/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;
import java.util.Map;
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
    protected Scanner scanner;
    protected Validaciones validar;
    protected BaseDatosDependencia depBase;
    protected RedDeTransmision red;
    
    public Usuario (String nombre, String userid, Dependencia dependencia, ModuloAutenticacion module, RedDeTransmision red) {
        validar = new Validaciones ();
        scanner = new Scanner (System.in);
        depBase = new BaseDatosDependencia ();
        this.red = red;
        this.nombre = nombre;
        this.userid = userid;
        this.dependencia = dependencia;
        this.module = module;
    }

    public Dependencia getDependencia() {
        return dependencia;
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

    public void setModule(ModuloAutenticacion module) {
        this.module = module;
    }
    
    public RedDeTransmision getRed() {
        return red;
    }

    public void setRed(RedDeTransmision red) {
        this.red = red;
    }
    
    public void mostrarDatos () {
        System.out.println ("Nombre: " + nombre + "\nUsuario: " + userid);
    }
    
    public void enviaroficio() {
        Oficio nuevoOficio = new Oficio();

        nuevoOficio.setUserIdRemitente(this.userid); // 'this.userid' heredado de Usuario

        System.out.println("\n--- REDACTAR NUEVO OFICIO ---");
        int depDestino = validar.leerInt("Ingrese el ID de la dependencia destino: ");
        if (!depBase.buscarDependencia(depDestino)) {
            System.out.println("Error: Dependencia destino inválida.");
            return;
        }
        nuevoOficio.setIdDependenciaDestino(depDestino);

        nuevoOficio.setAsunto(validar.texto("Asunto del Oficio: "));
        nuevoOficio.setCuerpo(validar.texto("Cuerpo del Oficio:\n"));

        // Lógica opcional para simular adjuntar un PDF de OpenPDF por consola
        int adjuntar = validar.leerInt("¿Desea agregar un documento PDF adjunto? (1. Sí / 2. No): ");
        if (adjuntar == 1) {
            String ruta = validar.texto("Ingrese la ruta del archivo: ");
            Documento doc = new Documento(ruta);
            doc.encriptar ();
            nuevoOficio.getAdjuntos().add(doc);
        }
        // Transmitir a través de la red encriptada
        red.enrutarOficio (nuevoOficio);
    }
    /*
    public Map <Integer, String> mostrarBandejaEntrada() {
        // Recuperamos los IDs de los oficios dirigidos a este usuario o a su dependencia
        Map <Integer, String> bandeja = red.consultarBandejaEntrada(this.userid, this.dependencia.getId());

        if (bandeja.isEmpty()) {
            System.out.println("\nNo tienes oficios en tu bandeja de entrada.");
            return bandeja;
        }

        System.out.println("\n--- BANDEJA DE ENTRADA ---");
        bandeja.forEach ((k, v) ->  {
            System.out.print ("Oficio ID: " + k + " Asunto: " + v);
            if (!red.isOficioLeido(k, this.userid)) System.out.println(" [Pendiente de revisión]");
            else 
                System.out.println("");
        });
        return bandeja;
    }
    
    public void revisarOficio () {
        Map <Integer, String> bandeja = mostrarBandejaEntrada();
        if (bandeja.isEmpty ()) return;
        int seleccion = validar.leerInt("\nIngrese el ID del oficio que desea abrir (0 para salir): ");
        if (seleccion == 0) return;

        if (bandeja.containsKey(seleccion)) {
            String cuerpo = red.buscarCuerpo (seleccion, dependencia.getId ());
            System.out.println ("Cuerpo:\n" + cuerpo);
            List <String> firmas = red.obtenerFirmas (seleccion);
            for (String firm : firmas) System.out.println ("Oficio firmado por: " + firm);
            red.registrarLecturaOficio(seleccion, this.userid);
        } else {
            System.out.println("No tienes acceso a ese oficio o no existe.");
        }
    }
    */
    public void mostrarMenu () {
        int x = -1;
        while (x != 0) {
            x = validar.leerInt ("1. Enviar Oficio.\n2. Revisar Bandeja de Entrada.\n3. Imprimir datos de usuario.\n4. Revisar Oficio Específico\n0. Cerrar sesión.\nSu opción: ");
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
                    //revisarOficio ();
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
