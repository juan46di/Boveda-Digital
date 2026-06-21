/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan
 */
public class KPICard extends JPanel {
    
    Color color;
    
    public KPICard (String icono, String titulo, JLabel lblValor, String subtitulo, Color color) {
        setLayout (new MigLayout("insets 18, gap 0", "[fill]", "[]8[]4[]"));
        this.color = color;
        setOpaque(false);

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

        add(lblIcono, "wrap");
        add(lblTitulo, "wrap");
        add(lblValor, "wrap");
        add(lblSub);
    }
    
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
}
