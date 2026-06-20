package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.CardLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class DashboardVista extends JFrame {

    // ========== COMPONENTES UI ==========
    private CardLayout cardLayout;
    private JPanel panelCards;
    private JPanel panelRecibidos;
    private JPanel panelEnviados;
    private PanelNuevoOficio panelNuevoOficio;
    private JTable tablaOficiosRecibidos;
    private JTable tablaOficiosEnviados;
    private DefaultTableModel modelEnviados;
    private DefaultTableModel modelRecibidos;
    private JLabel lblNombreUsuario;
    private JLabel lblDependencia;
    private JLabel lblTotalRecibidos;
    private JLabel lblPendientes;
    private JLabel lblRevisados;
    private JLabel lblEnviados;
    private JLabel lblInfoPaginacion;
    private JButton btnNuevoOficio;
    private JButton btnCerrarSesion;
    private JButton btnRecibidos;
    private JButton btnEnviados;
    private JTextField txtBuscar;
    private JPanel panelPaginacion;
    private int paginaActual;

    // Panel de acciones dinámico según tipo de usuario (derecha del header)
    private JPanel panelAccionesUsuario;

    // Mapa de acciones disponibles por tipo de usuario
    private int totalPaginas = 1;
    private int itemsPorPagina = 10;
    private int totalItems = 0;

    // Estados hover para botón gradiente
    private boolean hoverNuevo = false;
    private boolean pressedNuevo = false;

    public DashboardVista (String nombre, String dep) {
        initComponents(nombre, dep);
    }

    public PanelNuevoOficio getPanelNuevoOficio() {
        return panelNuevoOficio;
    }
    
    public void mostrarWarn (String nombre, String msg) {
        JOptionPane.showMessageDialog(this, msg, nombre, JOptionPane.WARNING_MESSAGE);
    }
    
    public void mostrarError (String nombre, String msg) {
        JOptionPane.showMessageDialog(this, msg, nombre, JOptionPane.ERROR_MESSAGE);
    }
    
    public void mostrarExito (String nombre, String msg) {
        JOptionPane.showMessageDialog(this, msg, nombre, JOptionPane.INFORMATION_MESSAGE);
    }

    // ========== INICIALIZACIÓN ==========

    private void initComponents (String nombre, String dep) {
        setTitle("Bóveda Digital - Panel de Control");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1100, 700));

        JPanel panelMain = new JPanel(new BorderLayout());
        panelMain.setBackground(new Color(15, 23, 42));

        // Sidebar
        JPanel sidebar = createSidebar(nombre, dep);
        panelMain.add(sidebar, BorderLayout.WEST);

        // Content
        JPanel content = createContentPanel();
        panelMain.add(content, BorderLayout.CENTER);

        add(panelMain);
    }

    // ========== SIDEBAR ==========

    private JPanel createSidebar(String nombre, String dep) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(true);
        sidebar.setBackground(new Color(15, 23, 42));
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(51, 65, 85)));

        // Panel superior
        JPanel panelTop = new JPanel();
        panelTop.setLayout(new BoxLayout(panelTop, BoxLayout.Y_AXIS));
        panelTop.setOpaque(false);
        panelTop.setBorder(BorderFactory.createEmptyBorder(20, 16, 0, 16));

        // Logo
        JPanel panelLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelLogo.setOpaque(false);
        panelLogo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panelLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLogoIcon = new JLabel();
        try {
            FlatSVGIcon shieldIcon = new FlatSVGIcon("icons/shield-lock.svg", 26, 26);
            shieldIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> new Color(248, 250, 252)));
            lblLogoIcon.setIcon(shieldIcon);
        } catch (Exception e) {
            lblLogoIcon.setText("S");
            lblLogoIcon.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 20));
            lblLogoIcon.setForeground(new Color(248, 250, 252));
        }

        JLabel lblLogoText = new JLabel("Bóveda Digital");
        lblLogoText.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 18));
        lblLogoText.setForeground(new Color(248, 250, 252));
        lblLogoText.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        panelLogo.add(lblLogoIcon);
        panelLogo.add(lblLogoText);

        // Card usuario - REDISEÑO SIMPLE CON BORDES REDONDOS
        JPanel panelUsuario = new JPanel();
        panelUsuario.setLayout(new BoxLayout(panelUsuario, BoxLayout.Y_AXIS));
        panelUsuario.setBackground(new Color(30, 41, 59));
        panelUsuario.setOpaque(true);
        panelUsuario.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        panelUsuario.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        panelUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        panelUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblNombreUsuario = new JLabel(nombre);
        lblNombreUsuario.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 13));
        lblNombreUsuario.setForeground(new Color(248, 250, 252));
        lblNombreUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblDependencia = new JLabel(dep);
        lblDependencia.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));
        lblDependencia.setForeground(new Color(148, 163, 184));
        lblDependencia.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelUsuario.add(lblNombreUsuario);
        panelUsuario.add(Box.createRigidArea(new Dimension(0, 4)));
        panelUsuario.add(lblDependencia);

        // Menú principal
        JPanel panelMenu = new JPanel();
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setOpaque(false);
        panelMenu.setBorder(BorderFactory.createEmptyBorder(28, 0, 0, 0));
        panelMenu.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnRecibidos = createMenuItem("✉", "Recibidos", "0", true);
        panelMenu.add(btnRecibidos);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        
        btnEnviados = createMenuItem("↗", "Enviados", "", false);
        panelMenu.add(btnEnviados);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 6)));

        panelTop.add(panelLogo);
        panelTop.add(Box.createRigidArea(new Dimension(0, 18)));
        panelTop.add(panelUsuario);
        panelTop.add(panelMenu);

        // Panel inferior - Cerrar sesión
        JPanel panelBottom = new JPanel();
        panelBottom.setLayout(new BoxLayout(panelBottom, BoxLayout.Y_AXIS));
        panelBottom.setOpaque(false);
        panelBottom.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        btnCerrarSesion = createMenuItemSimpleRed("↩", "Cerrar Sesión");

        panelBottom.add(btnCerrarSesion);

        sidebar.add(panelTop);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(panelBottom);

        return sidebar;
    }

    // ========== CONTENT PANEL ==========

    private JPanel createContentPanel() {
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(true);
        content.setBackground(new Color(15, 23, 42));

        // Inicializar CardLayout
        cardLayout = new CardLayout();
        panelCards = new JPanel(cardLayout);
        panelCards.setOpaque(false);

        // Crear paneles para cada sección
        panelRecibidos = createPanelRecibidos();
        panelEnviados = createPanelEnviados();
        panelNuevoOficio = new PanelNuevoOficio ();

        // Agregar paneles al CardLayout con identificadores
        panelCards.add(panelRecibidos, "RECIBIDOS");
        panelCards.add(panelEnviados, "ENVIADOS");
        panelCards.add(panelNuevoOficio, "NUEVO_OFICIO");

        content.add(panelCards, BorderLayout.CENTER);

        return content;
    }

    // ========== PANEL RECIBIDOS (Bandeja de Entrada) ==========
    
    private JPanel createPanelRecibidos() {
        JPanel content = new JPanel(new MigLayout("fill, insets 24", "[fill]", "[]16[]20[]14[fill]14[]"));
        content.setOpaque(true);
        content.setBackground(new Color(15, 23, 42));

        // HEADER
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill][fill]", "[fill]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("Bandeja de Entrada");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24));
        lblTitulo.setForeground(new Color(248, 250, 252));

        JLabel lblSubtitulo = new JLabel("Gestión de comunicaciones oficiales recibidas");
        lblSubtitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblSubtitulo.setForeground(new Color(148, 163, 184));

        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]3[]"));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lblTitulo, "wrap");
        panelTitulo.add(lblSubtitulo);

        JPanel panelAcciones = new JPanel(new MigLayout("insets 0, gap 10", "[]10[]10[]", "[fill]"));
        panelAcciones.setOpaque(false);

        txtBuscar = new JTextField();
        txtBuscar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar por N° de Control o Asunto...");
        txtBuscar.putClientProperty(FlatClientProperties.STYLE,
            "arc: 12; background: #1E293B; foreground: #F1F5F9; borderColor: #334155");
        txtBuscar.setPreferredSize(new Dimension(280, 38));

        btnNuevoOficio = createGradientButton("+ Nuevo Oficio");
        btnNuevoOficio.setPreferredSize(new Dimension(170, 44));

        // Panel de acciones dinámico por nivel de usuario
        panelAccionesUsuario = new JPanel();
        panelAccionesUsuario.setLayout(new BoxLayout(panelAccionesUsuario, BoxLayout.X_AXIS));
        panelAccionesUsuario.setOpaque(false);

        panelAcciones.add(txtBuscar);
        panelAcciones.add(btnNuevoOficio);
        panelAcciones.add(panelAccionesUsuario);

        panelHeader.add(panelTitulo, "align left");
        panelHeader.add(panelAcciones, "align right");

        // KPIs
        JPanel panelKPIs = new JPanel(new MigLayout("insets 0, gap 14", "[grow][grow][grow][grow]", "[fill]"));
        panelKPIs.setOpaque(false);

        panelKPIs.add(createKPICard("✉", "TOTAL RECIBIDOS", lblTotalRecibidos = new JLabel("0"), "Oficios en bandeja", new Color(59, 130, 246)), "grow");
        panelKPIs.add(createKPICard("⏳", "PENDIENTES", lblPendientes = new JLabel("0"), "Sin revisar", new Color(251, 146, 60)), "grow");
        panelKPIs.add(createKPICard("✓", "REVISADOS", lblRevisados = new JLabel("0"), "Leídos", new Color(34, 197, 94)), "grow");
        panelKPIs.add(createKPICard("↗", "ENVIADOS", lblEnviados = new JLabel("0"), "Por ti", new Color(168, 85, 247)), "grow");

        // Tabla header
        JPanel panelTablaHeader = new JPanel(new MigLayout("insets 0", "[fill][fill]", "[fill]"));
        panelTablaHeader.setOpaque(false);

        JLabel lblRegistro = new JLabel("Registro de Comunicaciones");
        lblRegistro.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 15));
        lblRegistro.setForeground(new Color(248, 250, 252));

        JPanel panelTablaActions = new JPanel(new MigLayout("insets 0, gap 10", "[]10[]", "[fill]"));
        panelTablaActions.setOpaque(false);

        panelTablaActions.add(createSecondaryButton("↻ Actualizar"));

        panelTablaHeader.add(lblRegistro, "align left");
        panelTablaHeader.add(panelTablaActions, "align right");

        // TABLA
        String[] columnas = {"N°", "REMITENTE", "ASUNTO", "FECHA RECEPCIÓN", "ESTADO"};
        modelRecibidos = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaOficiosRecibidos = new JTable(modelRecibidos);
        tablaOficiosRecibidos.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        tablaOficiosRecibidos.setRowHeight(48);
        tablaOficiosRecibidos.setShowGrid(false);
        tablaOficiosRecibidos.setIntercellSpacing(new Dimension(0, 0));
        tablaOficiosRecibidos.setSelectionBackground(new Color(30, 41, 59));
        tablaOficiosRecibidos.setSelectionForeground(new Color(248, 250, 252));
        tablaOficiosRecibidos.setBackground(new Color(15, 23, 42));
        tablaOficiosRecibidos.setForeground(new Color(203, 213, 225));
        tablaOficiosRecibidos.setFillsViewportHeight(true);

        JTableHeader header = tablaOficiosRecibidos.getTableHeader();
        header.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 11));
        header.setForeground(new Color(148, 163, 184));
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        header.setPreferredSize(new Dimension(0, 42));

        tablaOficiosRecibidos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 41, 59)));
                lbl.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));

                if (column == 4) {
                    String estado = value.toString();
                    if (estado.equals("Leído")) {
                        lbl.setForeground(new Color(34, 197, 94));
                        lbl.setText("●  " + estado);
                    } else if (estado.equals("Pendiente")) {
                        lbl.setForeground(new Color(251, 146, 60));
                        lbl.setText("●  " + estado);
                    }
                } else {
                    lbl.setForeground(new Color(203, 213, 225));
                }

                if (isSelected) {
                    lbl.setBackground(new Color(30, 41, 59));
                } else {
                    lbl.setBackground(row % 2 == 0 ? new Color(15, 23, 42) : new Color(20, 28, 47));
                }

                lbl.setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                return lbl;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaOficiosRecibidos);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(15, 23, 42));
        scrollPane.setOpaque(false);

        // FOOTER con paginación dinámica
        JPanel panelFooter = new JPanel(new MigLayout("insets 0", "[fill][fill][fill]", "[fill]"));
        panelFooter.setOpaque(false);

        lblInfoPaginacion = new JLabel("Mostrando 0 entradas");
        lblInfoPaginacion.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));
        lblInfoPaginacion.setForeground(new Color(100, 116, 139));

        panelPaginacion = new JPanel(new MigLayout("insets 0, gap 5", "", "[fill]"));
        panelPaginacion.setOpaque(false);

        JLabel lblFooterInfo = new JLabel("© 2024 Bóveda Digital v2.0.0");
        lblFooterInfo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 10));
        lblFooterInfo.setForeground(new Color(71, 85, 105));
        lblFooterInfo.setHorizontalAlignment(SwingConstants.RIGHT);

        panelFooter.add(lblInfoPaginacion, "align left");
        panelFooter.add(panelPaginacion, "center");
        panelFooter.add(lblFooterInfo, "align right");

        // Layout final
        content.add(panelHeader, "wrap, growx");
        content.add(panelKPIs, "wrap, growx");
        content.add(panelTablaHeader, "wrap, growx");
        content.add(scrollPane, "grow, wrap");
        content.add(panelFooter, "growx");

        return content;
    }

    // ========== PANEL ENVIADOS ==========

    private JPanel createPanelEnviados() {
        JPanel content = new JPanel(new MigLayout("fill, insets 24", "[fill]", "[]16[]20[]14[fill]14[]"));
        content.setOpaque(true);
        content.setBackground(new Color(15, 23, 42));

        // Header
        JLabel lblTitulo = new JLabel("Oficios Enviados");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24));
        lblTitulo.setForeground(new Color(248, 250, 252));

        JLabel lblSub = new JLabel("Comunicaciones oficiales enviadas por tu dependencia");
        lblSub.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblSub.setForeground(new Color(148, 163, 184));

        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]3[]"));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lblTitulo, "wrap");
        panelTitulo.add(lblSub);

        // Tabla de enviados
        String[] columnas = {"N°", "DESTINATARIO", "ASUNTO", "FECHA ENVÍO"};
        modelEnviados = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaOficiosEnviados = new JTable(modelEnviados);
        tablaOficiosEnviados.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        tablaOficiosEnviados.setRowHeight(48);
        tablaOficiosEnviados.setShowGrid(false);
        tablaOficiosEnviados.setIntercellSpacing(new Dimension(0, 0));
        tablaOficiosEnviados.setSelectionBackground(new Color(30, 41, 59));
        tablaOficiosEnviados.setSelectionForeground(new Color(248, 250, 252));
        tablaOficiosEnviados.setBackground(new Color(15, 23, 42));
        tablaOficiosEnviados.setForeground(new Color(203, 213, 225));
        tablaOficiosEnviados.setFillsViewportHeight(true);

        JTableHeader headerEnviados = tablaOficiosEnviados.getTableHeader();
        headerEnviados.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 11));
        headerEnviados.setForeground(new Color(148, 163, 184));
        headerEnviados.setBackground(new Color(15, 23, 42));
        headerEnviados.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        headerEnviados.setPreferredSize(new Dimension(0, 42));

        tablaOficiosEnviados.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 41, 59)));
                lbl.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));

                if (column == 4) {
                    String estado = value.toString();
                    if (estado.equals("Enviado")) {
                        lbl.setForeground(new Color(34, 197, 94));
                        lbl.setText("●  " + estado);
                    } else if (estado.equals("Pendiente")) {
                        lbl.setForeground(new Color(251, 146, 60));
                        lbl.setText("●  " + estado);
                    }
                } else {
                    lbl.setForeground(new Color(203, 213, 225));
                }

                if (isSelected) {
                    lbl.setBackground(new Color(30, 41, 59));
                } else {
                    lbl.setBackground(row % 2 == 0 ? new Color(15, 23, 42) : new Color(20, 28, 47));
                }

                lbl.setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(tablaOficiosEnviados);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(15, 23, 42));
        scroll.setOpaque(false);

        content.add(panelTitulo, "wrap, growx");
        content.add(scroll, "grow");

        return content;
    }

    // ========== HELPERS UI ==========

    private JButton createMenuItem(String icono, String texto, String badge, boolean activo) {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout());
        btn.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));

        // Panel para contener icono y texto con fuentes diferentes
        JPanel panelTexto = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTexto.setOpaque(false);

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        lblIcono.setForeground(activo ? new Color(248, 250, 252) : new Color(203, 213, 225));

        JLabel lblTexto = new JLabel(texto);
        lblTexto.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 15));
        lblTexto.setForeground(activo ? new Color(248, 250, 252) : new Color(203, 213, 225));

        panelTexto.add(lblIcono);
        panelTexto.add(lblTexto);
        btn.add(panelTexto, BorderLayout.WEST);
        btn.setForeground(activo ? new Color(248, 250, 252) : new Color(203, 213, 225));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        btn.setPreferredSize(new Dimension(0, 52));
        btn.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        if (activo) {
            btn.setBackground(new Color(30, 41, 59));
            btn.setOpaque(true);
        }

        if (!badge.isEmpty()) {
            JLabel lblBadge = new JLabel(badge);
            lblBadge.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 10));
            lblBadge.setForeground(Color.WHITE);
            lblBadge.setBackground(new Color(59, 130, 246));
            lblBadge.setOpaque(true);
            lblBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            lblBadge.setHorizontalAlignment(SwingConstants.CENTER);
            btn.add(lblBadge, BorderLayout.EAST);
        }

        // ANIMACIÓN: hover con color suave
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!activo) {
                    btn.setBackground(new Color(51, 65, 85));
                    btn.setOpaque(true);
                    lblIcono.setForeground(new Color(96, 165, 250));
                    lblTexto.setForeground(new Color(96, 165, 250));
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!activo) {
                    btn.setOpaque(false);
                    lblIcono.setForeground(new Color(203, 213, 225));
                    lblTexto.setForeground(new Color(203, 213, 225));
                    btn.repaint();
                }
            }
        });

        return btn;
    }

    private JButton createMenuItemSimple(String icono, String texto) {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout());
        btn.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        btn.setForeground(new Color(148, 163, 184));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        btn.setPreferredSize(new Dimension(0, 52));
        btn.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel panelTexto = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTexto.setOpaque(false);

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        lblIcono.setForeground(new Color(148, 163, 184));

        JLabel lblTexto = new JLabel(texto);
        lblTexto.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 15));
        lblTexto.setForeground(new Color(148, 163, 184));

        panelTexto.add(lblIcono);
        panelTexto.add(lblTexto);
        btn.add(panelTexto, BorderLayout.WEST);

        // ANIMACIÓN: hover con color
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(51, 65, 85));
                btn.setOpaque(true);
                lblIcono.setForeground(new Color(96, 165, 250));
                lblTexto.setForeground(new Color(96, 165, 250));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setOpaque(false);
                lblIcono.setForeground(new Color(148, 163, 184));
                lblTexto.setForeground(new Color(148, 163, 184));
                btn.repaint();
            }
        });

        return btn;
    }

    private JButton createMenuItemSimpleRed(String icono, String texto) {
        JButton btn = new JButton();
        btn.setLayout(new BorderLayout());
        btn.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        btn.setForeground(new Color(239, 68, 68));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        btn.setPreferredSize(new Dimension(0, 52));
        btn.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel panelTexto = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelTexto.setOpaque(false);

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        lblIcono.setForeground(new Color(239, 68, 68));

        JLabel lblTexto = new JLabel(texto);
        lblTexto.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 15));
        lblTexto.setForeground(new Color(239, 68, 68));

        panelTexto.add(lblIcono);
        panelTexto.add(lblTexto);
        btn.add(panelTexto, BorderLayout.WEST);

        // ANIMACIÓN: hover con color rojo más brillante
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(51, 65, 85));
                btn.setOpaque(true);
                lblIcono.setForeground(new Color(248, 113, 113));
                lblTexto.setForeground(new Color(248, 113, 113));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setOpaque(false);
                lblIcono.setForeground(new Color(239, 68, 68));
                lblTexto.setForeground(new Color(239, 68, 68));
                btn.repaint();
            }
        });

        return btn;
    }

    private JPanel createKPICard(String icono, String titulo, JLabel lblValor, String subtitulo, Color color) {
        JPanel card = new JPanel(new MigLayout("insets 18, gap 0", "[fill]", "[]8[]4[]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int shadowSize = 10;
                for (int i = 0; i < shadowSize; i++) {
                    float alpha = 0.04f * (1 - (float) i / shadowSize);
                    g2d.setColor(new Color(0, 0, 0, (int) (alpha * 255)));
                    g2d.fillRoundRect(i, i + 2, getWidth() - i * 2, getHeight() - i * 2 - 2, 14, 14);
                }

                g2d.setColor(new Color(30, 41, 59));
                g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

                g2d.setColor(color);
                g2d.fillRoundRect(0, 0, 4, getHeight(), 14, 14);
                g2d.fillRect(0, 0, 4, getHeight());

                g2d.dispose();
            }
        };
        card.setOpaque(false);

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 10));
        lblTitulo.setForeground(new Color(148, 163, 184));

        lblValor.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 30));
        lblValor.setForeground(new Color(248, 250, 252));

        JLabel lblSub = new JLabel(subtitulo);
        lblSub.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));
        lblSub.setForeground(color);

        card.add(lblIcono, "wrap");
        card.add(lblTitulo, "wrap");
        card.add(lblValor, "wrap");
        card.add(lblSub);

        return card;
    }

    private JButton createGradientButton(String texto) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

                Color colorBase = new Color(59, 130, 246);
                Color colorHover = new Color(96, 165, 250);
                Color colorPressed = new Color(37, 99, 235);

                Color actualColor;
                if (pressedNuevo) actualColor = colorPressed;
                else if (hoverNuevo) actualColor = colorHover;
                else actualColor = colorBase;

                // 🔧 CORRECCIÓN: Usa getInsets() correctamente
                Insets insets = getInsets();
                int x = insets.left;
                int y = insets.top;
                int w = getWidth() - insets.left - insets.right;
                int h = getHeight() - insets.top - insets.bottom;

                // 🔧 CORRECCIÓN: Asegura que w y h no sean negativos
                if (w < 0) w = 0;
                if (h < 0) h = 0;

                GradientPaint gp = new GradientPaint(
                    x, y, actualColor,
                    x + w, y + h, pressedNuevo ? new Color(29, 78, 216) : new Color(37, 99, 235)
                );
                g2d.setPaint(gp);
                g2d.fillRoundRect(x, y, w, h, 24, 24);

                if (!pressedNuevo) {
                    GradientPaint shine = new GradientPaint(
                        x, y, new Color(255, 255, 255, hoverNuevo ? 40 : 20),
                        x, y + h / 2, new Color(255, 255, 255, 0)
                    );
                    g2d.setPaint(shine);
                    g2d.fillRoundRect(x, y, w, h / 2, 24, 24);
                }

                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                String text = getText();
                int textWidth = fm.stringWidth(text);
                int textHeight = fm.getHeight();

                // 🔧 CORRECCIÓN: Centrado preciso en el área interna
                int textX = x + (w - textWidth) / 2;
                int textY = y + (h - textHeight) / 2 + fm.getAscent();

                // 🔧 CORRECCIÓN: Asegura que el texto no se salga
                textX = Math.max(x, textX);

                g2d.drawString(text, textX, textY);
                g2d.dispose();
            }

            // 🔧 CORRECCIÓN CLAVE: Sobrescribe getPreferredSize para incluir el border
            @Override
            public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                Insets insets = getInsets();
                // Añade el padding del border al tamaño calculado por el texto
                d.width += insets.left + insets.right;
                d.height += insets.top + insets.bottom;
                return d;
            }

            // 🔧 CORRECCIÓN CLAVE: También minimumSize
            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }
        };

        btn.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 🔧 Aumenta el padding si quieres más espacio
        //btn.setBorder(BorderFactory.createEmptyBorder(14, 40, 14, 40)); // Más generoso

        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hoverNuevo = true; btn.repaint(); }
            @Override public void mouseExited(MouseEvent e) { hoverNuevo = false; pressedNuevo = false; btn.repaint(); }
            @Override public void mousePressed(MouseEvent e) { pressedNuevo = true; btn.repaint(); }
            @Override public void mouseReleased(MouseEvent e) { pressedNuevo = false; btn.repaint(); }
        });

        return btn;
    }

    private JButton createSecondaryButton(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        btn.setForeground(new Color(148, 163, 184));
        btn.putClientProperty(FlatClientProperties.STYLE,
            "arc: 12; borderColor: #334155; background: #1E293B; hoverBackground: #334155");
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 🔧 CORRECCIÓN: Deja que el botón calcule su tamaño ideal basado en el texto
        // No fuerces PreferredSize en ancho, solo en alto si quieres
        btn.setPreferredSize(null); // ← MigLayout calculará el ancho según el texto

        // 🔧 CORRECCIÓN: Elimina o aumenta el mínimo, o déjalo también al layout
        btn.setMinimumSize(null);   // ← Sin mínimo forzado

        // Alternativa: Si necesitas un alto fijo pero ancho flexible:
        // btn.setPreferredSize(new Dimension(btn.getPreferredSize().width, 36));

        return btn;
    }

    public void actualizarPaginacion(int totalItems) {
        this.totalItems = totalItems;
        this.totalPaginas = Math.max(1, (int) Math.ceil((double) totalItems / itemsPorPagina));
        this.paginaActual = 1;
        
        reconstruirPaginacion();
        actualizarInfoPaginacion();
    }

    public void setPaginaActual(int pagina) {
        if (pagina >= 1 && pagina <= totalPaginas) {
            this.paginaActual = pagina;
            reconstruirPaginacion();
            actualizarInfoPaginacion();
        }
    }

    private void reconstruirPaginacion() {
        panelPaginacion.removeAll();
        
        // Botón Anterior
        JButton btnAnterior = createPageButton("Anterior");
        btnAnterior.setEnabled(paginaActual > 1);
        btnAnterior.addActionListener(e -> setPaginaActual(paginaActual - 1));
        panelPaginacion.add(btnAnterior);
        
        // Números de página
        List<Integer> paginasAMostrar = calcularPaginasVisibles();
        
        for (int p : paginasAMostrar) {
            if (p == -1) {
                // Elipsis
                JLabel lblDots = new JLabel("...");
                lblDots.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
                lblDots.setForeground(new Color(100, 116, 139));
                lblDots.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                panelPaginacion.add(lblDots);
            } else {
                JButton btnPagina = createPageButton(String.valueOf(p), p == paginaActual);
                final int numPagina = p;
                btnPagina.addActionListener(e -> setPaginaActual(numPagina));
                panelPaginacion.add(btnPagina);
            }
        }
        
        // Botón Siguiente
        JButton btnSiguiente = createPageButton("Siguiente");
        btnSiguiente.setEnabled(paginaActual < totalPaginas);
        btnSiguiente.addActionListener(e -> setPaginaActual(paginaActual + 1));
        panelPaginacion.add(btnSiguiente);
        
        panelPaginacion.revalidate();
        panelPaginacion.repaint();
    }

    private List<Integer> calcularPaginasVisibles() {
        List<Integer> paginas = new ArrayList<>();
        
        if (totalPaginas <= 7) {
            for (int i = 1; i <= totalPaginas; i++) {
                paginas.add(i);
            }
        } else {
            paginas.add(1);
            
            if (paginaActual > 4) {
                paginas.add(-1); // ...
            }
            
            int inicio = Math.max(2, paginaActual - 2);
            int fin = Math.min(totalPaginas - 1, paginaActual + 2);
            
            for (int i = inicio; i <= fin; i++) {
                paginas.add(i);
            }
            
            if (paginaActual < totalPaginas - 3) {
                paginas.add(-1); // ...
            }
            
            paginas.add(totalPaginas);
        }
        
        return paginas;
    }

    private void actualizarInfoPaginacion() {
        int inicio = (paginaActual - 1) * itemsPorPagina + 1;
        int fin = Math.min(paginaActual * itemsPorPagina, totalItems);
        lblInfoPaginacion.setText("Mostrando " + inicio + "-" + fin + " de " + totalItems + " entradas");
    }

    private JButton createPageButton(String texto) {
        return createPageButton(texto, false);
    }

    private JButton createPageButton(String texto, boolean activo) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));

        if (activo) {
            btn.setForeground(Color.WHITE);
            btn.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; background: #3B82F6; borderColor: #3B82F6");
        } else {
            btn.setForeground(new Color(148, 163, 184));
            btn.putClientProperty(FlatClientProperties.STYLE,
                "arc: 12; background: #1E293B; borderColor: #334155; hoverBackground: #334155");
        }

        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 34));
        return btn;
    }

    // ========== CAMBIO DE PANEL (CardLayout) ==========

    public void mostrarPanel(String nombrePanel) {
        if (cardLayout != null && panelCards != null) {
            cardLayout.show(panelCards, nombrePanel);
        }
    }

    public String getPanelActual() {
        // Retorna el nombre del panel visible
        // Esto se puede mejorar con una variable de estado
        return "RECIBIDOS"; // Simplificado
    }

    // ========== MÉTODOS PÚBLICOS - SOLO int y String (MVC) ==========

    public void setNombreUsuario(String nombre) {
        lblNombreUsuario.setText(nombre);
    }

    public void setDependencia(String dependencia) {
        lblDependencia.setText(dependencia);
    }

    public void setTotalRecibidos(int total) {
        lblTotalRecibidos.setText(String.valueOf(total));
    }

    public void setPendientes(int total) {
        lblPendientes.setText(String.valueOf(total));
    }

    public void setRevisados(int total) {
        lblRevisados.setText(String.valueOf(total));
    }

    public void setEnviados(int total) {
        lblEnviados.setText(String.valueOf(total));
    }

    public void setInfoPaginacion(String texto) {
        lblInfoPaginacion.setText(texto);
    }

    public String getTextoBusqueda() {
        return txtBuscar.getText().trim();
    }

    public void cargarTablaRecibidos(String[][] datos) {
        modelRecibidos.setRowCount(0);
        for (String[] fila : datos) {
            modelRecibidos.addRow(fila);
        }
        actualizarPaginacion(datos.length);
    }

    public void agregarFilaTablaRecibidos(String[] datos) {
        modelRecibidos.addRow (datos);
    }

    public void limpiarTablaRecibidos() {
        modelRecibidos.setRowCount(0);
    }

    public int getOficioSeleccionadoRecibido() {
        int row = tablaOficiosEnviados.getSelectedRow();
        if (row >= 0) {
            return Integer.parseInt(modelRecibidos.getValueAt(row, 0).toString());
        }
        return -1;
    }
    
    public void cargarTablaEnviados(String[][] datos) {
        modelEnviados.setRowCount(0);
        for (String[] fila : datos) {
            modelEnviados.addRow(fila);
        }
        actualizarPaginacion(datos.length);
    }

    public void agregarFilaTablaEnviados(String[] datos) {
        modelEnviados.addRow (datos);
    }

    public void limpiarTablaEnviados() {
        modelEnviados.setRowCount(0);
    }

    public int getOficioSeleccionadoEnviado() {
        int row = tablaOficiosEnviados.getSelectedRow();
        if (row >= 0) {
            return Integer.parseInt(modelEnviados.getValueAt(row, 0).toString());
        }
        return -1;
    }
    
    public JPanel crearPanelDetalleOficioEnviado(
        String id,
        String asunto,
        String contenido,
        String dependenciaDestino,
        List<List<String>> usuariosReceptores,
        String fechaEnvio,
        List<String> adjuntos,
        List<Runnable> adjuntosAccionDescargar,
        List<Runnable> adjuntosAccionVer) {

        JPanel panel = new JPanel(new MigLayout("fill, insets 32", "[fill]", "[]20[]20[]20[]20[fill, grow]20[]"));
        panel.setOpaque(true);
        panel.setBackground(new Color(15, 23, 42));

        // ===== HEADER =====
        JPanel panelHeader = new JPanel(new MigLayout("insets 0, gap 12", "[fill][]", "[fill]"));
        panelHeader.setOpaque(false);

        // Título y número de control
        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]4[]"));
        panelTitulo.setOpaque(false);

        JLabel lblNumero = new JLabel("Oficio Enviado N° " + id);
        lblNumero.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24));
        lblNumero.setForeground(new Color(248, 250, 252));

        JLabel lblAsunto = new JLabel(asunto);
        lblAsunto.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14));
        lblAsunto.setForeground(new Color(148, 163, 184));

        panelTitulo.add(lblNumero, "wrap");
        panelTitulo.add(lblAsunto);

        panelHeader.add(panelTitulo, "align left");

        // ===== INFO GRID =====
        // Fila 1: Dependencia Destino + Fecha de Envío
        JPanel panelInfo = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow]", "[fill]"));
        panelInfo.setOpaque(false);

        panelInfo.add(crearInfoCard("Dependencia Destino", dependenciaDestino, new Color(59, 130, 246)), "grow");
        panelInfo.add(crearInfoCard("Fecha de Envío", fechaEnvio, new Color(34, 197, 94)), "grow");

        // ===== USUARIOS RECEPTORES CON FECHAS DE LECTURA =====
        JPanel panelReceptores = new JPanel(new MigLayout("insets 0, gap 12", "[fill]", "[]8[]"));
        panelReceptores.setOpaque(false);

        // Contar cuántos han leído
        int leidos = 0;
        for (List<String> fechaLectura : usuariosReceptores) {
            if (fechaLectura.get (1) != null && !fechaLectura.get(1).isEmpty()) leidos++;
        }

        JLabel lblReceptoresTitulo = new JLabel("👥 Usuarios Receptores (" + leidos + "/" + usuariosReceptores.size() + " leídos)");
        lblReceptoresTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 14));
        lblReceptoresTitulo.setForeground(new Color(248, 250, 252));
        panelReceptores.add(lblReceptoresTitulo, "wrap");

        if (usuariosReceptores.isEmpty()) {
            JLabel lblVacio = new JLabel("No hay usuarios receptores registrados");
            lblVacio.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
            lblVacio.setForeground(new Color(100, 116, 139));
            panelReceptores.add(lblVacio);
        } else {
            JPanel panelListaReceptores = new JPanel(new MigLayout("insets 0, gap 6", "[fill]", "[]6[]"));
            panelListaReceptores.setOpaque(false);

            for (List<String> lista : usuariosReceptores) {
                String nombreReceptor = lista.get (0);
                String fechaLectura = lista.get (1);
                boolean haLeido = fechaLectura != null && !fechaLectura.isEmpty();

                JPanel itemReceptor = new JPanel(new MigLayout("insets 10 14, gap 10", "[fill][fill]", "[fill]")) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2d = (Graphics2D) g.create();
                        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2d.setColor(new Color(30, 41, 59));
                        g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                        // Indicador visual de lectura (línea izquierda verde si leído, naranja si pendiente)
                        Color indicadorColor = haLeido ? new Color(34, 197, 94) : new Color(251, 146, 60);
                        g2d.setColor(indicadorColor);
                        g2d.fillRoundRect(0, 0, 3, getHeight(), 10, 10);
                        g2d.dispose();
                    }
                };
                itemReceptor.setOpaque(false);

                // Nombre del receptor
                JLabel lblReceptor = new JLabel("👤 " + nombreReceptor);
                lblReceptor.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));
                lblReceptor.setForeground(new Color(248, 250, 252));

                // Fecha de lectura o estado pendiente
                JLabel lblFechaLectura;
                if (haLeido) {
                    lblFechaLectura = new JLabel("✓ Leído el " + fechaLectura);
                    lblFechaLectura.setForeground(new Color(34, 197, 94));
                } else {
                    lblFechaLectura = new JLabel("⏳ Pendiente de lectura");
                    lblFechaLectura.setForeground(new Color(251, 146, 60));
                }
                lblFechaLectura.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));

                itemReceptor.add(lblReceptor, "align left");
                itemReceptor.add(lblFechaLectura, "align right");
                panelListaReceptores.add(itemReceptor, "wrap");
            }
            panelReceptores.add(panelListaReceptores);
        }

        // ===== CONTENIDO / CUERPO =====
        JLabel lblContenidoTitulo = new JLabel("📝 Contenido del Oficio");
        lblContenidoTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 14));
        lblContenidoTitulo.setForeground(new Color(248, 250, 252));
        lblContenidoTitulo.setPreferredSize(new Dimension(0, 20));

        JTextArea txtContenido = new JTextArea(contenido);
        txtContenido.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        txtContenido.setForeground(new Color(203, 213, 225));
        txtContenido.setBackground(new Color(30, 41, 59));
        txtContenido.setLineWrap(true);
        txtContenido.setWrapStyleWord(true);
        txtContenido.setEditable(false);
        txtContenido.setPreferredSize(new Dimension(0, 120));
        txtContenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scrollContenido = new JScrollPane(txtContenido);
        scrollContenido.setBorder(BorderFactory.createEmptyBorder());
        scrollContenido.getViewport().setBackground(new Color(30, 41, 59));
        scrollContenido.setOpaque(false);

        // ===== ADJUNTOS =====
        JPanel panelAdjuntos = new JPanel(new MigLayout("insets 0, gap 4", "[fill]", "[]4[]"));
        panelAdjuntos.setOpaque(false);

        JLabel lblAdjuntos = new JLabel("📎 Archivos Adjuntos (" + adjuntos.size() + ")");
        lblAdjuntos.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 14));
        lblAdjuntos.setForeground(new Color(248, 250, 252));
        panelAdjuntos.add(lblAdjuntos, "wrap");

        if (adjuntos.isEmpty()) {
            JLabel lblVacio = new JLabel("No hay archivos adjuntos");
            lblVacio.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
            lblVacio.setForeground(new Color(100, 116, 139));
            panelAdjuntos.add(lblVacio);
        } else {
            JPanel panelListaAdjuntos = new JPanel(new MigLayout("insets 0, gap 6", "[fill]", "[]6[]"));
            panelListaAdjuntos.setOpaque(false);
            for (int i = 0; i < adjuntos.size(); i++) {
                panelListaAdjuntos.add(crearAdjuntoItem(adjuntos.get(i), adjuntosAccionDescargar.get(i), adjuntosAccionVer.get(i)), "wrap");
            }
            panelAdjuntos.add(panelListaAdjuntos);
        }

        // ===== ASSEMBLY =====
        panel.add(panelHeader, "wrap, growx");
        panel.add(panelInfo, "wrap, growx");
        panel.add(panelReceptores, "wrap, growx");
        panel.add(lblContenidoTitulo, "wrap, growx 0, aligny top");
        panel.add(scrollContenido, "grow, wrap");
        panel.add(panelAdjuntos, "wrap, growx");

        return panel;
    }

    public void mostrarDetalleOficioEnviado(
            String id,
            String asunto,
            String contenido,
            String dependenciaDestino,
            List<List<String>> usuariosReceptores,
            String fechaEnvio,
            List<String> adjuntos,
            List<Runnable> adjuntosAccionDescargar,
            List<Runnable> adjuntosAccionVer) {

        JDialog dialog = new JDialog(this, "Detalle del Oficio Enviado", false);
        dialog.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        dialog.setSize(720, 850);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalle = crearPanelDetalleOficioEnviado(
            id, asunto, contenido, dependenciaDestino, usuariosReceptores,
            fechaEnvio, adjuntos, adjuntosAccionDescargar, adjuntosAccionVer
        );

        JScrollPane scroll = new JScrollPane(panelDetalle);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(15, 23, 42));
        scroll.setOpaque(false);

        dialog.add(scroll);
        dialog.setVisible(true);
    }

    // ========== GETTER PARA DOBLE CLIC EN TABLA ENVIADOS ==========

    public void setAccionElegirOficioEnviado(Runnable accion) {
        tablaOficiosEnviados.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tablaOficiosEnviados.getSelectedRow();
                    if (row >= 0) {
                        accion.run();
                    }
                }
            }
        });
    }

    public int getPaginaActual() {
        return paginaActual;
    }

    public int getItemsPorPagina() {
        return itemsPorPagina;
    }

    public void setItemsPorPagina(int items) {
        this.itemsPorPagina = items;
    }
    
    private JPanel crearInfoCard(String label, String valor, String icono, Color color) {
        JPanel card = new JPanel(new MigLayout("insets 14, gap 0", "[fill]", "[]6[]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(30, 41, 59));
                g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2d.setColor(color);
                g2d.fillRoundRect(0, 0, 3, getHeight(), 12, 12);
                g2d.dispose();
            }
        };
        card.setOpaque(false);

        JLabel lblIcono = new JLabel(icono);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 10));
        lblLabel.setForeground(new Color(100, 116, 139));

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 13));
        lblValor.setForeground(new Color(248, 250, 252));

        card.add(lblIcono, "wrap");
        card.add(lblLabel, "wrap");
        card.add(lblValor);

        return card;
    }
    
    private JPanel crearInfoCard(String label, String valor, Color color) {
        JPanel card = new JPanel(new MigLayout("insets 14, gap 0", "[fill]", "[]6[]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(30, 41, 59));
                g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2d.setColor(color);
                g2d.fillRoundRect(0, 0, 3, getHeight(), 12, 12);
                g2d.dispose();
            }
        };
        card.setOpaque(false);

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 10));
        lblLabel.setForeground(new Color(100, 116, 139));

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 13));
        lblValor.setForeground(new Color(248, 250, 252));

        card.add(lblLabel, "wrap");
        card.add(lblValor);

        return card;
    }

    private JPanel crearAdjuntoItem(String nombre, Runnable accionDescargar, Runnable accionVer) {
        JPanel item = new JPanel(new MigLayout("insets 10 14, gap 10", "[fill][]", "[fill]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(30, 41, 59));
                g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2d.dispose();
            }
        };
        item.setOpaque(false);
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel lblNombre = new JLabel("📄 " + nombre);
        lblNombre.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblNombre.setForeground(new Color(203, 213, 225));
        lblNombre.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {accionVer.run();}
        });

        JButton btnDescargar = new JButton("⬇ Descargar");
        btnDescargar.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));
        btnDescargar.setForeground(new Color(59, 130, 246));
        btnDescargar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDescargar.addActionListener (e -> accionDescargar.run ());

        item.add(lblNombre, "align left");
        item.add(btnDescargar, "align right");

        return item;
    }
    
    public JPanel crearPanelDetalleOficio(
        String id,
        String remitente,
        String asunto,
        String fechaRecepcion,
        String fechaEmision,
        String estado,
        String contenido,
        String dependencia,
        List<String> adjuntos,
        List<Runnable> adjuntosAccionDescargar,
        List<Runnable> adjuntosAccionVer) {

        JPanel panel = new JPanel(new MigLayout("fill, insets 32", "[fill]", "[]20[]20[]20[]20[fill, grow]20[]"));
        panel.setOpaque(true);
        panel.setBackground(new Color(15, 23, 42));

        // ===== HEADER =====
        JPanel panelHeader = new JPanel(new MigLayout("insets 0, gap 12", "[fill][]", "[fill]"));
        panelHeader.setOpaque(false);

        // Título y número de control
        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]4[]"));
        panelTitulo.setOpaque(false);

        JLabel lblNumero = new JLabel("Oficio N° " + id);
        lblNumero.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24)); // Un toque más compacto (de 28 a 24)
        lblNumero.setForeground(new Color(248, 250, 252));

        JLabel lblAsunto = new JLabel(asunto);
        lblAsunto.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14));
        lblAsunto.setForeground(new Color(148, 163, 184));

        panelTitulo.add(lblNumero, "wrap");
        panelTitulo.add(lblAsunto);

        // Badge de estado
        JLabel lblEstado = new JLabel(estado);
        lblEstado.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));
        lblEstado.setOpaque(true);
        lblEstado.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12)); // Padding interno del badge más ajustado

        Color colorEstado;
        if (estado.equals("Leído")) colorEstado = new Color(34, 197, 94);
        else if (estado.equals("Pendiente")) colorEstado = new Color(251, 146, 60);
        else if (estado.equals("Archivado")) colorEstado = new Color(168, 85, 247);
        else colorEstado = new Color(239, 68, 68);

        lblEstado.setForeground(colorEstado);
        lblEstado.setBackground(new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 30));
        lblEstado.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        panelHeader.add(panelTitulo, "align left");
        panelHeader.add(lblEstado, "align right, aligny center");

        // ===== INFO GRID =====
        JPanel panelInfo = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow][grow]", "[fill]"));
        panelInfo.setOpaque(false);

        panelInfo.add(crearInfoCard("Usuario remitente", remitente, new Color(59, 130, 246)), "grow");
        panelInfo.add(crearInfoCard("Dependencia", dependencia, new Color(168, 85, 247)), "grow");

        // Fechas
        JPanel panelFechas = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow]", "[fill]"));
        panelFechas.setOpaque(false);
        panelFechas.add(crearInfoCard("Fecha Recepción", fechaRecepcion, new Color(34, 197, 94)), "grow");
        panelFechas.add(crearInfoCard("Fecha Emisión", fechaEmision != null ? fechaEmision : "No disponible", new Color(251, 146, 60)), "grow");

        // ===== CONTENIDO =====
        JLabel lblContenidoTitulo = new JLabel("Contenido del Oficio");
        lblContenidoTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 14));
        lblContenidoTitulo.setForeground(new Color(248, 250, 252));
        lblContenidoTitulo.setPreferredSize(new Dimension(0, 20));

        JTextArea txtContenido = new JTextArea(contenido);
        txtContenido.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        txtContenido.setForeground(new Color(203, 213, 225));
        txtContenido.setBackground(new Color(30, 41, 59));
        txtContenido.setLineWrap(true);
        txtContenido.setWrapStyleWord(true);
        txtContenido.setEditable(false);
        txtContenido.setPreferredSize (new Dimension (0, 120));
        txtContenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scrollContenido = new JScrollPane(txtContenido);
        scrollContenido.setBorder(BorderFactory.createEmptyBorder());
        scrollContenido.getViewport().setBackground(new Color(30, 41, 59));
        scrollContenido.setOpaque(false);

        // ===== ADJUNTOS =====
        JPanel panelAdjuntos = new JPanel(new MigLayout("insets 0, gap 4", "[fill]", "[]4[]"));
        panelAdjuntos.setOpaque(false);

        JLabel lblAdjuntos = new JLabel("Archivos Adjuntos (" + adjuntos.size() + ")");
        lblAdjuntos.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 14));
        lblAdjuntos.setForeground(new Color(248, 250, 252));
        panelAdjuntos.add(lblAdjuntos, "wrap");

        if (adjuntos.isEmpty()) {
            JLabel lblVacio = new JLabel("No hay archivos adjuntos");
            lblVacio.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
            lblVacio.setForeground(new Color(100, 116, 139));
            panelAdjuntos.add(lblVacio);
        } else {
            JPanel panelListaAdjuntos = new JPanel(new MigLayout("insets 0, gap 6", "[fill]", "[]6[]"));
            panelListaAdjuntos.setOpaque(false);
            for (int i = 0; i < adjuntos.size (); i ++) {
                panelListaAdjuntos.add(crearAdjuntoItem(adjuntos.get(i), adjuntosAccionDescargar.get(i), adjuntosAccionVer.get (i)), "wrap");
            }
            panelAdjuntos.add(panelListaAdjuntos);
        }

        // ===== ASSEMBLY =====
        panel.add(panelHeader, "wrap, growx");
        panel.add(panelInfo, "wrap, growx");
        panel.add(panelFechas, "wrap, growx");
        panel.add(lblContenidoTitulo, "wrap, growx 0, aligny top");    
        panel.add(scrollContenido, "grow, wrap");
        panel.add(panelAdjuntos, "wrap, growx");

        return panel;
    }
    
    public void mostrarDetalleOficio(
            String id,
            String remitente,
            String asunto,
            String fechaRecepcion,
            String fechaEmision,
            String estado,
            String contenido,
            String dependencia,
            List<String> adjuntos,
            List<Runnable> adjuntosAccionDescargar,
            List<Runnable> adjuntosAccionVer) {

        JDialog dialog = new JDialog(this, "Detalle del Oficio", false);
        dialog.setDefaultCloseOperation (JFrame.DISPOSE_ON_CLOSE);
        dialog.setSize(700, 800);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalle = crearPanelDetalleOficio(
            id, remitente, asunto, fechaRecepcion, fechaEmision,
            estado, contenido, dependencia, adjuntos, adjuntosAccionDescargar, adjuntosAccionVer
        );

        JScrollPane scroll = new JScrollPane(panelDetalle);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(15, 23, 42));
        scroll.setOpaque(false);

        dialog.add(scroll);
        dialog.setVisible(true);
    }
    
    public void cambiarEstado (String id) {
        for (int i = 0; i < tablaOficiosRecibidos.getRowCount (); i ++) {
            if (tablaOficiosRecibidos.getValueAt (i, 0).equals (id)) tablaOficiosRecibidos.setValueAt ("Leído", i, 4);
        }
    }

    // ========== GETTERS PARA LISTENERS (Controller) ==========

    public JTable getTablaOficios() {
        return tablaOficiosRecibidos;
    }
    
    public void setAccionRecibidos (Runnable accion) {
        btnRecibidos.addActionListener (e -> accion.run ());
    }
    
    public void setAccionEnviados (Runnable accion) {
        btnEnviados.addActionListener (e -> accion.run ());
    }
    
    public void setAccionCerrarSesion (Runnable accion) {
        btnCerrarSesion.addActionListener (e -> accion.run ());
    }
    
    public void setAccionNuevoOficio (Runnable accion) {
        btnNuevoOficio.addActionListener (e -> accion.run ());
    }
    
    public void setAccionElegirOficioRecibido (Runnable accion) {
        tablaOficiosRecibidos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tablaOficiosRecibidos.getSelectedRow();
                    if (row >= 0) {
                        accion.run ();
                    }
                }
            }
        });
    }
    
    public void reiniciarNuevoOficio () {
        panelNuevoOficio.clear ();
    }
}