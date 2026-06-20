/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Vista.VisorPDFSwing;
import Modelo.DashboardModelo;
import Modelo.Documento;
import Modelo.LoginModelo;
import Modelo.Oficio;
import Vista.DashboardVista;
import Vista.LoginVista;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 *
 * @author juan
 */
public class DashboardControlador {
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private DashboardVista vista;
    private DashboardModelo modelo;
    private int totalItemsRecibidos;
    private int totalItemsEnviados;
    
    public DashboardControlador (DashboardVista vista, DashboardModelo modelo) {
        this.vista = vista;
        this.modelo = modelo;
        totalItemsRecibidos = 0;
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
        
        vista.setAccionEnviados(() -> {
            actualizarBandejaSalida();
            vista.mostrarPanel ("ENVIADOS");
        });
        
        vista.setAccionElegirOficioRecibido(() -> {
            abrirDetalleOficioRecibido (vista.getOficioSeleccionadoRecibido());
            actualizarBandejaEntrada ();
        });
        
        vista.setAccionElegirOficioEnviado(() -> {
            abrirDetalleOficioEnviado (vista.getOficioSeleccionadoEnviado());
            actualizarBandejaSalida ();
        });
        
        vista.setAccionNuevoOficio (() -> {
            modelo.reiniciarArchivos ();
            vista.reiniciarNuevoOficio ();
            vista.mostrarPanel("NUEVO_OFICIO");
        });
        
        vista.getPanelNuevoOficio().setAccionDependencia(() -> vista.getPanelNuevoOficio().setUsuarios(modelo.getUsuariosDependencia (vista.getPanelNuevoOficio().getIdDependencia())));
        
        vista.getPanelNuevoOficio().setAccionVolver (() -> vista.mostrarPanel ("RECIBIDOS"));
        
        vista.getPanelNuevoOficio().setAccionAdjuntar (() -> {
            List<java.io.File> archivosSeleccionados = modelo.getArchivosSeleccionados();
            long MAX_TAMANO_TOTAL = 15L * 1024 * 1024; // 15 MB
            int MAX_ARCHIVOS = 3;
            if (archivosSeleccionados.size() >= MAX_ARCHIVOS) {
                vista.mostrarWarn ("Límite alcanzado", "Máximo " + MAX_ARCHIVOS + " archivos permitidos.");
                return;
            }

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Seleccionar archivo PDF");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos PDF", "pdf"));
            fileChooser.setMultiSelectionEnabled(false);

            int result = fileChooser.showOpenDialog(vista);
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File archivo = fileChooser.getSelectedFile();

                // Validar que sea PDF
                if (!archivo.getName().toLowerCase().endsWith(".pdf")) {
                    JOptionPane.showMessageDialog(vista.getPanelNuevoOficio(),
                        "Solo se permiten archivos PDF.",
                        "Formato no válido", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Validar tamaño total
                long tamanoTotalActual = archivosSeleccionados.stream().mapToLong(java.io.File::length).sum();
                if (tamanoTotalActual + archivo.length() > MAX_TAMANO_TOTAL) {
                    vista.mostrarError("El archivo excede el límite de 15 MB en total.", "Tamaño excedido");
                    return;
                }

                // Validar no duplicado
                if (archivosSeleccionados.stream().anyMatch(f -> f.getAbsolutePath().equals(archivo.getAbsolutePath()))) {
                    vista.mostrarWarn ("Este archivo ya fue agregado.","Archivo duplicado");
                    return;
                }

                // Agregar archivo
                archivosSeleccionados.add(archivo);
                
                List <String> a = new ArrayList<>();

                for (int i = 0; i < archivosSeleccionados.size (); i ++) {
                    java.io.File f = archivosSeleccionados.get (i);
                    a.add (i, f.getName() + "\t - \t" + f.length ());
                }
                
                //Actualizar vista
                vista.getPanelNuevoOficio().actualizarListaVisual(a, archivosSeleccionados.stream().mapToLong(java.io.File::length).sum(), () -> archivosSeleccionados.remove(archivo));
            }
        });
        
