/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author juan
 */
public class DashboardModelo {
    
    private Usuario usuarioActual;
    private ModuloSeguridad secure;
    private ModuloAutenticacion module;
    private RedDeTransmision red;
    private BaseDatosOficio ofBase;
    private BaseDatosDependencia depBase;
    private BaseDatosUsuario usBase;
    private BaseDatosLogs logBase;
    private List <Oficio> listaOficiosRecibidos;
    private List <Oficio> listaOficiosEnviados;
    private List<java.io.File> archivosSeleccionados;
    private List<Usuario> usuarios;
    private List<List<String>> logs;
    
    private int totalEnviados = 0;
    private int totalLeidos = 0;
    private int totalUsuarios = 0;
    private int totalLogs = 0;

    public DashboardModelo(Usuario usuarioActual, ModuloSeguridad secure, ModuloAutenticacion module, RedDeTransmision red) {
        this.usuarioActual = usuarioActual;
        this.secure = secure;
        this.module = module;
        this.red = red;
        ofBase = new BaseDatosOficio ();
        depBase = new BaseDatosDependencia ();
        usBase = new BaseDatosUsuario();
        logBase = new BaseDatosLogs ();
        listaOficiosRecibidos = new ArrayList<> ();
        listaOficiosEnviados = new ArrayList<> ();
        usuarios = new ArrayList<>();
    }
    
    public void reiniciarArchivos () {
        archivosSeleccionados = new ArrayList<>();
    }

