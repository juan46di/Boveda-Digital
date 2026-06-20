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
            if (!userDest.isEmpty ())
                for (String user : userDest) 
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
    
    public List<List<Object>> consultarBandejaEntrada(String userId, int idDependenciaUsuario) {
        List<List<Object>> oficiosId = new ArrayList<>();
        String sql = "SELECT DISTINCT o.id, o.asunto, o.cuerpo, o.fecha_envio, o.user_id_remitente, od.fecha_lectura " +
                 "FROM oficio o " +
                 "LEFT JOIN oficio_destinatario od ON o.id = od.oficio_id AND od.user_id_destino = ? " +
                 "WHERE (o.id_dependencia_destino = ? AND NOT EXISTS (" +
                 "    SELECT 1 FROM oficio_destinatario sub WHERE sub.oficio_id = o.id AND sub.user_id_destino IS NOT NULL" +
                 ")) " +
                 "OR (od.user_id_destino = ?)";
        String sql2 = "SELECT nombre_archivo, ruta FROM adjunto WHERE (oficio_id = ?)";

        try (Connection conn = conectar();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, userId);
            pstmt.setInt(2, idDependenciaUsuario);
            pstmt.setString(3, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    List<List<String>> adjuntos = new ArrayList<>();
                    try (PreparedStatement pstmt2 = conn.prepareStatement(sql2)) {
                        pstmt2.setInt (1, rs.getInt ("id"));
                        try (ResultSet rs2 = pstmt2.executeQuery()) {
                            while (rs2.next ()) {
                                adjuntos.add (List.of (rs2.getString("nombre_archivo"), rs2.getString("ruta")));
                            }
                        }
                    }
                    if (!rs.getString ("user_id_remitente").equals (userId))
                        oficiosId.add(Arrays.asList (rs.getInt ("id"), rs.getString ("user_id_remitente"), rs.getString ("asunto"), rs.getString ("cuerpo"), rs.getString ("fecha_envio"), rs.getString ("fecha_lectura"), adjuntos));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar la bandeja de entrada: " + e.getMessage());
        }
        return oficiosId;
    }
    
    public List<List<Object>> consultarOficiosEnviados(String userIdRemitente) {
        List<List<Object>> oficiosId = new ArrayList<>();

        // Consulta principal: Filtra estrictamente por el remitente
        String sqlOficios = "SELECT id, asunto, cuerpo, fecha_envio, id_dependencia_destino " +
                            "FROM oficio " +
                            "WHERE user_id_remitente = ?";

        // Consulta para obtener TODOS los destinatarios de un oficio específico
        String sqlDestinatarios = "SELECT user_id_destino, fecha_lectura FROM oficio_destinatario WHERE oficio_id = ?";

        // Consulta para obtener los adjuntos
        String sqlAdjuntos = "SELECT nombre_archivo, ruta FROM adjunto WHERE oficio_id = ?";

        try (Connection conn = conectar();
             PreparedStatement pstmtOficio = conn.prepareStatement(sqlOficios)) {

            pstmtOficio.setString(1, userIdRemitente);

            try (ResultSet rsOficio = pstmtOficio.executeQuery()) {
                while (rsOficio.next()) {
                    int oficioId = rsOficio.getInt("id");

                    // 1. Obtener múltiples destinatarios (Maneja N filas o ninguna/NULL)
                    List<List<String>> destinatarios = new ArrayList<>();
                    try (PreparedStatement pstmtDest = conn.prepareStatement(sqlDestinatarios)) {
                        pstmtDest.setInt(1, oficioId);
                        try (ResultSet rsDest = pstmtDest.executeQuery()) {
                            while (rsDest.next()) {
                                String destino = rsDest.getString("user_id_destino");
                                String lectura = rsDest.getString("fecha_lectura");
                                if (destino != null)
                                    destinatarios.add(Arrays.asList(destino, lectura));
                            }
                        }
                    }

                    // 2. Obtener los adjuntos
                    List<List<String>> adjuntos = new ArrayList<>();
                    try (PreparedStatement pstmtAdj = conn.prepareStatement(sqlAdjuntos)) {
                        pstmtAdj.setInt(1, oficioId);
                        try (ResultSet rsAdj = pstmtAdj.executeQuery()) {
                            while (rsAdj.next()) {
                                adjuntos.add(Arrays.asList(rsAdj.getString("nombre_archivo"), rsAdj.getString("ruta")));
                            }
                        }
                    }

                    // 3. Armar la estructura final de la fila
                    // Agregamos la lista de destinatarios y la lista de adjuntos al final
                    oficiosId.add(Arrays.asList(
                        oficioId,
                        rsOficio.getInt ("id_dependencia_destino"),
                        rsOficio.getString("asunto"),
                        rsOficio.getString("cuerpo"),
                        rsOficio.getString("fecha_envio"),
                        destinatarios, // <-- Lista con todas las filas de destinatarios
                        adjuntos
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar los oficios enviados: " + e.getMessage());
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
