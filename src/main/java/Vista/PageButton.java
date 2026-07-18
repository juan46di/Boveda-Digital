/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.JButton;

/**
 *
 * @author juan
 */
public class PageButton extends JButton{
    public PageButton (String txt) {
        this (txt, false);
    }
    
    public PageButton (String txt, boolean activo) {
        super (txt);
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        setMargin(new Insets(4, 8, 4, 8));
        String commonStyle = "arc: 12; minimumWidth: 0; ";

        if (activo) {
            setForeground(Color.WHITE);
            putClientProperty(FlatClientProperties.STYLE,
                commonStyle + "background: #3B82F6; borderColor: #3B82F6");
        } else {
            setForeground(new Color(148, 163, 184));
            putClientProperty(FlatClientProperties.STYLE,
                commonStyle + "background: #1E293B; borderColor: #334155; hoverBackground: #334155");
        }

        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
