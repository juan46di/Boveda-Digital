/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author juan0
 */
public class UsuarioFactory {
    public Usuario nuevoUsuario (String userid, String nombre, Dependencia dep, String tipo, ModuloAutenticacion module, RedDeTransmision red) {
        if (tipo.equals ("Admin")) {
            System.out.println ("Admin");
            return new Administrador (nombre, userid, dep, module, red);
        }
        else if (tipo.equals ("Firmante")) {
            System.out.println ("Firmante");
            return new UsuarioFirmante (nombre, userid, dep, module, red);
        }
        else {
            System.out.println ("Operativo");
            return new UsuarioOperativo (nombre, userid, dep, module, red);
        }
    }
}
