/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

/**
 *
 * @author juan
 */
public class LoginModelo {
    private Usuario usuarioActual;
    private ModuloSeguridad secure;
    private ModuloAutenticacion module;
    private RedDeTransmision red;

    public LoginModelo(ModuloSeguridad secure, ModuloAutenticacion module, RedDeTransmision red) {
        usuarioActual = null;
        this.secure = secure;
        this.module = module;
        this.red = red;
    }
    
    
    
    public boolean comprobarUsuario (String userId, String password) throws ErrorLogin {
        return module.verificar (userId, password);
    }
    
    public Usuario comprobarUsuario (String userId, String password, String code) throws ErrorLogin {
        return module.verificar (userId, password, code);
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public ModuloSeguridad getSecure() {
        return secure;
    }

    public ModuloAutenticacion getModule() {
        return module;
    }

    public RedDeTransmision getRed() {
        return red;
    }

    public void setUsuarioActual(Usuario usuarioActual) {
        this.usuarioActual = usuarioActual;
    }
}
