/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 *
 * @author carl
 */
public class ModuloSeguridad {
    static private String Algorithm = "AES";
    
    static public SecretKey generarllave () throws Exception {
        KeyGenerator keyGen = KeyGenerator.getInstance(Algorithm);
        keyGen.init (256);
        return keyGen.generateKey ();
    }
    
    static public String encriptar (String msg, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(Algorithm);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        byte[] encryptedData = cipher.doFinal(msg.getBytes());
        return Base64.getEncoder().encodeToString(encryptedData);
    }
    
    static public String desencriptar (String msg, SecretKey key) throws Exception {
        byte[] decodedData = Base64.getDecoder().decode(msg);
        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.DECRYPT_MODE, key);
        byte[] decryptedData = cipher.doFinal(decodedData);
        return new String(decryptedData);
    }
    
    static public void encriptarArchivoEnDisco(String rutaOrigen, String rutaDestino, SecretKey key) throws Exception {
        // 1. Inicializar el Cipher en modo encriptación con CBC
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        
        // 2. Generar un Vector de Inicialización (IV) aleatorio de 16 bytes
        byte[] iv = new byte[16];
        new java.security.SecureRandom().nextBytes(iv);
        javax.crypto.spec.IvParameterSpec ivSpec = new javax.crypto.spec.IvParameterSpec(iv);
        
        cipher.init(Cipher.ENCRYPT_MODE, key, ivSpec);

        // 3. Crear los flujos de lectura y escritura
        try (java.io.FileInputStream fis = new java.io.FileInputStream(rutaOrigen);
             java.io.FileOutputStream fos = new java.io.FileOutputStream(rutaDestino)) {
             
            // ¡MUY IMPORTANTE! Escribir el IV en los primeros 16 bytes del archivo destino.
            // Si no lo guardamos, será matemáticamente imposible desencriptarlo después.
            fos.write(iv);
            
            // 4. Envolver el FileOutputStream en un CipherOutputStream
            try (javax.crypto.CipherOutputStream cos = new javax.crypto.CipherOutputStream(fos, cipher)) {
                // Buffer de 8KB para leer el archivo original en pedacitos
                byte[] buffer = new byte[8192];
                int bytesLeidos;
                
                // Mientras haya datos, leer del original y escribir (ya encriptado) en el destino
                while ((bytesLeidos = fis.read(buffer)) != -1) {
                    cos.write(buffer, 0, bytesLeidos);
                }
            }
        }
    }
    
    static public void desencriptarArchivoDeDisco(String rutaOrigen, String rutaDestino, SecretKey key) throws Exception {
        try (java.io.FileInputStream fis = new java.io.FileInputStream(rutaOrigen)) {
            
            // 1. Leer los primeros 16 bytes para recuperar el IV
            byte[] iv = new byte[16];
            int ivLeido = fis.read(iv);
            
            if (ivLeido < 16) {
                throw new Exception("El archivo es demasiado pequeño o está corrupto.");
            }
            
            javax.crypto.spec.IvParameterSpec ivSpec = new javax.crypto.spec.IvParameterSpec(iv);
            
            // 2. Inicializar el Cipher en modo desencriptación
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
            
            // 3. Desencriptar el resto del archivo usando CipherInputStream
            try (javax.crypto.CipherInputStream cis = new javax.crypto.CipherInputStream(fis, cipher);
                 java.io.FileOutputStream fos = new java.io.FileOutputStream(rutaDestino)) {
                 
                byte[] buffer = new byte[8192];
                int bytesLeidos;
                
                while ((bytesLeidos = cis.read(buffer)) != -1) {
                    fos.write(buffer, 0, bytesLeidos);
                }
            }
        }
    }
    
    static public String generarhash (String msg) {
        return org.apache.commons.codec.digest.DigestUtils.sha256Hex(msg);
    }
}
