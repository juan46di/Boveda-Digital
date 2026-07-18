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
import javax.swing.JPasswordField;
import javax.swing.text.DocumentFilter;

/**
 *
 * @author juan
 */
public class CampoContraseña extends JPasswordField{
    public CampoContraseña () {
        super ();
        putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        putClientProperty(FlatClientProperties.STYLE,
            "arc: 12; focusWidth: 2; innerFocusWidth: 1; showRevealButton: true; background: #1E293B; foreground: #F1F5F9; focusedBorderColor: #3B82F6; borderColor: #334155");
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14));
        setForeground(new Color(203, 213, 225));
        setBackground(new Color(30, 41, 59));
        setCaretColor(new Color(241, 245, 249));
        
        ((javax.swing.text.AbstractDocument) getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() {
            int limite = 24; 
            
            @Override
            public void insertString(DocumentFilter.FilterBypass fb, int offset, String string, javax.swing.text.AttributeSet attr) throws javax.swing.text.BadLocationException {
                if (string != null && (fb.getDocument().getLength() + string.length()) <= limite) {
                    super.insertString(fb, offset, string, attr);
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }

            @Override
            public void replace(DocumentFilter.FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
                if (text == null) return;
                int espacioDisponible = limite - fb.getDocument().getLength() + length;

                if (espacioDisponible >= text.length()) {
                    super.replace(fb, offset, length, text, attrs);
                } else if (espacioDisponible > 0) {
                    super.replace(fb, offset, length, text.substring(0, espacioDisponible), attrs);
                    java.awt.Toolkit.getDefaultToolkit().beep();
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }
        });
    }
    
    public CampoContraseña (String placeHolder) {
        this ();
        putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeHolder);
    }
    
    @Override
    public Dimension getMinimumSize() {
        return new Dimension(super.getMinimumSize().width, 40);
    }
}
