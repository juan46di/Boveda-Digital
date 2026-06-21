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
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.SwingUtilities;

/**
 *
 * @author juan
 */
public class GradientButton extends JButton {

    // Encapsulamos los estados dentro del propio botón
    private boolean isHovered = false;
    private boolean isPressed = false;

    public GradientButton(String texto) {
        super(texto);
        initStyles();
        initEvents();
        setMinimumSize(new Dimension(getMinimumSize().width + 10, 42));
        setPreferredSize(new Dimension(getPreferredSize().width + 20, 45));
    }

    private void initStyles() {
        setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 14));
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void initEvents() {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                isPressed = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    isPressed = true;
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    isPressed = false;
                    repaint();
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

        Color colorBase = new Color(59, 130, 246);
        Color colorHover = new Color(96, 165, 250);
        Color colorPressed = new Color(37, 99, 235);

        Color actualColor;
        if (isPressed) actualColor = colorPressed;
        else if (isHovered) actualColor = colorHover;
        else actualColor = colorBase;

        Insets insets = getInsets();
        int x = insets.left;
        int y = insets.top;
        int w = Math.max(0, getWidth() - insets.left - insets.right);
        int h = Math.max(0, getHeight() - insets.top - insets.bottom);

        GradientPaint gp = new GradientPaint(
            x, y, actualColor,
            x + w, y + h, isPressed ? new Color(29, 78, 216) : new Color(37, 99, 235)
        );
        g2d.setPaint(gp);
        g2d.fillRoundRect(x, y, w, h, 12, 12);

        // Efecto reflejo brillante superior
        if (!isPressed) {
            GradientPaint shine = new GradientPaint(
                x, y, new Color(255, 255, 255, isHovered ? 40 : 20),
                x, y + h / 2, new Color(255, 255, 255, 0)
            );
            g2d.setPaint(shine);
            g2d.fillRoundRect(x, y, w, h / 2, 12, 12);
        }

        // Renderizado del Texto centrado de forma precisa
        g2d.setColor(Color.WHITE);
        g2d.setFont(getFont());
        FontMetrics fm = g2d.getFontMetrics();
        String text = getText();
        int textWidth = fm.stringWidth(text);
        int textHeight = fm.getHeight();

        int textX = Math.max(x, x + (w - textWidth) / 2);
        int textY = y + (h - textHeight) / 2 + fm.getAscent();

        g2d.drawString(text, textX, textY);
        g2d.dispose();
    }
}