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
public class LabelForm extends JLabel{
    public LabelForm (String txt, boolean titulo) {
        super (txt);
        if (!titulo) {
            setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));
            setForeground(new Color(148, 163, 184));
        }
        else {
            setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24));
            setForeground(new Color(248, 250, 252));
        }
    }
}
