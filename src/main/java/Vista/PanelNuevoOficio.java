/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan
 */
public class PanelNuevoOficio extends JPanel {
    private JTextField txtAsunto;
    private JTextArea txtCuerpo;
    private JPanel panelCheckboxes;
    private JComboBox<String> cmbDependenciaDestino;
    private JCheckBox chkTodos;
    private List<JCheckBox> checksUsuarios;
    private JPanel panelListaAdjuntos;
    private JButton btnCancelar;
    private JButton btnEnviar;
    private JButton btnAdjuntar;
    private JLabel lblContadorArchivos;
    
    private boolean hoverNuevo = false;
    private boolean pressedNuevo = false;
    
    public PanelNuevoOficio() {
        setLayout(new MigLayout("fillx, insets 24", "[fill]", "[]12[grow]20[]"));
        setOpaque(true);
        setBackground(new Color(15, 23, 42));

        // ===== HEADER =====
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill][]", "[fill]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new LabelForm ("Nuevo Oficio", true);
        JLabel lblSubtitulo = new LabelSubtitulo ("Crear y enviar una nueva comunicación oficial");
//        lblSubtitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
//        lblSubtitulo.setForeground(new Color(148, 163, 184));

        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]3[]"));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lblTitulo, "wrap");
        panelTitulo.add(lblSubtitulo);


        panelHeader.add(panelTitulo, "align left");

        // ===== FORMULARIO =====
        // Layout corregido: sin columna fija de 120, todo alineado a la izquierda
        JPanel panelForm = new JPanel(new MigLayout("fillx, insets 20, gap 10 14", "[fill]", ""));
        panelForm.setOpaque(true);
        panelForm.setBackground(new Color(30, 41, 59));
        panelForm.putClientProperty(FlatClientProperties.STYLE, "arc: 14");

        // 1. ASUNTO
        JLabel lblAsunto = new LabelForm ("Asunto *", false);
        txtAsunto = new CampoTexto ("Ingrese el asunto del oficio...");

        // 2. DEPENDENCIA DESTINO
        JLabel lblDependenciaDestino = new LabelForm ("Dependencia Destino *", false);
        cmbDependenciaDestino = new ComboBox ();

        // 3. USUARIOS DESTINATARIOS — 3 columnas, filas infinitas con scroll
        JLabel lblUsuariosDestino = new LabelForm ("Usuarios Destinatarios", false);

        JPanel panelUsuarios = new JPanel(new MigLayout("insets 0, gap 8", "[fill, grow]", "[]8[fill, grow]"));
        panelUsuarios.setOpaque(false);

        // Checkbox "Todos"
        chkTodos = new JCheckBox("Todos los usuarios de la dependencia");
        chkTodos.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        chkTodos.setForeground(new Color(203, 213, 225));
        chkTodos.setBackground(new Color(30, 41, 59));
        chkTodos.setSelected(true);

        panelCheckboxes = new JPanel(new MigLayout("insets 10, gap 8 6, fillx", "[grow, fill][grow, fill][grow, fill]", ""));
        panelCheckboxes.setOpaque(true);
        panelCheckboxes.setBackground (new Color(30, 41, 59));
        panelCheckboxes.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85), 1));

        checksUsuarios = new ArrayList<>();

        // Lógica "Todos" vs individuales
        chkTodos.addActionListener(e -> {
            boolean todos = chkTodos.isSelected();
            for (JCheckBox chk : checksUsuarios) {
                chk.setEnabled(!todos);
                if (todos) chk.setSelected(false);
            }
        });

        for (JCheckBox chk : checksUsuarios) {
            chk.addActionListener(e -> {
                if (chk.isSelected()) chkTodos.setSelected(false);
            });
        }

        // Scroll con altura fija, ancho automático (3 columnas visibles)
        JScrollPane scrollChecks = new JScrollPane(panelCheckboxes);
        scrollChecks.setPreferredSize(new Dimension(0, 80));
        scrollChecks.setBorder(BorderFactory.createEmptyBorder());
        scrollChecks.getViewport().setBackground(new Color(15, 23, 42));
        scrollChecks.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollChecks.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        JLabel lblInfoUsuarios = new LabelSubtitulo ("ⓘ Marque 'Todos' para enviar a toda la dependencia, o seleccione individuales.");
        //lblInfoUsuarios.setFont(new Font(FlatRobotoFont.FAMILY, Font.ITALIC, 11));
        //lblInfoUsuarios.setForeground(new Color(100, 116, 139));

        panelUsuarios.add(chkTodos, "wrap");
        panelUsuarios.add(lblInfoUsuarios, "wrap");
        panelUsuarios.add(scrollChecks, "grow");

        // En el layout del formulario:
        panelForm.add(lblDependenciaDestino, "wrap");
        panelForm.add(cmbDependenciaDestino, "growx, wrap");
        panelForm.add(lblUsuariosDestino, "wrap");
        panelForm.add(panelUsuarios, "growx, wrap");

        // 4. CUERPO DEL OFICIO
        JLabel lblCuerpo = new LabelForm ("Cuerpo", false);
        txtCuerpo = new AreaTexto ("Escriba el contenido del oficio...");

        JScrollPane scrollCuerpo = new JScrollPane(txtCuerpo);
        
        scrollCuerpo.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollCuerpo.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        scrollCuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder());
        scrollCuerpo.setOpaque(false);
        scrollCuerpo.getViewport().setOpaque(false);

        // 5. ADJUNTOS (con JFileChooser funcional)
        JLabel lblAdjuntos = new LabelForm ("Archivos Adjuntos", false);

        JPanel panelAdjuntos = new JPanel(new MigLayout("insets 0, gap 8", "[fill]", "[]5[]"));
        panelAdjuntos.setOpaque(false);

        JLabel lblRestricciones = new LabelSubtitulo ("Máximo 3 archivos PDF · 15 MB en total");

        // Panel de acciones de adjuntos
        JPanel panelAdjuntosActions = new JPanel(new MigLayout("insets 0, gap 10", "[]10[fill]", "[fill]"));
        panelAdjuntosActions.setOpaque(false);

        btnAdjuntar = new SecondaryButton ("+ Agregar archivo");

        // Lista de archivos seleccionados
        panelListaAdjuntos = new JPanel(new MigLayout("insets 0, gap 6", "[fill]", "[]6[]"));
        panelListaAdjuntos.setOpaque(false);

        // Contador
        lblContadorArchivos = new JLabel("0/3 archivos · 0.00/15 MB");
        lblContadorArchivos.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 11));
        lblContadorArchivos.setForeground(new Color(100, 116, 139));

        panelAdjuntosActions.add(btnAdjuntar, "aligny top");
        panelAdjuntosActions.add(panelListaAdjuntos, "grow");

        panelAdjuntos.add(lblRestricciones, "wrap");
        panelAdjuntos.add(panelAdjuntosActions, "grow");

        // ===== AGREGAR CAMPOS AL FORMULARIO (sin columna fija de labels) =====
        panelForm.add(lblAsunto, "wrap");
        panelForm.add(txtAsunto, "growx, wrap");

        panelForm.add(lblDependenciaDestino, "wrap");
        panelForm.add(cmbDependenciaDestino, "growx, wrap");

        panelForm.add(lblUsuariosDestino, "wrap");
        panelForm.add(panelUsuarios, "growx, wrap");

        panelForm.add(lblCuerpo, "wrap");
        panelForm.add(scrollCuerpo, "grow, h 120!, wrap");

        panelForm.add(lblAdjuntos, "wrap");
        panelForm.add(panelAdjuntos, "growx, wrap 0");

        // ===== BOTONES DE ACCIÓN =====
        JPanel panelBotones = new JPanel(new MigLayout("insets 0, gap 12", "[][]", "[fill]"));
        panelBotones.setOpaque(false);

        btnCancelar = new SecondaryButton ("← Volver a Recibidos");

        btnEnviar = new GradientButton ("📨 Enviar Oficio");

        panelBotones.add(btnCancelar);
        panelBotones.add(btnEnviar);

        // ===== ASSEMBLY FINAL =====
        add(panelHeader, "growx, wrap");
        add(panelForm, "grow, wrap");
        add(panelBotones, "align right, growx");
    }
    
    public JPanel crearItemArchivo(String nombreArchivo, long tamanoBytes, Runnable onEliminar) {
        double mb = tamanoBytes / (1024.0 * 1024.0);
        String tamanoStr = String.format("%.2f MB", mb);

        JPanel item = new JPanel(new MigLayout("insets 8 12, gap 10", "[24][fill][]10[]", "[fill]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(15, 23, 42));
                g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2d.dispose();
            }
        };
        item.setOpaque(false);
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel lblIcono = new JLabel("📄📁📁📁📁📁📁📁📁📁📁📁");
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));

        String nombreMostrar = nombreArchivo.length() > 30
            ? nombreArchivo.substring(0, 27) + "..."
            : nombreArchivo;
        JLabel lblNombre = new JLabel(nombreMostrar);
        lblNombre.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblNombre.setForeground(new Color(203, 213, 225));

        JLabel lblTamano = new JLabel(tamanoStr);
        lblTamano.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));
        lblTamano.setForeground(new Color(100, 116, 139));

        JButton btnEliminar = new JButton("✕");
        btnEliminar.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));
        btnEliminar.setForeground(new Color(239, 68, 68));
        btnEliminar.setFocusPainted(false);
        btnEliminar.setBorderPainted(false);
        btnEliminar.setContentAreaFilled(false);
        btnEliminar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEliminar.setToolTipText("Eliminar archivo");
        btnEliminar.addActionListener(e -> onEliminar.run());

        btnEliminar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btnEliminar.setForeground(new Color(248, 113, 113));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btnEliminar.setForeground(new Color(239, 68, 68));
            }
        });

        item.add(lblIcono, "aligny center");
        item.add(lblNombre, "aligny center");
        item.add(lblTamano, "aligny center");
        item.add(btnEliminar, "aligny center");

        return item;
    }
    
    public void actualizarListaVisual (List<String> archivosSeleccionados, long total, Runnable accion) {
        panelListaAdjuntos.removeAll();
        for (int i = 0; i < archivosSeleccionados.size(); i++) {
            final int index = i;
            String f = archivosSeleccionados.get (i);
            JPanel item = crearItemArchivo(f.split ("\t - \t") [0], Long.parseLong(f.split ("\t - \t") [1]), () -> {
                archivosSeleccionados.remove(index);
                // Reconstruir lista visual
                panelListaAdjuntos.removeAll();
                for (String archivo : archivosSeleccionados) {
                    panelListaAdjuntos.add(crearItemArchivo(archivo.split ("\t - \t") [0], Long.parseLong(archivo.split ("\t - \t") [1]), () -> {}), "wrap");
                }
                panelListaAdjuntos.revalidate();
                panelListaAdjuntos.repaint();

                // Actualizar contador
                lblContadorArchivos.setText(String.format("%d/3 archivos · %.2f/15 MB",
                    archivosSeleccionados.size(), total / (1024.0 * 1024.0)));
                btnAdjuntar.setEnabled(archivosSeleccionados.size() < 3);
                accion.run ();
            });
            panelListaAdjuntos.add(item, "wrap");
        }
        panelListaAdjuntos.revalidate();
        panelListaAdjuntos.repaint();

        // Actualizar contador
        lblContadorArchivos.setText(String.format("%d/3 archivos · %.2f/15 MB",
            archivosSeleccionados.size(), total / (1024.0 * 1024.0)));

        // Deshabilitar botón si llegó al límite
        btnAdjuntar.setEnabled(archivosSeleccionados.size() < 3);
    }
    
    public void setAccionAdjuntar (Runnable accion) {
        btnAdjuntar.addActionListener (e -> accion.run ());
    }
    
    public void setAccionVolver (Runnable accion) {
        btnCancelar.addActionListener (e -> accion.run ());
    }
    
    public void setAccionEnviar (Runnable accion) {
        btnEnviar.addActionListener (e -> accion.run ());
    }
    
    public void setAccionDependencia (Runnable accion) {
        cmbDependenciaDestino.addActionListener (e -> accion.run ());
    }
    
    public String getAsunto () {
        return txtAsunto.getText();
    }
    
    public String getCuerpo () {
        return txtCuerpo.getText ();
    }
    
    public int getIdDependencia () {
        return cmbDependenciaDestino.getSelectedIndex();
    }
    
    public boolean getTotal () {
        return chkTodos.isSelected ();
    }
    
    public boolean [] getUsuarios () {
        boolean [] usuariosSeleccionados = new boolean[checksUsuarios.size ()];
        for (int i = 0; i < checksUsuarios.size(); i ++) usuariosSeleccionados [i] = checksUsuarios.get(i).isSelected();
        return usuariosSeleccionados;
    }
    
    public void eliminarUsuarios () {
        checksUsuarios.clear();
    }
    
    public void setUsuarios(List<String> usuarios) {
        panelCheckboxes.removeAll();
        checksUsuarios.clear();

        for (int i = 0; i < usuarios.size(); i++) {
            JCheckBox chk = new JCheckBox(usuarios.get(i));
            chk.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
            chk.setForeground(new Color(203, 213, 225));
            chk.setBackground(new Color(30, 41, 59));
            chk.setEnabled(false);
            checksUsuarios.add(chk);

            chk.addActionListener(e -> {
                if (chk.isSelected()) chkTodos.setSelected(false);
            });

            if ((i + 1) % 3 == 0) {
                panelCheckboxes.add(chk, "growx, wrap");
            } else {
                panelCheckboxes.add(chk, "growx");
            }
        }

        panelCheckboxes.revalidate();
        panelCheckboxes.repaint();
        chkTodos.setSelected(true);
    }
    
    public void agregarDependencias (String desc) {
        cmbDependenciaDestino.addItem (desc);
    }
    
    public void clear () {
        txtAsunto.setText("");
        txtCuerpo.setText("");
        cmbDependenciaDestino.setSelectedIndex(0);
        chkTodos.setSelected(true);
    }
}
