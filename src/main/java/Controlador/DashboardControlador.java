/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controlador;

import Modelo.Administrador;
import Vista.VisorPDFSwing;
import Modelo.DashboardModelo;
import Modelo.Documento;
import Modelo.FirmaDigital;
import Modelo.LoginModelo;
import Modelo.Oficio;
import Modelo.Usuario;
import Modelo.UsuarioFirmante;
import Vista.DashboardVista;
import Vista.LoginVista;
import Vista.TwoFAVista;
import java.awt.Cursor;
import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 *
 * @author juan
 */
public class DashboardControlador {
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private DashboardVista vista;
    private DashboardModelo modelo;
    
    /**
     * Contrusctor del controlador, inicializa todas las acciones
     * @param vista
     * @param modelo 
     */
    public DashboardControlador (DashboardVista vista, DashboardModelo modelo) {
        this.vista = vista;
        this.modelo = modelo;
        vista.setVisible (true);
        
        //Todas las acciones que ocurren en el programa
        
        vista.setAccionCerrarSesion(() -> {
            modelo.registrarLog("Usuario " + modelo.getUsuarioActual().getUserId() + " cerró sesión");
            LoginVista viewLogin = new LoginVista ();
            LoginModelo modeloLogin = new LoginModelo (modelo.getSecure(), modelo.getModule(), modelo.getRed());
            vista.dispose ();
            new LoginControlador(viewLogin, modeloLogin);
        });
        
        vista.setAccionRecibidos(() -> {
            actualizarBandejaEntrada ();
            System.out.println ("Oficios Recibidos cargados, mostrando panel");
            vista.mostrarPanel ("RECIBIDOS");
        });
        
        vista.getPanelRecibidos().setAccionActualizar(() -> {
            actualizarBandejaEntrada ();
            System.out.println ("Oficios Recibidos cargados, mostrando panel");
            vista.mostrarPanel ("RECIBIDOS");
        });
        
        vista.setAccionEnviados(() -> {
            actualizarBandejaSalida();
            System.out.println ("Oficios Enviados cargados, mostrando panel");
            vista.mostrarPanel ("ENVIADOS");
        });
        
        vista.getPanelRecibidos().setAccionElegirTabla(()-> {
            abrirDetalleOficioRecibido (Integer.parseInt(vista.getPanelRecibidos().getSeleccionadoTabla()));
            modelo.registrarLog("Usuario " + modelo.getUsuarioActual().getUserId() + " revisó el oficio con id: " + vista.getPanelRecibidos().getSeleccionadoTabla ());
            actualizarBandejaEntrada ();
        });
        
        vista.getPanelEnviados().setAccionElegirTabla(() -> {
            abrirDetalleOficioEnviado (Integer.parseInt(vista.getPanelEnviados().getSeleccionadoTabla()));
            modelo.registrarLog("Usuario " + modelo.getUsuarioActual().getUserId() + " revisó el oficio con id: " + vista.getPanelEnviados().getSeleccionadoTabla ());
            actualizarBandejaSalida ();
        });
        
        Runnable accionNuevoOficio = () -> {
            modelo.reiniciarArchivos ();
            vista.reiniciarNuevoOficio ();
            vista.mostrarPanel("NUEVO_OFICIO");
        };
        
        vista.getPanelEnviados().setAccionNuevoOficio (accionNuevoOficio);
        vista.getPanelRecibidos().setAccionNuevoOficio (accionNuevoOficio);
        
        vista.getPanelNuevoOficio().setAccionDependencia(() -> vista.getPanelNuevoOficio().setUsuarios(modelo.getUsuariosDependencia (vista.getPanelNuevoOficio().getIdDependencia())));
        
        vista.getPanelNuevoOficio().setAccionVolver (() -> vista.mostrarPanel ("RECIBIDOS"));
        
        vista.getPanelNuevoOficio().setAccionAdjuntar (() -> {
            List<java.io.File> archivosSeleccionados = modelo.getArchivosSeleccionados();
            long MAX_TAMANO_TOTAL = 15L * 1024 * 1024; // 15 MB
            int MAX_ARCHIVOS = 2;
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
                List<Runnable> acciones = new ArrayList<>();

                for (int i = 0; i < archivosSeleccionados.size (); i ++) {
                    java.io.File f = archivosSeleccionados.get (i);
                    a.add (i, f.getName() + "\t - \t" + f.length ());
                    acciones.add (() -> archivosSeleccionados.remove(f));
                }
                
                //Actualizar vista
                vista.getPanelNuevoOficio().actualizarListaVisual(a, archivosSeleccionados.stream().mapToLong(java.io.File::length).sum(), acciones);
            }
        });
        
