package restaurante;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

public class TarjetaPlatoPanel extends JPanel {

    private static final Color FONDO_NORMAL = new Color(24, 31, 42);
    private static final Color FONDO_HOVER = new Color(34, 44, 60);
    private static final Color BORDE_NORMAL = new Color(45, 56, 74);
    private static final Color BORDE_ACTIVO = new Color(245, 158, 11);

    private final PlatoCatalogo plato;
    private int cantidadEnComanda;
    private boolean hover;

    public TarjetaPlatoPanel(PlatoCatalogo plato, int cantidadEnComanda, Consumer<PlatoCatalogo> onClick) {
        this.plato = plato;
        this.cantidadEnComanda = cantidadEnComanda;

        setLayout(new BorderLayout(0, 6));
        setPreferredSize(new Dimension(155, 158));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        actualizarEstilo();

        JPanel zonaVisual = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibujarIlustracion(g, getWidth(), getHeight());
            }
        };
        zonaVisual.setOpaque(false);
        zonaVisual.setPreferredSize(new Dimension(140, 86));

        JLabel lblNombre = new JLabel(plato.getNombre(), SwingConstants.CENTER);
        lblNombre.setForeground(new Color(241, 245, 249));
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 12));

        JLabel lblDetalle = new JLabel(
                String.format("%.2f €  ·  %d min", plato.getPrecio(), plato.getTiempoMin()),
                SwingConstants.CENTER
        );
        lblDetalle.setForeground(new Color(251, 191, 36));
        lblDetalle.setFont(new Font("SansSerif", Font.BOLD, 12));

        JPanel pie = new JPanel(new GridLayout(2, 1, 0, 2));
        pie.setOpaque(false);
        pie.add(lblNombre);
        pie.add(lblDetalle);

        add(zonaVisual, BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                actualizarEstilo();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                actualizarEstilo();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.accept(plato);
            }
        });
    }

    public void setCantidadEnComanda(int cantidadEnComanda) {
        this.cantidadEnComanda = cantidadEnComanda;
        actualizarEstilo();
        repaint();
    }

    private void actualizarEstilo() {
        setBackground(hover ? FONDO_HOVER : FONDO_NORMAL);
        Color borde = cantidadEnComanda > 0 ? BORDE_ACTIVO : (hover ? new Color(96, 165, 250) : BORDE_NORMAL);
        setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(borde, cantidadEnComanda > 0 ? 2 : 1, true),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
    }

    private void dibujarIlustracion(Graphics g, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cx = w / 2;
        int cy = h / 2 + 2;

        // Fondo circular suave detrás del plato
        g2.setColor(new Color(38, 49, 67));
        g2.fillOval(cx - 34, cy - 34, 68, 68);

        switch (plato.getIconoTipo()) {
            case "hamburguesa" -> {
                g2.setColor(new Color(217, 119, 6));
                g2.fillArc(cx - 24, cy - 16, 48, 22, 0, 180);
                g2.setColor(new Color(34, 197, 94));
                g2.fillRoundRect(cx - 23, cy - 6, 46, 6, 4, 4);
                g2.setColor(new Color(120, 53, 15));
                g2.fillRoundRect(cx - 22, cy, 44, 8, 4, 4);
                g2.setColor(new Color(217, 119, 6));
                g2.fillRoundRect(cx - 24, cy + 8, 48, 8, 4, 4);
            }
            case "pescado" -> {
                g2.setColor(new Color(251, 146, 60));
                g2.fillOval(cx - 22, cy - 11, 44, 22);
                int[] px = {cx + 20, cx + 31, cx + 31};
                int[] py = {cy, cy - 10, cy + 10};
                g2.fillPolygon(px, py, 3);
                g2.setColor(new Color(17, 21, 28));
                g2.fillOval(cx - 14, cy - 4, 5, 5);
            }
            case "carne" -> {
                g2.setColor(new Color(153, 27, 27));
                g2.fillRoundRect(cx - 22, cy - 12, 44, 24, 12, 12);
                g2.setColor(new Color(254, 243, 199));
                g2.fillOval(cx + 8, cy - 5, 8, 10);
            }
            case "pasta" -> {
                g2.setColor(new Color(234, 179, 8));
                g2.setStroke(new BasicStroke(3f));
                g2.drawArc(cx - 18, cy - 14, 36, 20, 10, 160);
                g2.drawArc(cx - 14, cy - 8, 28, 18, 10, 160);
                g2.setColor(new Color(226, 232, 240));
                g2.fillRoundRect(cx - 24, cy + 4, 48, 10, 6, 6);
            }
            case "postre" -> {
                g2.setColor(new Color(254, 240, 138));
                int[] tx = {cx - 20, cx + 20, cx};
                int[] ty = {cy + 12, cy + 12, cy - 14};
                g2.fillPolygon(tx, ty, 3);
                g2.setColor(new Color(239, 68, 68));
                g2.fillOval(cx - 4, cy - 19, 8, 8);
            }
            default -> {
                g2.setColor(new Color(245, 158, 11));
                g2.fillRoundRect(cx - 22, cy - 10, 44, 20, 10, 10);
                g2.setColor(new Color(22, 163, 74));
                g2.fillOval(cx - 12, cy - 6, 8, 8);
                g2.fillOval(cx + 4, cy - 2, 8, 8);
            }
        }

        // Badge de cantidad en la comanda
        if (cantidadEnComanda > 0) {
            g2.setColor(new Color(16, 185, 129));
            g2.fillOval(w - 28, 2, 24, 24);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            String badge = String.valueOf(cantidadEnComanda);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(badge, w - 16 - fm.stringWidth(badge) / 2, 18);
        }

        g2.dispose();
    }
}