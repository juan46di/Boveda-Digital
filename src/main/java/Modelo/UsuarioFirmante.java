/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.Map;

/**
 *
 * @author carl
 */
public class UsuarioFirmante extends Usuario{
    
    public UsuarioFirmante(String nombre, String userid, Dependencia dependencia, ModuloAutenticacion module, RedDeTransmision red) {
        super(nombre, userid, dependencia, module, red);
    }
    
    public void revisarOficio () {
        Map <Integer, String> bandeja = mostrarBandejaEntrada();
        int seleccion = validar.leerInt("\nIngrese el ID del oficio que desea abrir (0 para salir): ");
        if (seleccion == 0) return;

        if (bandeja.containsKey(seleccion)) {
            String cuerpo = red.buscarCuerpo (seleccion, dependencia.getId ());
            System.out.println ("Cuerpo:\n" + cuerpo);
            red.registrarLecturaOficio(seleccion, this.userid);
            seleccion = validar.leerInt("Desea firmar el oficio? (1. Si, 0. No): ");
            if (seleccion == 1) {
                firmar (seleccion);
            }
        } else {
            System.out.println("No tienes acceso a ese oficio o no existe.");
        }
    }
    
    public void firmar (int idOficio) {
        if (module.verificar2FA (userid)) {
            red.agregarFirma (idOficio, userid);
        }
        else System.err.println("Error verificando 2FA, no puede firmar el documento.");
    }
}
