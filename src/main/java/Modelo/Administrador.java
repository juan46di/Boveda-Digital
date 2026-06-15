/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author carl
 */
public class Administrador extends Usuario{
    
    public Administrador(String nombre, String userid, Dependencia dependencia, ModuloAutenticacion module, RedDeTransmision red) {
        super(nombre, userid, dependencia, module, red);
    }
    
    public void registrarUsuario (String nombre, String userid, Dependencia dependencia, String clave, int tipo) {
        switch (tipo) {
            case 1:
                module.registrarUsuario (new UsuarioOperativo (nombre, userid, dependencia, module, red), clave);
                break;
            case 2:
                module.registrarUsuario (new UsuarioFirmante (nombre, userid, dependencia, module, red), clave);
                break;
            case 3:
                module.registrarUsuario (new Administrador (nombre, userid, dependencia, module, red), clave);
                break;
        }
    }
    
    public void registrarUsuario () {
        String nombre = validar.texto("Ingrese el nombre del usuario: ");
        String userid = validar.texto("Ingrese el usuario: ");
        Dependencia dependencia = module.existeDependencia (validar.leerInt ("Ingrese el id de la dependencia destino: "));
        if (dependencia == null) {
            System.out.println("Error: La dependencia especificada no existe. Intente de nuevo.");
            registrarUsuario ();
            return;
        }
        String clave = validar.texto("Ingrese la contraseña del usuario: ");
        int x = validar.constrain (1, 3, "¿De qué tipo es el usuario?:\n1. Usuario Operativo\n2. Usuario Firmante\n3. Administrador\nSu opción: ");
        registrarUsuario (nombre, userid, dependencia, clave, x);
    }
    
    public void eliminarUsuario (String userid) {
        module.eliminarUsuario (userid);
    }
    
    public void eliminarUsuario () {
        String userid = validar.texto ("Ingrese el nombre del usuario a eliminar: ");
        if (userid.equals (this.userid)) {
            System.out.println("No te puedes eliminar a ti mismo.");
            return;
        }
        eliminarUsuario (userid);
    }
    
    @Override
    public void mostrarMenu () {
        int x = 1;
        while (x != 0) {
            x = validar.leerInt ("1. Enviar Oficio. \n2. Revisar Bandeja.\n3. Imprimir datos de usuario.\n4. Administrar Usuarios\n0. Cerrar sesión.\nSu opción: ");
            switch (x) {
                case 1:
                    enviaroficio ();
                    break;
                case 2:
                    //mostrarBandejaEntrada();
                    break;
                case 3:
                    mostrarDatos ();
                    break;
                case 4:
                    x = validar.leerInt ("1. Registrar Usuario. \n2. Eliminar usuario.\nSu opción: ");
                    if (x == 1) registrarUsuario ();
                    else eliminarUsuario ();
                    break;
                case 0:
                    break;
                default:
                    System.out.println ("La opción elegida no existe");
                    break;
            }
        }
    }
}
