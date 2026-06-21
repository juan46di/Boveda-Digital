/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.BaseDatosLogs;
import Modelo.DashboardModelo;
import Modelo.LoginModelo;
import Modelo.ErrorLogin;
import Vista.DashboardVista;
import Vista.LoginVista;
import Vista.TwoFAVista;

/**
 *
 * @author juan
 */
public class LoginControlador {
    
    private LoginVista vista;
    private LoginModelo modelo;
    private TwoFAVista vista2FA;
    
    public LoginControlador (LoginVista vista, LoginModelo modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.setVisible (true);
        
        vista.setAccionBotonLogin (() -> {
            try {
                if (modelo.comprobarUsuario(vista.getUsuario (), vista.getPassword())) {
                    vista.limpiarError();
                    
                    vista2FA = new TwoFAVista ();
                    vista2FA.setVisible (true);
                    vista2FA.setTextoVolver ("Volver a inicio de sesión");
                    
                    vista2FA.setAccionVolver (() -> {
                        vista.limpiarCampos ();
                        vista2FA.dispose ();
                    });
                    
                    vista2FA.setAccionVerificar(() -> {
                        try {modelo.setUsuarioActual(modelo.comprobarUsuario(vista.getUsuario (), vista.getPassword(), vista2FA.getCodigo()));}
                        catch (ErrorLogin e) {
                            vista2FA.mostrarError (e.getMessage());
                            new BaseDatosLogs().insertarLog("Inicio de sesión fallido como usuario " + vista.getUsuario () + "\nError: " + e.getMessage());
                            return;
                        }
                        vista2FA.dispose ();
                        vista.mostrarExito ("Iniciaste sesión exitosamente como " + modelo.getUsuarioActual().getUserId ());
                        new BaseDatosLogs().insertarLog("Inicio de sesión exitoso como usuario " + modelo.getUsuarioActual().getUserId ());
                        vista.dispose ();
                        DashboardVista vistaDashboard = new DashboardVista (modelo.getUsuarioActual().getNombre (), modelo.getUsuarioActual().getDependencia().getDireccion());
                        DashboardModelo modeloDashboard = new DashboardModelo (modelo.getUsuarioActual(), modelo.getSecure(), modelo.getModule(), modelo.getRed());
                        new DashboardControlador (vistaDashboard, modeloDashboard);
                    });
                }
            }
            catch (ErrorLogin e) {
                vista.mostrarError (e.getMessage());
            }
        });
    }
}