        vista.getPanelNuevoOficio().setAccionEnviar(() -> {
            Oficio oficio = new Oficio ();
            oficio.setUserIdRemitente (modelo.getUsuarioActual().getUserId());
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
            modelo.registrarLog("Usuario " + modelo.getUsuarioActual().getUserId() + " envía oficio con asunto: " + oficio.getAsunto() + ", cuerpo: " + oficio.getCuerpo() + "\n y " + oficio.getAdjuntos().size() + "archivos adjuntos");
            actualizarBandejaEntrada ();
            vista.mostrarPanel ("RECIBIDOS");
        });
        
        //Inicialización de componentes
        
        actualizarBandejaEntrada();
        actualizarBandejaSalida();
        
        for (String deps : modelo.getDependencias())
            vista.getPanelNuevoOficio().agregarDependencias(deps);
        
        if (modelo.getUsuarioActual() instanceof Administrador) {
            actualizarUsuarios();
            actualizarLogs ();
            vista.setGestionUsuariosState (true);
            vista.setRevisionDeLogsState (true);
            
            vista.addPanelGestionUsuarios ();
            vista.addPanelRevisionDeLogs ();
            
            for (String deps : modelo.getDependencias())
                vista.getPanelAgregarUsuario().agregarDependencia (deps);
            
            vista.getPanelGestionUsuarios().setAccionElegirTabla(() -> {
                if (modelo.getUsuarioActual().getUserId().equals (vista.getPanelGestionUsuarios().getSeleccionadoTabla())) {
                    vista.mostrarError ("Error", "No puedes eliminarte a ti mismo.");
                    return;
                }
                TwoFAVista vista2FA = new TwoFAVista ();
                vista2FA.setTextoVolver ("Volver a gestión de usuarios.");
                vista2FA.setAccionVolver (() -> vista2FA.dispose ());
                
                vista2FA.setAccionVerificar(() -> {
                    if (modelo.getModule().verificar2FA(modelo.getUsBase().buscarSecret(modelo.getUsuarioActual().getUserId()), vista2FA.getCodigo())) {
                        vista2FA.dispose ();
                        modelo.registrarLog("Usuario " + modelo.getUsuarioActual().getUserId() + " eliminó al usuario con id: " + vista.getPanelGestionUsuarios().getSeleccionadoTabla ());
                        modelo.getModule ().eliminarUsuario (vista.getPanelGestionUsuarios().getSeleccionadoTabla());
                        vista.getPanelGestionUsuarios().eliminarFilaSeleccionada();
                        vista.mostrarExito("Estado eliminación", "¡Usuario eliminado exitosamente!");
                    }
                    else vista2FA.mostrarError ("Código 2FA inválido.");
                });
                vista2FA.setVisible (true);
            });
            
            vista.getPanelAgregarUsuario().setAccionGuardar(() -> {
                String userId = vista.getPanelAgregarUsuario().getUserId(),
                                nombre = vista.getPanelAgregarUsuario().getNombre(),
                                password = vista.getPanelAgregarUsuario().getPassword();
                int idDependencia = Integer.valueOf (vista.getPanelAgregarUsuario().getIndexDependencia());

                if (nombre.isEmpty ()) {
                    vista.mostrarError ("Error en campos", "El nombre no puede estar vacío");
                    return;
                }

                if (nombre.length () <= 2) {
                    vista.mostrarError ("Error en campos", "El nombre no puede tener menos de 2 caracteres");
                    return;
                }

                if (userId.isEmpty ()) {
                    vista.mostrarError ("Error en campos", "El id de usuario no puede estar vacío");
                    return;
                }
                
                if (modelo.getUsBase().buscarUsuario(userId) != null) {
                    vista.mostrarError ("Error en campos", "El id de usuario que ingresó ya existe, ingrese otro.");
                    return;
                }

                if (modelo.getSecure().validarPassword (password) != null) {
                    vista.mostrarError ("Error en campos", modelo.getSecure().validarPassword(password));
                    return;
                }
                vista.mostrarWarn ("Información", "Para completar el registro de usuario ingrese su código 2FA");
                TwoFAVista vista2FA = new TwoFAVista ();
                vista2FA.setTextoVolver ("Volver a gestión de usuarios.");
                vista2FA.setAccionVolver (() -> vista2FA.dispose ());
                
                vista2FA.setAccionVerificar(() -> {
                    if (modelo.getModule().verificar2FA(modelo.getUsBase().buscarSecret(modelo.getUsuarioActual().getUserId()), vista2FA.getCodigo())) {

                        vista.getPanelAgregarUsuario().setImagenQR(modelo.getModule().registrarUsuario (userId, nombre, idDependencia, password, vista.getPanelAgregarUsuario().getTipoUsuario()));
                        vista.getPanelAgregarUsuario().setEdicion (false);
                        
                        vista2FA.dispose ();
                        modelo.registrarLog("Usuario " + modelo.getUsuarioActual().getUserId() + " agregó al usuario con id: " + vista.getPanelAgregarUsuario().getUserId());
                        vista.mostrarExito("Estado registro", "¡Usuario agregado exitosamente!");
                        vista.mostrarWarn("Cuidado", "Antes de cambiar de panel recuerde scanear el qr del código 2FA. ¡Si no lo hace perderá el acceso a la cuenta!");
                    }
                    else vista2FA.mostrarError ("Código 2FA inválido.");
                });
                vista2FA.setVisible (true);
            });
            
            vista.getPanelGestionUsuarios().setAccionAgregar(() -> {
                vista.getPanelAgregarUsuario().setEdicion (true);
                vista.getPanelAgregarUsuario().clear ();
                vista.mostrarPanel("AGREGAR_USUARIO");
            });
            
            vista.getPanelAgregarUsuario().setAccionVolver(()-> {
                actualizarUsuarios();
                vista.mostrarPanel("USUARIOS");
            });
            
            vista.setAccionGestionUsuarios(() -> {
                actualizarUsuarios();
                vista.mostrarPanel("USUARIOS");
            });
            
            vista.setAccionRevisionDeLogs(() -> {
                actualizarLogs ();
                vista.mostrarPanel("LOGS");
            });
            
            vista.getPanelRevisionDeLogs().setAccionElegirTabla (() -> {
                abrirDetalleLog ();
                modelo.registrarLog("Usuario " + modelo.getUsuarioActual().getUserId() + " revisó el log con id: " + vista.getPanelRevisionDeLogs().getSeleccionadoTabla ());
                actualizarLogs();
            });
        }
        else {
            vista.setGestionUsuariosState (false);
            vista.setRevisionDeLogsState (false);
        }
    }
    /**
     * Revisa en la base de datos si hay logs nuevos o no (comparando la cantidad que hay actualmente)
     */
    public void actualizarLogs() {
        vista.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        vista.setBtnLogs(false);

        // SwingWorker<Resultado, DatosIntermedios>
        SwingWorker<String[][], Void> worker = new SwingWorker<>() {
            @Override
            protected String[][] doInBackground() throws Exception {
                modelo.leerLogs();
                List<List<String>> temp = modelo.getLogs();

                String[][] datosTabla = new String[temp.size()][3];
                for (int i = 0; i < temp.size(); i++) {
                    datosTabla[i][0] = temp.get (i).get (0);
                    datosTabla[i][1] = temp.get (i).get (1);
                    datosTabla[i][2] = temp.get (i).get (2);
                }
                return datosTabla;
            }

            @Override
            protected void done() {
                try {
                    String[][] datosTabla = get();
                    
                    if (datosTabla.length != modelo.getTotalLogs ()) {
                        int diff = datosTabla.length - modelo.getTotalLogs ();
                        modelo.setTotalLogs(datosTabla.length);
                        for (int i = modelo.getTotalLogs () - diff; i < modelo.getTotalLogs (); i++) {
                            vista.getPanelRevisionDeLogs().agregarFilaTabla(datosTabla [i]);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error al procesar recibidos en segundo plano: " + e.getMessage());
                } finally {
                    vista.setCursor(Cursor.getDefaultCursor());
                    vista.getPanelRevisionDeLogs().actualizarPaginacion(modelo.getTotalLogs());
                    vista.setBtnLogs(true);
                }
            }
        };
        worker.execute();
    }
    /**
     * Revisa en la base de datos si hay usuarios nuevos o no (comparando la cantidad que hay actualmente)
     */
    public void actualizarUsuarios () {
        vista.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        vista.setBtnUsuarios(false);

        // SwingWorker<Resultado, DatosIntermedios>
        SwingWorker<String[][], Void> worker = new SwingWorker<>() {
            @Override
            protected String[][] doInBackground() throws Exception {
                modelo.leerUsuarios();
                List<Usuario> usuarios = modelo.getUsuarios();

                String[][] datosTabla = new String[usuarios.size()][4];
                for (int i = 0; i < usuarios.size(); i++) {
                    Usuario us = usuarios.get(i);
                    datosTabla[i][0] = us.getUserId();
                    datosTabla[i][1] = us.getNombre();
                    datosTabla[i][2] = us.getDependencia ().getDireccion ();
                    String tipo = "Operativo";
                    if (us instanceof Administrador) tipo = "Administrador";
                    else if (us instanceof UsuarioFirmante) tipo = "Firmante";
                    datosTabla[i][3] = tipo;
                }
                return datosTabla;
            }

            @Override
            protected void done() {
                try {
                    String[][] datosTabla = get();
                    
                    if (datosTabla.length != modelo.getTotalUsuarios ()) {
                        int diff = datosTabla.length - modelo.getTotalUsuarios ();
                        modelo.setTotalUsuarios(datosTabla.length);
                        for (int i = modelo.getTotalUsuarios () - diff; i < modelo.getTotalUsuarios (); i++) {
                            vista.getPanelGestionUsuarios().agregarFilaTabla (datosTabla [i]);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error al procesar recibidos en segundo plano: " + e.getMessage());
                } finally {
                    vista.setCursor(Cursor.getDefaultCursor());
                    vista.getPanelGestionUsuarios().actualizarPaginacion(modelo.getTotalUsuarios());
                    vista.setBtnUsuarios(true);
                }
            }
        };
        worker.execute();
    }
    /**
     * Revisa en la base de datos si hay oficios recibidos nuevos o no (comparando la cantidad que hay actualmente)
     */
    public void actualizarBandejaEntrada() {
        // Colocamos un cursor de carga para dar feedback al usuario
        vista.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        vista.setBtnRecibidos(false);
        vista.getPanelRecibidos().setBtnUpdate(false);

        // SwingWorker<Resultado, DatosIntermedios>
        SwingWorker<String[][], Void> worker = new SwingWorker<>() {
            @Override
            protected String[][] doInBackground() throws Exception {
                // 1. Esto corre en un HILO DE FONDO. La base de datos y AES no congelan la app.
                modelo.leerOficiosRecibidos();
                List<Oficio> oficios = modelo.getListaOficiosRecibidos();

                String[][] datosTabla = new String[oficios.size()][5];
                for (int i = 0; i < oficios.size(); i++) {
                    Oficio of = oficios.get(i);
                    datosTabla[i][0] = String.valueOf(of.getId());
                    datosTabla[i][1] = of.getUserIdRemitente();
                    datosTabla[i][2] = of.getAsunto();
                    datosTabla[i][3] = of.getFechaEnvio().format(formatoFecha);
                    datosTabla[i][4] = (of.getFechaLectura() != null) ? "Leído" : "Pendiente";
                }
                return datosTabla;
            }

            @Override
            protected void done() {
                // 2. Esto corre de vuelta en el EDT (Hilo seguro de la UI)
                try {
                    String[][] datosTabla = get();
                    List<Oficio> oficios = modelo.getListaOficiosRecibidos();

                    int leidos = 0;
                    int pendientes = 0;
                    for (String[] fila : datosTabla) {
                        if (fila[4].equals("Leído")) leidos++;
                        else pendientes++;
                    }

                    vista.getPanelRecibidos().setRevisados(leidos);
                    vista.getPanelRecibidos().setPendientes(pendientes);

                    // NOTA: Para aprovechar tu paginación, lo ideal es cargar solo el subconjunto de la página actual.
                    // Por ahora, cargamos los datos de manera limpia y asíncrona:
                    if (oficios.size() != modelo.getTotalRecibidos()) {
                        int diff = oficios.size() - modelo.getTotalRecibidos();
                        modelo.setTotalRecibidos(oficios.size());
                        for (int i = modelo.getTotalRecibidos() - diff; i < modelo.getTotalRecibidos(); i++) {
                            vista.getPanelRecibidos().agregarFilaTabla (datosTabla[i]);
                        }
                        vista.getPanelRecibidos().setTotal (modelo.getTotalRecibidos());
                        vista.getPanelRecibidos().actualizarPaginacion(modelo.getTotalRecibidos());
                    }
                } catch (Exception e) {
                    System.err.println("Error al procesar recibidos en segundo plano: " + e.getMessage());
                } finally {
                    vista.setCursor(Cursor.getDefaultCursor());
                    vista.setBtnRecibidos(true);
                    vista.getPanelRecibidos().setBtnUpdate(true);
                }
            }
        };
        worker.execute(); // Inicia el hilo asíncrono
    }
    /**
     * Revisa en la base de datos si hay oficios enviados nuevos o no (comparando la cantidad que hay actualmente)
     */
    public void actualizarBandejaSalida () {
        vista.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)); //Cursor cargando indicando que está buscando nuevos oficios
        vista.setBtnEnviados(false); //Desactiva el botón para no sobresaturar el método (evitar bugs)
        
        SwingWorker<String[][], Void> worker = new SwingWorker<>() {
            @Override
            protected String[][] doInBackground() throws Exception {
                modelo.leerOficiosEnviados();
                List <Oficio> oficios = modelo.getListaOficiosEnviados ();

                String [][] datosTabla = new String [oficios.size()][4];

                for (int i = 0; i < oficios.size(); i++) {
                    Oficio of = oficios.get(i);

                    datosTabla[i][0] = String.valueOf (of.getId());
                    datosTabla[i][1] = modelo.getDependencias().get(of.getIdDependenciaDestino());
                    datosTabla[i][2] = of.getAsunto();
                    datosTabla[i][3] = of.getFechaEnvio().format (formatoFecha);
                }
                return datosTabla;
            }
            
            @Override
            protected void done() {
                try {
                    String[][] datosTabla = get();
                    List<Oficio> oficios = modelo.getListaOficiosEnviados();
                    if (oficios.size() == modelo.getTotalEnviados()) return;
                    int diff = oficios.size () - modelo.getTotalEnviados();
                    modelo.setTotalEnviados(oficios.size ());
                    for (int i = modelo.getTotalEnviados() - diff; i < modelo.getTotalEnviados(); i ++)
                        vista.getPanelEnviados().agregarFilaTabla (datosTabla [i]);
                    vista.getPanelRecibidos().setEnviados(modelo.getTotalEnviados());
                    vista.getPanelEnviados().actualizarPaginacion (modelo.getTotalEnviados());
                }
                catch (Exception e) {
                    System.err.println("Error al procesar recibidos en segundo plano: " + e.getMessage());
                } finally {
                    vista.setCursor(Cursor.getDefaultCursor());
                    vista.setBtnEnviados(true);
                }
            }
        };
        worker.execute();
        //Usamos un worker para evitar congelar el programa principal (Igual en todos los de antes)
    }

    /**
     * Muestra en pantalla una ventana con el detalle de un oficio seleccionado (Desde la vista de quien recibe)
     * @param id El id del oficio que se quiere mostrar
     */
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
        byte[] llave = modelo.getDepBase().buscarLlave (modelo.getUsuarioActual().getDependenciaId());
        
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
                    String resultado = modelo.getSecure().desencriptarArchivoAES(doc.getRutaPdf(), doc.getNombreArchivo (), llave, rutaDestinoCompleta);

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
        
        Runnable verFirmasAccion = () -> {
            List<FirmaDigital> firmas = modelo.getRed().obtenerFirmas (id);
            String [][] datosFirmas = new String[firmas.size()][2];
            
            for (int i = 0; i < firmas.size (); i ++) {
                datosFirmas [i] [0] = firmas.get (i).getUserIdFirmante();
                datosFirmas [i] [1] = firmas.get (i).getFechaFirma().format(formatoFecha);
            }
            vista.mostrarVentanaFirmas(datosFirmas);
        };
        
        System.out.println ("Datos de oficio cargado!");
        if (!(modelo.getUsuarioActual() instanceof UsuarioFirmante))
            vista.mostrarDetalleOficio (String.valueOf (oficio.getId ()), oficio.getUserIdRemitente(), oficio.getAsunto (), fechaRecepcion, fechaEmision, estado, oficio.getCuerpo(),
                modelo.getUsuarioActual().getDependencia().getDireccion(), adjuntos, adjuntosAccionDescargar, adjuntosAccionVer, verFirmasAccion);
        else {
            final int idOficio = oficio.getId ();
            Runnable firmarAccion = () -> {
                if (modelo.existeFirma (idOficio)) {
                    vista.mostrarWarn ("Error", "No puedes firmar un documento que ya firmaste.");
                    return;
                }
                vista.mostrarExito("Atención", "Para poder firmar el documento te debes verificar con tu código 2FA");
                TwoFAVista vista2FA = new TwoFAVista ();
                vista2FA.setTextoVolver ("Volver a información de oficio.");
                vista2FA.setAccionVolver (() -> vista2FA.dispose ());
                vista2FA.setAccionVerificar(() -> {
                    if (modelo.getModule().verificar2FA(modelo.getUsBase().buscarSecret(modelo.getUsuarioActual().getUserId()), vista2FA.getCodigo())) {
                        vista2FA.dispose ();
                        modelo.getRed().agregarFirma (id, modelo.getUsuarioActual().getUserId());
                        vista.mostrarExito("Firma estado", "¡Firma agregada exitosamente!");
                    }
                    else vista2FA.mostrarError ("Código 2FA inválido.");
                });
                vista2FA.setVisible (true);
            };
            vista.mostrarDetalleOficio (String.valueOf (oficio.getId ()), oficio.getUserIdRemitente(), oficio.getAsunto (), fechaRecepcion, fechaEmision, estado, oficio.getCuerpo(),
                modelo.getUsuarioActual().getDependencia().getDireccion(), adjuntos, adjuntosAccionDescargar, adjuntosAccionVer, verFirmasAccion, firmarAccion);
        }
        if (fechaEmision.equals ("N/A")) {
            oficio.setFechaLectura(LocalDateTime.now ());
            modelo.registrarLectura (oficio);
            vista.getPanelRecibidos().cambiarEstado (String.valueOf (oficio.getId ()));
        }
    }
    /**
     * Muestra en pantalla una ventana con el detalle de un oficio seleccionado (Desde la vista de quien envió)
     * @param id El id del oficio que se quiere mostrar
     */
    private void abrirDetalleOficioEnviado (int id) {
        Oficio oficio = null;
        for (Oficio of : modelo.getListaOficiosEnviados()) {
            if (of.getId () == id) {
                oficio = of;
                break;
            }
        }
        
        final int idDependencia = oficio.getIdDependenciaDestino();
        
        List <String> adjuntos = new ArrayList<>();
        List <Runnable> adjuntosAccionDescargar = new ArrayList<>();
        List <Runnable> adjuntosAccionVer = new ArrayList<>();
        byte [] llave = modelo.getDepBase().buscarLlave (idDependencia);
        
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
                    String resultado = modelo.getSecure().desencriptarArchivoAES(doc.getRutaPdf(), doc.getNombreArchivo (), llave, rutaDestinoCompleta);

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
                String resultado = modelo.getSecure().desencriptarArchivoAES(doc.getRutaPdf(), doc.getNombreArchivo (), llave);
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
        
        Runnable verFirmasAccion = () -> {
            List<FirmaDigital> firmas = modelo.getRed().obtenerFirmas (id);
            String [][] datosFirmas = new String[firmas.size()][2];
            
            for (int i = 0; i < firmas.size (); i ++) {
                datosFirmas [i] [0] = firmas.get (i).getUserIdFirmante();
                datosFirmas [i] [1] = firmas.get (i).getFechaFirma().format(formatoFecha);
            }
            vista.mostrarVentanaFirmas(datosFirmas);
        };
        
        System.out.println ("Datos de oficio cargado!");
        vista.mostrarDetalleOficioEnviado (String.valueOf (oficio.getId ()), oficio.getAsunto (), oficio.getCuerpo (), modelo.getDependencias().get(oficio.getIdDependenciaDestino()),
                oficio.getDestinatarios(), oficio.getFechaEnvio().format (formatoFecha), adjuntos, adjuntosAccionDescargar, adjuntosAccionVer, verFirmasAccion);
    }

    /**
     * Muestra los detalles del log que está seleccionado
     */
    private void abrirDetalleLog() {
        List<String> log = null;
        
        for (List<String> temp : modelo.getLogs()) if (vista.getPanelRevisionDeLogs().getSeleccionadoTabla().equals (temp.get (0))) {
            log = temp;
            break;
        }
        vista.mostrarDetalleLog(log.get (1), log.get (2));
    }
}
