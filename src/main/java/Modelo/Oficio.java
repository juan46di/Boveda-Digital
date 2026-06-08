/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.crypto.SecretKey;

/**
 *
 * @author carl
 */
public class Oficio {
    private String idRemitente;
    private int idReceptor;
    private ArrayList<String> usuariosReceptores;
    private String asuntoEncriptado;
    private String cuerpoEncriptado;
    private List<Documento> docs;
    private LocalDateTime fechaEnvio;
    private boolean leido;
    private LocalDateTime fechaLectura;
    private Validaciones validar = new Validaciones ();

    public Oficio(String idRemitente, int idReceptor, String asuntoEncriptado, String cuerpoEncriptado) {
        this.idRemitente = idRemitente;
        this.idReceptor = idReceptor;
        this.asuntoEncriptado = asuntoEncriptado;
        this.cuerpoEncriptado = cuerpoEncriptado;
        usuariosReceptores = null;
        docs = new ArrayList<> ();
        fechaEnvio = LocalDateTime.now();
        leido = false;
    }
    
    public Oficio(String idRemitente, int idReceptor, String asuntoEncriptado, String cuerpoEncriptado, ArrayList<String> usuariosReceptores) {
        this.idRemitente = idRemitente;
        this.idReceptor = idReceptor;
        this.asuntoEncriptado = asuntoEncriptado;
        this.cuerpoEncriptado = cuerpoEncriptado;
        this.usuariosReceptores = usuariosReceptores;
        docs = new ArrayList<> ();
        fechaEnvio = LocalDateTime.now();
        leido = false;
    }

    public String getIdRemitente() {
        return idRemitente;
    }

    public int getIdReceptor() {
        return idReceptor;
    }

    public String getAsuntoEncriptado() {
        return asuntoEncriptado;
    }

    public String getCuerpoEncriptado() {
        return cuerpoEncriptado;
    }

    public boolean isLeido() {
        return leido;
    }

    public void setLeido(boolean leido) {
        this.leido = leido;
    }

    public ArrayList<String> getUsuariosReceptores() {
        return usuariosReceptores;
    }
    
    public void adjuntarDocumento (SecretKey llave) throws IOException {
        int x;
        String pathOriginal = validar.texto("Ingrese la ubicación del archivo (Solo PDF): ");
        String nombre = java.nio.file.Paths.get(pathOriginal).getFileName().toString();
        String ext = nombre.substring(nombre.lastIndexOf('.'));

        if (ext.equalsIgnoreCase(".pdf")) {
            try {
                String rutaDestino = "C:/BovedaDigital/Archivos/" + System.currentTimeMillis() + ".enc";

                // 2. Encriptar directamente de disco a disco (¡Sin saturar la RAM!)
                // Reutiliza la lógica de Streams que vimos anteriormente en tu ModuloSeguridad
                ModuloSeguridad.encriptarArchivoEnDisco(pathOriginal, rutaDestino, llave);

                // 3. Añadir el objeto a la lista, pero solo con la ruta
                docs.add(new Documento(nombre, rutaDestino));
                System.out.println("Archivo PDF adjuntado y encriptado en disco correctamente!");

            } catch (Exception e) {
                System.out.println("Error al encriptar: " + e.getMessage());
            }
        } else {
            System.out.println("Tipo de archivo no permitido.");
        }

        x = validar.constrain(0, 1, "¿Desea agregar otro? (1. Sí, 0. No): ");
        if (x == 1) adjuntarDocumento(llave);
    }
}
