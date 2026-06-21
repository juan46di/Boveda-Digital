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
import javax.swing.JComboBox;

/**
 *
 * @author juan
 */
public class ComboBox extends JComboBox<String> {
    public ComboBox () {
        super ();
        setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        setForeground(new Color(203, 213, 225));
        setBackground(new Color(30, 41, 59));
        putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #334155");
        setPreferredSize(new Dimension(0, 40));
    }
}
