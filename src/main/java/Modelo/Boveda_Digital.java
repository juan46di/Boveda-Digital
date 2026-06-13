/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package Modelo;

/**
 *
 * @author juan0
 */
public class Boveda_Digital {
    public static void main(String[] args) {
        /*
        GestorBaseDatos.instanciarTablas ();
        GestorBaseDatos.insertarDependencia(1, "Despacho del Alcalde / Alcaldesa", ModuloSeguridad.generarllave().getEncoded());
        GestorBaseDatos.insertarDependencia(2, "Secretaría General de Gobierno", ModuloSeguridad.generarllave().getEncoded());
        GestorBaseDatos.insertarDependencia(3, "Dirección de Hacienda y Presupuesto (Finanzas)", ModuloSeguridad.generarllave().getEncoded());
        GestorBaseDatos.insertarDependencia(4, "Dirección de Recursos Humanos", ModuloSeguridad.generarllave().getEncoded());
        GestorBaseDatos.insertarDependencia(5, "Dirección de Obras Públicas y Urbanismo", ModuloSeguridad.generarllave().getEncoded());
        GestorBaseDatos.insertarDependencia(6, "Dirección de Servicios Públicos (Aseo, Agua, Alumbrado)", ModuloSeguridad.generarllave().getEncoded());
        GestorBaseDatos.insertarDependencia(7, "Dirección de Seguridad Ciudadana y Policía Municipal", ModuloSeguridad.generarllave().getEncoded());
        GestorBaseDatos.insertarDependencia(8, "Dirección de Desarrollo Social y Salud", ModuloSeguridad.generarllave().getEncoded());
        GestorBaseDatos.insertarDependencia(9, "Dirección de Informática y Tecnología", ModuloSeguridad.generarllave().getEncoded());
        GestorBaseDatos.insertarDependencia(10, "Oficina de Prensa y Comunicación", ModuloSeguridad.generarllave().getEncoded());

        GestorBaseDatos.insertarDependencia(0, "Dependencia No Asignada / General", ModuloSeguridad.generarllave().getEncoded());
        
        GestorBaseDatos.insertarUsuario("juandi46", "Juan", "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4", "BP26TDZUZ5SVPZJRIHCAUVREO5EWMHHV", 0, "Admin");
        
        GestorBaseDatos.leerDependencias();
        GestorBaseDatos.leerUsuarios();
        */

        ModuloAutenticacion module = new ModuloAutenticacion ();
        Validaciones validar = new Validaciones ();
        Usuario user = null;
        
        while (true) {
            user = null;
            try {user = module.verificar (validar.texto("Ingrese su usuario: "), validar.texto ("Ingrese su contraseña: "));}
            catch (ErrorLogin e) {
                System.out.println (e.getMessage());
            }
            if (user != null) user.mostrarMenu();
        }
    }
}