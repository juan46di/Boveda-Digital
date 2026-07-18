/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan0
 */
public class PanelDetalleLog extends JPanel{
    public PanelDetalleLog (String fecha, String descripcion) {
        super (new MigLayout("fill, insets 32", "[fill]", "[]20[]5[fill, grow]"));
        setOpaque(true);
        setBackground(new Color(15, 23, 42));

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
        add(panelHeader, "wrap, growx");
        add(panelFecha, "wrap, growx");
        add(lblDescripcionTitulo, "wrap, growx 0, aligny top");
        add(scrollDescripcion, "grow");
    }
}
