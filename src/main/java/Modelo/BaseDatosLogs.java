/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 *
 * @author juan
 */
public class BaseDatosLogs extends BaseDatos{
    public void insertarLog (String desc) {
        insertarFila (List.of (desc, LocalDateTime.now().format (DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))), List.of ("descripcion", "fecha"), "logs");
    }
    
    public List<List<String>> leerLogs () {
        String sql = "SELECT id, descripcion, fecha FROM logs";
        List <List<String>> temp = new ArrayList<>();
        try (Connection conn = conectar (); PreparedStatement pstmt = conn.prepareStatement(sql);) {
            try (ResultSet rs = pstmt.executeQuery();) {
                while (rs.next()) {
                    temp.add (List.of (String.valueOf (rs.getInt ("id")), rs.getString ("fecha"), rs.getString ("descripcion")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar la tabla dependencias: " + e.getMessage());
        }
        return temp;
    }
}
