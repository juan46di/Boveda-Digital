/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.DashboardModelo;
import Modelo.LoginModelo;
import Modelo.Oficio;
import Vista.DashboardVista;
import Vista.LoginVista;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 *
 * @author juan
 */
public class DashboardControlador {
    private DashboardVista vista;
    private DashboardModelo modelo;
    private int totalItems;
    
    public DashboardControlador (DashboardVista vista, DashboardModelo modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.setVisible (true);
        
        vista.setAccionCerrarSesion(() -> {
            LoginVista viewLogin = new LoginVista ();
            LoginModelo modeloLogin = new LoginModelo (modelo.getSecure(), modelo.getModule(), modelo.getRed());
            vista.dispose ();
            new LoginControlador(viewLogin, modeloLogin);
        });
        
        vista.setAccionRecibidos(() -> vista.mostrarPanel ("RECIBIDOS"));
        
        vista.setAccionEnviados(() -> vista.mostrarPanel ("ENVIADOS"));
        
        actualizarBandejaEntrada ();
    }
    
    public void actualizarBandejaEntrada () {
        List <Oficio> oficios = modelo.leerOficios();
        
        String [][] datosTabla = new String [oficios.size()][5];
        
        int pendientes = 0;
        int leidos = 0;

        for (int i = 0; i < oficios.size(); i++) {
            Oficio of = oficios.get(i);
            
            datosTabla[i][0] = String.valueOf (of.getId());
            datosTabla[i][1] = of.getUserIdRemitente();
            datosTabla[i][2] = of.getAsunto();
            datosTabla[i][3] = of.getFechaEnvio().format (DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            if (of.getFechaLectura() != null) {
                datosTabla[i][4] = "Leído";
                leidos ++;
            }
            else {
                datosTabla[i][4] = "Pendiente";
                pendientes ++;
            }
        }
        vista.cargarTabla (datosTabla);
        vista.setTotalRecibidos (oficios.size ());
        vista.setRevisados(leidos);
        vista.setPendientes (pendientes);
    }
}
