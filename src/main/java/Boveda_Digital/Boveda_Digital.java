/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Boveda_Digital;

import Controlador.LoginControlador;
import Modelo.DashboardModelo;
import Modelo.LoginModelo;
import Modelo.ModuloAutenticacion;
import Modelo.ModuloSeguridad;
import Modelo.RedDeTransmision;
import Vista.DashboardVista;
import Vista.LoginVista;
import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;

import javax.swing.*;
import java.awt.*;


/**
 *
 * @author juan0
 */
public class Boveda_Digital {
    public static void main(String[] args) {
        // Inicializar FlatLaf
        try {
            FlatDarkLaf.setup();
            // O FlatDarkLaf.setup() para tema oscuro
            
            // Configuración global
            UIManager.put("defaultFont", new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14));
            UIManager.put("Button.arc", 12);
            UIManager.put("Component.arc", 12);
            UIManager.put("TextComponent.arc", 12);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 8);
            
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            LoginVista vista = new LoginVista ();
            LoginModelo modelo = new LoginModelo (new ModuloSeguridad (), new ModuloAutenticacion (), new RedDeTransmision ());

            new LoginControlador (vista, modelo);
        });
    }
}