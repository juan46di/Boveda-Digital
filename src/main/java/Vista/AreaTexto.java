/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import com.formdev.flatlaf.ui.FlatLineBorder;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JTextArea;

/**
 *
 * @author juan
 */
public class AreaTexto extends JTextArea {

    public AreaTexto() {
        super();
        inicializarEstilos();
    }

    public AreaTexto(String placeHolder) {
        this();
        setPlaceHolder(placeHolder);
    }

    private void inicializarEstilos() {
        // 🎨 Eliminamos 'arc' y las propiedades de bordes que JTextArea no reconoce
        putClientProperty(FlatClientProperties.STYLE, 
            "background: #1E293B; " +
            "foreground: #F1F5F9"
        );

        // Configuración de fuentes y cursor
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14));
        setForeground(new Color(203, 213, 225));
        setBackground(new Color(30, 41, 59)); 
        setCaretColor(new Color(241, 245, 249));

        // Ajustes estructurales y márgenes internos nativos de Swing
        setLineWrap(true);       
        setWrapStyleWord(true);  
        setMargin(new Insets(8, 12, 8, 12));

        setBorder(BorderFactory.createLineBorder(Color.decode("#334155"), 1, true));
    }

    public void setPlaceHolder(String placeHolder) {
        putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeHolder);
    }

    @Override
    public Dimension getMinimumSize() {
        return new Dimension(super.getMinimumSize().width, 60);
    }
}