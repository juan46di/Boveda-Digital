package Vista;

import javax.swing.*;
import java.awt.*;
import java.awt.CardLayout;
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
    private Sidebar sidebar;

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
        sidebar = new Sidebar (nombre, dep);
        panelMain.add(sidebar, BorderLayout.WEST);

        // Content
        JPanel content = createContentPanel();
        panelMain.add(content, BorderLayout.CENTER);

        add(panelMain);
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

    public void mostrarPanel(String nombrePanel) {
        if (cardLayout != null && panelCards != null) {
            cardLayout.show(panelCards, nombrePanel);
        }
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

        JPanel panelDetalle = new PanelDetalleOficioEnviado(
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
    
    public void mostrarDetalleOficioRecibido(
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
        dialog.setSize(720, 850);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalle = new PanelDetalleOficioRecibido (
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
        dialog.setSize(720, 850);
        dialog.setLocationRelativeTo(this);

        JPanel panelDetalle = new PanelDetalleOficioRecibido(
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

        dialog.add(new PanelDetalleLog(fecha, descripcion));
        dialog.setVisible(true);
    }
    
    public void mostrarVentanaFirmas(String[][] datosFirmas) {
        // 1. Configuración del JDialog (No modal para no bloquear, o true si prefieres congelar la app)
        JDialog dialog = new JDialog(this, "Firmas Digitales del Oficio", false);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(550, 450);
        dialog.setLocationRelativeTo(this);

        dialog.add(new PanelDetalleFirmas (datosFirmas));
        dialog.setVisible(true);
    }

    // ========== GETTERS PARA LISTENERS (Controller) ==========
    
    public void setAccionRecibidos (Runnable accion) {
        sidebar.getBtnRecibidos().addActionListener (e -> accion.run ());
    }
    
    public void setAccionEnviados (Runnable accion) {
        sidebar.getBtnEnviados().addActionListener (e -> accion.run ());
    }
    
    public void setAccionCerrarSesion (Runnable accion) {
        sidebar.getBtnCerrarSesion().addActionListener (e -> accion.run ());
    }
    
    public void setAccionGestionUsuarios (Runnable accion) {
        sidebar.getBtnGestionUsuarios ().addActionListener (e -> accion.run ());
    }
    
    public void setAccionRevisionDeLogs (Runnable accion) {
        sidebar.getBtnRevisionDeLogs().addActionListener (e -> accion.run ());
    }
    
    public void setGestionUsuariosState (boolean x) {
        sidebar.getBtnGestionUsuarios().setVisible (x);
    }
    
    public void setRevisionDeLogsState (boolean x) {
        sidebar.getBtnRevisionDeLogs().setVisible (x);
    }
    
    public void setBtnRecibidos (boolean x) {
        sidebar.getBtnRecibidos().setEnabled (x);
    }
    
    public void setBtnEnviados (boolean x) {
        sidebar.getBtnEnviados().setEnabled (x);
    }
    
    public void setBtnLogs (boolean x) {
        sidebar.getBtnRevisionDeLogs().setEnabled (x);
    }
    
    public void setBtnUsuarios (boolean x) {
        sidebar.getBtnGestionUsuarios().setEnabled (x);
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