/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 *
 * @author juan
 */
public class BaseDatosLogs extends BaseDatos{
    public void insertarLog (String desc) {
        insertarFila (List.of (desc, LocalDateTime.now().format (DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))), List.of ("descripcion", "fecha"), "logs");
    }
}
