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
        if ("Admin".equals (tipo)) {
            System.out.println ("Admin");
            return new Administrador (nombre, userid, dep, module, red);
        }
        else if ("Firmante".equals (tipo)) {
            System.out.println ("Firmante");
            return new UsuarioFirmante (nombre, userid, dep, module, red);
        }
        else if ("Operativo".equals (tipo)){
            System.out.println ();
            return new UsuarioOperativo (nombre, userid, dep, module, red);
        }
        return null;
    }
}