        vista.getPanelNuevoOficio().setAccionEnviar(() -> {
            Oficio oficio = new Oficio ();
            oficio.setUserIdRemitente (modelo.getUsuarioActual().getUserid());
            oficio.setAsunto (vista.getPanelNuevoOficio().getAsunto());
            oficio.setCuerpo (vista.getPanelNuevoOficio().getCuerpo());
            oficio.setIdDependenciaDestino(vista.getPanelNuevoOficio().getIdDependencia());
            if (!vista.getPanelNuevoOficio().getTotal()) {
                boolean [] usuariosCheck = vista.getPanelNuevoOficio().getUsuarios();
                List <String> usuarios = modelo.getUsuariosDependencia(oficio.getIdDependenciaDestino());
                for (int i = 0; i < usuariosCheck.length; i ++) {
                    if (usuariosCheck [i]) {
                        oficio.getDestinatarios().add(List.of (usuarios.get(i).substring(usuarios.get(i).indexOf("(") + 1, usuarios.get(i).indexOf(")")).trim(), ""));
                    }
                }
            }
            for (java.io.File f : modelo.getArchivosSeleccionados ()) 
                oficio.getAdjuntos().add (new Documento (f.getName (), f.getAbsolutePath()));
            modelo.getRed().enrutarOficio (oficio);
            vista.mostrarExito("Oficio enviado exitosamente!", "El oficio se ha enviado de manera correcta y cifrada!");
            actualizarBandejaEntrada ();
            vista.mostrarPanel ("RECIBIDOS");
        });
        
        actualizarBandejaEntrada ();
        
