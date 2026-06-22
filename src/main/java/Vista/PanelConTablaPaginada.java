/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan
 */
public abstract class PanelConTablaPaginada extends JPanel {
    
    protected int totalPaginas = 1;
    protected int itemsPorPagina = 10;
    protected int totalItems = 0;
    protected int paginaActual = 1;
    protected JLabel lblInfoPaginacion;
    protected JPanel panelPaginacion;
    protected JPanel panelFooter;
    protected JTable tabla;
    protected DefaultTableModel model;
    protected CampoTexto txtBuscar;
    protected TableRowSorter<DefaultTableModel> sorter;
    
    public PanelConTablaPaginada () {
        panelFooter = new JPanel(new MigLayout("insets 0", "[fill][fill][fill]", "[fill]"));
        panelFooter.setOpaque(false);

        lblInfoPaginacion = new JLabel("Mostrando 0 entradas");
        lblInfoPaginacion.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));
        lblInfoPaginacion.setForeground(new Color(100, 116, 139));

        panelPaginacion = new JPanel(new MigLayout("insets 0, gap 5", "", "[fill]"));
        panelPaginacion.setOpaque(false);

        JLabel lblFooterInfo = new JLabel("© 2026 Bóveda Digital v1.0");
        lblFooterInfo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 10));
        lblFooterInfo.setForeground(new Color(71, 85, 105));
        lblFooterInfo.setHorizontalAlignment(SwingConstants.RIGHT);
        
        model = crearModel();
        tabla = crearTabla ();
        sorter = new TableRowSorter<>(model);
        tabla.setRowSorter (sorter);
        
        txtBuscar = new CampoTexto ("");
        txtBuscar.setPreferredSize(new Dimension(280, 40));
        
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override public void changedUpdate(DocumentEvent e) { filtrar(); }
        });

        panelFooter.add(lblInfoPaginacion, "align left");
        panelFooter.add(panelPaginacion, "center");
        panelFooter.add(lblFooterInfo, "align right");
    }
    
    public JTable crearTabla () {
        JTable tabla = new JTable(model);
        tabla.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        tabla.setRowHeight(48);
        tabla.setShowGrid(false);
        tabla.setIntercellSpacing(new Dimension(0, 0));
        tabla.setSelectionBackground(new Color(30, 41, 59));
        tabla.setSelectionForeground(new Color(248, 250, 252));
        tabla.setBackground(new Color(15, 23, 42));
        tabla.setForeground(new Color(203, 213, 225));
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 11));
        header.setForeground(new Color(148, 163, 184));
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        header.setPreferredSize(new Dimension(0, 42));
        
        tabla.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 41, 59)));
                lbl.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));

                if (isSelected) {
                    lbl.setBackground(new Color(30, 41, 59));
                } else {
                    lbl.setBackground(row % 2 == 0 ? new Color(15, 23, 42) : new Color(20, 28, 47));
                }

                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                return lbl;
            }
        });
        
        return tabla;
    }

    public void aplicarFiltroPaginado() {
        String texto = txtBuscar.getText().trim();
        List<RowFilter<DefaultTableModel, Object>> filtros = new ArrayList<>();
        
        if (!texto.isEmpty()) {
            String regex = "(?i)" + java.util.regex.Pattern.quote(texto);
            filtros.add(RowFilter.regexFilter(regex));
        }
        
        RowFilter<DefaultTableModel, Object> filtroTextoCombinado = filtros.isEmpty() ? null : RowFilter.andFilter(filtros);
        
        // Evaluamos primero cuántos ítems pasan el filtro de texto global
        sorter.setRowFilter(filtroTextoCombinado);
        this.totalItems = sorter.getViewRowCount();
        this.totalPaginas = Math.max(1, (int) Math.ceil((double) totalItems / itemsPorPagina));
        
        if (paginaActual > totalPaginas) {
            paginaActual = totalPaginas;
        }
        
        // Rangos para la página actual
        final int inicioIndice = (paginaActual - 1) * itemsPorPagina;
        final int finIndice = inicioIndice + itemsPorPagina;
        
        RowFilter<DefaultTableModel, Object> filtroPaginacion = new RowFilter<>() {
            private int coincidenciasEncontradas = 0;

            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                if (filtroTextoCombinado != null && !filtroTextoCombinado.include(entry)) {
                    return false;
                }
                boolean incluirEnPagina = (coincidenciasEncontradas >= inicioIndice && coincidenciasEncontradas < finIndice);
                coincidenciasEncontradas++;
                return incluirEnPagina;
            }
        };
        
        // Aplicamos el filtro definitivo a la JTable visual
        sorter.setRowFilter(filtroPaginacion);
        
        reconstruirPaginacion();
        actualizarInfoPaginacion();
    }
    
    public void filtrar () {
        this.paginaActual = 1; 
        aplicarFiltroPaginado();
    }
    
    public void actualizarInfoPaginacion () {
        int inicio = totalItems == 0 ? 0 : (paginaActual - 1) * itemsPorPagina + 1;
        int fin = Math.min(paginaActual * itemsPorPagina, totalItems);
        lblInfoPaginacion.setText("Mostrando " + inicio + "-" + fin + " de " + totalItems + " entradas");
    }
    
    public void actualizarPaginacion(int totalItems) {
        // En lugar de reconstruir a ciegas, delegamos al filtro paginado central
        this.paginaActual = 1;
        aplicarFiltroPaginado();
    }

    public void setPaginaActual(int pagina) {
        if (pagina >= 1 && pagina <= totalPaginas) {
            this.paginaActual = pagina;
            // CORRECCIÓN: Volver a ejecutar el filtro para que la tabla oculte/muestre las filas de la nueva página
            aplicarFiltroPaginado(); 
        }
    }

    public void reconstruirPaginacion() {
        panelPaginacion.removeAll();
        
        JButton btnAnterior = new PageButton ("Anterior");
        btnAnterior.setEnabled(paginaActual > 1);
        btnAnterior.addActionListener(e -> setPaginaActual(paginaActual - 1));
        panelPaginacion.add(btnAnterior);
        
        List<Integer> paginasAMostrar = calcularPaginasVisibles();
        
        for (int p : paginasAMostrar) {
            if (p == -1) {
                JLabel lblDots = new JLabel("...");
                lblDots.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
                lblDots.setForeground(new Color(100, 116, 139));
                lblDots.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                panelPaginacion.add(lblDots);
            } else {
                JButton btnPagina = new PageButton (String.valueOf(p), p == paginaActual);
                final int numPagina = p;
                btnPagina.addActionListener(e -> setPaginaActual(numPagina));
                panelPaginacion.add(btnPagina);
            }
        }
        
        JButton btnSiguiente = new PageButton ("Siguiente");
        btnSiguiente.setEnabled(paginaActual < totalPaginas);
        btnSiguiente.addActionListener(e -> setPaginaActual(paginaActual + 1));
        panelPaginacion.add(btnSiguiente);
        
        panelPaginacion.revalidate();
        panelPaginacion.repaint();
    }

    public List<Integer> calcularPaginasVisibles () {
        List<Integer> paginas = new ArrayList<>();
        
        if (totalPaginas <= 7) {
            for (int i = 1; i <= totalPaginas; i++) {
                paginas.add(i);
            }
        } else {
            paginas.add(1);
            
            if (paginaActual > 4) {
                paginas.add(-1); // ...
            }
            
            int inicio = Math.max(2, paginaActual - 2);
            int fin = Math.min(totalPaginas - 1, paginaActual + 2);
            
            for (int i = inicio; i <= fin; i++) {
                paginas.add(i);
            }
            
            if (paginaActual < totalPaginas - 3) {
                paginas.add(-1); // ...
            }
            
            paginas.add(totalPaginas);
        }
        
        return paginas;
    }
    
    public void setAccionElegirTabla (Runnable accion) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tabla.getSelectedRow();
                    if (row >= 0) {
                        accion.run ();
                    }
                }
            }
        });
    }

    public void agregarFilaTabla (String[] datos) {
        model.insertRow (0, datos);
    }
    
    public abstract String getSeleccionadoTabla ();
    public abstract DefaultTableModel crearModel ();
}
