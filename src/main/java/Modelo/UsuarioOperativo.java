/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author carl
 */
public class UsuarioOperativo extends Usuario{
    
    public UsuarioOperativo(String nombre, String userid, Dependencia dependencia, ModuloAutenticacion module, RedDeTransmision red) {
        super(nombre, userid, dependencia, module, red);
    }
}
