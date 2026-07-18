/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan0
 */
public class PanelDetalleOficioRecibido extends JPanel {
    public PanelDetalleOficioRecibido (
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

        super (new MigLayout("fill, insets 32", "[fill]", "[]20[]20[]20[]20[fill, grow]20[]"));
        setOpaque(true);
        setBackground(new Color(15, 23, 42));

        // ===== HEADER =====
        JPanel panelHeader = new JPanel(new MigLayout("insets 0, gap 12", "[fill][]", "[fill]"));
        panelHeader.setOpaque(false);

        // Título y número de control
        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]4[]"));
        panelTitulo.setOpaque(false);

        JLabel lblNumero = new LabelForm ("Oficio N° " + id, true);

        JLabel lblAsunto = new LabelSubtitulo (asunto);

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
        JPanel panelInfo = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow]", "[fill]"));
        panelInfo.setOpaque(false);

        panelInfo.add(new InfoCard("Usuario remitente", remitente, new Color(59, 130, 246)), "grow");
        panelInfo.add(new InfoCard("Dependencia", dependencia, new Color(168, 85, 247)), "grow");

        // Fechas
        JPanel panelFechas = new JPanel(new MigLayout("insets 0, gap 12", "[grow][grow]", "[fill]"));
        panelFechas.setOpaque(false);
        panelFechas.add(new InfoCard("Fecha Recepción", fechaRecepcion, new Color(34, 197, 94)), "grow");
        panelFechas.add(new InfoCard("Fecha Lectura", fechaEmision != null ? fechaEmision : "No disponible", new Color(251, 146, 60)), "grow");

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
        scrollContenido.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollContenido.setPreferredSize(new Dimension(0, 120));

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
                panelListaAdjuntos.add(new AdjuntoItem (adjuntos.get(i), adjuntosAccionDescargar.get(i), adjuntosAccionVer.get (i)), "gapright 5");
            }
            panelAdjuntos.add(panelListaAdjuntos);
        }

        // ===== ASSEMBLY =====
        add(panelHeader, "wrap, growx");
        add(panelInfo, "wrap, growx");
        add(panelFechas, "wrap, growx");
        add(lblContenidoTitulo, "wrap, growx 0, aligny top");    
        add(scrollContenido, "grow, wrap");
        
        // Creamos un panel contenedor para la parte baja que contendrá todo lo que falte
        JPanel panelBajo = new JPanel(new MigLayout("insets 0, fillx, gapy 12", "[fill]", "[]"));
        panelBajo.setOpaque(false);
        panelBajo.add(panelAdjuntos, "wrap");
        
        // Guardamos una referencia o lo agregamos directamente. 
        // Como el segundo constructor corre DESPUÉS, podemos añadir el botón a este panelBajo.
        putClientProperty("panelBajo", panelBajo); 
        
        add(panelBajo, "growx"); // Esta es nuestra última fila oficial de las 6 definidas
    }
    
        public PanelDetalleOficioRecibido (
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
            
        this (id, remitente, asunto, fechaRecepcion, fechaEmision, estado, contenido, dependencia, adjuntos, adjuntosAccionDescargar, adjuntosAccionVer, verFirmasAccion);
        
        JButton firmar = new GradientButton("Firmar documento");
        firmar.addActionListener (e -> firmarAccion.run ());
        

        // Obtenemos el contenedor bajo que está dentro del flujo correcto del layout
        JPanel panelBajo = (JPanel) getClientProperty("panelBajo");
        if (panelBajo != null) {
            // Lo agregamos con un gap controlado respecto a los adjuntos
            panelBajo.add(firmar, "wrap");
        }
        
        // Aseguramos que se redibuje la interfaz con el nuevo componente
        revalidate();
        repaint();
    }
}
