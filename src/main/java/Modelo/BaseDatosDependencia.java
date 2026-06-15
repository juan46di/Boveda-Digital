/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.List;

/**
 *
 * @author juan0
 */
public class BaseDatosDependencia extends BaseDatos{
    public void insertarDependencia(int idDependencia, String nombre, byte[] llave) {insertarFila(List.of (idDependencia, nombre, llave), List.of ("idDependencia", "nombre", "llave"), "dependencias");}
    
    public boolean buscarDependencia(int idDependencia) {return buscar (idDependencia, "idDependencia", "dependencias");}
    
    private String buscarFieldStringDependencia(int idDependencia, String field) {return buscarFieldString(idDependencia, "idDependencia", field, "dependencias");}

    private byte [] buscarFieldBytesDependencia(int idDependencia, String field) {return buscarFieldBytes(idDependencia, "idDependencia", field, "dependencias");}
    
    public String buscarNombre (int idDependencia) {return buscarFieldStringDependencia (idDependencia, "nombre");}
    
    public byte [] buscarLlave (int idDependencia) {return buscarFieldBytesDependencia (idDependencia, "llave");}
}
