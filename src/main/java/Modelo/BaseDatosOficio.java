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
 * @author juand
 */
public class BaseDatosOficio extends BaseDatos {
    public void transmitirOficio(String userIdremitente, int idDependenciaDestino, String asunto, String cuerpo, String FechaEnvio, List <String> userDest, List <String> nombreArchivo, List <String> rutaArchivo) {
        try (Connection conn = conectar()) {
            int idOficioGenerado = insertarFila(List.of (userIdremitente, idDependenciaDestino, asunto, cuerpo, FechaEnvio), List.of ("user_id_remitente", "id_dependencia_destino", "asunto", "cuerpo", "fecha_envio"), "oficio", conn, true);
            if (!userDest.isEmpty ()) for (String user : userDest) 
                insertarFila (Arrays.asList (idOficioGenerado, user, null), List.of ("oficio_id", "user_id_destino", "fecha_lectura"), "oficio_destinatario", conn);
            else 
                insertarFila (Arrays.asList (idOficioGenerado, null, null), List.of ("oficio_id", "user_id_destino", "fecha_lectura"), "oficio_destinatario", conn);
            for (int i = 0; i < nombreArchivo.size (); i ++) 
                insertarFila(List.of (idOficioGenerado, nombreArchivo.get(i), rutaArchivo.get(i)), List.of ("oficio_id", "nombre_archivo", "ruta"), "adjunto", conn);
        }
        catch (SQLException e) {
            System.err.println("No se pudo guardar el oficio en la base de datos:\n" + e.getMessage ());
        }
    }
    
    public List<String> consultarBandejaEntrada(String userId, int idDependenciaUsuario) {
        List<String> oficiosId = new ArrayList<>();
        String sql = "SELECT DISTINCT o.id, o.asunto, o.user_id_remitente FROM oficio o " +
                     "LEFT JOIN oficio_destinatario od ON o.id = od.oficio_id " +
                     "WHERE (o.id_dependencia_destino = ? AND od.user_id_destino IS NULL) " + 
                     "OR (od.user_id_destino = ?)";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, idDependenciaUsuario);
            pstmt.setString(2, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    if (!rs.getString ("user_id_remitente").equals (userId)) oficiosId.add(String.valueOf (rs.getInt("id")) + "\t - \t" +rs.getString ("asunto"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar la bandeja de entrada: " + e.getMessage());
        }
        return oficiosId;
    }
    
    public void registrarLecturaOficio(int oficioId, String userIdDestino) {
        DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        // Usamos INSERT con ON CONFLICT para SQLite
        String sql = "INSERT INTO oficio_destinatario (oficio_id, user_id_destino, fecha_lectura) " +
                 "VALUES (?, ?, ?) " +
                 "ON CONFLICT(oficio_id, user_id_destino) DO UPDATE SET " +
                 "fecha_lectura = excluded.fecha_lectura " +
                 "WHERE oficio_destinatario.fecha_lectura IS NULL";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, oficioId);
            pstmt.setString(2, userIdDestino);
            pstmt.setString(3, LocalDateTime.now().format(FORMATTER));

            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("Acuse de lectura registrado/actualizado para: " + userIdDestino);
            }
        } catch (SQLException e) {
            System.err.println("Error al registrar acuse de lectura: " + e.getMessage());
        }
    }
    
    public String buscarFechaLectura (int oficioId, String userId) {
        String sql = "SELECT fecha_lectura FROM oficio_destinatario WHERE (oficio_id = ? AND user_id_destino = ?)";
        try (Connection conn = conectar(); 
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, oficioId);
            pstmt.setString (2, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("fecha_lectura"); // Se extrae y retorna aquí, mientras rs está vivo
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda de string: " + e.getMessage());
        }
        return null;
    }
    
    public String buscarFieldStringOficio (int idOficio, String field) {return buscarFieldString(idOficio, "id", field, "oficio");}
    
    public String buscarCuerpo (int idOficio) {return buscarFieldStringOficio(idOficio, "cuerpo");}
    
    public void insertarFirma (int oficioId, String user_id, String hash, String fecha) {insertarFila(List.of (oficioId, user_id, hash, fecha), List.of ("oficio_id", "user_id_firmante", "hash_firma", "fecha_firma"), "firmas_oficios");}
    
    public List<List<Object>> obtenerFirmasPorOficio(int oficioId) {
        List<List<Object>> listaFirmas = new ArrayList<>();
        
        // No requerimos columna 'hash_firma' en la tabla
        String sql = "SELECT id, oficio_id, user_id_firmante, hash_firma, fecha_firma " +
                     "FROM firmas_oficios WHERE oficio_id = ?";

        try (Connection conn = conectar(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, oficioId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    List<Object> temp = new ArrayList<>();
                    temp.add (rs.getInt("id"));
                    temp.add (rs.getInt("oficio_id"));
                    temp.add (rs.getString("user_id_firmante"));
                    temp.add (rs.getString("hash_firma"));
                    temp.add (rs.getString("fecha_firma"));

                    listaFirmas.add(temp);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al mapear la lista de firmas: " + e.getMessage());
        }
        
        return listaFirmas;
    }
}
