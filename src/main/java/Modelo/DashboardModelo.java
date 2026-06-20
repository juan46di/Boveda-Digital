/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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
    private List <Oficio> listaOficiosRecibidos;
    private List <Oficio> listaOficiosEnviados;
    private List<java.io.File> archivosSeleccionados;

    public DashboardModelo(Usuario usuarioActual, ModuloSeguridad secure, ModuloAutenticacion module, RedDeTransmision red) {
        this.usuarioActual = usuarioActual;
        this.secure = secure;
        this.module = module;
        this.red = red;
        ofBase = new BaseDatosOficio ();
        depBase = new BaseDatosDependencia ();
        usBase = new BaseDatosUsuario();
        listaOficiosRecibidos = new ArrayList<> ();
        listaOficiosEnviados = new ArrayList<> ();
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

    public List<Oficio> getListaOficiosRecibidos() {
        return listaOficiosRecibidos;
    }

    public List<Oficio> getListaOficiosEnviados() {
        return listaOficiosEnviados;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }
    
    public void leerOficiosRecibidos () {
        List <List<Object>> temp = ofBase.consultarBandejaEntrada (usuarioActual.getUserid (), usuarioActual.getDependenciaId());
        listaOficiosRecibidos = new ArrayList<>();
        for (List <Object> aux : temp) {
            Oficio oficioTemp = new Oficio ();
            ArrayList <Documento> docsTemp = new ArrayList<>();
            oficioTemp.setId ((int) aux.get (0));
            oficioTemp.setUserIdRemitente((String) aux.get (1));
            String asunto = secure.desencriptar ((String) aux.get(2), depBase.buscarLlave(usuarioActual.getDependenciaId()));
            oficioTemp.setAsunto(asunto);
            String cuerpo = secure.desencriptar ((String) aux.get(3), depBase.buscarLlave(usuarioActual.getDependenciaId()));
            oficioTemp.setCuerpo (cuerpo);
            oficioTemp.setFechaEnvio(LocalDateTime.parse ((String) aux.get (4), DateTimeFormatter.ofPattern ("yyyy-MM-dd HH:mm:ss")));
            if (aux.get (5) != null) oficioTemp.setFechaLectura (LocalDateTime.parse ((String) aux.get (5), DateTimeFormatter.ofPattern ("yyyy-MM-dd HH:mm:ss")));
            for (List <String> adjunto : (List<List<String>>) aux.get (6)) {
                Documento doc = new Documento (secure.desencriptar (adjunto.get (0), depBase.buscarLlave(usuarioActual.getDependenciaId())), adjunto.get (1));
                docsTemp.add (doc);
            }
            oficioTemp.setAdjuntos (docsTemp);
            
            listaOficiosRecibidos.add (oficioTemp);
        }
    }
    
    public void leerOficiosEnviados () {
        List <List<Object>> temp = ofBase.consultarOficiosEnviados (usuarioActual.getUserid ());
        listaOficiosEnviados = new ArrayList<>();
        for (List <Object> aux : temp) {
            Oficio oficioTemp = new Oficio ();
            ArrayList <Documento> docsTemp = new ArrayList<>();
            oficioTemp.setId ((int) aux.get (0));
            String asunto = secure.desencriptar ((String) aux.get(2), depBase.buscarLlave((int) aux.get (1)));
            oficioTemp.setAsunto(asunto);
            String cuerpo = secure.desencriptar ((String) aux.get(3), depBase.buscarLlave((int) aux.get (1)));
            oficioTemp.setCuerpo (cuerpo);
            oficioTemp.setFechaEnvio(LocalDateTime.parse ((String) aux.get (4), DateTimeFormatter.ofPattern ("yyyy-MM-dd HH:mm:ss")));
            oficioTemp.setDestinatarios ((List<List<String>>) aux.get (5));
            for (List <String> adjunto : (List<List<String>>) aux.get (6)) {
                Documento doc = new Documento (secure.desencriptar (adjunto.get (0), depBase.buscarLlave(usuarioActual.getDependenciaId())), adjunto.get (1));
                docsTemp.add (doc);
            }
            oficioTemp.setAdjuntos (docsTemp);
            
            listaOficiosEnviados.add (oficioTemp);
        }
    }

    public void registrarLectura(Oficio oficio) {
        ofBase.registrarLecturaOficio (oficio.getId (), usuarioActual.getUserid ());
    }
    
    public List <String> getDependencias () {
        return depBase.getDependencias ();
    }
    
    public List<String> getUsuariosDependencia (int idDependencia) {
        return usBase.buscarUsuariosDependencia(idDependencia);
    }
}
