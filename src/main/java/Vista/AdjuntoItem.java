/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan0
 */
public class AdjuntoItem extends JPanel{
    public AdjuntoItem (String nombre, Runnable accionDescargar, Runnable accionVer) {
        super (new MigLayout("insets 10 14, gap 10", "[fill][]", "[fill]"));
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel lblNombre;

        if (nombre.length () > 20) lblNombre = new JLabel(nombre.substring(0, 16) + "...");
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

        add(lblNombre, "align left");
        add(btnDescargar, "align right");
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(30, 41, 59));
        g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
        g2d.dispose();
    }
}
