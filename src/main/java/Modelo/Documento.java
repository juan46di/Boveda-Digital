/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.nio.file.Paths;

/**
 *
 * @author carl
 */
public class Documento {
    private String nombreArchivo;
    private String rutaPdf;
    
    public Documento (String ruta) {
        rutaPdf = ruta;
        nombreArchivo = Paths.get(ruta).getFileName().toString();
    }

    public Documento(String nombreArchivo, String rutaPdf) {
        this.nombreArchivo = nombreArchivo;
        this.rutaPdf = rutaPdf;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public void setNombreArchivo(String nombreArchivo) {
        this.nombreArchivo = nombreArchivo;
    }

    public String getRutaPdf() {
        return rutaPdf;
    }

    public void setRutaPdf(String rutaPdf) {
        this.rutaPdf = rutaPdf;
    }

    public void encriptar() {
        
    }
}
