/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 *
 * @author juan0
 */
public class Sidebar extends JPanel{
    private JButton btnCerrarSesion;
    private JButton btnRecibidos;
    private JButton btnEnviados;
    private JButton btnGestionUsuarios;
    private JButton btnRevisionDeLogs;
    
    public Sidebar (String nombre, String dep) {
        super ();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setOpaque(true);
        setBackground(new Color(15, 23, 42));
        setPreferredSize(new Dimension(280, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(51, 65, 85)));

        // Panel superior
        JPanel panelTop = new JPanel();
        panelTop.setLayout(new BoxLayout(panelTop, BoxLayout.Y_AXIS));
        panelTop.setOpaque(false);
        panelTop.setBorder(BorderFactory.createEmptyBorder(20, 16, 0, 16));

        // Logo
        JPanel panelLogo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelLogo.setOpaque(false);
        panelLogo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        panelLogo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblLogoIcon = new JLabel();
        try {
            FlatSVGIcon shieldIcon = new FlatSVGIcon("icons/shield-lock.svg", 26, 26);
            shieldIcon.setColorFilter(new FlatSVGIcon.ColorFilter(color -> new Color(248, 250, 252)));
            lblLogoIcon.setIcon(shieldIcon);
        } catch (Exception e) {
            lblLogoIcon.setText("S");
            lblLogoIcon.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 20));
            lblLogoIcon.setForeground(new Color(248, 250, 252));
        }

        JLabel lblLogoText = new JLabel("Bóveda Digital");
        lblLogoText.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 18));
        lblLogoText.setForeground(new Color(248, 250, 252));
        lblLogoText.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        panelLogo.add(lblLogoIcon);
        panelLogo.add(lblLogoText);

        // Card usuario - REDISEÑO SIMPLE CON BORDES REDONDOS
        JPanel panelUsuario = new JPanel();
        panelUsuario.setLayout(new BoxLayout(panelUsuario, BoxLayout.Y_AXIS));
        panelUsuario.setBackground(new Color(30, 41, 59));
        panelUsuario.setOpaque(true);
        panelUsuario.putClientProperty(FlatClientProperties.STYLE, "arc: 10");
        panelUsuario.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        panelUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        panelUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblNombreUsuario = new JLabel(nombre);
        lblNombreUsuario.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 13));
        lblNombreUsuario.setForeground(new Color(248, 250, 252));
        lblNombreUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblDependencia = new JLabel(dep);
        lblDependencia.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));
        lblDependencia.setForeground(new Color(148, 163, 184));
        lblDependencia.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelUsuario.add(lblNombreUsuario);
        panelUsuario.add(Box.createRigidArea(new Dimension(0, 4)));
        panelUsuario.add(lblDependencia);

        // Menú principal
        JPanel panelMenu = new JPanel();
        panelMenu.setLayout(new BoxLayout(panelMenu, BoxLayout.Y_AXIS));
        panelMenu.setOpaque(false);
        panelMenu.setBorder(BorderFactory.createEmptyBorder(28, 0, 0, 0));
        panelMenu.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnRecibidos = new MenuItem("✉", "Recibidos", "0", false);
        panelMenu.add(btnRecibidos);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        
        btnEnviados = new MenuItem("↗", "Enviados", "", false);
        panelMenu.add(btnEnviados);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        
        btnGestionUsuarios = new MenuItem ("👤", "Gestión de usuarios", "", false);
        panelMenu.add(btnGestionUsuarios);
        panelMenu.add(Box.createRigidArea(new Dimension(0, 6)));
        
        btnRevisionDeLogs = new MenuItem ("📋", "Revisión de logs", "", false);
        panelMenu.add(btnRevisionDeLogs);

        panelTop.add(panelLogo);
        panelTop.add(Box.createRigidArea(new Dimension(0, 18)));
        panelTop.add(panelUsuario);
        panelTop.add(panelMenu);

        // Panel inferior - Cerrar sesión
        JPanel panelBottom = new JPanel();
        panelBottom.setLayout(new BoxLayout(panelBottom, BoxLayout.Y_AXIS));
        panelBottom.setOpaque(false);
        panelBottom.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        btnCerrarSesion = new MenuItemRed ("↩", "Cerrar Sesión");

        panelBottom.add(btnCerrarSesion);

        add(panelTop);
        add(Box.createVerticalGlue());
        add(panelBottom);
    }

    public JButton getBtnCerrarSesion() {
        return btnCerrarSesion;
    }

    public JButton getBtnRecibidos() {
        return btnRecibidos;
    }

    public JButton getBtnEnviados() {
        return btnEnviados;
    }

    public JButton getBtnGestionUsuarios() {
        return btnGestionUsuarios;
    }

    public JButton getBtnRevisionDeLogs() {
        return btnRevisionDeLogs;
    }
}
