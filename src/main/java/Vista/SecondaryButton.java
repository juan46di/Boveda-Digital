/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JButton;

/**
 *
 * @author juan
 */
public class SecondaryButton extends JButton{
    public SecondaryButton (String texto) {
        super (texto);
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        setForeground(new Color(148, 163, 184));
        putClientProperty(FlatClientProperties.STYLE, "arc: 12; borderColor: #334155; background: #1E293B; hoverBackground: #334155");
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(getPreferredSize().width + 20, 38));
    }
}
