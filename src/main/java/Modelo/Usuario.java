/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.ArrayList;
import java.util.Scanner;

/**
 *
 * @author carl
 */
public abstract class Usuario {
    protected String nombre;
    protected String userid;
    protected Dependencia dependencia;
    protected ModuloAutenticacion module;
    protected RedDeTransmision red;
    protected Scanner scanner = new Scanner (System.in);
    protected Validaciones validar = new Validaciones ();
    
    public Usuario (String nombre, String userid, Dependencia dependencia, ModuloAutenticacion module, RedDeTransmision red) {
        this.nombre = nombre;
        this.userid = userid;
        this.dependencia = dependencia;
        this.module = module;
        this.red = red;
    }
    
    public String getUserid() {
        return userid;
    }
    
    public int getDependenciaId () {
        return dependencia.getId();
    }

    public String getNombre() {
        return nombre;
    }
    
    public void mostrarDatos () {
        System.out.println ("Nombre: " + nombre + "\nUsuario: " + userid);
    }
    
    public void enviaroficio () {
        String asunto = "", cuerpo = "";
        int dest;
        dest = validar.leerInt("Ingrese el id de la dependencia destino: ");
        Dependencia temp = module.existeDependencia (dest);
        if (temp == null) {
            System.out.println ("La dependencia destino no existe, por favor intente nuevamente. ");
            return;
        }
        try {
            System.out.print ("Ingrese el asunto del oficio: ");
            asunto = ModuloSeguridad.encriptar (scanner.nextLine(), module.getLlave(temp));
            System.out.print ("Ingrese el cuerpo del oficio: ");
            cuerpo = ModuloSeguridad.encriptar (scanner.nextLine(), module.getLlave(temp));
        }
        catch (Exception e) {System.out.println (e.getMessage());}
        Oficio o = new Oficio (userid, dest, asunto, cuerpo);
        int x = validar.constrain (0, 1, "¿Desea adjuntar archivos? (1. Sí, 0. No): ");
        if (x == 1) {
            try {o.adjuntarDocumento (module.getLlave(temp));}
            catch (Exception e) {}
        }
        red.enrutar (o);
    }
    
    public void mostrarBandejaEntrada () {
        ArrayList <Oficio> oficio = red.recibir (userid, dependencia.getId());
        for (Oficio of : oficio) {
            String asunto = "", cuerpo = "";
            try {
                asunto = ModuloSeguridad.desencriptar(of.getAsuntoEncriptado(), module.getLlave (dependencia));
                cuerpo = ModuloSeguridad.desencriptar(of.getCuerpoEncriptado(), module.getLlave (dependencia));
            }
            catch (Exception e) {}
            System.out.println (asunto);
            System.out.println (cuerpo);
            System.out.println ();
        }
    }
    
    public void mostrarMenu () {
        int x = -1;
        while (x != 0) {
            x = validar.leerInt ("1. Enviar Oficio. \n2. Revisar Bandeja.\n3. Imprimir datos de usuario. \n0. Cerrar sesión.\nSu opción: ");
            switch (x) {
                case 1:
                    enviaroficio ();
                    break;
                case 2:
                    mostrarBandejaEntrada();
                    break;
                case 3:
                    mostrarDatos ();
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
