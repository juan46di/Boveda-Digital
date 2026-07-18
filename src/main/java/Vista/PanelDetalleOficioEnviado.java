/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan0
 */
public class PanelDetalleOficioEnviado extends JPanel{
    public PanelDetalleOficioEnviado(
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

        super (new MigLayout("fill, insets 32", "[fill]", "[]20[]20[]20[]20[fill, grow]20[]"));
        setOpaque(true);
        setBackground(new Color(15, 23, 42));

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
            JPanel panelListaReceptores = new JPanel(new MigLayout("insets 2, gap 10, fillx, wrap 2", "[grow, fill][grow, fill]", "[]"));
            panelListaReceptores.setOpaque(false);
            for (List<String> lista : usuariosReceptores) {
                String nombreReceptor = lista.get(0);
                String fechaLectura = lista.get(1);
                boolean haLeido = fechaLectura != null && !fechaLectura.isEmpty();

                JPanel itemReceptor = new JPanel(new MigLayout("insets 10 14, gap 10", "[fill][fill]", "[fill]")) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2d = (Graphics2D) g.create();
                        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2d.setColor(new Color(30, 41, 59));
                        g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                        Color indicadorColor = haLeido ? new Color(34, 197, 94) : new Color(251, 146, 60);
                        g2d.setColor(indicadorColor);
                        g2d.fillRoundRect(0, 0, 3, getHeight(), 10, 10);
                        g2d.dispose();
                    }
                };
                itemReceptor.setOpaque(false);

                JLabel lblReceptor = new JLabel("👤 " + nombreReceptor);
                lblReceptor.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));
                lblReceptor.setForeground(new Color(248, 250, 252));

                JLabel lblFechaLectura;
                if (haLeido) {
                    lblFechaLectura = new JLabel("✓ " + fechaLectura); // Más corto para que no choque en 2 columnas
                    lblFechaLectura.setForeground(new Color(34, 197, 94));
                } else {
                    lblFechaLectura = new JLabel("⏳ Pendiente");
                    lblFechaLectura.setForeground(new Color(251, 146, 60));
                }
                lblFechaLectura.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));

                itemReceptor.add(lblReceptor, "align left");
                itemReceptor.add(lblFechaLectura, "align right");
                
                panelListaReceptores.add(itemReceptor); 
            }

            JScrollPane scrollReceptores = new JScrollPane(panelListaReceptores);
            scrollReceptores.setBorder(BorderFactory.createEmptyBorder());
            scrollReceptores.getViewport().setBackground(new Color(15, 23, 42));
            scrollReceptores.setOpaque(false);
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
        txtContenido.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        
        JScrollPane scrollContenido = new JScrollPane(txtContenido);
        scrollContenido.setBorder(BorderFactory.createEmptyBorder());
        scrollContenido.getViewport().setBackground(new Color(30, 41, 59));
        scrollContenido.setOpaque(false);
        scrollContenido.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollContenido.setPreferredSize(new Dimension(0, 120));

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
        add(panelHeader, "wrap, growx");
        add(panelInfo, "wrap, growx");
        add(panelReceptores, "wrap, growx");
        add(lblContenidoTitulo, "wrap, growx 0, aligny top");
        add(scrollContenido, "grow, wrap");
        add(panelAdjuntos, "wrap, growx");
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
        
        JLabel lblNombre;

        if (nombre.length () > 31) lblNombre = new JLabel(nombre.substring(0, 27) + "...");
        else lblNombre = new JLabel(nombre);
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
}
