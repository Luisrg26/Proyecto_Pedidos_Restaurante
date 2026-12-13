package restaurante;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaRestaurante ventana = new VentanaRestaurante();
            ventana.setVisible(true);
        });
    }
}