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
import java.util.Arrays;
import java.util.List;

/**
 *
 * @author juand
 */
public class BaseDatosUsuario extends BaseDatos{
    
    public void insertarUsuario(String userid, String nombre, String hashPassword, String Secret, int idDependencia, String tipo) {
        List <Object> datos = List.of (userid, nombre, hashPassword, Secret, idDependencia, tipo);
        List <String> datosNombre = List.of ("userid", "nombre", "hashPassword", "Secret", "idDependencia", "tipo");
        insertarFila (datos, datosNombre, "usuarios");
    }
    
    public Usuario buscarUsuario(String userid) {
        try (Connection conn = conectar ();) {
            String nombre = buscarFieldString(userid, "userid", "nombre", "usuarios", conn);
            String tipo = buscarFieldString  (userid, "userid", "tipo", "usuarios", conn);
            int idDependencia = buscarFieldInt(userid, "userid", "idDependencia", "usuarios", conn);
            Dependencia dep = new Dependencia (buscarFieldString(idDependencia, "idDependencia", "nombre", "dependencias", conn), idDependencia);
            UsuarioFactory factory = new UsuarioFactory ();
            return factory.nuevoUsuario(userid, nombre, dep, tipo, null, null);
        }
        catch (SQLException e) {
            System.err.println("Error: " + e.getMessage ());
        }
        return null;
    }
    
    public String[] buscarSecretos (String userid) {
        try (Connection conn = conectar ();) {
            String hashPassword = buscarFieldString(userid, "userid", "hashPassword", "usuarios", conn);
            String Secret = buscarFieldString (userid, "userid", "Secret", "usuarios", conn);
            String [] retorno = {hashPassword, Secret};
            return retorno;
        }
        catch (SQLException e) {
            System.err.println("Error: " + e.getMessage ());
        }
        return null;
    }
    
    public List <String> buscarUsuariosDependencia (int idDependencia) {
        String sql = "SELECT nombre, userid FROM usuarios WHERE idDependencia = ?";
        List <String> Usuarios = new ArrayList<>();
        try (Connection conn = conectar ();) {
            return buscarUsuariosDependencia(idDependencia, conn);
        } catch (SQLException e) {
            System.err.println("Error al consultar la tabla dependencias: " + e.getMessage());
        }
        return null;
    }
    
    public List <String> buscarUsuariosDependencia (int idDependencia, Connection conn) {
        String sql = "SELECT nombre, userid FROM usuarios WHERE idDependencia = ?";
        List <String> Usuarios = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);) {
            pstmt.setInt (1, idDependencia);
            try (ResultSet rs = pstmt.executeQuery();) {
                while (rs.next()) {
                    Usuarios.add (rs.getString ("nombre") + " (" + rs.getString ("userid") + ")");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar la tabla dependencias: " + e.getMessage());
        }
        return Usuarios;
    }
    
    public List <List<Object>> buscarUsuarios () {
        String sql = "SELECT userid, nombre, idDependencia, tipo FROM usuarios";
        List <List<Object>> temp = new ArrayList<>();
        try (Connection conn = conectar (); PreparedStatement pstmt = conn.prepareStatement(sql);) {
            try (ResultSet rs = pstmt.executeQuery();) {
                while (rs.next()) {
                    temp.add (Arrays.asList (rs.getString ("userid"), rs.getString ("nombre"), rs.getInt ("idDependencia"), rs.getString ("tipo")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar la tabla dependencias: " + e.getMessage());
        }
        return temp;
    }
    
    
    private String buscarFieldStringUsuarios (String userid, String field) {return buscarFieldString(userid, "userid", field, "usuarios");}

    private int buscarFieldIntUsuarios (String userid, String field) {return buscarFieldInt(userid, "userid", field, "usuarios");}
    
    public String buscarNombre (String userid) {return buscarFieldStringUsuarios (userid, "nombre");}
    
    public String buscarHashPassword (String userid) {return buscarFieldStringUsuarios (userid, "hashPassword");}
    
    public String buscarSecret (String userid) {return buscarFieldStringUsuarios (userid, "Secret");}
    
    public int buscarIdDependencia (String userid) {return buscarFieldIntUsuarios(userid, "idDependencia");}
    
    public String buscarTipo (String userid) {return buscarFieldStringUsuarios (userid, "tipo");}

    public void eliminarUsuario(String userid) {eliminarFila(userid, "userid", "usuarios");}
}
