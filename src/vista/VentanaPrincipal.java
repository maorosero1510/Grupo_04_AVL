package vista;

import java.awt.*;
import javax.swing.*;

public class VentanaPrincipal extends JFrame {

    // Componentes de Entrada
    private JTextField txtClave;
    private JButton btnInsertar;
    private JButton btnEliminar;
    private JButton btnReiniciar;

    // Componentes de Control de Animación
    private JButton btnPausarContinuar;
    private JRadioButton rbtLenta;
    private JRadioButton rbtNormal;
    private JRadioButton rbtRapida;
    private ButtonGroup grupoVelocidad;
    private JLabel lblEstado;

    // Paneles de la Vista
    private JPanel panelArbolPlaceholder; // Reservado para el PanelArbol del Integrante 2
    private PanelExplicacion panelExplicacion;

    public VentanaPrincipal() {
        super("Visualizador Animado de Árboles AVL - Grupo 04");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // --- NORTE: ENTRADA Y BOTONES PRINCIPALES ---
        JPanel panelNorte = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panelNorte.setBorder(BorderFactory.createEtchedBorder());

        panelNorte.add(new JLabel("Clave (1 - 100):"));
        txtClave = new JTextField(8);
        panelNorte.add(txtClave);

        btnInsertar = new JButton("Insertar");
        btnEliminar = new JButton("Eliminar");
        btnReiniciar = new JButton("Reiniciar Árbol");

        panelNorte.add(btnInsertar);
        panelNorte.add(btnEliminar);
        panelNorte.add(btnReiniciar);

        add(panelNorte, BorderLayout.NORTH);

        // --- CENTRO: ESPACIO PARA EL ÁRBOLES (Panel del Integrante 2) ---
        panelArbolPlaceholder = new JPanel();
        panelArbolPlaceholder.setBackground(Color.WHITE);
        panelArbolPlaceholder.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        add(panelArbolPlaceholder, BorderLayout.CENTER);

        // --- ESTE: PANEL LATERAL DE EXPLICACIÓN ---
        panelExplicacion = new PanelExplicacion();
        add(panelExplicacion, BorderLayout.EAST);

        // --- SUR: CONTROLES DE VELOCIDAD Y BARRA DE ESTADO ---
        JPanel panelSur = new JPanel(new BorderLayout());
        JPanel panelControles = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));

        btnPausarContinuar = new JButton("Pausar");

        rbtLenta = new JRadioButton("Lenta");
        rbtNormal = new JRadioButton("Normal", true); // Seleccionado por defecto
        rbtRapida = new JRadioButton("Rápida");

        grupoVelocidad = new ButtonGroup();
        grupoVelocidad.add(rbtLenta);
        grupoVelocidad.add(rbtNormal);
        grupoVelocidad.add(rbtRapida);

        panelControles.add(btnPausarContinuar);
        panelControles.add(new JLabel(" | Velocidad:"));
        panelControles.add(rbtLenta);
        panelControles.add(rbtNormal);
        panelControles.add(rbtRapida);

        lblEstado = new JLabel(" Estado: Listo", JLabel.LEFT);
        lblEstado.setPreferredSize(new Dimension(0, 25));
        lblEstado.setBorder(BorderFactory.createLoweredBevelBorder());

        panelSur.add(panelControles, BorderLayout.CENTER);
        panelSur.add(lblEstado, BorderLayout.SOUTH);

        add(panelSur, BorderLayout.SOUTH);
    }

    // Método para cambiar el panel central cuando el Integrante 2 tenga listo su PanelArbol
    public void setPanelArbol(JPanel nuevoPanel) {
        remove(panelArbolPlaceholder);
        panelArbolPlaceholder = nuevoPanel;
        add(panelArbolPlaceholder, BorderLayout.CENTER);
        revalidate();
        repaint();
    }

    // Getters para que el Integrante 4 (Controlador) conecte las acciones
    public JTextField getTxtClave() { return txtClave; }
    public JButton getBtnInsertar() { return btnInsertar; }
    public JButton getBtnEliminar() { return btnEliminar; }
    public JButton getBtnReiniciar() { return btnReiniciar; }
    public JButton getBtnPausarContinuar() { return btnPausarContinuar; }
    public JRadioButton getRbtLenta() { return rbtLenta; }
    public JRadioButton getRbtNormal() { return rbtNormal; }
    public JRadioButton getRbtRapida() { return rbtRapida; }
    public PanelExplicacion getPanelExplicacion() { return panelExplicacion; }
    public JLabel getLblEstado() { return lblEstado; }
}