    public List<File> getArchivosSeleccionados() {
        return archivosSeleccionados;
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

    public BaseDatosDependencia getDepBase() {
        return depBase;
    }

    public BaseDatosOficio getOfBase() {
        return ofBase;
    }

    public BaseDatosUsuario getUsBase() {
        return usBase;
    }

    public List<Oficio> getListaOficiosRecibidos() {
        return listaOficiosRecibidos;
    }

    public List<Oficio> getListaOficiosEnviados() {
        return listaOficiosEnviados;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public List<Usuario> getUsuarios() {
        return usuarios;
    }

    public int getTotalUsuarios() {
        return totalUsuarios;
    }

    public void setTotalUsuarios(int totalUsuarios) {
        this.totalUsuarios = totalUsuarios;
    }

    public List<List<String>> getLogs() {
        return logs;
    }

    public int getTotalEnviados() {
        return totalEnviados;
    }

    public void setTotalEnviados(int totalEnviados) {
        this.totalEnviados = totalEnviados;
    }

    public int getTotalRecibidos() {
        return totalLeidos;
    }

    public void setTotalRecibidos(int totalLeidos) {
        this.totalLeidos = totalLeidos;
    }
    
    public void leerOficiosRecibidos () {
        List <List<Object>> temp = ofBase.consultarBandejaEntrada (usuarioActual.getUserId (), usuarioActual.getDependenciaId());
        listaOficiosRecibidos = new ArrayList<>();
        byte [] llave = depBase.buscarLlave(usuarioActual.getDependenciaId());
        for (List <Object> aux : temp) {
            Oficio oficioTemp = new Oficio ();
            ArrayList <Documento> docsTemp = new ArrayList<>();
            oficioTemp.setId ((int) aux.get (0));
            oficioTemp.setUserIdRemitente((String) aux.get (1));
            String asunto = secure.desencriptar ((String) aux.get(2), llave);
            oficioTemp.setAsunto(asunto);
            String cuerpo = secure.desencriptar ((String) aux.get(3), llave);
            oficioTemp.setCuerpo (cuerpo);
            oficioTemp.setFechaEnvio(LocalDateTime.parse ((String) aux.get (4), DateTimeFormatter.ofPattern ("yyyy-MM-dd HH:mm:ss")));
            if (aux.get (5) != null) oficioTemp.setFechaLectura (LocalDateTime.parse ((String) aux.get (5), DateTimeFormatter.ofPattern ("yyyy-MM-dd HH:mm:ss")));
            for (List <String> adjunto : (List<List<String>>) aux.get (6)) {
                Documento doc = new Documento (secure.desencriptar (adjunto.get (0), llave), adjunto.get (1));
                docsTemp.add (doc);
            }
            oficioTemp.setAdjuntos (docsTemp);
            
            listaOficiosRecibidos.add (oficioTemp);
        }
        System.out.println ("Oficios recibidos leídos con éxito.");
    }
    
    public void leerOficiosEnviados () {
        List <List<Object>> temp = ofBase.consultarOficiosEnviados (usuarioActual.getUserId ());
        listaOficiosEnviados = new ArrayList<>();
        Map<Integer, byte[]> cacheLlaves = new HashMap<>();
        for (List <Object> aux : temp) {
            if (!cacheLlaves.containsKey((int) aux.get(1))) {
                cacheLlaves.put((int) aux.get(1), depBase.buscarLlave((int) aux.get(1)));
            }
            byte[] llave = cacheLlaves.get((int) aux.get(1));
            Oficio oficioTemp = new Oficio ();
            ArrayList <Documento> docsTemp = new ArrayList<>();
            oficioTemp.setId ((int) aux.get (0));
            oficioTemp.setIdDependenciaDestino((int) aux.get(1));
            String asunto = secure.desencriptar ((String) aux.get(2), llave);
            oficioTemp.setAsunto(asunto);
            String cuerpo = secure.desencriptar ((String) aux.get(3), llave);
            oficioTemp.setCuerpo (cuerpo);
            oficioTemp.setFechaEnvio(LocalDateTime.parse ((String) aux.get (4), DateTimeFormatter.ofPattern ("yyyy-MM-dd HH:mm:ss")));
            oficioTemp.setDestinatarios ((List<List<String>>) aux.get (5));
            for (List <String> adjunto : (List<List<String>>) aux.get (6)) {
                Documento doc = new Documento (secure.desencriptar (adjunto.get (0), llave), adjunto.get (1));
                docsTemp.add (doc);
            }
            oficioTemp.setAdjuntos (docsTemp);
            
            listaOficiosEnviados.add (oficioTemp);
        }
        System.out.println ("Oficios enviados leídos con éxito.");
    }
    
    public void leerUsuarios () {
        List<List<Object>> temp = usBase.buscarUsuarios();
        usuarios = new ArrayList<>();
        for (List<Object> lista : temp) {
            Usuario user;
            if (((String) lista.get (3)).equals ("Operativo"))
                user = new UsuarioOperativo ((String) lista.get (1), (String) lista.get (0), module.existeDependencia((int) lista.get (2)), null, null);
            else if (((String) lista.get (3)).equals ("Firmante"))
                user = new UsuarioFirmante ((String) lista.get (1), (String) lista.get (0), module.existeDependencia((int) lista.get (2)), null, null);
            else 
                user = new Administrador ((String) lista.get (1), (String) lista.get (0), module.existeDependencia((int) lista.get (2)), null, null);
            usuarios.add (user);
        }
    }
    
    public void leerLogs () {
        logs = logBase.leerLogs();
    }

    public void registrarLectura(Oficio oficio) {
        ofBase.registrarLecturaOficio (oficio.getId (), usuarioActual.getUserId ());
    }
    
    public List <String> getDependencias () {
        return depBase.getDependencias ();
    }
    
    public List<String> getUsuariosDependencia (int idDependencia) {
        return usBase.buscarUsuariosDependencia(idDependencia);
    }

    public int getTotalLogs() {
        return totalLogs;
    }

    public void setTotalLogs(int totalLogs) {
        this.totalLogs = totalLogs;
    }
    
    public void registrarLog (String desc) {
        new Thread(() -> {logBase.insertarLog(desc);}).start();
    }

    public boolean existeFirma(int id) {
        return ofBase.existeFirma (id, usuarioActual.getUserId());
    }
}
