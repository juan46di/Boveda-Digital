/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author carl
 */
public class Dependencia {
    private String direccion;
    private int id;

    public Dependencia(String direccion, int id) {
        this.direccion = direccion;
        this.id = id;
    }

    public String getDireccion() {
        return direccion;
    }

    public int getId() {
        return id;
    }
}
