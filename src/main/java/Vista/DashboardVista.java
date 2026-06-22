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
import java.util.List;

public class DashboardVista extends JFrame {

    // ========== COMPONENTES UI ==========
    private CardLayout cardLayout;
    private JPanel panelCards;
    private PanelOficioRecibido panelRecibidos;
    private PanelOficioEnviado panelEnviados;
    private PanelNuevoOficio panelNuevoOficio;
    private PanelGestionUsuarios panelGestionUsuarios;
    private PanelAgregarUsuario panelAgregarUsuario;
    private PanelRevisionDeLogs panelRevisionDeLogs;
    private JLabel lblNombreUsuario;
    private JLabel lblDependencia;
    private JButton btnCerrarSesion;
    private JButton btnRecibidos;
    private JButton btnEnviados;
    private JButton btnGestionUsuarios;
    private JButton btnRevisionDeLogs;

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

    private void initComponents (String nombre, String dep) {
        setTitle("Bóveda Digital - Panel de Control");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 752);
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

        btnRecibidos = createMenuItem("✉", "Recibidos", "0", false);
        panelMenu.add(btnRecibidos);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        
        btnEnviados = createMenuItem("↗", "Enviados", "", false);
        panelMenu.add(btnEnviados);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        
        btnGestionUsuarios = createMenuItem ("👤", "Gestión de usuarios", "", false);
        panelMenu.add(btnGestionUsuarios);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        
        btnRevisionDeLogs = createMenuItem ("📋", "Revisión de logs", "", false);
        panelMenu.add(btnRevisionDeLogs);

        panelTop.add(panelLogo);
        panelTop.add(Box.createRigidArea(new Dimension(0, 18)));
        panelTop.add(panelUsuario);
        panelTop.add(panelMenu);

        // Panel inferior - Cerrar sesión
        JPanel panelBottom = new JPanel();
        panelBottom.setLayout(new BoxLayout(panelBottom, BoxLayout.Y_AXIS));
        panelBottom.setOpaque(false);
        panelBottom.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        btnCerrarSesion = createMenuItemRed("↩", "Cerrar Sesión");

        panelBottom.add(btnCerrarSesion);

        sidebar.add(panelTop);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(panelBottom);

