/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

public class CampoTextoSoloLetras extends CampoTexto {

    // Constructor con Placeholder y Límite
    public CampoTextoSoloLetras(String placeHolder, int limite) {
        super(placeHolder, limite);
    }
    
    // Constructor solo con Placeholder (usará el límite por defecto de 30)
    public CampoTextoSoloLetras(String placeHolder) {
        super(placeHolder);
    }
    
    // Constructor vacío
    public CampoTextoSoloLetras() {
        super();
    }

    // =========================================================
    // ¡La magia está aquí! Cambiamos la regla de validación.
    // =========================================================
    @Override
    protected boolean esTextoValido(String texto) {
        // Solo permite letras, acentos y espacios. Rechaza números y símbolos.
        return texto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s]+$");
    }
}