package Controlador;

import Modelo.ModeloPdfSwing;
import Vista.VisorPdfSwing;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import java.util.List;

public class ControladorPdfSwing {
    private final ModeloPdfSwing modelo;
    private final VisorPdfSwing vista;

    public ControladorPdfSwing(ModeloPdfSwing modelo, VisorPdfSwing vista) {
        this.modelo = modelo;
        this.vista = vista;
        
        inicializarEventos();
        
        // Disparar ajuste automático al instanciar
        SwingUtilities.invokeLater(this::ajustarAlAnchoVentana);
    }

    private void inicializarEventos() {
        vista.alPulsarZoomIn(() -> {
            if (modelo.modificarZoom(0.2f)) {
                ejecutarRenderizadoAsincrono();
            }
        });

        vista.alPulsarZoomOut(() -> {
            if (modelo.modificarZoom(-0.2f)) {
                ejecutarRenderizadoAsincrono();
            }
        });

        vista.alPulsarAjustarAncho(this::ajustarAlAnchoVentana);
    }

    private void ajustarAlAnchoVentana() {
        try {
            // CORREGIDO: Ahora coincide exactamente con obtenerAnchoPrimeraPagina() del modelo
            float anchoPdfOriginal = modelo.obtenerAnchoPrimeraPagina();
            if (anchoPdfOriginal > 0) {
                int anchoDisponible = vista.getAnchoViewport();
                float nuevoZoom = (float) anchoDisponible / anchoPdfOriginal;
                modelo.setFactorZoom(nuevoZoom);
                ejecutarRenderizadoAsincrono();
            }
        } catch (Exception e) {
            vista.mostrarError(e.getMessage());
            e.printStackTrace();
        }
    }

    private void ejecutarRenderizadoAsincrono() {
        Thread hiloCarga = new Thread(() -> {
            try {
                List<ImageIcon> paginasListas = modelo.renderizarPaginas();
                SwingUtilities.invokeLater(() -> vista.actualizarPaginas(paginasListas));
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> vista.mostrarError(e.getMessage()));
                e.printStackTrace();
            }
        });
        hiloCarga.start();
    }
}