        return sidebar;
    }


    private JPanel createContentPanel() {
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(true);
        content.setBackground(new Color(15, 23, 42));

        // Inicializar CardLayout
        cardLayout = new CardLayout();
        panelCards = new JPanel(cardLayout);
        panelCards.setOpaque(false);

        // Crear paneles para cada sección
        panelRecibidos = new PanelOficioRecibido ();
        panelEnviados = new PanelOficioEnviado ();
        panelNuevoOficio = new PanelNuevoOficio ();

        // Agregar paneles al CardLayout con identificadores
        panelCards.add(panelRecibidos, "RECIBIDOS");
        panelCards.add(panelEnviados, "ENVIADOS");
        panelCards.add(panelNuevoOficio, "NUEVO_OFICIO");

        content.add(panelCards, BorderLayout.CENTER);

        return content;
    }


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

    private JButton createMenuItemRed(String icono, String texto) {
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

    public void mostrarPanel(String nombrePanel) {
        if (cardLayout != null && panelCards != null) {
            cardLayout.show(panelCards, nombrePanel);
        }
    }

    public void setNombreUsuario(String nombre) {
        lblNombreUsuario.setText(nombre);
    }

    public void setDependencia(String dependencia) {
        lblDependencia.setText(dependencia);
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
        List<Runnable> adjuntosAccionVer,
        Runnable verFirmasAccion) {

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
        
        JButton verFirmas = new GradientButton("Ver Firmas Digitales");
        verFirmas.addActionListener (e -> verFirmasAccion.run ());

        panelHeader.add(panelTitulo, "align left");
        panelHeader.add(verFirmas, "align right, aligny center");
        
        
        // ===== INFO GRID =====
        // Fila 1: Dependencia Destino + Fecha de Envío
        JPanel panelInfo = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow]", "[fill]"));
        panelInfo.setOpaque(false);

        panelInfo.add(new InfoCard("Dependencia Destino", dependenciaDestino, new Color(59, 130, 246)), "grow");
        panelInfo.add(new InfoCard("Fecha de Envío", fechaEnvio, new Color(34, 197, 94)), "grow");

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
            boolean j = false;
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
                if (j) panelListaReceptores.add(itemReceptor, "wrap");
                else panelListaReceptores.add(itemReceptor, "");
                j = !j;
            }
            JScrollPane scrollReceptores = new JScrollPane(panelListaReceptores);
            scrollReceptores.setBorder(BorderFactory.createEmptyBorder());
            scrollReceptores.getViewport().setBackground(new Color(15, 23, 42)); // Mismo fondo oscuro Slate
            scrollReceptores.setOpaque(false);
            
            // Ocultamos la barra horizontal y permitimos la vertical dinámica
            scrollReceptores.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scrollReceptores.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

            scrollReceptores.getVerticalScrollBar().setUnitIncrement(12);

            panelReceptores.add(scrollReceptores, "grow, hmax 140");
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
                panelListaAdjuntos.add(crearAdjuntoItem(adjuntos.get(i), adjuntosAccionDescargar.get(i), adjuntosAccionVer.get(i)), "gapright 5");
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
            List<Runnable> adjuntosAccionVer,
            Runnable verFirmasAccion) {

        JDialog dialog = new JDialog(this, "Detalle del Oficio Enviado", false);
        dialog.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        dialog.setSize(720, 850);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalle = crearPanelDetalleOficioEnviado(
            id, asunto, contenido, dependenciaDestino, usuariosReceptores,
            fechaEnvio, adjuntos, adjuntosAccionDescargar, adjuntosAccionVer, verFirmasAccion
        );

        JScrollPane scroll = new JScrollPane(panelDetalle);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(15, 23, 42));
        scroll.setOpaque(false);

        dialog.add(scroll);
        dialog.setVisible(true);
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

        JLabel lblNombre = new JLabel(nombre);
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
        List<Runnable> adjuntosAccionVer,
        Runnable verFirmasAccion) {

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
        
        JButton verFirmas = new GradientButton("Ver Firmas Digitales");
        
        verFirmas.addActionListener (e -> verFirmasAccion.run ());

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
        panelHeader.add(verFirmas, "align right");

        // ===== INFO GRID =====
        JPanel panelInfo = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow][grow]", "[fill]"));
        panelInfo.setOpaque(false);

        panelInfo.add(new InfoCard("Usuario remitente", remitente, new Color(59, 130, 246)), "grow");
        panelInfo.add(new InfoCard("Dependencia", dependencia, new Color(168, 85, 247)), "grow");

        // Fechas
        JPanel panelFechas = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow]", "[fill]"));
        panelFechas.setOpaque(false);
        panelFechas.add(new InfoCard("Fecha Recepción", fechaRecepcion, new Color(34, 197, 94)), "grow");
        panelFechas.add(new InfoCard("Fecha Emisión", fechaEmision != null ? fechaEmision : "No disponible", new Color(251, 146, 60)), "grow");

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
                panelListaAdjuntos.add(crearAdjuntoItem(adjuntos.get(i), adjuntosAccionDescargar.get(i), adjuntosAccionVer.get (i)), "gapright 5");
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
            List<Runnable> adjuntosAccionVer,
            Runnable verFirmasAccion) {

        JDialog dialog = new JDialog(this, "Detalle del Oficio", false);
        dialog.setDefaultCloseOperation (JFrame.DISPOSE_ON_CLOSE);
        dialog.setSize(850, 800);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalle = crearPanelDetalleOficio(
            id, remitente, asunto, fechaRecepcion, fechaEmision,
            estado, contenido, dependencia, adjuntos, adjuntosAccionDescargar, adjuntosAccionVer, verFirmasAccion
        );

        JScrollPane scroll = new JScrollPane(panelDetalle);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(15, 23, 42));
        scroll.setOpaque(false);

        dialog.add(scroll);
        dialog.setVisible(true);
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
        List<Runnable> adjuntosAccionVer,
        Runnable verFirmasAccion,
        Runnable firmarAccion) {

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
        
        JButton verFirmas = new GradientButton("Ver Firmas Digitales");
        JButton firmar = new GradientButton("Firmar documento");
        
        verFirmas.addActionListener (e -> verFirmasAccion.run ());
        firmar.addActionListener (e -> firmarAccion.run ());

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
        panelHeader.add(verFirmas, "align right");

        // ===== INFO GRID =====
        JPanel panelInfo = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow][grow]", "[fill]"));
        panelInfo.setOpaque(false);

        panelInfo.add(new InfoCard("Usuario remitente", remitente, new Color(59, 130, 246)), "grow");
        panelInfo.add(new InfoCard("Dependencia", dependencia, new Color(168, 85, 247)), "grow");

        // Fechas
        JPanel panelFechas = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow]", "[fill]"));
        panelFechas.setOpaque(false);
        panelFechas.add(new InfoCard("Fecha Recepción", fechaRecepcion, new Color(34, 197, 94)), "grow");
        panelFechas.add(new InfoCard("Fecha Emisión", fechaEmision != null ? fechaEmision : "No disponible", new Color(251, 146, 60)), "grow");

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
                panelListaAdjuntos.add(crearAdjuntoItem(adjuntos.get(i), adjuntosAccionDescargar.get(i), adjuntosAccionVer.get (i)), "gapright 5");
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
        panel.add (firmar, "wrap");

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
            List<Runnable> adjuntosAccionVer,
            Runnable verFirmasAccion,
            Runnable firmarAccion) {

        JDialog dialog = new JDialog(this, "Detalle del Oficio", false);
        dialog.setDefaultCloseOperation (JFrame.DISPOSE_ON_CLOSE);
        dialog.setSize(850, 800);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalle = crearPanelDetalleOficio(
            id, remitente, asunto, fechaRecepcion, fechaEmision,
            estado, contenido, dependencia, adjuntos, adjuntosAccionDescargar,
            adjuntosAccionVer, verFirmasAccion, firmarAccion
        );

        JScrollPane scroll = new JScrollPane(panelDetalle);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(15, 23, 42));
        scroll.setOpaque(false);

        dialog.add(scroll);
        dialog.setVisible(true);
    }
    
    public void mostrarDetalleLog(String fecha, String descripcion) {
        JDialog dialog = new JDialog(this, "Detalle del Log", false);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(600, 450);
        dialog.setLocationRelativeTo(this);

        JPanel panelMain = new JPanel(new MigLayout("fill, insets 32", "[fill]", "[]20[]5[fill, grow]"));
        panelMain.setOpaque(true);
        panelMain.setBackground(new Color(15, 23, 42));

        // ===== HEADER =====
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill]", "[]4[]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("📋 Detalle del Log");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24));
        lblTitulo.setForeground(new Color(248, 250, 252));

        JLabel lblSubtitulo = new JLabel("Registro de actividad del sistema");
        lblSubtitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(148, 163, 184));

        panelHeader.add(lblTitulo, "wrap");
        panelHeader.add(lblSubtitulo);

        // ===== INFO CARD: FECHA =====
        JPanel panelFecha = new InfoCard("Fecha y Hora", fecha, new Color(59, 130, 246));

        // ===== DESCRIPCIÓN =====
        JLabel lblDescripcionTitulo = new JLabel("📝 Descripción");
        lblDescripcionTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 14));
        lblDescripcionTitulo.setForeground(new Color(248, 250, 252));

        JTextArea txtDescripcion = new JTextArea(descripcion);
        txtDescripcion.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        txtDescripcion.setForeground(new Color(203, 213, 225));
        txtDescripcion.setBackground(new Color(30, 41, 59));
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setEditable(false);
        txtDescripcion.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JScrollPane scrollDescripcion = new JScrollPane(txtDescripcion);
        scrollDescripcion.setBorder(BorderFactory.createEmptyBorder());
        scrollDescripcion.getViewport().setBackground(new Color(30, 41, 59));
        scrollDescripcion.setOpaque(false);

        // ===== ASSEMBLY =====
        panelMain.add(panelHeader, "wrap, growx");
        panelMain.add(panelFecha, "wrap, growx");
        panelMain.add(lblDescripcionTitulo, "wrap, growx 0, aligny top");
        panelMain.add(scrollDescripcion, "grow");

        dialog.add(panelMain);
        dialog.setVisible(true);
    }
    
    public void mostrarVentanaFirmas(String[][] datosFirmas) {
        // 1. Configuración del JDialog (No modal para no bloquear, o true si prefieres congelar la app)
        JDialog dialog = new JDialog(this, "Firmas Digitales del Oficio", false);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(550, 450);
        dialog.setLocationRelativeTo(this);

        // Panel principal con el fondo Slate oscuro de tu app
        JPanel panelMain = new JPanel(new MigLayout("fill, insets 24", "[fill]", "[]16[fill, grow]"));
        panelMain.setBackground(new Color(15, 23, 42)); // #0F172A

        // ===== HEADER =====
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill]", "[]4[]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("Historial de Firmas");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 18));
        lblTitulo.setForeground(new Color(248, 250, 252));

        JLabel lblSubtitulo = new JLabel("Usuarios que han firmado digitalmente este documento");
        lblSubtitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblSubtitulo.setForeground(new Color(148, 163, 184));

        panelHeader.add(lblTitulo, "wrap");
        panelHeader.add(lblSubtitulo);

        // ===== TABLA DE FIRMAS =====
        String[] columnas = {"USUARIO FIRMANTE", "FECHA Y HORA"};
        DefaultTableModel modelFirmas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        // Llenar la tabla con la matriz que viene del controlador
        for (String[] fila : datosFirmas) {
            modelFirmas.addRow(fila);
        }

        JTable tablaFirmas = new JTable(modelFirmas);
        tablaFirmas.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        tablaFirmas.setRowHeight(42);
        tablaFirmas.setShowGrid(false);
        tablaFirmas.setIntercellSpacing(new Dimension(0, 0));
        tablaFirmas.setSelectionBackground(new Color(30, 41, 59));
        tablaFirmas.setSelectionForeground(new Color(248, 250, 252));
        tablaFirmas.setBackground(new Color(15, 23, 42));
        tablaFirmas.setForeground(new Color(203, 213, 225));
        tablaFirmas.setFillsViewportHeight(true);

        // Estilo del Header de la tabla
        JTableHeader header = tablaFirmas.getTableHeader();
        header.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 11));
        header.setForeground(new Color(148, 163, 184));
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        header.setPreferredSize(new Dimension(0, 36));

        // Renderizador personalizado idéntico a tus otras tablas
        tablaFirmas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 41, 59)));
                lbl.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
                lbl.setForeground(new Color(203, 213, 225));

                // Si es la columna del usuario, le ponemos un pequeño prefijo estético
                if (column == 0 && value != null) {
                    lbl.setText("🔑  " + value.toString());
                }

                if (isSelected) {
                    lbl.setBackground(new Color(30, 41, 59));
                } else {
                    lbl.setBackground(row % 2 == 0 ? new Color(15, 23, 42) : new Color(20, 28, 47));
                }
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(tablaFirmas);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, new Color(51, 65, 85)));
        scroll.getViewport().setBackground(new Color(15, 23, 42));

        scroll.setBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
            new Insets(1, 1, 1, 1), 
            new Color(51, 65, 85), // El color gris azulado #334155 que usas
            1f,                    // Grosor de la línea
            12                     // ¡Aquí va el ARC (redondeado) de 12px!
        ));

        // Ensamblar todo al panel principal
        panelMain.add(panelHeader, "wrap, growx");
        panelMain.add(scroll, "grow");

        dialog.add(panelMain);
        dialog.setVisible(true);
    }

    // ========== GETTERS PARA LISTENERS (Controller) ==========
    
    public void setAccionRecibidos (Runnable accion) {
        btnRecibidos.addActionListener (e -> accion.run ());
    }
    
    public void setAccionEnviados (Runnable accion) {
        btnEnviados.addActionListener (e -> accion.run ());
    }
    
    public void setAccionCerrarSesion (Runnable accion) {
        btnCerrarSesion.addActionListener (e -> accion.run ());
    }
    
    public void setAccionGestionUsuarios (Runnable accion) {
        btnGestionUsuarios.addActionListener (e -> accion.run ());
    }
    
    public void setAccionRevisionDeLogs (Runnable accion) {
        btnRevisionDeLogs.addActionListener (e -> accion.run ());
    }
    
    public void setGestionUsuariosState (boolean x) {
        btnGestionUsuarios.setVisible (x);
    }
    
    public void setRevisionDeLogsState (boolean x) {
        btnRevisionDeLogs.setVisible (x);
    }
    
    public void setBtnRecibidos (boolean x) {
        btnRecibidos.setEnabled (x);
    }
    
    public void setBtnEnviados (boolean x) {
        btnEnviados.setEnabled (x);
    }
    
    public void setBtnLogs (boolean x) {
        btnRevisionDeLogs.setEnabled (x);
    }
    
    public void setBtnUsuarios (boolean x) {
        btnGestionUsuarios.setEnabled (x);
    }
    
    public void reiniciarNuevoOficio () {
        panelNuevoOficio.clear ();
    }

    public void addPanelGestionUsuarios() {
        panelGestionUsuarios = new PanelGestionUsuarios ();
        panelCards.add(panelGestionUsuarios, "USUARIOS");
        panelAgregarUsuario = new PanelAgregarUsuario ();
        panelCards.add(panelAgregarUsuario, "AGREGAR_USUARIO");
    }

    public PanelAgregarUsuario getPanelAgregarUsuario() {
        return panelAgregarUsuario;
    }

    public void addPanelRevisionDeLogs() {
        panelRevisionDeLogs = new PanelRevisionDeLogs ();
        panelCards.add(panelRevisionDeLogs, "LOGS");
    }

    public PanelGestionUsuarios getPanelGestionUsuarios() {
        return panelGestionUsuarios;
    }

    public PanelRevisionDeLogs getPanelRevisionDeLogs() {
        return panelRevisionDeLogs;
    }

    public PanelOficioRecibido getPanelRecibidos() {
        return panelRecibidos;
    }

    public PanelOficioEnviado getPanelEnviados() {
        return panelEnviados;
    }
}