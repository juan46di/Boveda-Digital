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
import javax.swing.JTextField;

/**
 *
 * @author juan
 */
public class CampoTexto extends JTextField {
    public CampoTexto () {
        super ();
        putClientProperty(FlatClientProperties.STYLE, "arc: 12; focusWidth: 2; innerFocusWidth: 1; background: #1E293B; foreground: #F1F5F9; focusedBorderColor: #3B82F6; borderColor: #334155");
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14));
        setForeground(new Color(203, 213, 225));
        setBackground(new Color(30, 41, 59)); 
        setCaretColor(new Color(241, 245, 249));
    }
    
    public CampoTexto (String placeHolder) {
        this ();
        putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeHolder);
    }
    
    public void setPlaceHolder (String placeHolder) {
        putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeHolder);
    }
    
    @Override
    public Dimension getMinimumSize() {
        // 🔧 Mantiene el ancho mínimo original, pero bloquea la altura mínima en 44px
        return new Dimension(super.getMinimumSize().width, 40);
    }
}
