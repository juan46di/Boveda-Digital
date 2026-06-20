/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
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
    
    public List <String> getDependencias () {
        List<String> listaDependencias = new ArrayList<>();
        String sql = "SELECT idDependencia, nombre FROM dependencias";

        // El try-with-resources asegura el cierre automático de los recursos de la BD
        try (Connection conn = conectar (); PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {

            // Recorrer todas las filas devueltas por la consulta
            while (rs.next()) {
                int id = rs.getInt("idDependencia");
                String nombre = rs.getString("nombre");
                
                // Instanciar el objeto y agregarlo a la lista
                listaDependencias.add(id + " " + nombre);
            }

        } catch (SQLException e) {
            System.err.println("Error al consultar la tabla dependencias: " + e.getMessage());
        }

        return listaDependencias;
    }
}
