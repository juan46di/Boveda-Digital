/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import javax.crypto.SecretKey;

/**
 *
 * @author carl
 */
public class Documento {
    private String nombreArchivo;
    private String rutaArchivoEncriptado;
    
    public Documento(String nombreArchivo, String rutaArchivoEncriptado) {
        this.nombreArchivo = nombreArchivo;
        this.rutaArchivoEncriptado = rutaArchivoEncriptado;
    }
}
