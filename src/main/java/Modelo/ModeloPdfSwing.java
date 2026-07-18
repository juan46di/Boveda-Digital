package Modelo;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.Loader;
import javax.swing.ImageIcon;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ModeloPdfSwing {
    private final String rutaArchivoPDF;
    private float factorZoom = 1.0f;
    private final float ESCALA_MINIMA = 0.5f;
    private final float ESCALA_MAXIMA = 3.0f;

    public ModeloPdfSwing(String rutaArchivoPDF) {
        this.rutaArchivoPDF = rutaArchivoPDF;
    }

    public List<ImageIcon> renderizarPaginas() throws Exception {
        List<ImageIcon> paginas = new ArrayList<>();
        File archivo = new File(rutaArchivoPDF);
        
        try (PDDocument documento = Loader.loadPDF(archivo)) {
            PDFRenderer renderer = new PDFRenderer(documento);
            int totalPaginas = documento.getNumberOfPages();

            for (int i = 0; i < totalPaginas; i++) {
                BufferedImage paginaImagen = renderer.renderImage(i, factorZoom);
                paginas.add(new ImageIcon(paginaImagen));
            }
        }
        return paginas;
    }

    public float obtenerAnchoPrimeraPagina() throws Exception {
        File archivo = new File(rutaArchivoPDF);
        try (PDDocument documento = Loader.loadPDF(archivo)) {
            if (documento.getNumberOfPages() > 0) {
                return documento.getPage(0).getMediaBox().getWidth();
            }
        }
        return 0;
    }

    public boolean modificarZoom(float cambio) {
        float nuevoZoom = factorZoom + cambio;
        if (nuevoZoom >= ESCALA_MINIMA && nuevoZoom <= ESCALA_MAXIMA) {
            this.factorZoom = nuevoZoom;
            return true;
        }
        return false;
    }

    public void setFactorZoom(float factorZoom) {
        if (factorZoom >= ESCALA_MINIMA && factorZoom <= ESCALA_MAXIMA) {
            this.factorZoom = factorZoom;
        }
    }

    public float getFactorZoom() { return factorZoom; }
    public String getRutaArchivoPDF() { return rutaArchivoPDF; }
}