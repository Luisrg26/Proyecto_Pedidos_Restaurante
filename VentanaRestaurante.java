package restaurante;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VentanaRestaurante extends JFrame {

    private static final Color BG_APP = new Color(15, 20, 28);
    private static final Color BG_PANEL = new Color(22, 29, 40);
    private static final Color BG_CARD = new Color(30, 39, 54);
    private static final Color TEXT_MAIN = new Color(241, 245, 249);
    private static final Color TEXT_MUTED = new Color(148, 163, 184);
    private static final Color ACCENT_AMBER = new Color(245, 158, 11);
    private static final Color ACCENT_GREEN = new Color(16, 185, 129);
    private static final Color ACCENT_BLUE = new Color(59, 130, 246);
    private static final Color ACCENT_RED = new Color(153, 27, 27);

    private final List<PlatoCatalogo> catalogo = DatosEjemplo.crearCatalogo();
    private final List<Pedido> colaCocina = new ArrayList<>();
    private final Map<String, Integer> comandaActual = new LinkedHashMap<>();
    private final Map<String, TarjetaPlatoPanel> tarjetasPorPlato = new HashMap<>();

    private final AlgoritmosClasicos algoritmos = new AlgoritmosClasicos();
    private final HeuristicaCocineros heuristica = new HeuristicaCocineros();

    private final CardLayout cardLayoutCentral = new CardLayout();
    private final JPanel panelCentralCards = new JPanel(cardLayoutCentral);

    private String mesaSeleccionada = "Mesa 5";
    private String categoriaActiva = "Principales";
    private String subcategoriaActiva = "Todas";
    private String filtroBusqueda = "";
    private int siguienteId = 109;

    // Componentes TPV
    private final JLabel lblMesaActiva = new JLabel("Mesa 5");
    private final JLabel lblComandaContador = new JLabel("0");
    private final JLabel lblComandaTotal = new JLabel("0,00 €");
    private final JLabel lblComandaSub = new JLabel("0 productos");
    private final JTextArea areaComandaDetalle = new JTextArea();
    private final JPanel gridPlatos = new JPanel(new GridLayout(0, 4, 12, 12));

    // Componentes Barra Superior
    private final JButton btnVerCola = crearBotonPildora("Cola Cocina (0)", BG_CARD, ACCENT_GREEN);

    // Componentes Cocina & Algoritmos
    private final DefaultTableModel modeloCocina;
    private final JTable tablaCocina;
    private final JSpinner spCocineros = new JSpinner(new SpinnerNumberModel(3, 1, 8, 1));
    private final JSpinner spTiempoBuscar = new JSpinner(new SpinnerNumberModel(12, 1, 120, 1));
    private final JComboBox<String> cmbOrden = new JComboBox<>(new String[]{
            "Más rápidos primero (Ascendente)",
            "Más lentos primero (Descendente)"
    });
    private final JTextArea areaResumenAlg = new JTextArea();
    private final JTextArea areaPasosAlg = new JTextArea();
    private final JLabel lblBarraEstado = new JLabel("Listo · TPV activo en Mesa 5");

    public VentanaRestaurante() {
        super("TPV & Simulador de Cocina — Restaurante");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);

        colaCocina.addAll(DatosEjemplo.crearPedidosIniciales());

        String[] cols = {"ID", "Mesa", "Plato", "Ud.", "Tiempo"};
        modeloCocina = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaCocina = new JTable(modeloCocina);
        tablaCocina.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCocina.setBackground(BG_CARD);
        tablaCocina.setForeground(TEXT_MAIN);
        tablaCocina.setSelectionBackground(ACCENT_BLUE);
        tablaCocina.setSelectionForeground(Color.WHITE);
        tablaCocina.setRowHeight(26);
        tablaCocina.getTableHeader().setBackground(BG_PANEL);
        tablaCocina.getTableHeader().setForeground(ACCENT_AMBER);
        tablaCocina.getTableHeader().setReorderingAllowed(false);

        configurarAreasTexto();
        construirInterfaz();
        refrescarGridPlatos();
        refrescarComanda();
        refrescarTablaCocina();
    }

    private void configurarAreasTexto() {
        areaComandaDetalle.setEditable(false);
        areaComandaDetalle.setBackground(BG_CARD);
        areaComandaDetalle.setForeground(TEXT_MAIN);
        areaComandaDetalle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        areaComandaDetalle.setBorder(new EmptyBorder(8, 8, 8, 8));

        areaResumenAlg.setEditable(false);
        areaResumenAlg.setBackground(BG_CARD);
        areaResumenAlg.setForeground(TEXT_MAIN);
        areaResumenAlg.setFont(new Font("SansSerif", Font.PLAIN, 13));
        areaResumenAlg.setBorder(new EmptyBorder(10, 10, 10, 10));

        areaPasosAlg.setEditable(false);
        areaPasosAlg.setBackground(new Color(11, 15, 22));
        areaPasosAlg.setForeground(new Color(167, 243, 208));
        areaPasosAlg.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaPasosAlg.setBorder(new EmptyBorder(10, 10, 10, 10));
    }

    private void construirInterfaz() {
        JPanel raiz = new JPanel(new BorderLayout(0, 0));
        raiz.setBackground(BG_APP);

        raiz.add(crearBarraSuperior(), BorderLayout.NORTH);

        panelCentralCards.add(crearVistaTPV(), "TPV");
        panelCentralCards.add(crearVistaCocinaYAlgoritmos(), "ALGORITMOS");
        raiz.add(panelCentralCards, BorderLayout.CENTER);

        raiz.add(crearBarraInferior(), BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private JPanel crearBarraSuperior() {
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBackground(BG_PANEL);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(36, 46, 62)),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izq.setOpaque(false);

        JButton btnMesa = crearBotonPildora("+ " + mesaSeleccionada, BG_CARD, TEXT_MAIN);
        btnMesa.addActionListener(e -> {
            String[] mesas = {"Mesa 1", "Mesa 2", "Mesa 3", "Mesa 4", "Mesa 5", "Mesa 6", "Mesa 7", "Mesa 8"};
            String elegida = (String) JOptionPane.showInputDialog(
                    this, "Selecciona la mesa activa:", "Cambiar mesa",
                    JOptionPane.PLAIN_MESSAGE, null, mesas, mesaSeleccionada
            );
            if (elegida != null) {
                mesaSeleccionada = elegida;
                btnMesa.setText("+ " + mesaSeleccionada);
                lblMesaActiva.setText(mesaSeleccionada);
                actualizarEstado("Mesa seleccionada: " + mesaSeleccionada);
            }
        });

        lblMesaActiva.setForeground(TEXT_MAIN);
        lblMesaActiva.setFont(new Font("SansSerif", Font.BOLD, 15));

        JLabel lblTurno = new JLabel("Comida · Turno activo");
        lblTurno.setForeground(TEXT_MUTED);
        lblTurno.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel infoMesa = new JPanel(new GridLayout(2, 1));
        infoMesa.setOpaque(false);
        infoMesa.add(lblMesaActiva);
        infoMesa.add(lblTurno);

        izq.add(btnMesa);
        izq.add(infoMesa);

        JPanel centro = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        centro.setOpaque(false);

        JTextField txtBuscar = new JTextField(14);
        txtBuscar.setBackground(BG_CARD);
        txtBuscar.setForeground(TEXT_MAIN);
        txtBuscar.setCaretColor(ACCENT_AMBER);
        txtBuscar.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(51, 65, 85), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        txtBuscar.setToolTipText("Buscar plato por nombre...");
        txtBuscar.addActionListener(e -> {
            filtroBusqueda = txtBuscar.getText().trim().toLowerCase();
            refrescarGridPlatos();
        });

        JButton btnBuscar = crearBotonPildora("Buscar", BG_CARD, TEXT_MAIN);
        btnBuscar.addActionListener(e -> {
            filtroBusqueda = txtBuscar.getText().trim().toLowerCase();
            refrescarGridPlatos();
        });

        JButton btnPestanaTPV = crearBotonPildora("Carta", ACCENT_AMBER, new Color(17, 24, 39));
        JButton btnPestanaAlg = crearBotonPildora("Cocina y Simulación", ACCENT_BLUE, Color.WHITE);

        btnPestanaTPV.addActionListener(e -> {
            cardLayoutCentral.show(panelCentralCards, "TPV");
            btnPestanaTPV.setBackground(ACCENT_AMBER);
            btnPestanaTPV.setForeground(new Color(17, 24, 39));
            btnPestanaAlg.setBackground(BG_CARD);
            btnPestanaAlg.setForeground(TEXT_MAIN);
            actualizarEstado("Vista TPV: pulsa un plato para añadirlo a la comanda.");
        });

        btnPestanaAlg.addActionListener(e -> {
            cardLayoutCentral.show(panelCentralCards, "ALGORITMOS");
            btnPestanaAlg.setBackground(ACCENT_BLUE);
            btnPestanaAlg.setForeground(Color.WHITE);
            btnPestanaTPV.setBackground(BG_CARD);
            btnPestanaTPV.setForeground(TEXT_MAIN);
            actualizarEstado("Vista Cocina y Simulación: gestiona pedidos o ejecuta simulaciones.");
        });

        centro.add(txtBuscar);
        centro.add(btnBuscar);
        centro.add(btnPestanaTPV);
        centro.add(btnPestanaAlg);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        der.setOpaque(false);
        btnVerCola.addActionListener(e -> btnPestanaAlg.doClick());
        der.add(btnVerCola);

        top.add(izq, BorderLayout.WEST);
        top.add(centro, BorderLayout.CENTER);
        top.add(der, BorderLayout.EAST);
        return top;
    }

    private JPanel crearVistaTPV() {
        JPanel vista = new JPanel(new BorderLayout(12, 12));
        vista.setBackground(BG_APP);
        vista.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel lateralComanda = new JPanel(new BorderLayout(8, 8));
        lateralComanda.setPreferredSize(new Dimension(235, 0));
        lateralComanda.setBackground(BG_PANEL);
        lateralComanda.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(36, 46, 62), 1, true),
                new EmptyBorder(14, 12, 14, 12)
        ));

        JPanel cabeceraComanda = new JPanel(new GridLayout(4, 1, 0, 4));
        cabeceraComanda.setOpaque(false);

        JLabel lblTitulo = new JLabel("COMANDA", SwingConstants.CENTER);
        lblTitulo.setForeground(TEXT_MUTED);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));

        lblComandaContador.setForeground(ACCENT_AMBER);
        lblComandaContador.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblComandaContador.setHorizontalAlignment(SwingConstants.CENTER);

        lblComandaTotal.setForeground(ACCENT_BLUE);
        lblComandaTotal.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblComandaTotal.setHorizontalAlignment(SwingConstants.CENTER);

        lblComandaSub.setForeground(TEXT_MUTED);
        lblComandaSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblComandaSub.setHorizontalAlignment(SwingConstants.CENTER);

        cabeceraComanda.add(lblTitulo);
        cabeceraComanda.add(lblComandaContador);
        cabeceraComanda.add(lblComandaTotal);
        cabeceraComanda.add(lblComandaSub);

        JPanel accionesComanda = new JPanel(new GridLayout(2, 1, 0, 6));
        accionesComanda.setOpaque(false);

        JButton btnQuitarUd = crearBotonPildora("Quitar 1 ud.", BG_CARD, TEXT_MAIN);
        btnQuitarUd.addActionListener(e -> quitarUnidadComanda());

        JButton btnEnviarCocina = crearBotonPildora("Enviar a Cocina", ACCENT_GREEN, Color.WHITE);
        btnEnviarCocina.addActionListener(e -> enviarComandaACocina());

        accionesComanda.add(btnQuitarUd);
        accionesComanda.add(btnEnviarCocina);

        lateralComanda.add(cabeceraComanda, BorderLayout.NORTH);
        lateralComanda.add(new JScrollPane(areaComandaDetalle), BorderLayout.CENTER);
        lateralComanda.add(accionesComanda, BorderLayout.SOUTH);

        JPanel centroCatalogo = new JPanel(new BorderLayout(8, 10));
        centroCatalogo.setOpaque(false);

        JPanel filtros = new JPanel(new GridLayout(2, 1, 0, 8));
        filtros.setOpaque(false);

        JPanel filaCategorias = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaCategorias.setOpaque(false);
        String[] cats = {"Principales", "Entrantes", "Pasta", "Postres"};
        for (String c : cats) {
            JButton b = crearBotonPildora(c, c.equals(categoriaActiva) ? ACCENT_AMBER : BG_CARD,
                    c.equals(categoriaActiva) ? new Color(17, 24, 39) : TEXT_MAIN);
            b.addActionListener(ev -> {
                categoriaActiva = c;
                subcategoriaActiva = "Todas";
                refrescarGridPlatos();
                actualizarEstado("Categoría: " + categoriaActiva);
            });
            filaCategorias.add(b);
        }

        JPanel filaSub = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaSub.setOpaque(false);
        JLabel lblSub = new JLabel("Subcategorías:");
        lblSub.setForeground(TEXT_MUTED);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        filaSub.add(lblSub);

        String[] subs = {"Todas", "Carnes", "Aves", "Hamburguesas", "Pescados"};
        for (String s : subs) {
            JButton b = crearBotonPildora(s, s.equals(subcategoriaActiva) ? ACCENT_GREEN : BG_CARD,
                    s.equals(subcategoriaActiva) ? Color.WHITE : TEXT_MAIN);
            b.addActionListener(ev -> {
                subcategoriaActiva = s;
                refrescarGridPlatos();
            });
            filaSub.add(b);
        }

        filtros.add(filaCategorias);
        filtros.add(filaSub);

        gridPlatos.setBackground(BG_APP);
        JScrollPane scrollGrid = new JScrollPane(gridPlatos);
        scrollGrid.setBorder(BorderFactory.createEmptyBorder());
        scrollGrid.getViewport().setBackground(BG_APP);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(16);

        centroCatalogo.add(filtros, BorderLayout.NORTH);
        centroCatalogo.add(scrollGrid, BorderLayout.CENTER);

        vista.add(lateralComanda, BorderLayout.WEST);
        vista.add(centroCatalogo, BorderLayout.CENTER);
        return vista;
    }

    private JPanel crearVistaCocinaYAlgoritmos() {
        JPanel vista = new JPanel(new BorderLayout(12, 12));
        vista.setBackground(BG_APP);
        vista.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel izq = new JPanel(new BorderLayout(8, 8));
        izq.setPreferredSize(new Dimension(430, 0));
        izq.setBackground(BG_PANEL);
        izq.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(36, 46, 62), 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JPanel cabeceraCola = new JPanel(new BorderLayout(6, 0));
        cabeceraCola.setOpaque(false);

        JLabel lblTituloCola = new JLabel("Pedidos en cocina");
        lblTituloCola.setForeground(TEXT_MAIN);
        lblTituloCola.setFont(new Font("SansSerif", Font.BOLD, 15));

        JButton btnCancelarPedido = crearBotonPildora("Cancelar pedido", ACCENT_RED, Color.WHITE);
        btnCancelarPedido.addActionListener(e -> cancelarPedidoSeleccionado());

        cabeceraCola.add(lblTituloCola, BorderLayout.WEST);
        cabeceraCola.add(btnCancelarPedido, BorderLayout.EAST);

        JPanel panelControles = new JPanel(new GridLayout(0, 1, 8, 8));
        panelControles.setOpaque(false);

        JPanel filaOrden = new JPanel(new BorderLayout(6, 0));
        filaOrden.setOpaque(false);
        cmbOrden.setBackground(BG_CARD);
        cmbOrden.setForeground(TEXT_MAIN);
        JButton btnOrdenar = crearBotonPildora("Ordenar pedidos", ACCENT_BLUE, Color.WHITE);
        btnOrdenar.addActionListener(e -> ejecutarOrdenacion());
        filaOrden.add(cmbOrden, BorderLayout.CENTER);
        filaOrden.add(btnOrdenar, BorderLayout.EAST);

        JPanel filaBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filaBuscar.setOpaque(false);
        JLabel lblMin = new JLabel("Tiempo (min):");
        lblMin.setForeground(TEXT_MUTED);
        JButton btnBuscarTiempo = crearBotonPildora("Buscar pedido", BG_CARD, TEXT_MAIN);
        btnBuscarTiempo.addActionListener(e -> ejecutarBusquedaTiempo());
        filaBuscar.add(lblMin);
        filaBuscar.add(spTiempoBuscar);
        filaBuscar.add(btnBuscarTiempo);

        JButton btnPlatoEstrella = crearBotonPildora("Detectar plato mayoritario", ACCENT_AMBER, new Color(17, 24, 39));
        btnPlatoEstrella.addActionListener(e -> ejecutarPlatoMayoritario());

        JPanel filaCocineros = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filaCocineros.setOpaque(false);
        JLabel lblCoc = new JLabel("Cocineros:");
        lblCoc.setForeground(TEXT_MUTED);
        JButton btnCompararReparto = crearBotonPildora("Comparar reparto a cocineros", ACCENT_GREEN, Color.WHITE);
        btnCompararReparto.addActionListener(e -> ejecutarComparativaCocineros());
        filaCocineros.add(lblCoc);
        filaCocineros.add(spCocineros);
        filaCocineros.add(btnCompararReparto);

        panelControles.add(filaOrden);
        panelControles.add(filaBuscar);
        panelControles.add(btnPlatoEstrella);
        panelControles.add(filaCocineros);

        izq.add(cabeceraCola, BorderLayout.NORTH);
        izq.add(new JScrollPane(tablaCocina), BorderLayout.CENTER);
        izq.add(panelControles, BorderLayout.SOUTH);

        JSplitPane der = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        der.setResizeWeight(0.38);
        der.setBorder(BorderFactory.createEmptyBorder());

        JPanel boxResumen = new JPanel(new BorderLayout(4, 4));
        boxResumen.setBackground(BG_PANEL);
        boxResumen.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(36, 46, 62), 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
        JLabel lblRes = new JLabel("Resultado y comparativa");
        lblRes.setForeground(TEXT_MAIN);
        lblRes.setFont(new Font("SansSerif", Font.BOLD, 14));
        boxResumen.add(lblRes, BorderLayout.NORTH);
        boxResumen.add(new JScrollPane(areaResumenAlg), BorderLayout.CENTER);

        JPanel boxPasos = new JPanel(new BorderLayout(4, 4));
        boxPasos.setBackground(BG_PANEL);
        boxPasos.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(36, 46, 62), 1, true),
                new EmptyBorder(10, 10, 10, 10)
        ));
        JLabel lblPasos = new JLabel("Pasos ejecutados (traza del algoritmo)");
        lblPasos.setForeground(TEXT_MAIN);
        lblPasos.setFont(new Font("SansSerif", Font.BOLD, 14));
        boxPasos.add(lblPasos, BorderLayout.NORTH);
        boxPasos.add(new JScrollPane(areaPasosAlg), BorderLayout.CENTER);

        der.setTopComponent(boxResumen);
        der.setBottomComponent(boxPasos);

        vista.add(izq, BorderLayout.WEST);
        vista.add(der, BorderLayout.CENTER);
        return vista;
    }

    private JPanel crearBarraInferior() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(BG_PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(36, 46, 62)),
                new EmptyBorder(8, 14, 8, 14)
        ));

        lblBarraEstado.setForeground(TEXT_MUTED);
        lblBarraEstado.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel accionesDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        accionesDer.setOpaque(false);

        JButton btnLimpiar = crearBotonPildora("Limpiar comanda", BG_CARD, TEXT_MAIN);
        btnLimpiar.addActionListener(e -> {
            comandaActual.clear();
            refrescarGridPlatos();
            refrescarComanda();
            actualizarEstado("Comanda limpiada.");
        });

        JButton btnRestaurar = crearBotonPildora("Restaurar datos", BG_CARD, ACCENT_AMBER);
        btnRestaurar.addActionListener(e -> {
            comandaActual.clear();
            colaCocina.clear();
            colaCocina.addAll(DatosEjemplo.crearPedidosIniciales());
            siguienteId = 109;
            refrescarGridPlatos();
            refrescarComanda();
            refrescarTablaCocina();
            actualizarEstado("Datos de ejemplo restaurados.");
        });

        JButton btnSalir = crearBotonPildora("Salida", ACCENT_RED, Color.WHITE);
        btnSalir.addActionListener(e -> dispose());

        accionesDer.add(btnLimpiar);
        accionesDer.add(btnRestaurar);
        accionesDer.add(btnSalir);

        bar.add(lblBarraEstado, BorderLayout.WEST);
        bar.add(accionesDer, BorderLayout.EAST);
        return bar;
    }

    private JButton crearBotonPildora(String texto, Color fondo, Color textoColor) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(textoColor);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(fondo.darker(), 1, true),
                new EmptyBorder(7, 13, 7, 13)
        ));
        return btn;
    }

    private void refrescarGridPlatos() {
        gridPlatos.removeAll();
        tarjetasPorPlato.clear();

        for (PlatoCatalogo p : catalogo) {
            boolean coincideCat = categoriaActiva.equals("Principales")
                    ? (p.getCategoria().equals("Principales") || !filtroBusqueda.isEmpty())
                    : p.getCategoria().equalsIgnoreCase(categoriaActiva);

            boolean coincideSub = subcategoriaActiva.equals("Todas")
                    || p.getSubcategoria().equalsIgnoreCase(subcategoriaActiva);

            boolean coincideTexto = filtroBusqueda.isEmpty()
                    || p.getNombre().toLowerCase().contains(filtroBusqueda);

            if (coincideCat && coincideSub && coincideTexto) {
                int cant = comandaActual.getOrDefault(p.getNombre(), 0);
                TarjetaPlatoPanel tarjeta = new TarjetaPlatoPanel(p, cant, this::anadirPlatoAComanda);
                tarjetasPorPlato.put(p.getNombre(), tarjeta);
                gridPlatos.add(tarjeta);
            }
        }

        gridPlatos.revalidate();
        gridPlatos.repaint();
    }

    private void anadirPlatoAComanda(PlatoCatalogo plato) {
        int nuevaCant = comandaActual.getOrDefault(plato.getNombre(), 0) + 1;
        comandaActual.put(plato.getNombre(), nuevaCant);
        TarjetaPlatoPanel tarjeta = tarjetasPorPlato.get(plato.getNombre());
        if (tarjeta != null) {
            tarjeta.setCantidadEnComanda(nuevaCant);
        }
        refrescarComanda();
        actualizarEstado("Añadido '" + plato.getNombre() + "' a " + mesaSeleccionada);
    }

    private void quitarUnidadComanda() {
        if (comandaActual.isEmpty()) {
            actualizarEstado("No hay platos en la comanda para quitar.");
            return;
        }
        List<String> platos = new ArrayList<>(comandaActual.keySet());
        String ultimoPlato = platos.get(platos.size() - 1);
        int actual = comandaActual.get(ultimoPlato);
        if (actual <= 1) {
            comandaActual.remove(ultimoPlato);
        } else {
            comandaActual.put(ultimoPlato, actual - 1);
        }
        TarjetaPlatoPanel tarjeta = tarjetasPorPlato.get(ultimoPlato);
        if (tarjeta != null) {
            tarjeta.setCantidadEnComanda(comandaActual.getOrDefault(ultimoPlato, 0));
        }
        refrescarComanda();
        actualizarEstado("Quitada 1 unidad de '" + ultimoPlato + "' de la comanda.");
    }

    private void cancelarPedidoSeleccionado() {
        int fila = tablaCocina.getSelectedRow();
        if (fila < 0 || fila >= colaCocina.size()) {
            JOptionPane.showMessageDialog(this, "Selecciona un pedido de la tabla 'Pedidos en cocina' para cancelarlo.");
            return;
        }
        Pedido eliminado = colaCocina.remove(fila);
        refrescarTablaCocina();
        actualizarEstado("Cancelado pedido #" + eliminado.getId() + " (" + eliminado.getPlatoPrincipal() + ").");
    }

    private void enviarComandaACocina() {
        if (comandaActual.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Haz clic en algún plato de la carta para añadirlo a la comanda.");
            return;
        }

        for (Map.Entry<String, Integer> entry : comandaActual.entrySet()) {
            PlatoCatalogo plato = buscarPlatoPorNombre(entry.getKey());
            int tiempo = plato != null ? plato.getTiempoMin() : 12;
            colaCocina.add(new Pedido(siguienteId++, mesaSeleccionada, entry.getKey(), entry.getValue(), tiempo));
        }

        comandaActual.clear();
        refrescarGridPlatos();
        refrescarComanda();
        refrescarTablaCocina();
        actualizarEstado("Comanda de " + mesaSeleccionada + " enviada a cocina.");
    }

    private PlatoCatalogo buscarPlatoPorNombre(String nombre) {
        for (PlatoCatalogo p : catalogo) {
            if (p.getNombre().equals(nombre)) {
                return p;
            }
        }
        return null;
    }

    private void refrescarComanda() {
        int totalUnidades = 0;
        double totalEuros = 0.0;
        StringBuilder sb = new StringBuilder();

        for (Map.Entry<String, Integer> entry : comandaActual.entrySet()) {
            PlatoCatalogo p = buscarPlatoPorNombre(entry.getKey());
            int ud = entry.getValue();
            double precioUd = p != null ? p.getPrecio() : 10.0;
            totalUnidades += ud;
            totalEuros += ud * precioUd;
            sb.append(String.format("• %dx %s (%.2f €)\n", ud, entry.getKey(), ud * precioUd));
        }

        lblComandaContador.setText(String.valueOf(totalUnidades));
        lblComandaTotal.setText(String.format("%.2f €", totalEuros).replace('.', ','));
        lblComandaSub.setText(totalUnidades + (totalUnidades == 1 ? " producto" : " productos"));
        areaComandaDetalle.setText(sb.length() == 0 ? "Pulsa en un plato para comenzar..." : sb.toString());
    }

    private void refrescarTablaCocina() {
        modeloCocina.setRowCount(0);
        for (Pedido p : colaCocina) {
            modeloCocina.addRow(new Object[]{
                    "#" + p.getId(),
                    p.getMesa(),
                    p.getPlatoPrincipal(),
                    p.getCantidadPlatos(),
                    p.getTiempoPreparacionMin() + " min"
            });
        }
        refrescarContadorCola();
    }

    private void refrescarContadorCola() {
        btnVerCola.setText("Cola Cocina (" + colaCocina.size() + ")");
    }

    private void ejecutarOrdenacion() {
        if (colaCocina.isEmpty()) return;
        boolean asc = cmbOrden.getSelectedIndex() == 0;
        ResultadoEjecucion res = algoritmos.ordenarPorTiempoMergeSort(colaCocina, asc);
        colaCocina.clear();
        colaCocina.addAll(res.getPedidosResultado());
        refrescarTablaCocina();
        areaResumenAlg.setText(res.getResumen());
        areaPasosAlg.setText(String.join("\n", res.getTrazaPasos()));
        areaPasosAlg.setCaretPosition(0);
        actualizarEstado("Cola ordenada por tiempo de preparación.");
    }

    private void ejecutarBusquedaTiempo() {
        if (colaCocina.isEmpty()) return;
        int objetivo = (Integer) spTiempoBuscar.getValue();
        ResultadoEjecucion ordenada = algoritmos.ordenarPorTiempoMergeSort(colaCocina, true);
        colaCocina.clear();
        colaCocina.addAll(ordenada.getPedidosResultado());
        refrescarTablaCocina();

        ResultadoEjecucion res = algoritmos.buscarPorTiempoBinaria(colaCocina, objetivo);
        areaResumenAlg.setText(res.getResumen());
        areaPasosAlg.setText(String.join("\n", res.getTrazaPasos()));
        areaPasosAlg.setCaretPosition(0);
        actualizarEstado("Búsqueda de pedidos de " + objetivo + " min completada.");
    }

    private void ejecutarPlatoMayoritario() {
        if (colaCocina.isEmpty()) return;
        ResultadoEjecucion res = algoritmos.detectarPlatoMayoritario(colaCocina);
        areaResumenAlg.setText(res.getResumen());
        areaPasosAlg.setText(String.join("\n", res.getTrazaPasos()));
        areaPasosAlg.setCaretPosition(0);
        actualizarEstado("Análisis de plato mayoritario completado.");
    }

    private void ejecutarComparativaCocineros() {
        if (colaCocina.isEmpty()) return;
        int n = (Integer) spCocineros.getValue();
        ResultadoEjecucion base = heuristica.asignarSinOrdenacion(colaCocina, n);
        ResultadoEjecucion heur = heuristica.asignarHeuristicaLPT(colaCocina, n);

        int ahorro = base.getTiempoTotalMin() - heur.getTiempoTotalMin();
        StringBuilder sb = new StringBuilder();
        sb.append("COMPARATIVA DE REPARTO A COCINEROS (").append(n).append(" cocineros)\n\n");
        sb.append("• Sin heurística (orden de llegada): tiempo total = ").append(base.getTiempoTotalMin()).append(" min\n");
        sb.append("• Con heurística LPT (mayor duración primero al más libre): tiempo total = ")
                .append(heur.getTiempoTotalMin()).append(" min\n");
        sb.append("• Mejora en tiempo total: ").append(ahorro >= 0 ? "-" + ahorro : "+" + (-ahorro)).append(" min\n\n");

        Map<Integer, Integer> cargasBase = heuristica.obtenerCargaPorCocinero(colaCocina, n, false);
        Map<Integer, Integer> cargasHeur = heuristica.obtenerCargaPorCocinero(colaCocina, n, true);
        for (int i = 1; i <= n; i++) {
            sb.append(String.format("Cocinero %d -> Base: %d min | Heurística: %d min\n",
                    i, cargasBase.getOrDefault(i, 0), cargasHeur.getOrDefault(i, 0)));
        }

        areaResumenAlg.setText(sb.toString());
        areaPasosAlg.setText("--- REPARTO SIN HEURÍSTICA ---\n" + String.join("\n", base.getTrazaPasos())
                + "\n\n--- REPARTO CON HEURÍSTICA ---\n" + String.join("\n", heur.getTrazaPasos()));
        areaPasosAlg.setCaretPosition(0);
        actualizarEstado("Comparativa de reparto completada (" + base.getTiempoTotalMin() + " min -> " + heur.getTiempoTotalMin() + " min).");
    }

    private void actualizarEstado(String msg) {
        lblBarraEstado.setText(msg + " · Pedidos en cocina: " + colaCocina.size());
    }
}