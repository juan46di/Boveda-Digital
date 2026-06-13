/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import java.util.Scanner;

/**
 *
 * @author carl
 */
public class ModuloAutenticacion {
    private Scanner scanner;
    private BaseDatosUsuario userBase;
    private BaseDatosDependencia depBase;
    private ModuloSeguridad secure;
    private RedDeTransmision red;
    
    public ModuloAutenticacion () {
        scanner = new Scanner (System.in);
        userBase = new BaseDatosUsuario ();
        depBase = new BaseDatosDependencia ();
        secure = new ModuloSeguridad ();
        red = new RedDeTransmision ();
    }
    
    public String generarLlave2FA () {
        SecretGenerator generador = new DefaultSecretGenerator ();
        return generador.generate();
    }
    
    public void eliminarUsuario (String userid) {
        if (userBase.buscarUsuario(userid) == null) {
            System.out.println ("No existe ningún usuario con " + userid + " este usuario, por favor introduzca uno correcto.");
            return;
        }
        userBase.eliminarUsuario (userid);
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
        userBase.insertarUsuario(user.getUserid(), user.getNombre (), secure.generarhash(clave), secret, user.getDependenciaId(), tipo);
    }
    
    public Usuario existeUsuario (String userid) {
        Usuario userTemp = userBase.buscarUsuario(userid);
        userTemp.setModule (this);
        userTemp.setRed (red);
        return userTemp;
    }
    
    public Dependencia existeDependencia (int id) {
        if (!depBase.buscarDependencia(id)) return null;
        String nombre = depBase.buscarNombre(id);
        return new Dependencia (nombre, id);
    }
    
    public void agregarDependendcia (int id, String nombre) {
        depBase.insertarDependencia(id, nombre, secure.generarllave().getEncoded());
    }
    
    public boolean verificar2FA (String secret, String code) {
        TimeProvider tiempo = new SystemTimeProvider ();
        CodeGenerator generador = new DefaultCodeGenerator ();
        CodeVerifier verificador = new DefaultCodeVerifier (generador, tiempo);
        
        return verificador.isValidCode (secret, code);
    }
    
    public boolean verificar2FA (String userid) {
        System.out.print ("Ingrese el código 2FA: ");
        String code = scanner.nextLine ();
        return verificar2FA (userBase.buscarSecret (userid), code);
    }
    
    public Usuario verificar (String userid, String password, String code) throws ErrorLogin {
        Usuario temp = existeUsuario (userid);
        String[] tempSecretos = userBase.buscarSecretos(userid);
        if (temp == null || !tempSecretos[0].equals(secure.generarhash(password))) throw new ErrorLogin ("Combinación de Usuario o clave inválida.");
        if (!verificar2FA (tempSecretos[1], code)) throw new ErrorLogin ("Código 2FA inválido.");
        return temp;
    }
    
    public Usuario verificar (String userid, String password) throws ErrorLogin {
        Usuario temp = existeUsuario (userid);
        String[] tempSecretos = userBase.buscarSecretos(userid);
        if (temp == null || !tempSecretos[0].equals(secure.generarhash(password))) throw new ErrorLogin ("Combinación de Usuario o clave inválida.");
        System.out.print ("Ingrese el código 2FA: ");
        String code = scanner.nextLine ();
        if (!verificar2FA (tempSecretos[1], code)) throw new ErrorLogin ("Código 2FA inválido.");
        return temp;
    }
}
