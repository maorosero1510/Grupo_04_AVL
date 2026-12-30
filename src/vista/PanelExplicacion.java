package vista;

import javax.swing.*;
import java.awt.*;

public class PanelExplicacion extends JPanel {
    private JTextArea txtExplicacion;

    public PanelExplicacion() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Explicación de la Operación"));
        setPreferredSize(new Dimension(300, 0));

        txtExplicacion = new JTextArea();
        txtExplicacion.setEditable(false);
        txtExplicacion.setLineWrap(true);
        txtExplicacion.setWrapStyleWord(true);
        txtExplicacion.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtExplicacion.setMargin(new Insets(10, 10, 10, 10));

        txtExplicacion.setText("Bienvenido al Visualizador de Árboles AVL (Grupo 04).\n\n" +
                "• Ingrese un valor entero (1 - 100) y presione 'Insertar' o 'Eliminar'.\n" +
                "• Utilice las opciones del panel inferior para pausar o ajustar la velocidad de animación.");

        add(new JScrollPane(txtExplicacion), BorderLayout.CENTER);
    }

    // Método para que el controlador actualice el texto durante la animación
    public void setExplicacion(String texto) {
        txtExplicacion.setText(texto);
    }

    public void limpiar() {
        txtExplicacion.setText("");
    }
}