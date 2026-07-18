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
import javax.swing.SwingConstants;

/**
 *
 * @author juan0
 */
public class MenuItem extends JButton{
    public MenuItem (String icono, String texto, String badge, boolean activo) {
        super ();
        setLayout(new BorderLayout());
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));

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
        add(panelTexto, BorderLayout.WEST);
        setForeground(activo ? new Color(248, 250, 252) : new Color(203, 213, 225));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setHorizontalAlignment(SwingConstants.LEFT);
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        setPreferredSize(new Dimension(0, 52));
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        if (activo) {
            setBackground(new Color(30, 41, 59));
            setOpaque(true);
        }

        if (!badge.isEmpty()) {
            JLabel lblBadge = new JLabel(badge);
            lblBadge.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 10));
            lblBadge.setForeground(Color.WHITE);
            lblBadge.setBackground(new Color(59, 130, 246));
            lblBadge.setOpaque(true);
            lblBadge.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
            lblBadge.setHorizontalAlignment(SwingConstants.CENTER);
            add(lblBadge, BorderLayout.EAST);
        }

        // ANIMACIÓN: hover con color suave
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!activo) {
                    setBackground(new Color(51, 65, 85));
                    setOpaque(true);
                    lblIcono.setForeground(new Color(96, 165, 250));
                    lblTexto.setForeground(new Color(96, 165, 250));
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!activo) {
                    setOpaque(false);
                    lblIcono.setForeground(new Color(203, 213, 225));
                    lblTexto.setForeground(new Color(203, 213, 225));
                    repaint();
                }
            }
        });
    }
}
