package vista;

import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

/**
 * Panel que dibuja el árbol AVL: nodos, aristas, factores de equilibrio,
 * nodo desequilibrado en rojo y el movimiento de los nodos con flechas.
 * No depende del modelo: recibe listas de {@link Nodo}. El tiempo de la
 * animación (velocidad y pausa) lo maneja quien llama a {@link #setProgreso}.
 */
public class PanelArbol extends JPanel {

    /** Fotografía de un nodo en un instante dado. */
    public static class Nodo {
        /** Clave del nodo. */
        public final int clave;
        /** Clave del padre, o null si es la raíz. */
        public final Integer padre;
        /** Factor de equilibrio. */
        public final int fe;

        /**
         * @param clave clave del nodo
         * @param padre clave del padre, o null si es la raíz
         * @param fe factor de equilibrio
         */
        public Nodo(int clave, Integer padre, int fe) {
            this.clave = clave;
            this.padre = padre;
            this.fe = fe;
        }
    }

    private static final int RADIO = 20;
    private static final int PASO_X = 46;
    private static final int PASO_Y = 80;
    private static final int MARGEN = 50;

    private Map<Integer, Nodo> antes = new TreeMap<>();
    private Map<Integer, Nodo> despues = new TreeMap<>();
    private double progreso = 1.0;
    private Integer desequilibrado;
    private final Lienzo lienzo = new Lienzo();

    /** Crea el panel con el árbol vacío. */
    public PanelArbol() {
        super(new BorderLayout());
        lienzo.setBackground(Color.WHITE);
        add(new JScrollPane(lienzo), BorderLayout.CENTER);
    }

    /**
     * Muestra un árbol sin animación.
     * @param nodos todos los nodos del árbol
     */
    public void mostrar(List<Nodo> nodos) {
        antes = indexar(nodos);
        despues = antes;
        progreso = 1.0;
        actualizar();
    }
    /**
     * Prepara una animación entre dos estados. Una rotación doble se anima
     * con dos llamadas, una por cada rotación simple.
     * @param inicio árbol antes del movimiento
     * @param fin árbol después del movimiento
     */
    public void prepararTransicion(List<Nodo> inicio, List<Nodo> fin) {
        antes = indexar(inicio);
        despues = indexar(fin);
        progreso = 0.0;
        actualizar();
    }

    /**
     * Avanza la animación preparada.
     * @param t avance entre 0 (inicio) y 1 (final)
     */
    public void setProgreso(double t) {
        progreso = Math.max(0, Math.min(1, t));
        lienzo.repaint();
    }

    /**
     * Marca en rojo un nodo.
     * @param clave clave del nodo desequilibrado, o null para quitar la marca
     */
    public void setDesequilibrado(Integer clave) {
        desequilibrado = clave;
        lienzo.repaint();
    }

    private static Map<Integer, Nodo> indexar(List<Nodo> nodos) {
        Map<Integer, Nodo> mapa = new TreeMap<>();
        for (Nodo n : nodos) {
            mapa.put(n.clave, n);
        }
        return mapa;
    }

    /* La columna es el orden de la clave (recorrido inorden) y la fila, la profundidad. */
    private Map<Integer, Point2D> posiciones(Map<Integer, Nodo> arbol, double ancho) {
        Map<Integer, Point2D> pos = new HashMap<>();
        double x = Math.max(MARGEN, (ancho - (arbol.size() - 1) * PASO_X) / 2);
        for (Nodo n : arbol.values()) {
            int nivel = 0;
            for (Integer p = n.padre; p != null; p = arbol.get(p).padre) {
                nivel++;
            }
            pos.put(n.clave, new Point2D.Double(x, MARGEN + nivel * PASO_Y));
            x += PASO_X;
        }
        return pos;
    }

    private void actualizar() {
        int n = Math.max(antes.size(), despues.size());
        // Un AVL de hasta 100 nodos tiene como máximo 9 niveles.
        lienzo.setPreferredSize(new Dimension(n * PASO_X + 2 * MARGEN, 9 * PASO_Y + MARGEN));
        lienzo.revalidate();
        lienzo.repaint();
    }

