/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author juand
 */
public class RedDeTransmision {
    private BaseDatosDependencia depBase;
    private BaseDatosOficio ofBase;
    private ModuloSeguridad secure;

    public RedDeTransmision() {
        depBase = new BaseDatosDependencia ();
        ofBase = new BaseDatosOficio ();
        secure = new ModuloSeguridad ();
    }

    public void enrutarOficio (Oficio of) {
        DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String asuntoEncriptado = secure.encriptar (of.getAsunto(), depBase.buscarLlave(of.getIdDependenciaDestino()));
        String cuerpoEncriptado = secure.encriptar (of.getCuerpo(), depBase.buscarLlave(of.getIdDependenciaDestino()));
        List <String> nombreArchivo = new ArrayList<>();
        List <String> rutaArchivo = new ArrayList<>();
        
        for (Documento doc : of.getAdjuntos()) {
            nombreArchivo.add (doc.getNombreArchivo ());
            rutaArchivo.add (doc.getRutaPdf());
        }
        
        for (int i = 0; i < rutaArchivo.size (); i ++) {
            byte [] llave = depBase.buscarLlave(of.getIdDependenciaDestino());
            rutaArchivo.set (i, secure.cifrarArchivoAES256(nombreArchivo.get (i), rutaArchivo.get (i), llave));
            nombreArchivo.set (i, secure.encriptar (nombreArchivo.get (i), llave));
        }
        List <String> usuarios = new ArrayList<>();
        for (List <String> lista : of.getDestinatarios()) {
            usuarios.add (lista.get (0));
        }
        
        ofBase.transmitirOficio (of.getUserIdRemitente(), of.getIdDependenciaDestino(), asuntoEncriptado, cuerpoEncriptado, of.getFechaEnvio().format (FORMATTER), usuarios, nombreArchivo, rutaArchivo);
    }
/*
    public Map <Integer, String> consultarBandejaEntrada(String userid, int id) {
        List <String> bandejaEncriptada = ofBase.consultarBandejaEntrada(userid, id);
        Map <Integer, String> bandejaFormateada = new HashMap<>();
        for (String msg : bandejaEncriptada) {
            String temp [] = msg.split ("\t - \t");
            int idOficio = Integer.parseInt(temp [0]);
            String asunto = secure.desencriptar (temp [1], depBase.buscarLlave(id));
            bandejaFormateada.put(idOficio, asunto);
        }
        return bandejaFormateada;
    }
*/
    public String buscarCuerpo(int idOficio, int idDependencia) {
        String cuerpoEncriptado = ofBase.buscarCuerpo(idOficio);
        return secure.desencriptar (cuerpoEncriptado, depBase.buscarLlave (idDependencia));
    }

    public void registrarLecturaOficio(int seleccion, String userid) {
        ofBase.registrarLecturaOficio (seleccion, userid);
    }
    
    public boolean isOficioLeido (int idOficio, String userId) {
        if (ofBase.buscarFechaLectura (idOficio, userId) != null) return true;
        return false;
    };

    public void agregarFirma(int idOficio, String userid) {
        String fecha = LocalDateTime.now().format (DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        ofBase.insertarFirma(idOficio, userid, secure.generarHash(idOficio + userid + fecha), fecha);
    }

    public List<FirmaDigital> obtenerFirmas(int idOficio) { //Retorna lista con usuarios firmantes
        List <FirmaDigital> firmas = new ArrayList<>();
        for (List<Object> firma : ofBase.obtenerFirmasPorOficio (idOficio)) {
            if (((String) firma.get (2)).equals (secure.generarHash(idOficio + (String) firma.get (1) + (String) firma.get (3))))
                firmas.add (new FirmaDigital ((int) firma.get (0), idOficio, (String) firma.get (1), (String) firma.get (2), (String) firma.get (3)));
        }
        return firmas;
    }
}