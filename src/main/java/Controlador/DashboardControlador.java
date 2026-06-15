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
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author juan
 */
public class DashboardControlador {
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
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
        
        vista.setAccionRecibidos(() -> {
            actualizarBandejaEntrada ();
            vista.mostrarPanel ("RECIBIDOS");
        });
        
        vista.setAccionEnviados(() -> vista.mostrarPanel ("ENVIADOS"));
        
        vista.setAccionElegirOficio(() -> {
            abrirDetalleOficio (vista.getOficioSeleccionado());
        });
        
        actualizarBandejaEntrada ();
    }
    
    public void actualizarBandejaEntrada () {
        modelo.leerOficios();
        List <Oficio> oficios = modelo.getListaOficios ();
        
        String [][] datosTabla = new String [oficios.size()][5];
        
        int pendientes = 0;
        int leidos = 0;

        for (int i = 0; i < oficios.size(); i++) {
            Oficio of = oficios.get(i);
            
            datosTabla[i][0] = String.valueOf (of.getId());
            datosTabla[i][1] = of.getUserIdRemitente();
            datosTabla[i][2] = of.getAsunto();
            datosTabla[i][3] = of.getFechaEnvio().format (formatoFecha);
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
        vista.actualizarPaginacion(oficios.size ());
    }

    private void abrirDetalleOficio(int id) {
        Oficio oficio = null;
        for (Oficio of : modelo.getListaOficios()) {
            if (of.getId () == id) {
                oficio = of;
                break;
            }
        }
        
        String fechaRecepcion = oficio.getFechaEnvio().format (formatoFecha);
        String estado = "Pendiente";
        String fechaEmision = "N/A";
        if (oficio.getFechaLectura() != null) {
            estado = "Leído";
            fechaEmision = oficio.getFechaLectura().format (formatoFecha);
        }
        String prioridad = "Baja";
        
        vista.mostrarDetalleOficio (String.valueOf (oficio.getId ()), oficio.getUserIdRemitente(), oficio.getAsunto (), fechaRecepcion, fechaEmision, estado, oficio.getCuerpo(), modelo.getUsuarioActual().getDependencia().getNombre(), new ArrayList<>());
        if (fechaEmision.equals ("N/A")) {
            modelo.registrarLectura (oficio);
        }
    }
}
