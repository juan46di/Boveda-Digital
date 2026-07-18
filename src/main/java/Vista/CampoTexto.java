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

public class CampoTexto extends JTextField {
    
    // Lo hacemos protected para que las clases hijas lo vean, o lo modificamos con setLimite
    protected int limite;

    public CampoTexto (int limite) {
        super();
        this.limite = limite;
        
        putClientProperty(FlatClientProperties.STYLE, "arc: 12; focusWidth: 2; innerFocusWidth: 1; background: #1E293B; foreground: #F1F5F9; focusedBorderColor: #3B82F6; borderColor: #334155");
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14));
        setForeground(new Color(203, 213, 225));
        setBackground(new Color(30, 41, 59)); 
        setCaretColor(new Color(241, 245, 249));
        
        ((javax.swing.text.AbstractDocument) getDocument()).setDocumentFilter(new javax.swing.text.DocumentFilter() { 
            
            @Override
            public void insertString(FilterBypass fb, int offset, String string, javax.swing.text.AttributeSet attr) throws javax.swing.text.BadLocationException {
                if (string == null) return;
                
                // Aquí usamos el método esTextoValido()
                if (esTextoValido(string) && (fb.getDocument().getLength() + string.length()) <= CampoTexto.this.limite) {
                    super.insertString(fb, offset, string, attr);
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }

            @Override
            public void replace(FilterBypass fb, int offset, int length, String text, javax.swing.text.AttributeSet attrs) throws javax.swing.text.BadLocationException {
                if (text == null) return;
                
                // Aquí usamos el método esTextoValido()
                if (esTextoValido(text)) {
                    int espacioDisponible = CampoTexto.this.limite - fb.getDocument().getLength() + length;

                    if (espacioDisponible >= text.length()) {
                        super.replace(fb, offset, length, text, attrs);
                    } else if (espacioDisponible > 0) {
                        super.replace(fb, offset, length, text.substring(0, espacioDisponible), attrs);
                        java.awt.Toolkit.getDefaultToolkit().beep();
                    } else {
                        java.awt.Toolkit.getDefaultToolkit().beep();
                    }
                } else {
                    java.awt.Toolkit.getDefaultToolkit().beep();
                }
            }
        });
    }
    
    /**
     * MÉTODO CLAVE: Por defecto acepta cualquier texto. 
     * Las clases que hereden de esta pueden sobreescribirlo para aplicar sus propias reglas (ej: solo letras, solo números).
     */
    protected boolean esTextoValido(String texto) {
        return true;
    }
    
    public CampoTexto () {
        this (30);
    }
    
    public CampoTexto (String placeHolder, int limite) {
        this (limite);
        putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeHolder);
    }
    
    public CampoTexto (String placeHolder) {
        this ();
        putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeHolder);
    }
    
    public void setPlaceHolder (String placeHolder) {
        putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeHolder);
    }
    
    public void setLimite(int limite) { 
        this.limite = limite; 
    }

    public int getLimite() {
        return this.limite;
    }
    
    @Override
    public Dimension getMinimumSize() {
        return new Dimension(super.getMinimumSize().width, 40);
    }
}