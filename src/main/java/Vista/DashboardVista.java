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
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class DashboardVista extends JFrame {

    // ========== COMPONENTES UI ==========
    private CardLayout cardLayout;
    private JPanel panelCards;
    private JPanel panelRecibidos;
    private JPanel panelEnviados;
    private JTable tablaOficios;
    private DefaultTableModel tableModel;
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
    private Map<String, Supplier<List<JComponent>>> accionesPorTipoUsuario;
    private int totalPaginas = 1;
    private int itemsPorPagina = 10;
    private int totalItems = 0;

    // Estados hover para botón gradiente
    private boolean hoverNuevo = false;
    private boolean pressedNuevo = false;

    public DashboardVista() {
        initComponents();
    }

    // ========== INICIALIZACIÓN ==========

    private void initComponents() {
        initAccionesPorTipoUsuario();
        setTitle("Bóveda Digital - Panel de Control");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1100, 700));

        JPanel panelMain = new JPanel(new BorderLayout());
        panelMain.setBackground(new Color(15, 23, 42));

        // Sidebar
        JPanel sidebar = createSidebar();
        panelMain.add(sidebar, BorderLayout.WEST);

        // Content
        JPanel content = createContentPanel();
        panelMain.add(content, BorderLayout.CENTER);

        add(panelMain);
    }

    // ========== SIDEBAR ==========

    private JPanel createSidebar() {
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

        lblNombreUsuario = new JLabel("Usuario");
        lblNombreUsuario.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 13));
        lblNombreUsuario.setForeground(new Color(248, 250, 252));
        lblNombreUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblDependencia = new JLabel("Dependencia");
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

        // Agregar paneles al CardLayout con identificadores
        panelCards.add(panelRecibidos, "RECIBIDOS");
        panelCards.add(panelEnviados, "ENVIADOS");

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
        tableModel = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaOficios = new JTable(tableModel);
        tablaOficios.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        tablaOficios.setRowHeight(48);
        tablaOficios.setShowGrid(false);
        tablaOficios.setIntercellSpacing(new Dimension(0, 0));
        tablaOficios.setSelectionBackground(new Color(30, 41, 59));
        tablaOficios.setSelectionForeground(new Color(248, 250, 252));
        tablaOficios.setBackground(new Color(15, 23, 42));
        tablaOficios.setForeground(new Color(203, 213, 225));
        tablaOficios.setFillsViewportHeight(true);

        JTableHeader header = tablaOficios.getTableHeader();
        header.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 11));
        header.setForeground(new Color(148, 163, 184));
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        header.setPreferredSize(new Dimension(0, 42));

        tablaOficios.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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

        JScrollPane scrollPane = new JScrollPane(tablaOficios);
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
        String[] columnas = {"N°", "DESTINATARIO", "ASUNTO", "FECHA ENVÍO", "ESTADO"};
        DefaultTableModel modelEnviados = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        JTable tablaEnviados = new JTable(modelEnviados);
        tablaEnviados.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        tablaEnviados.setRowHeight(48);
        tablaEnviados.setShowGrid(false);
        tablaEnviados.setIntercellSpacing(new Dimension(0, 0));
        tablaEnviados.setSelectionBackground(new Color(30, 41, 59));
        tablaEnviados.setSelectionForeground(new Color(248, 250, 252));
        tablaEnviados.setBackground(new Color(15, 23, 42));
        tablaEnviados.setForeground(new Color(203, 213, 225));
        tablaEnviados.setFillsViewportHeight(true);

        JTableHeader headerEnviados = tablaEnviados.getTableHeader();
        headerEnviados.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 11));
        headerEnviados.setForeground(new Color(148, 163, 184));
        headerEnviados.setBackground(new Color(15, 23, 42));
        headerEnviados.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        headerEnviados.setPreferredSize(new Dimension(0, 42));

        tablaEnviados.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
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

        JScrollPane scroll = new JScrollPane(tablaEnviados);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(15, 23, 42));
        scroll.setOpaque(false);

        content.add(panelTitulo, "wrap, growx");
        content.add(scroll, "grow");

        return content;
    }
    
    // ========== ACCIONES POR NIVEL DE USUARIO ==========

    private void initAccionesPorTipoUsuario() {
        accionesPorTipoUsuario = new HashMap<>();

        // UsuarioBase - solo acciones básicas (heredadas por todos)
        accionesPorTipoUsuario.put("Usuario", () -> {
            List<JComponent> acciones = new ArrayList<>();
            acciones.add(createActionButton("👤 Perfil", new Color(148, 163, 184)));
            return acciones;
        });

        // Administrador - acceso total
        accionesPorTipoUsuario.put("Administrador", () -> {
            List<JComponent> acciones = new ArrayList<>();
            acciones.add(createActionButton("👥 Usuarios", new Color(168, 85, 247)));
            acciones.add(createActionButton("📊 Reportes", new Color(34, 197, 94)));
            acciones.add(createActionButton("⚡ Auditoría", new Color(251, 146, 60)));
            acciones.add(createActionButton("🔒 Seguridad", new Color(239, 68, 68)));
            acciones.add(createActionButton("⚙️ Sistema", new Color(59, 130, 246)));
            return acciones;
        });

        // Supervisor - puede revisar y reportar
        accionesPorTipoUsuario.put("Supervisor", () -> {
            List<JComponent> acciones = new ArrayList<>();
            acciones.add(createActionButton("📊 Reportes", new Color(34, 197, 94)));
            acciones.add(createActionButton("👁️ Revisar", new Color(251, 146, 60)));
            acciones.add(createActionButton("📋 Asignar", new Color(168, 85, 247)));
            return acciones;
        });

        // Operador - puede crear y editar oficios
        accionesPorTipoUsuario.put("Operador", () -> {
            List<JComponent> acciones = new ArrayList<>();
            acciones.add(createActionButton("✏️ Editar", new Color(59, 130, 246)));
            acciones.add(createActionButton("📤 Enviar", new Color(34, 197, 94)));
            acciones.add(createActionButton("📋 Bandeja", new Color(251, 146, 60)));
            return acciones;
        });

        // Archivista - solo acceso a archivo y búsqueda
        accionesPorTipoUsuario.put("Archivista", () -> {
            List<JComponent> acciones = new ArrayList<>();
            acciones.add(createActionButton("🔍 Buscar", new Color(59, 130, 246)));
            acciones.add(createActionButton("📁 Archivar", new Color(168, 85, 247)));
            return acciones;
        });

        // Consultor - solo lectura y reportes
        accionesPorTipoUsuario.put("Consultor", () -> {
            List<JComponent> acciones = new ArrayList<>();
            acciones.add(createActionButton("📊 Reportes", new Color(34, 197, 94)));
            acciones.add(createActionButton("🔍 Consultar", new Color(59, 130, 246)));
            return acciones;
        });
    }

    private JButton createActionButton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        btn.setForeground(color);
        btn.putClientProperty(FlatClientProperties.STYLE,
            "arc: 12; borderColor: " + String.format("#%02x%02x%02x", color.getRed(), color.getGreen(), color.getBlue()) + 
            "; background: #1E293B; hoverBackground: #334155");
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 34));
        return btn;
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

                // Obtener insets del borde
                Insets insets = getInsets();
                int x = insets.left;
                int y = insets.top;
                int w = getWidth() - insets.left - insets.right;
                int h = getHeight() - insets.top - insets.bottom;

                // Fondo con gradiente
                GradientPaint gp = new GradientPaint(
                    x, y, actualColor,
                    x + w, y + h, pressedNuevo ? new Color(29, 78, 216) : new Color(37, 99, 235)
                );
                g2d.setPaint(gp);
                g2d.fillRoundRect(x, y, w, h, 24, 24);

                // Brillo superior sutil
                if (!pressedNuevo) {
                    GradientPaint shine = new GradientPaint(
                        x, y, new Color(255, 255, 255, hoverNuevo ? 40 : 20),
                        x, y + h / 2, new Color(255, 255, 255, 0)
                    );
                    g2d.setPaint(shine);
                    g2d.fillRoundRect(x, y, w, h / 2, 24, 24);
                }

                // Dibujar texto centrado perfectamente dentro del área útil
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                String text = getText();
                int textWidth = fm.stringWidth(text);
                int textHeight = fm.getHeight();
                int textX = x + (w - textWidth) / 2;
                int textY = y + (h - textHeight) / 2 + fm.getAscent();
                g2d.drawString(text, textX, textY);

                g2d.dispose();
            }
        };

        btn.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        // Borde interno para que el rectángulo redondeado no se corte
        btn.setBorder(BorderFactory.createEmptyBorder(2, 12, 2, 12));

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
        btn.setPreferredSize(new Dimension(0, 34));
        return btn;
    }

    // ========== PAGINACIÓN DINÁMICA ==========

    /**
     * Actualiza la paginación según el total de items.
     * @param totalItems cantidad total de oficios
     */
    public void actualizarPaginacion(int totalItems) {
        this.totalItems = totalItems;
        this.totalPaginas = Math.max(1, (int) Math.ceil((double) totalItems / itemsPorPagina));
        this.paginaActual = 1;
        
        reconstruirPaginacion();
        actualizarInfoPaginacion();
    }

    /**
     * Cambia la página actual.
     * @param pagina número de página (1-based)
     */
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

    public void cargarTabla(String[][] datos) {
        tableModel.setRowCount(0);
        for (String[] fila : datos) {
            tableModel.addRow(fila);
        }
        actualizarPaginacion(datos.length);
    }

    public void agregarFilaTabla(int id, String remitente, String asunto, String fecha, String estado) {
        tableModel.addRow(new Object[]{id, remitente, asunto, fecha, estado});
    }

    public void limpiarTabla() {
        tableModel.setRowCount(0);
    }

    public int getOficioSeleccionado() {
        int row = tablaOficios.getSelectedRow();
        if (row >= 0) {
            return Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        }
        return -1;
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

    private JPanel crearAdjuntoItem(String nombre) {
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

        JLabel lblDescargar = new JLabel("⬇ Descargar");
        lblDescargar.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));
        lblDescargar.setForeground(new Color(59, 130, 246));
        lblDescargar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        item.add(lblNombre, "align left");
        item.add(lblDescargar, "align right");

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
            List<String> adjuntos) {

        JPanel panel = new JPanel(new MigLayout("fill, insets 32", "[fill]", "[]24[]16[]16[fill]16[]"));
        panel.setOpaque(true);
        panel.setBackground(new Color(15, 23, 42));

        // ===== HEADER =====
        JPanel panelHeader = new JPanel(new MigLayout("insets 0, gap 16", "[fill][]", "[fill]"));
        panelHeader.setOpaque(false);

        // Título y número de control
        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]6[]"));
        panelTitulo.setOpaque(false);

        JLabel lblNumero = new JLabel("Oficio N° " + id);
        lblNumero.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 28));
        lblNumero.setForeground(new Color(248, 250, 252));

        JLabel lblAsunto = new JLabel(asunto);
        lblAsunto.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 16));
        lblAsunto.setForeground(new Color(148, 163, 184));

        panelTitulo.add(lblNumero, "wrap");
        panelTitulo.add(lblAsunto);

        // Badge de estado
        JLabel lblEstado = new JLabel(estado);
        lblEstado.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));
        lblEstado.setOpaque(true);
        lblEstado.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));

        Color colorEstado;
        if (estado.equals("Leído")) colorEstado = new Color(34, 197, 94);
        else if (estado.equals("Pendiente")) colorEstado = new Color(251, 146, 60);
        else if (estado.equals("Archivado")) colorEstado = new Color(168, 85, 247);
        else colorEstado = new Color(239, 68, 68);

        lblEstado.setForeground(colorEstado);
        lblEstado.setBackground(new Color(colorEstado.getRed(), colorEstado.getGreen(), colorEstado.getBlue(), 30));
        lblEstado.putClientProperty(FlatClientProperties.STYLE, "arc: 20");

        panelHeader.add(panelTitulo, "align left");
        panelHeader.add(lblEstado, "align right");

        // ===== INFO GRID =====
        JPanel panelInfo = new JPanel(new MigLayout("insets 0, gap 16", "[grow][grow][grow]", "[fill]"));
        panelInfo.setOpaque(false);

        panelInfo.add(crearInfoCard("Remitente", remitente, "👤", new Color(59, 130, 246)), "grow");
        panelInfo.add(crearInfoCard("Dependencia", dependencia, "🏢", new Color(168, 85, 247)), "grow");

        // Fechas
        JPanel panelFechas = new JPanel(new MigLayout("insets 0, gap 16", "[grow][grow]", "[fill]"));
        panelFechas.setOpaque(false);
        panelFechas.add(crearInfoCard("Fecha Recepción", fechaRecepcion, "📥", new Color(34, 197, 94)), "grow");
        panelFechas.add(crearInfoCard("Fecha Emisión", fechaEmision != null ? fechaEmision : "No disponible", "📤", new Color(251, 146, 60)), "grow");

        // ===== CONTENIDO =====
        JLabel lblContenidoTitulo = new JLabel("Contenido del Oficio");
        lblContenidoTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 14));
        lblContenidoTitulo.setForeground(new Color(248, 250, 252));

        JTextArea txtContenido = new JTextArea(contenido);
        txtContenido.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        txtContenido.setForeground(new Color(203, 213, 225));
        txtContenido.setBackground(new Color(30, 41, 59));
        txtContenido.setLineWrap(true);
        txtContenido.setWrapStyleWord(true);
        txtContenido.setEditable(false);
        txtContenido.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        
        JScrollPane scrollContenido = new JScrollPane(txtContenido);
        scrollContenido.setBorder(BorderFactory.createEmptyBorder());
        scrollContenido.getViewport().setBackground(new Color(30, 41, 59));
        scrollContenido.setOpaque(false);
        
        // ===== ADJUNTOS =====
        JPanel panelAdjuntos = new JPanel(new MigLayout("insets 0, gap 8", "[fill]", "[]8[]"));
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
            JPanel panelListaAdjuntos = new JPanel(new MigLayout("insets 0, gap 8", "[fill]", "[]8[]"));
            panelListaAdjuntos.setOpaque(false);
            for (String adjunto : adjuntos) {
                panelListaAdjuntos.add(crearAdjuntoItem(adjunto), "wrap");
            }
            panelAdjuntos.add(panelListaAdjuntos);
        }

        // ===== ASSEMBLY =====
        panel.add(panelHeader, "wrap, growx");
        panel.add(panelInfo, "wrap, growx");
        panel.add(panelFechas, "wrap, growx");
        panel.add(lblContenidoTitulo, "wrap");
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
            List<String> adjuntos) {

        JDialog dialog = new JDialog(this, "Detalle del Oficio", true);
        dialog.setSize(700, 800);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalle = crearPanelDetalleOficio(
            id, remitente, asunto, fechaRecepcion, fechaEmision,
            estado, contenido, dependencia, adjuntos
        );

        JScrollPane scroll = new JScrollPane(panelDetalle);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(15, 23, 42));
        scroll.setOpaque(false);

        dialog.add(scroll);
        dialog.setVisible(true);
    }

    // ========== GETTERS PARA LISTENERS (Controller) ==========

    public JTable getTablaOficios() {
        return tablaOficios;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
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
    
    public void setAccionElegirOficio (Runnable accion) {
        tablaOficios.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tablaOficios.getSelectedRow();
                    if (row >= 0) {
                        accion.run ();
                    }
                }
            }
        });
    }
}