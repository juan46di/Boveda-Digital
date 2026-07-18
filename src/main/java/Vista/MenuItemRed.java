/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 *
 * @author juan0
 */
public class MenuItemRed extends JButton{
    public MenuItemRed (String icono, String texto) {
        super ();
        setLayout(new BorderLayout());
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        setForeground(new Color(239, 68, 68));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        setPreferredSize(new Dimension(0, 52));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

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
        add(panelTexto, BorderLayout.WEST);

        // ANIMACIÓN: hover con color rojo más brillante
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                setBackground(new Color(51, 65, 85));
                setOpaque(true);
                lblIcono.setForeground(new Color(248, 113, 113));
                lblTexto.setForeground(new Color(248, 113, 113));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                setOpaque(false);
                lblIcono.setForeground(new Color(239, 68, 68));
                lblTexto.setForeground(new Color(239, 68, 68));
                repaint();
            }
        });
    }
}
