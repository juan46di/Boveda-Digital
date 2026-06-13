/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author carl
 */
public class FirmaDigital {
    private int id;
    private int oficioId;
    private String userIdFirmante;
    private String hashFirma; // Hash único que valida que el documento no fue alterado
    private LocalDateTime fechaFirma;

    public FirmaDigital(int id, int oficioId, String userIdFirmante, String hashFirma, String fechaFirma) {
        this.oficioId = oficioId;
        this.userIdFirmante = userIdFirmante;
        this.hashFirma = hashFirma;
        this.fechaFirma = LocalDateTime.parse (fechaFirma, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOficioId() {
        return oficioId;
    }

    public void setOficioId(int oficioId) {
        this.oficioId = oficioId;
    }

    public String getUserIdFirmante() {
        return userIdFirmante;
    }

    public void setUserIdFirmante(String userIdFirmante) {
        this.userIdFirmante = userIdFirmante;
    }

    public String getHashFirma() {
        return hashFirma;
    }

    public void setHashFirma(String hashFirma) {
        this.hashFirma = hashFirma;
    }

    public LocalDateTime getFechaFirma() {
        return fechaFirma;
    }

    public void setFechaFirma(LocalDateTime fechaFirma) {
        this.fechaFirma = fechaFirma;
    }

    
}
