/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import io.github.cdimascio.dotenv.Dotenv;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author juan0
 */
public abstract class BaseDatos {
    
    protected String PASS = Dotenv.load().get("BOVEDA_CLAVE_MAESTRA");
    protected String URL = "jdbc:sqlite:boveda_digital.db?cipher=sqlcipher&key=" + PASS + "&legacy=4&legacy_page_size=4096&kdf_iter=256000";

    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }
    
    public boolean buscar (Object dato, String parametro, String tabla) {
        String sql = "SELECT COUNT(*) FROM " + tabla + " WHERE " + parametro + " = ?";
        try (Connection conn = conectar(); 
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setObject(1, dato);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    // Si el conteo es mayor a 0, significa que existe
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar existencia: " + e.getMessage());
        }
        return false; // Si ocurre un error, asumimos que no existe
    }
    
    public String buscarFieldString (Object datoTenido, String parametro, String field, String tabla) {
        String sql = "SELECT " + field + " FROM " + tabla + " WHERE " + parametro + " = ?";
        try (Connection conn = conectar(); 
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setObject(1, datoTenido);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(field); // Se extrae y retorna aquí, mientras rs está vivo
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda de string: " + e.getMessage());
        }
        return null;
    }
    
    public int buscarFieldInt (Object datoTenido, String parseTabla, String field, String tabla) {
        String sql = "SELECT " + field + " FROM " + tabla + " WHERE " + parseTabla + " = ?";
        try (Connection conn = conectar(); 
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setObject(1, datoTenido);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(field); // Se extrae y retorna aquí, mientras rs está vivo
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda de string: " + e.getMessage());
        }
        return -1;
    }
    
    public byte [] buscarFieldBytes (Object datoTenido, String parseTabla, String field, String tabla) {
        String sql = "SELECT " + field + " FROM " + tabla + " WHERE " + parseTabla + " = ?";
        try (Connection conn = conectar(); 
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setObject(1, datoTenido);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBytes (field); // Se extrae y retorna aquí, mientras rs está vivo
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda de string: " + e.getMessage());
        }
        return null;
    }
    
    public String buscarFieldString (Object datoTenido, String parametro, String field, String tabla, Connection conn) {
        String sql = "SELECT " + field + " FROM " + tabla + " WHERE " + parametro + " = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setObject(1, datoTenido);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString(field); // Se extrae y retorna aquí, mientras rs está vivo
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda de string: " + e.getMessage());
        }
        return null;
    }
    
    public int buscarFieldInt (Object datoTenido, String parseTabla, String field, String tabla, Connection conn) {
        String sql = "SELECT " + field + " FROM " + tabla + " WHERE " + parseTabla + " = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setObject(1, datoTenido);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(field); // Se extrae y retorna aquí, mientras rs está vivo
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda de string: " + e.getMessage());
        }
        return -1;
    }
    
    public byte [] buscarFieldBytes (Object datoTenido, String parseTabla, String field, String tabla, Connection conn) {
        String sql = "SELECT " + field + " FROM " + tabla + " WHERE " + parseTabla + " = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setObject(1, datoTenido);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBytes (field); // Se extrae y retorna aquí, mientras rs está vivo
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda de string: " + e.getMessage());
        }
        return null;
    }
    
    public void eliminarFila (Object datoTenido, String field, String tabla) {
        String sql = "DELETE FROM " + tabla + " WHERE " + field + " = ?";

        try (Connection conn = conectar(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Asignamos el valor al parámetro
            pstmt.setObject(1, datoTenido);

            // executeUpdate devuelve la cantidad de filas afectadas
            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("Fila con dato '" + datoTenido + "' eliminada correctamente.");
            } else {
                System.out.println("No se encontró ninguna fila con el dato: " + datoTenido);
            }

        } catch (SQLException e) {
            System.err.println("Error al intentar eliminar el usuario: " + e.getMessage());
        }
    }
    
    public void insertarFila (List <Object> datos, List <String> nombresDatos, String tabla) {
        String sql = "INSERT INTO " + tabla + " (";    //sql = "INSERT INTO usuarios (userid, nombre, hashPassword, Secret, idDependencia, tipo) VALUES (?, ?, ?, ?, ?, ?)";
        for (int i = 0; i < nombresDatos.size(); i ++) {
            sql += nombresDatos.get (i);
            if (i < nombresDatos.size () - 1) sql += ", ";
        }
        sql += ") VALUES (";
        for (int i = 0; i < nombresDatos.size(); i ++) {
            sql += "?";
            if (i < nombresDatos.size () - 1) sql += ", ";
        }
        sql += ")";
        
        try (Connection conn = conectar();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
                // Asignación de valores (los índices comienzan en 1)
                for (int i = 0; i < datos.size(); i ++) {
                    pstmt.setObject(i + 1, datos.get(i));

                }

                pstmt.executeUpdate();
                System.out.println("Fila insertado correctamente.");

            } catch (SQLException e) {
                System.err.println("Error al insertar fila: " + e.getMessage());
            }
        }
    
    public void insertarFila (List <Object> datos, List <String> nombresDatos, String tabla, Connection conn) {
        String sql = "INSERT INTO " + tabla + " (";    //sql = "INSERT INTO usuarios (userid, nombre, hashPassword, Secret, idDependencia, tipo) VALUES (?, ?, ?, ?, ?, ?)";
        for (int i = 0; i < nombresDatos.size(); i ++) {
            sql += nombresDatos.get (i);
            if (i < nombresDatos.size () - 1) sql += ", ";
        }
        sql += ") VALUES (";
        for (int i = 0; i < nombresDatos.size(); i ++) {
            sql += "?";
            if (i < nombresDatos.size () - 1) sql += ", ";
        }
        sql += ")";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Asignación de valores (los índices comienzan en 1)
            for (int i = 0; i < datos.size(); i ++) {
                pstmt.setObject(i + 1, datos.get(i));
            }

            pstmt.executeUpdate();
            System.out.println("Fila insertada correctamente.");
        } catch (SQLException e) {
            System.err.println("Error al insertar fila: " + e.getMessage());
        }
    }
    
    public int insertarFila (List <Object> datos, List <String> nombresDatos, String tabla, Connection conn, boolean x) {
        String sql = "INSERT INTO " + tabla + " (";    //sql = "INSERT INTO usuarios (userid, nombre, hashPassword, Secret, idDependencia, tipo) VALUES (?, ?, ?, ?, ?, ?)";
        for (int i = 0; i < nombresDatos.size(); i ++) {
            sql += nombresDatos.get (i);
            if (i < nombresDatos.size () - 1) sql += ", ";
        }
        sql += ") VALUES (";
        for (int i = 0; i < nombresDatos.size(); i ++) {
            sql += "?";
            if (i < nombresDatos.size () - 1) sql += ", ";
        }
        sql += ")";
        
        try (PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            // Asignación de valores (los índices comienzan en 1)
            for (int i = 0; i < datos.size(); i ++) {
                pstmt.setObject(i + 1, datos.get(i));
            }

            pstmt.executeUpdate();
            System.out.println("Fila insertada correctamente.");
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
        } catch (SQLException e) {
            System.err.println("Error al insertar fila: " + e.getMessage());
        }
        return 0;
    }
}
