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
        
        ModuloAutenticacion module = new ModuloAutenticacion ();
        RedDeTransmision red = new RedDeTransmision ();
        Validaciones validar = new Validaciones ();
        Usuario user = null;
        
        module.agregarDependendcia(new Dependencia ("Recursos Humanos", 0));
        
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