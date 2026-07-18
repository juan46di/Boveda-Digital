/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import javax.crypto.CipherOutputStream;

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
    
    public String encriptar(String msg, byte[] key) {
        if (msg == null || msg.isEmpty()) return "";

        // Convertimos el texto a un flujo de entrada de bytes (UTF-8)
        byte[] msgBytes = msg.getBytes(StandardCharsets.UTF_8);

        try {
            Cipher cipher = Cipher.getInstance(Algorithm);
            cipher.init(Cipher.ENCRYPT_MODE, obtenerLlave(key));

            // Usamos un stream en memoria para ir acumulando el resultado cifrado
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (CipherOutputStream cos = new CipherOutputStream(baos, cipher)) {

                ByteArrayInputStream bais = new ByteArrayInputStream(msgBytes);
                byte[] buffer = new byte[1024]; // Buffer para procesar en ráfagas de 1KB
                int bytesLeidos;

                while ((bytesLeidos = bais.read(buffer)) >= 0) {
                    cos.write(buffer, 0, bytesLeidos);
                }
                cos.flush();
            }

            // El resultado acumulado en el stream se pasa a Base64
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } 
        catch (Exception e) {
            System.err.println("Error al encriptar texto con buffer: " + e.getMessage());
        }
        return null;
    }

    public String desencriptar(String msg, byte[] key) {
        if (msg == null || msg.isEmpty()) return "";

        try {
            // 1. Decodificar Base64 directamente
            byte[] decodedData = Base64.getDecoder().decode(msg);

            // 2. Inicializar el Cipher
            Cipher cipher = Cipher.getInstance(Algorithm);
            cipher.init(Cipher.DECRYPT_MODE, obtenerLlave(key));

            // 3. Desencriptar en un solo paso rápido sin Streams
            byte[] decryptedBytes = cipher.doFinal(decodedData);

            // 4. Reconstruir el String en UTF-8
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } 
        catch (Exception e) {
            System.err.println("Error rápido al desencriptar texto: " + e.getMessage());
        }
        return null;
    }
    
    public String generarHash (String msg) {
        return org.apache.commons.codec.digest.DigestUtils.sha256Hex(msg);
    }
    
    public String cifrarArchivoAES256(String nombre, String rutaOriginal, byte[] llave32Bytes) {
        String marcaDeTiempo = String.valueOf(System.currentTimeMillis());

        // Pasamos al generador de hash el nombre concatenado con el tiempo único (ej. "factura.pdf1718764211000")
        String nombreUnicoParaHash = nombre + marcaDeTiempo;
        String nombreArchivoCifrado = generarHash(nombreUnicoParaHash) + ".dataFile";

        // Generar la ruta destino multiplataforma
        Path ruta = Paths.get(System.getProperty("user.home"), "Archivos", nombreArchivoCifrado);
        String rutaDestino = ruta.toString();

        try {
            Path carpetaPadre = ruta.getParent(); // Esto obtiene "/home/juan/Archivos"
            if (carpetaPadre != null && !Files.exists(carpetaPadre)) {
                Files.createDirectories(carpetaPadre); // Crea la carpeta "Archivos" de forma segura
            }
            // 2. Configurar el cifrado AES nativo de Java
            SecretKeySpec secretKey = new SecretKeySpec(llave32Bytes, "AES");
            Cipher cipher = Cipher.getInstance(Algorithm); 
            cipher.init(Cipher.ENCRYPT_MODE, secretKey);

            // 3. Cifrado por bloques con Buffer de 8KB
            try (InputStream is = new FileInputStream(rutaOriginal);
                 OutputStream os = new CipherOutputStream(new FileOutputStream(rutaDestino), cipher)) {

                byte[] buffer = new byte[8192];
                int bytesLeidos;

                while ((bytesLeidos = is.read(buffer)) >= 0) {
                    os.write(buffer, 0, bytesLeidos);
                }
            }

            System.out.println("Archivo cifrado con AES-256 sin riesgo de colisión de nombres.");

            // Retornas la ruta destino. 
            // TIP: Deberías guardar en tu base de datos SQLite este 'nombreArchivoCifrado' 
            // junto al mensaje para saber exactamente qué archivo ir a buscar cuando el receptor lo pida.
            return rutaDestino;

        } catch (Exception e) {
            System.out.println("Error al cifrar: " + e.getMessage());
        }
        return null;
    }
    
    public String desencriptarArchivoAES(String rutaCifrada, String nombreOriginal, byte[] llave32Bytes) {
        try {
            // 1. Obtener la ruta del directorio temporal del sistema operativo
            String rutaTemporalSistema = System.getProperty("java.io.tmpdir");

            // Separamos el nombre y la extensión para evitar conflictos con createTempFile
            String prefijo = "Descifrado_";
            String sufijo = "";

            int puntoIndex = nombreOriginal.lastIndexOf('.');
            if (puntoIndex != -1) {
                prefijo += nombreOriginal.substring(0, puntoIndex);
                sufijo = nombreOriginal.substring(puntoIndex); // Ej: ".pdf" o ".jpg"
            } else {
                prefijo += nombreOriginal;
            }

            // Si el prefijo es muy corto, Java exige mínimo 3 caracteres
            if (prefijo.length() < 3) {
                prefijo += "___";
            }

            // Crea un archivo temporal seguro en el directorio temporal del sistema
            // Ej. en Windows: C:\Users\Usuario\AppData\Local\Temp\Descifrado_factura12345678.pdf
            Path rutaTemp = Files.createTempFile(Paths.get(rutaTemporalSistema), prefijo, sufijo);
            String rutaDestino = rutaTemp.toString();

            // 2. Configurar el descifrado AES nativo de Java
            SecretKeySpec secretKey = new SecretKeySpec(llave32Bytes, "AES");
            Cipher cipher = Cipher.getInstance(Algorithm); 
            cipher.init(Cipher.DECRYPT_MODE, secretKey);

            // 3. Descifrado por bloques con Buffer de 8KB
            try (InputStream is = new FileInputStream(rutaCifrada);
                 OutputStream os = new CipherOutputStream(new FileOutputStream(rutaDestino), cipher)) {

                byte[] buffer = new byte[8192];
                int bytesLeidos;

                while ((bytesLeidos = is.read(buffer)) >= 0) {
                    os.write(buffer, 0, bytesLeidos);
                }
            }

            System.out.println("Archivo descifrado temporalmente en: " + rutaDestino);

            // Retornas la ruta temporal para que puedas abrir el archivo, mostrarlo o procesarlo
            return rutaDestino;

        } catch (Exception e) {
            System.out.println("Error al descifrar en temporales: " + e.getMessage());
        }
        return null;
    }
    
    public String desencriptarArchivoAES(String rutaCifrada, String nombreOriginal, byte[] llave32Bytes, String rutaDestino) {
        try {
            // 1. Obtener la ruta del directorio temporal del sistema operativo
            String rutaTemporalSistema = System.getProperty("java.io.tmpdir");

            // Separamos el nombre y la extensión para evitar conflictos con createTempFile
            String prefijo = "Descifrado_";
            String sufijo = "";

            int puntoIndex = nombreOriginal.lastIndexOf('.');
            if (puntoIndex != -1) {
                prefijo += nombreOriginal.substring(0, puntoIndex);
                sufijo = nombreOriginal.substring(puntoIndex); // Ej: ".pdf" o ".jpg"
            } else {
                prefijo += nombreOriginal;
            }

            // Si el prefijo es muy corto, Java exige mínimo 3 caracteres
            if (prefijo.length() < 3) {
                prefijo += "___";
            }

            // Crea un archivo temporal seguro en el directorio temporal del sistema
            // Ej. en Windows: C:\Users\Usuario\AppData\Local\Temp\Descifrado_factura12345678.pdf
            Path rutaTemp = Files.createTempFile(Paths.get(rutaTemporalSistema), prefijo, sufijo);

            // 2. Configurar el descifrado AES nativo de Java
            SecretKeySpec secretKey = new SecretKeySpec(llave32Bytes, "AES");
            Cipher cipher = Cipher.getInstance(Algorithm); 
            cipher.init(Cipher.DECRYPT_MODE, secretKey);

            // 3. Descifrado por bloques con Buffer de 8KB
            try (InputStream is = new FileInputStream(rutaCifrada);
                 OutputStream os = new CipherOutputStream(new FileOutputStream(rutaDestino), cipher)) {

                byte[] buffer = new byte[8192];
                int bytesLeidos;

                while ((bytesLeidos = is.read(buffer)) >= 0) {
                    os.write(buffer, 0, bytesLeidos);
                }
            }

            System.out.println("Archivo descifrado en: " + rutaDestino);

            // Retornas la ruta temporal para que puedas abrir el archivo, mostrarlo o procesarlo
            return rutaDestino;

        } catch (Exception e) {
            System.out.println("Error al descifrar en temporales: " + e.getMessage());
        }
        return null;
    }
    
    /**
    * Valida una contraseña requisito por requisito y devuelve el error específico.
    * * @param password La contraseña en texto plano
    * @return Un String con el mensaje de error detallado, o null si la contraseña es válida.
    */
   public String validarPassword (String password) {
       if (password == null || password.isEmpty()) {
           return "La contraseña no puede estar vacía.";
       }

       // 1. Validar Longitud (Mínimo 8, Máximo 24)
       if (password.length() < 8 || password.length() > 24) {
           return "La contraseña debe tener entre 8 y 24 caracteres.";
       }

       // 2. Validar que no contenga espacios en blanco
       if (password.contains(" ")) {
           return "La contraseña no puede contener espacios en blanco.";
       }

       // 3. Validar al menos una letra Mayúscula
       if (!password.matches(".*[A-Z].*")) {
           return "La contraseña debe contener al menos una letra mayúscula.";
       }

       // 4. Validar al menos una letra Minúscula
       if (!password.matches(".*[a-z].*")) {
           return "La contraseña debe contener al menos una letra minúscula.";
       }

       // 5. Validar al menos un Número
       if (!password.matches(".*\\d.*")) {
           return "La contraseña debe contener al menos un número.";
       }

       // 6. Validar al menos un Carácter Especial (@$!%*?&.)
       if (!password.matches(".*[@$!%*?&.].*")) {
           return "La contraseña debe incluir al menos un carácter especial (@, $, !, %, *, ?, &, .).";
       }

       // Si pasó todas las validaciones sin retornar, está perfecta
       return null;
   }
}
