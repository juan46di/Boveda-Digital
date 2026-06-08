/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Exception.java to edit this template
 */
package Modelo;

/**
 *
 * @author carl
 */
public class ErrorLogin extends Exception {

    /**
     * Creates a new instance of <code>ErrorLogin</code> without detail message.
     */
    public ErrorLogin() {
    }

    /**
     * Constructs an instance of <code>ErrorLogin</code> with the specified
     * detail message.
     *
     * @param msg the detail message.
     */
    public ErrorLogin(String msg) {
        super(msg);
    }
}
