/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Modelo;

import java.util.ArrayList;
import java.util.List;
import javax.crypto.SecretKey;

/**
 *
 * @author carl
 */
public class RedDeTransmision {
    private ArrayList<Oficio> oficios = new ArrayList<> ();
    
    public void enrutar (Oficio oficio) {
        oficios.add (oficio);
    }
    
    public ArrayList <Oficio> recibir (String userid, int depid) {
        ArrayList <Oficio> temp = new ArrayList<> ();
        for (Oficio of : oficios) {
            if (of.getIdReceptor() == depid && of.getIdRemitente() != userid && (of.getUsuariosReceptores() == null || of.getUsuariosReceptores().contains (userid))) temp.add (of);
        }
        return temp;
    }
}