        for (String deps : modelo.getDependencias())
            vista.getPanelNuevoOficio().agregarDependencias(deps);
    }
    
    public void actualizarBandejaEntrada () {
        modelo.leerOficiosRecibidos();
        List <Oficio> oficios = modelo.getListaOficiosRecibidos ();
        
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
        vista.setRevisados(leidos);
        vista.setPendientes (pendientes);
        if (oficios.size() == totalItemsRecibidos) return;
        int diff = oficios.size () - totalItemsRecibidos;
        totalItemsRecibidos = oficios.size ();
        for (int i = totalItemsRecibidos - diff; i < totalItemsRecibidos; i ++)
            vista.agregarFilaTablaRecibidos (datosTabla [i]);
        vista.setTotalRecibidos (totalItemsRecibidos);
        vista.actualizarPaginacion(totalItemsRecibidos);
    }
    
    public void actualizarBandejaSalida () {
        modelo.leerOficiosEnviados();
        List <Oficio> oficios = modelo.getListaOficiosEnviados ();
        
        String [][] datosTabla = new String [oficios.size()][4];

        for (int i = 0; i < oficios.size(); i++) {
            Oficio of = oficios.get(i);
            
            datosTabla[i][0] = String.valueOf (of.getId());
            datosTabla[i][1] = modelo.getDependencias().get(of.getIdDependenciaDestino()).substring(0, 25) + "...";
            datosTabla[i][2] = of.getAsunto();
            datosTabla[i][3] = of.getFechaEnvio().format (formatoFecha);
        }
        if (oficios.size() == totalItemsEnviados) return;
        int diff = oficios.size () - totalItemsEnviados;
        totalItemsEnviados = oficios.size ();
        for (int i = totalItemsEnviados - diff; i < totalItemsEnviados; i ++)
            vista.agregarFilaTablaEnviados (datosTabla [i]);
    }

    private void abrirDetalleOficioRecibido(int id) {
        Oficio oficio = null;
        for (Oficio of : modelo.getListaOficiosRecibidos()) {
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
        
        List <String> adjuntos = new ArrayList<>();
        List <Runnable> adjuntosAccionDescargar = new ArrayList<>();
        List <Runnable> adjuntosAccionVer = new ArrayList<>();
        
        for (Documento doc : oficio.getAdjuntos()) {
            adjuntos.add (doc.getNombreArchivo());
            adjuntosAccionDescargar.add (() -> {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Guardar archivo adjunto");

                // Sugerir el nombre original del archivo por defecto
                fileChooser.setSelectedFile(new File(doc.getNombreArchivo()));

                // 2. Mostrar la ventana de "Guardar"
                int seleccion = fileChooser.showSaveDialog(null); // 'null' o el componente padre (tu JFrame)

                if (seleccion == JFileChooser.APPROVE_OPTION) {
                    File archivoDestino = fileChooser.getSelectedFile();
                    String rutaDestinoCompleta = archivoDestino.getAbsolutePath();

                    // Validación: Si el usuario olvidó poner la extensión, se la agregamos automáticamente
                    if (!rutaDestinoCompleta.toLowerCase().endsWith(".pdf")) {
                        rutaDestinoCompleta += ".pdf";
                    }

                    // 3. Ejecutar el descifrado directamente en la ruta que eligió el usuario
                    // Nota: Aquí reutilizamos tu lógica de descifrado, pasándole la ruta destino elegida
                    String resultado = modelo.getSecure().desencriptarArchivoAES(doc.getRutaPdf(), doc.getNombreArchivo (), modelo.getDepBase().buscarLlave (modelo.getUsuarioActual().getDependenciaId()), rutaDestinoCompleta);

                    if (resultado != null) {
                        JOptionPane.showMessageDialog(null, 
                            "¡Archivo descargado y descifrado con éxito!", 
                            "Descarga Completada", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(null, 
                            "Hubo un error al descifrar el archivo.", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            adjuntosAccionVer.add (() -> {
                String resultado = modelo.getSecure().desencriptarArchivoAES(doc.getRutaPdf(), doc.getNombreArchivo (), modelo.getDepBase().buscarLlave (modelo.getUsuarioActual().getDependenciaId()));
                SwingUtilities.invokeLater(() -> {
                    try {
                        // Creamos la instancia del visor que creamos antes
                        VisorPDFSwing visor = new VisorPDFSwing(resultado);

                        // La hacemos visible. Al ser una ventana independiente (JFrame),
                        // el usuario puede arrastrarla, maximizarla o cerrarla libremente.
                        visor.setVisible(true);
                    } catch (Exception e) {
                        System.err.println("Error asíncrono al levantar el visor: " + e.getMessage());
                    }
                });
            });
        }
        
        vista.mostrarDetalleOficio (String.valueOf (oficio.getId ()), oficio.getUserIdRemitente(), oficio.getAsunto (), fechaRecepcion, fechaEmision, estado, oficio.getCuerpo(), modelo.getUsuarioActual().getDependencia().getDireccion(), adjuntos, adjuntosAccionDescargar, adjuntosAccionVer);
        if (fechaEmision.equals ("N/A")) {
            oficio.setFechaLectura(LocalDateTime.now ());
            modelo.registrarLectura (oficio);
            vista.cambiarEstado (String.valueOf (oficio.getId ()));
        }
    }
    
        private void abrirDetalleOficioEnviado (int id) {
        Oficio oficio = null;
        for (Oficio of : modelo.getListaOficiosEnviados()) {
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
        
        List <String> adjuntos = new ArrayList<>();
        List <Runnable> adjuntosAccionDescargar = new ArrayList<>();
        List <Runnable> adjuntosAccionVer = new ArrayList<>();
        
        for (Documento doc : oficio.getAdjuntos()) {
            adjuntos.add (doc.getNombreArchivo());
            adjuntosAccionDescargar.add (() -> {
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Guardar archivo adjunto");

                // Sugerir el nombre original del archivo por defecto
                fileChooser.setSelectedFile(new File(doc.getNombreArchivo()));

                // 2. Mostrar la ventana de "Guardar"
                int seleccion = fileChooser.showSaveDialog(null); // 'null' o el componente padre (tu JFrame)

                if (seleccion == JFileChooser.APPROVE_OPTION) {
                    File archivoDestino = fileChooser.getSelectedFile();
                    String rutaDestinoCompleta = archivoDestino.getAbsolutePath();

                    // Validación: Si el usuario olvidó poner la extensión, se la agregamos automáticamente
                    if (!rutaDestinoCompleta.toLowerCase().endsWith(".pdf")) {
                        rutaDestinoCompleta += ".pdf";
                    }

                    // 3. Ejecutar el descifrado directamente en la ruta que eligió el usuario
                    // Nota: Aquí reutilizamos tu lógica de descifrado, pasándole la ruta destino elegida
                    String resultado = modelo.getSecure().desencriptarArchivoAES(doc.getRutaPdf(), doc.getNombreArchivo (), modelo.getDepBase().buscarLlave (modelo.getUsuarioActual().getDependenciaId()), rutaDestinoCompleta);

                    if (resultado != null) {
                        JOptionPane.showMessageDialog(null, 
                            "¡Archivo descargado y descifrado con éxito!", 
                            "Descarga Completada", 
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(null, 
                            "Hubo un error al descifrar el archivo.", 
                            "Error", 
                            JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
            adjuntosAccionVer.add (() -> {
                String resultado = modelo.getSecure().desencriptarArchivoAES(doc.getRutaPdf(), doc.getNombreArchivo (), modelo.getDepBase().buscarLlave (modelo.getUsuarioActual().getDependenciaId()));
                SwingUtilities.invokeLater(() -> {
                    try {
                        // Creamos la instancia del visor que creamos antes
                        VisorPDFSwing visor = new VisorPDFSwing(resultado);

                        // La hacemos visible. Al ser una ventana independiente (JFrame),
                        // el usuario puede arrastrarla, maximizarla o cerrarla libremente.
                        visor.setVisible(true);
                    } catch (Exception e) {
                        System.err.println("Error asíncrono al levantar el visor: " + e.getMessage());
                    }
                });
            });
        }
        
        vista.mostrarDetalleOficioEnviado (String.valueOf (oficio.getId ()), oficio.getAsunto (), oficio.getCuerpo (), modelo.getDependencias().get(oficio.getIdDependenciaDestino()), oficio.getDestinatarios(), oficio.getFechaEnvio().format (formatoFecha), adjuntos, adjuntosAccionDescargar, adjuntosAccionVer);
    }
}