    private class Lienzo extends JPanel {
        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (despues.isEmpty()) {
                texto(g, "El árbol está vacío", getWidth() / 2.0, getHeight() / 2.0, Color.GRAY, 18);
                g.dispose();
                return;
            }

            Map<Integer, Point2D> ini = posiciones(antes, getWidth());
            Map<Integer, Point2D> fin = posiciones(despues, getWidth());
            double t = progreso * progreso * (3 - 2 * progreso); // arranque y frenado suaves

            Map<Integer, Point2D> ahora = new HashMap<>();
            for (Integer k : despues.keySet()) {
                Point2D a = ini.getOrDefault(k, fin.get(k));
                Point2D b = fin.get(k);
                ahora.put(k, new Point2D.Double(a.getX() + (b.getX() - a.getX()) * t,
                        a.getY() + (b.getY() - a.getY()) * t));
            }

            // Las aristas viejas se desvanecen mientras aparecen las nuevas.
            aristas(g, antes, ahora, 1 - t);
            aristas(g, despues, ahora, t);

            boolean animando = progreso < 1;
            if (animando) {
                for (Integer k : despues.keySet()) {
                    Point2D a = ini.get(k);
                    if (a != null && a.distance(fin.get(k)) > 1) {
                        flecha(g, a, fin.get(k));
                    }
                }
            }

            for (Nodo n : despues.values()) {
                Point2D p = ahora.get(n.clave);
                boolean rojo = desequilibrado != null && desequilibrado == n.clave;
                boolean movil = animando && ini.containsKey(n.clave)
                        && ini.get(n.clave).distance(fin.get(n.clave)) > 1;
                Shape c = new Ellipse2D.Double(p.getX() - RADIO, p.getY() - RADIO, 2 * RADIO, 2 * RADIO);
                g.setColor(rojo ? new Color(211, 47, 47)
                        : movil ? new Color(255, 183, 77) : new Color(187, 222, 251));
                g.fill(c);
                g.setColor(Color.DARK_GRAY);
                g.setStroke(new BasicStroke(1.5f));
                g.draw(c);
                texto(g, String.valueOf(n.clave), p.getX(), p.getY(),
                        rojo ? Color.WHITE : Color.BLACK, 14);
                if (!animando) {
                    texto(g, "FE " + (n.fe > 0 ? "+" : "") + n.fe,
                            p.getX(), p.getY() - RADIO - 9, Color.DARK_GRAY, 11);
                }
            }
            g.dispose();
        }

        private void aristas(Graphics2D g, Map<Integer, Nodo> arbol,
                Map<Integer, Point2D> pos, double opacidad) {
            Graphics2D h = (Graphics2D) g.create();
            h.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) opacidad));
            h.setColor(Color.GRAY);
            h.setStroke(new BasicStroke(2f));
            for (Nodo n : arbol.values()) {
                if (n.padre != null && pos.containsKey(n.clave) && pos.containsKey(n.padre)) {
                    h.draw(new Line2D.Double(pos.get(n.clave), pos.get(n.padre)));
                }
            }
            h.dispose();
        }

        private void flecha(Graphics2D g, Point2D a, Point2D b) {
            double ang = Math.atan2(b.getY() - a.getY(), b.getX() - a.getX());
            Graphics2D h = (Graphics2D) g.create();
            h.setColor(new Color(230, 81, 0));
            h.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    10f, new float[] {7f, 5f}, 0f));
            h.draw(new Line2D.Double(a, b));
            h.translate(b.getX(), b.getY());
            h.rotate(ang);
            h.fillPolygon(new int[] {0, -13, -13}, new int[] {0, -7, 7}, 3);
            h.dispose();
        }

        private void texto(Graphics2D g, String s, double x, double y, Color color, int tam) {
            g.setFont(new Font("SansSerif", Font.BOLD, tam));
            FontMetrics fm = g.getFontMetrics();
            g.setColor(color);
            g.drawString(s, (float) (x - fm.stringWidth(s) / 2.0),
                    (float) (y + (fm.getAscent() - fm.getDescent()) / 2.0));
        }
    }
}
