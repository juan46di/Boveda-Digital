/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author carl
 */
public class Oficio {
    private int id;
    private String userIdRemitente;
    private int idDependenciaDestino;
    private String asunto;
    private String cuerpo;
    private LocalDateTime FechaEnvio;
    private LocalDateTime fechaLectura;
    private List <Documento> Adjuntos;
    private List<List<String>> destinatarios;
    
    public Oficio() {
        this.FechaEnvio = LocalDateTime.now();
        this.destinatarios = new ArrayList<>();
        this.Adjuntos = new ArrayList<>();
        fechaLectura = null;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUserIdRemitente() {
        return userIdRemitente;
    }

    public void setUserIdRemitente(String userIdRemitente) {
        this.userIdRemitente = userIdRemitente;
    }

    public int getIdDependenciaDestino() {
        return idDependenciaDestino;
    }

    public void setIdDependenciaDestino(int idDependenciaDestino) {
        this.idDependenciaDestino = idDependenciaDestino;
    }

    public String getAsunto() {
        return asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getCuerpo() {
        return cuerpo;
    }

    public void setCuerpo(String cuerpo) {
        this.cuerpo = cuerpo;
    }

    public LocalDateTime getFechaEnvio() {
        return FechaEnvio;
    }

    public void setFechaEnvio(LocalDateTime FechaEnvio) {
        this.FechaEnvio = FechaEnvio;
    }

    public LocalDateTime getFechaLectura() {
        return fechaLectura;
    }

    public void setFechaLectura(LocalDateTime fechaLectura) {
        this.fechaLectura = fechaLectura;
    }

    public List<Documento> getAdjuntos() {
        return Adjuntos;
    }

    public void setAdjuntos(ArrayList<Documento> Adjuntos) {
        this.Adjuntos = Adjuntos;
    }

    public List<List<String>> getDestinatarios() {
        return destinatarios;
    }

    public void setDestinatarios(List<List<String>> destinatarios) {
        this.destinatarios = destinatarios;
    }
}
