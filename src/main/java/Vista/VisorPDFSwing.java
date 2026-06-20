/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.Loader;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;      // <--- ESTA ES LA CORRECTA
import java.util.ArrayList;

/**
 *
 * @author juan
 */
public class VisorPDFSwing extends JFrame {

    private final String rutaArchivoPDF;
    private JPanel panelPaginas;
    private JScrollPane scrollPane;

    public VisorPDFSwing(String rutaArchivoPDF) {
        this.rutaArchivoPDF = rutaArchivoPDF;
        
        setTitle("Visor de PDF Integrado");
        setSize(800, 900);
        // DISPOSE_ON_CLOSE asegura que solo se cierre esta ventana y libere memoria
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); 
        setLocationRelativeTo(null);

        initUI();
        cargarPDFDeFondo(); // <- Aquí ocurre la magia asíncrona
    }

    private void initUI() {
        panelPaginas = new JPanel();
        panelPaginas.setLayout(new BoxLayout(panelPaginas, BoxLayout.Y_AXIS));
        panelPaginas.setBackground(new Color(51, 65, 85));

        scrollPane = new JScrollPane(panelPaginas);
        // Esto arregla el scroll lento en Swing
        scrollPane.getVerticalScrollBar().setUnitIncrement(25); 
        
        // Mientras carga, mostramos un mensaje o barra de carga provisional
        JLabel lblCargando = new JLabel("Cargando documento, por favor espere...", SwingConstants.CENTER);
        lblCargando.setForeground(Color.WHITE);
        lblCargando.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblCargando.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblCargando.setBorder(BorderFactory.createEmptyBorder(50, 0, 0, 0));
        panelPaginas.add(lblCargando);

        add(scrollPane);
    }

    private void cargarPDFDeFondo() {
        // Creamos un hilo secundario puro para no congelar la interfaz gráfica
        Thread hiloCarga = new Thread(() -> {
            List<ImageIcon> paginasRenderizadas = new ArrayList<>();
            
            try {
                File archivo = new File(rutaArchivoPDF);
                // Usamos Loader.loadPDF si estás en PDFBox 3.0 (si estás en 2.0 usa PDDocument.load)
                try (PDDocument documento = Loader.loadPDF(archivo)) {
                    PDFRenderer renderer = new PDFRenderer(documento);
                    int totalPaginas = documento.getNumberOfPages();

                    // Procesamiento pesado: Convertir PDF a imágenes en segundo plano
                    for (int i = 0; i < totalPaginas; i++) {
                        // Escala 1.2f para buena nitidez sin saturar memoria
                        BufferedImage paginaImagen = renderer.renderImage(i, 1.2f);
                        paginasRenderizadas.add(new ImageIcon(paginaImagen));
                    }
                } // El try-with-resources cierra el documento automáticamente aquí

                // Una vez que tenemos las imágenes listas, volvemos al hilo de Swing
                // únicamente para pintar los componentes en pantalla
                SwingUtilities.invokeLater(() -> {
                    panelPaginas.removeAll(); // Quitamos el mensaje de "Cargando..."
                    
                    for (ImageIcon iconoPagina : paginasRenderizadas) {
                        JLabel lblPagina = new JLabel(iconoPagina);
                        lblPagina.setAlignmentX(Component.CENTER_ALIGNMENT);
                        lblPagina.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
                        panelPaginas.add(lblPagina);
                    }
                    
                    // Forzar a Swing a recalcular el tamaño del panel para que el scroll funcione
                    panelPaginas.revalidate();
                    panelPaginas.repaint();
                });

            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    panelPaginas.removeAll();
                    JLabel lblError = new JLabel("Error al cargar el PDF: " + e.getMessage());
                    lblError.setForeground(Color.RED);
                    panelPaginas.add(lblError);
                    panelPaginas.revalidate();
                    panelPaginas.repaint();
                });
                e.printStackTrace();
            }
        });

        // Arrancamos el hilo de fondo
        hiloCarga.start();
    }
}