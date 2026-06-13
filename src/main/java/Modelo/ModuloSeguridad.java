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
    private String Algorithm = "AES";
    
    public SecretKey generarllave () {
        KeyGenerator keyGen = null;
        try {
            keyGen = KeyGenerator.getInstance(Algorithm);
            keyGen.init (256);
        }
        catch (Exception e) {}
        return keyGen.generateKey ();
    }
    
    private SecretKeySpec obtenerLlave (byte[] msg) {
        return new SecretKeySpec (msg, Algorithm);
    }
    
    public String encriptar (String msg, byte [] key) {
        try {
            Cipher cipher = Cipher.getInstance(Algorithm);
            cipher.init(Cipher.ENCRYPT_MODE, obtenerLlave (key));
            byte[] encryptedData = cipher.doFinal(msg.getBytes());
            return Base64.getEncoder().encodeToString(encryptedData);
        }
        catch (Exception e) {System.err.println(e.getMessage());}
        return null;
    }
    
    public String desencriptar (String msg, byte[] key) {
        try {
            byte[] decodedData = Base64.getDecoder().decode(msg);
            Cipher cipher = Cipher.getInstance("AES");
            cipher.init(Cipher.DECRYPT_MODE, obtenerLlave (key));
            byte[] decryptedData = cipher.doFinal(decodedData);
            return new String(decryptedData);
        }
        catch (Exception e) {System.err.println(e.getMessage());}
        return null;
    }
    
    public byte[] encriptarBytes(byte[] datosPlanos, byte[] keyBytes) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec keySpec = obtenerLlave(keyBytes);
            
            // Generar IV aleatorio de 16 bytes
            byte[] iv = new byte[16];
            new java.security.SecureRandom().nextBytes(iv);
            javax.crypto.spec.IvParameterSpec ivSpec = new javax.crypto.spec.IvParameterSpec(iv);
            
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] datosEncriptados = cipher.doFinal(datosPlanos);
            
            // Unir [IV (16 bytes)] + [Datos Encriptados] en un solo arreglo
            byte[] resultado = new byte[iv.length + datosEncriptados.length];
            System.arraycopy(iv, 0, resultado, 0, iv.length);
            System.arraycopy(datosEncriptados, 0, resultado, iv.length, datosEncriptados.length);
            
            return resultado;
        } catch (Exception e) {
            System.err.println("Error al encriptar bytes: " + e.getMessage());
        }
        return null;
    }

    public byte[] desencriptarBytes(byte[] datosCifradosConIv, byte[] keyBytes) {
        try {
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            SecretKeySpec keySpec = obtenerLlave(keyBytes);
            
            // Extraer los primeros 16 bytes correspondientes al IV
            byte[] iv = new byte[16];
            System.arraycopy(datosCifradosConIv, 0, iv, 0, iv.length);
            javax.crypto.spec.IvParameterSpec ivSpec = new javax.crypto.spec.IvParameterSpec(iv);
            
            // Extraer el resto del contenido cifrado
            int tamañoCifrado = datosCifradosConIv.length - iv.length;
            byte[] datosCifrados = new byte[tamañoCifrado];
            System.arraycopy(datosCifradosConIv, iv.length, datosCifrados, 0, tamañoCifrado);
            
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
            return cipher.doFinal(datosCifrados);
        } catch (Exception e) {
            System.err.println("Error al desencriptar bytes: " + e.getMessage());
        }
        return null;
    }
    
    public String generarhash (String msg) {
        return org.apache.commons.codec.digest.DigestUtils.sha256Hex(msg);
    }
}
