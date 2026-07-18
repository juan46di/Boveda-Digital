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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
        // Esta es la lista idéntica a la que usas actualmente
        List<List<Object>> oficiosId = new ArrayList<>();

        // Este mapa es temporal y solo sirve para saber en qué lista meter cada adjunto
        Map<Integer, List<List<String>>> mapaTemporalAdjuntos = new HashMap<>();
        List<Integer> idsOficios = new ArrayList<>();

        String sqlOficios = "SELECT DISTINCT o.id, o.asunto, o.cuerpo, o.fecha_envio, o.user_id_remitente, od.fecha_lectura " +
                    "FROM oficio o " +
                    "LEFT JOIN oficio_destinatario od ON o.id = od.oficio_id AND (od.user_id_destino = ? OR od.user_id_destino IS NULL) " +
                    "WHERE (o.id_dependencia_destino = ? AND EXISTS (" +
                    "    SELECT 1 FROM oficio_destinatario sub WHERE sub.oficio_id = o.id AND sub.user_id_destino IS NULL" +
                    ") AND NOT EXISTS (" +
                    "    SELECT 1 FROM oficio_destinatario sub WHERE sub.oficio_id = o.id AND sub.user_id_destino = ?" +
                    ")) " +
                    "OR (od.user_id_destino = ?)";

        try (Connection conn = conectar()) {

            // 1. Llenamos la lista principal de oficios
            try (PreparedStatement pstmt = conn.prepareStatement(sqlOficios)) {
                pstmt.setString(1, userId);
                pstmt.setInt(2, idDependenciaUsuario);
                pstmt.setString(3, userId);
                pstmt.setString(4, userId);

                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        if (rs.getString("user_id_remitente").equals(userId)) continue;

                        int id = rs.getInt("id");
                        idsOficios.add(id);

                        // Creamos la sublista de adjuntos para este oficio específico
                        List<List<String>> listaAdjuntosEsteOficio = new ArrayList<>();

                        // Guardamos la referencia en el mapa temporal para encontrarla rápido después
                        mapaTemporalAdjuntos.put(id, listaAdjuntosEsteOficio);

                        // Insertamos los datos en tu estructura de Lista tradicional
                        oficiosId.add(new ArrayList<>(Arrays.asList(
                            id, 
                            rs.getString("user_id_remitente"), 
                            rs.getString("asunto"), 
                            rs.getString("cuerpo"), 
                            rs.getString("fecha_envio"), 
                            rs.getString("fecha_lectura"), 
                            listaAdjuntosEsteOficio // <-- Aquí va la lista de adjuntos vacía por ahora
                        )));
                    }
                }
            }

            // 2. Traemos todos los adjuntos juntos y los metemos en sus respectivas listas
            if (!idsOficios.isEmpty()) {
                String placeholders = String.join(",", Collections.nCopies(idsOficios.size(), "?"));
                String sqlAdjuntos = "SELECT oficio_id, nombre_archivo, ruta FROM adjunto WHERE oficio_id IN (" + placeholders + ")";

                try (PreparedStatement pstmtAdj = conn.prepareStatement(sqlAdjuntos)) {
                    for (int i = 0; i < idsOficios.size(); i++) {
                        pstmtAdj.setInt(i + 1, idsOficios.get(i));
                    }

                    try (ResultSet rsAdj = pstmtAdj.executeQuery()) {
                        while (rsAdj.next()) {
                            int oficioId = rsAdj.getInt("oficio_id");
                            String nombre = rsAdj.getString("nombre_archivo");
                            String ruta = rsAdj.getString("ruta");

                            // Buscamos la lista interna del oficio usando el mapa temporal y añadimos el adjunto
                            if (mapaTemporalAdjuntos.containsKey(oficioId)) {
                                mapaTemporalAdjuntos.get(oficioId).add(Arrays.asList(nombre, ruta));
                            }
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en la consulta: " + e.getMessage());
        }

        // Retorna exactamente el List<List<Object>> que tus otros métodos esperan recibir
        return oficiosId;
    }
    
    public List<List<Object>> consultarOficiosEnviados(String userIdRemitente) {
        // Esta es la lista principal idéntica a la tuya
        List<List<Object>> oficiosId = new ArrayList<>();

        // Mapas temporales en memoria para asociar los IDs con sus respectivas listas
        Map<Integer, List<List<String>>> mapaDestinatarios = new HashMap<>();
        Map<Integer, List<List<String>>> mapaAdjuntos = new HashMap<>();
        List<Integer> idsOficios = new ArrayList<>();

        // 1. CONSULTA PRINCIPAL: Solo los oficios del remitente
        String sqlOficios = "SELECT id, asunto, cuerpo, fecha_envio, id_dependencia_destino " +
                            "FROM oficio " +
                            "WHERE user_id_remitente = ?";

        try (Connection conn = conectar()) {

            // FASE 1: Obtener la lista base de oficios
            try (PreparedStatement pstmtOficio = conn.prepareStatement(sqlOficios)) {
                pstmtOficio.setString(1, userIdRemitente);

                try (ResultSet rsOficio = pstmtOficio.executeQuery()) {
                    while (rsOficio.next()) {
                        int oficioId = rsOficio.getInt("id");
                        idsOficios.add(oficioId);

                        // Inicializamos las sublistas para este oficio específico
                        List<List<String>> listaDestinatariosEsteOficio = new ArrayList<>();
                        List<List<String>> listaAdjuntosEsteOficio = new ArrayList<>();

                        // Guardamos la referencia en los mapas para llenarlas después
                        mapaDestinatarios.put(oficioId, listaDestinatariosEsteOficio);
                        mapaAdjuntos.put(oficioId, listaAdjuntosEsteOficio);

                        // Armamos la estructura de fila idéntica a tu código original
                        oficiosId.add(new ArrayList<>(Arrays.asList(
                            oficioId,
                            rsOficio.getInt("id_dependencia_destino"),
                            rsOficio.getString("asunto"),
                            rsOficio.getString("cuerpo"),
                            rsOficio.getString("fecha_envio"),
                            listaDestinatariosEsteOficio, // <-- Sublista de destinatarios (vacía por ahora)
                            listaAdjuntosEsteOficio        // <-- Sublista de adjuntos (vacía por ahora)
                        )));
                    }
                }
            }

            // Si no hay oficios, no tiene sentido hacer las siguientes consultas
            if (!idsOficios.isEmpty()) {
                // Preparamos los placeholders (?, ?, ...) para el operador IN
                String placeholders = String.join(",", Collections.nCopies(idsOficios.size(), "?"));

                // FASE 2: Obtener TODOS los destinatarios de golpe
                String sqlDestinatarios = "SELECT oficio_id, user_id_destino, fecha_lectura " +
                                          "FROM oficio_destinatario WHERE oficio_id IN (" + placeholders + ")";

                try (PreparedStatement pstmtDest = conn.prepareStatement(sqlDestinatarios)) {
                    for (int i = 0; i < idsOficios.size(); i++) {
                        pstmtDest.setInt(i + 1, idsOficios.get(i));
                    }
                    try (ResultSet rsDest = pstmtDest.executeQuery()) {
                        while (rsDest.next()) {
                            int oficioId = rsDest.getInt("oficio_id");
                            String destino = rsDest.getString("user_id_destino");
                            String lectura = rsDest.getString("fecha_lectura");

                            if (destino != null && mapaDestinatarios.containsKey(oficioId)) {
                                boolean x = true;
                                for (List <String> objeto : mapaDestinatarios.get(oficioId))
                                    if (destino.equals (objeto.get (0))){
                                        x = false;
                                        objeto.set (1, lectura);
                                        break;
                                    }
                                if (x)
                                    mapaDestinatarios.get(oficioId).add(Arrays.asList(destino, lectura));
                            }
                            
                            else if (mapaDestinatarios.containsKey(oficioId)) {
                                BaseDatosUsuario userBase = new BaseDatosUsuario ();
                                List <String> temporary = userBase.buscarUsuariosDependencia(buscarFieldInt(oficioId, "id", "id_dependencia_destino", "oficio", conn), conn);
                                
                                for (String usuario : temporary) {
                                    String userIdTemp = usuario.substring(1 + usuario.indexOf("("), usuario.indexOf(")"));
                                    if (!userIdRemitente.equals (userIdTemp))
                                        mapaDestinatarios.get(oficioId).add(Arrays.asList(userIdTemp, lectura));
                                }
                            }
                        }
                    }
                }

                // FASE 3: Obtener TODOS los adjuntos de golpe
                String sqlAdjuntos = "SELECT oficio_id, nombre_archivo, ruta " +
                                     "FROM adjunto WHERE oficio_id IN (" + placeholders + ")";

                try (PreparedStatement pstmtAdj = conn.prepareStatement(sqlAdjuntos)) {
                    for (int i = 0; i < idsOficios.size(); i++) {
                        pstmtAdj.setInt(i + 1, idsOficios.get(i));
                    }
                    try (ResultSet rsAdj = pstmtAdj.executeQuery()) {
                        while (rsAdj.next()) {
                            int oficioId = rsAdj.getInt("oficio_id");
                            String nombre = rsAdj.getString("nombre_archivo");
                            String ruta = rsAdj.getString("ruta");

                            if (mapaAdjuntos.containsKey(oficioId)) {
                                // Al añadirlo aquí, automáticamente se refleja dentro de 'oficiosId'
                                mapaAdjuntos.get(oficioId).add(Arrays.asList(nombre, ruta));
                            }
                        }
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al consultar los oficios enviados optimizados: " + e.getMessage());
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
    
    public boolean existeFirma (int oficioId, String userIdFirmante) {
        String sql = "SELECT COUNT(1) FROM firmas_oficios WHERE oficio_id = ? AND user_id_firmante = ?";

        try (Connection conn = conectar(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, oficioId);
            pstmt.setString(2, userIdFirmante);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Si el conteo es mayor a 0, significa que el usuario ya firmó ese oficio
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia de firma: " + e.getMessage());
        }

        return false;
    }
}
