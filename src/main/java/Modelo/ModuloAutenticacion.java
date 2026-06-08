/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.HashMap;
import java.util.Map;
import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javax.crypto.SecretKey;

/**
 *
 * @author carl
 */
public class ModuloAutenticacion {
    private List<Dependencia> deps = new ArrayList<> ();
    private Map <Dependencia, SecretKey> llaves = new HashMap<> ();
    private Scanner scanner = new Scanner (System.in);
    
    public ModuloAutenticacion () {}
    
    public String generarLlave2FA () {
        SecretGenerator generador = new DefaultSecretGenerator ();
        return generador.generate();
    }
    
    public void eliminarUsuario (String userid) {
        if (!GestorBaseDatos.buscarUsuario(userid)) {
            System.out.println ("No existe ningún usuario con " + userid + " este usuario, por favor introduzca uno correcto.");
            return;
        }
        GestorBaseDatos.eliminarUsuario (userid);
    }
    
    public void registrarUsuario (Usuario user, String clave) {
        String secret = generarLlave2FA(), tipo = "";
        System.out.println (secret); //Lógica para mostrar la llave, por ahora solamente la imprime
        if (user instanceof Administrador) {
            tipo = "Admin";
        }
        else if (user instanceof UsuarioOperativo) {
            tipo = "Operativo";
        }
        else if (user instanceof UsuarioFirmante) {
            tipo = "Firmante";
        }
        GestorBaseDatos.insertarUsuario(user.getUserid(), user.getNombre (), ModuloSeguridad.generarhash(clave), secret, user.getDependenciaId(), tipo);
    }
    
    public Usuario existeUsuario (String userid) {
        if (!GestorBaseDatos.buscarUsuario(userid)) return null;
        String nombre = GestorBaseDatos.buscarNombre(userid);
        int idDependencia = GestorBaseDatos.buscarIdDependencia(userid);
        switch (GestorBaseDatos.buscarTipo (userid)) {
            case "Admin":
                return new Administrador (nombre, userid, existeDependencia (idDependencia), this, null);
            case "Firmante":
                return new UsuarioFirmante (nombre, userid, existeDependencia (idDependencia), this, null);
            default:
                return new UsuarioOperativo (nombre, userid, existeDependencia (idDependencia), this, null);
        }
    }
    
    public Dependencia existeDependencia (int id) {
        for (int i = 0; i < deps.size (); i++) {
            if (deps.get(i).getId() == id) return deps.get(i);
        }
        return null;
    }
    
    public void agregarDependendcia (Dependencia dep) {
        deps.add (dep);
        try {llaves.put (dep, ModuloSeguridad.generarllave ());}
        catch (Exception e) {System.out.println (e.getMessage());}
    }
    
    public SecretKey getLlave (Dependencia dep) {
        return llaves.get (dep);
    }
    
    public boolean verificar2FA (String secret, String code) {
        TimeProvider tiempo = new SystemTimeProvider ();
        CodeGenerator generador = new DefaultCodeGenerator ();
        CodeVerifier verificador = new DefaultCodeVerifier (generador, tiempo);
        
        return verificador.isValidCode (secret, code);
    }
    
    public Usuario verificar (String userid, String password) throws ErrorLogin {
        Usuario temp = existeUsuario (userid);
        if (temp == null || !GestorBaseDatos.buscarHashPassword(userid).equals(ModuloSeguridad.generarhash(password))) throw new ErrorLogin ("Combinación de Usuario o clave inválida.");
        System.out.print ("Ingrese el código 2FA: ");
        String code = scanner.nextLine ();
        if (!verificar2FA (GestorBaseDatos.buscarSecret(userid), code)) throw new ErrorLogin ("Código 2FA inválido.");
        return temp;
    }
}
