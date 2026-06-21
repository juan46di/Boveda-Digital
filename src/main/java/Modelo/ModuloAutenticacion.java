/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import dev.samstevens.totp.code.CodeGenerator;
import dev.samstevens.totp.code.CodeVerifier;
import dev.samstevens.totp.code.DefaultCodeGenerator;
import dev.samstevens.totp.code.DefaultCodeVerifier;
import dev.samstevens.totp.code.HashingAlgorithm;
import dev.samstevens.totp.exceptions.QrGenerationException;
import dev.samstevens.totp.qr.QrData;
import dev.samstevens.totp.qr.QrDataFactory;
import dev.samstevens.totp.qr.QrGenerator;
import dev.samstevens.totp.qr.ZxingPngQrGenerator;
import dev.samstevens.totp.secret.DefaultSecretGenerator;
import dev.samstevens.totp.secret.SecretGenerator;
import dev.samstevens.totp.time.SystemTimeProvider;
import dev.samstevens.totp.time.TimeProvider;
import java.util.Scanner;
import javax.swing.ImageIcon;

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
    
    public ImageIcon generarImagenQR(String label, String secretKey) {
        try {
            // 1. Crear la estructura de datos compatible con Google Authenticator / Authy
            QrData data = new QrData.Builder()
                    .label(label)
                    .secret(secretKey)
                    .issuer("Bóveda Digital")
                    .algorithm(HashingAlgorithm.SHA1) // Forzamos SHA1 estándar
                    .digits(6)                        // 6 dígitos
                    .period(30)                       // Bloques de 30 segundos
                    .build();

            // 2. Instanciar el generador de imágenes QR (Genera un PNG en un arreglo de bytes)
            QrGenerator generator = new ZxingPngQrGenerator();
            byte[] imageData = generator.generate(data);

            // 3. Convertir el arreglo de bytes directamente a un ImageIcon de Swing
            return new ImageIcon(imageData);

        } catch (QrGenerationException e) {
            System.err.println("Error de auditoría: No se pudo renderizar la matriz del QR: " + e.getMessage());
            return null;
        }
    }
    
    public ImageIcon registrarUsuario (String userId, String nombre, int idDependencia, String tipo, String clave) {
        String secret = generarLlave2FA();
        userBase.insertarUsuario(userId, nombre, secure.generarHash(clave), secret, idDependencia, tipo);
        return generarImagenQR("Bóveda Digital - " + userId, secret);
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
        if (temp == null || !secure.generarHash(password).equals (tempSecretos[0])) throw new ErrorLogin ("Combinación de Usuario o clave inválida.");
        if (!verificar2FA (tempSecretos[1], code)) throw new ErrorLogin ("Código 2FA inválido.");
        System.out.println ("Verificación exitosa");
        return temp;
    }
    
    public boolean verificar (String userid, String password) throws ErrorLogin {
        String[] tempSecretos = userBase.buscarSecretos(userid);
        if (tempSecretos == null || !secure.generarHash(password).equals (tempSecretos[0])) throw new ErrorLogin ("Combinación de Usuario o clave inválida.");
        System.out.println ("Verificación exitosa");
        return true;
    }
}
