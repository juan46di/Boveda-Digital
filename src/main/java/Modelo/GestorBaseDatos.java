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
import java.sql.Statement;

/**
 *
 * @author juan0
 */
public class GestorBaseDatos {
    
    private static final String PASS = Dotenv.load().get("BOVEDA_CLAVE_MAESTRA");
    private static final String URL = "jdbc:sqlite:boveda_digital.db?cipher=sqlcipher&key=" + PASS;

    public static Connection conectar() throws SQLException {
        // Retornamos la conexión abierta, sin cerrarla aquí
        return DriverManager.getConnection(URL);
    }
    
    public static void instanciarTablas() {
        String sqlUsuarios = "CREATE TABLE IF NOT EXISTS usuarios (" +
                             "userid TEXT UNIQUE NOT NULL," +
                             "hashPassword TEXT NOT NULL," +
                             "Secret TEXT UNIQUE NOT NULL," +
                             "nombre TEXT NOT NULL," +
                             "idDependencia INTEGER NOT NULL," +
                             "tipo TEXT NOT NULL);";

        // Aquí usamos try-with-resources para asegurar que la conexión se cierre 
        // solo cuando hayamos terminado de ejecutar todas las sentencias
        try (Connection conn = conectar(); 
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sqlUsuarios);
            
            System.out.println("Tablas instanciadas correctamente.");
            
        } catch (SQLException e) {
            System.err.println("Error al instanciar tablas: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void insertarUsuario(String userid, String nombre, String hashPassword, String Secret, int idDependencia, String tipo) {
        String sql = "INSERT INTO usuarios (userid, nombre, hashPassword, Secret, idDependencia, tipo) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = conectar(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Asignación de valores (los índices comienzan en 1)
            pstmt.setString(1, userid);
            pstmt.setString(2, nombre);
            pstmt.setString(3, hashPassword);
            pstmt.setString(4, Secret);
            pstmt.setInt(5, idDependencia);
            pstmt.setString(6, tipo);

            pstmt.executeUpdate();
            System.out.println("Usuario insertado correctamente.");

        } catch (SQLException e) {
            System.err.println("Error al insertar usuario: " + e.getMessage());
        }
    }
    
        public static void leerUsuarios() {
        String sql = "SELECT userid, nombre, idDependencia, tipo FROM usuarios";

        try (Connection conn = conectar(); 
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("--- Registro de Usuarios ---");
            // Iterar sobre cada fila obtenida
            while (rs.next()) {
                String uid = rs.getString("userid");
                String nombre = rs.getString("nombre");
                int dependencia = rs.getInt("idDependencia");
                String tipo = rs.getString("tipo");

                System.out.printf("UID: %s | Nombre: %s | Dep: %d | Tipo: %s%n", 
                                  uid, nombre, dependencia, tipo);
            }
        } catch (SQLException e) {
            System.err.println("Error al leer usuarios: " + e.getMessage());
        }
    }
    
    public static boolean buscarUsuario(String userid) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE userid = ?";
        try (Connection conn = conectar(); 
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userid);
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
    
    private static String buscarFieldString(String userid, String field) {
        String sql = "SELECT " + field + " FROM usuarios WHERE userid = ?";
        try (Connection conn = conectar(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userid);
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

    private static int buscarFieldInt(String userid, String field) {
        String sql = "SELECT " + field + " FROM usuarios WHERE userid = ?";
        try (Connection conn = conectar(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, userid);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(field); // Se extrae y retorna aquí
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda de int: " + e.getMessage());
        }
        return -1; // O el valor que consideres como 'no encontrado'
    }
    
    public static String buscarNombre (String userid) {
        return buscarFieldString (userid, "nombre");
    }
    
    public static String buscarHashPassword (String userid) {
        return buscarFieldString (userid, "hashPassword");
    }
    
    public static String buscarSecret (String userid) {
        return buscarFieldString (userid, "Secret");
    }
    
    public static int buscarIdDependencia (String userid) {
        return buscarFieldInt(userid, "idDependencia");
    }
    
    public static String buscarTipo (String userid) {
        return buscarFieldString (userid, "tipo");
    }

    public static void eliminarUsuario(String userid) {
        String sql = "DELETE FROM usuarios WHERE userid = ?";

        try (Connection conn = conectar(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Asignamos el valor al parámetro
            pstmt.setString(1, userid);

            // executeUpdate devuelve la cantidad de filas afectadas
            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                System.out.println("Usuario con ID '" + userid + "' eliminado correctamente.");
            } else {
                System.out.println("No se encontró ningún usuario con el ID: " + userid);
            }

        } catch (SQLException e) {
            System.err.println("Error al intentar eliminar el usuario: " + e.getMessage());
        }
    }
}
