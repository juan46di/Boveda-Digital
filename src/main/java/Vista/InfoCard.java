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
public class InfoCard extends JPanel {
    
    private Color color;
    
    
    public InfoCard (String label, String valor, Color color) {
        this.color = color;
        setLayout(new MigLayout("insets 14, gap 0", "[fill]", "[]6[]"));
        setOpaque(false);

        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 10));
        lblLabel.setForeground(new Color(100, 116, 139));

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 13));
        lblValor.setForeground(new Color(248, 250, 252));

        add(lblLabel, "wrap");
        add(lblValor);
    }
    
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
}
