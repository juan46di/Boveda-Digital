/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Font;
import javax.swing.JLabel;

/**
 *
 * @author juan
 */
public class LabelSubtitulo extends JLabel {
    public LabelSubtitulo (String txt) {
        super (txt);
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        setForeground(new Color(148, 163, 184));
    }
}
