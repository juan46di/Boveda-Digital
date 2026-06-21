/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan
 */
public class PanelOficioRecibido extends PanelConTablaPaginada{
    
    private JLabel lblTotal;
    private JLabel lblPendientes;
    private JLabel lblRevisados;
    private JLabel lblEnviados;
    
    private JButton btnNuevoOficio;
    private JButton update;
    
    public PanelOficioRecibido () {
        super ();
        itemsPorPagina = 7;
        setLayout (new MigLayout("fill, insets 24", "[fill]", "[]16[]20[]14[fill]14[]"));
        setOpaque(true);
        setBackground(new Color(15, 23, 42));

        // HEADER
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill] 20 [fill]", "[center]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("Bandeja de Entrada");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24));
        lblTitulo.setForeground(new Color(248, 250, 252));

        JLabel lblSubtitulo = new JLabel("Gestión de comunicaciones oficiales recibidas");
        lblSubtitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblSubtitulo.setForeground(new Color(148, 163, 184));

        // 🔧 Aseguramos que el contenedor del título también se alinee al centro
        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]3[]"));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lblTitulo, "wrap");
        panelTitulo.add(lblSubtitulo);

        // 🔧 CAMBIO AQUÍ: El panel de las acciones también debe alinear sus componentes al [center]
        JPanel panelAcciones = new JPanel(new MigLayout("insets 0, gap 10", "[]10[]", "[center]"));
        panelAcciones.setOpaque(false);

        txtBuscar.setPlaceHolder ("Buscar por N° de Control o Asunto...");
        
        btnNuevoOficio = new GradientButton("+ Nuevo Oficio");

        panelAcciones.add(txtBuscar);
        panelAcciones.add(btnNuevoOficio);

        // Los agregamos manteniendo la alineación limpia
        panelHeader.add(panelTitulo, "align left");
        panelHeader.add(panelAcciones, "align right");

        // KPIs
        JPanel panelKPIs = new JPanel(new MigLayout("insets 0, gap 14", "[grow][grow][grow][grow]", "[fill]"));
        panelKPIs.setOpaque(false);

        panelKPIs.add(new KPICard ("✉", "TOTAL RECIBIDOS", lblTotal = new JLabel("0"), "Oficios en bandeja", new Color(59, 130, 246)), "grow");
        panelKPIs.add(new KPICard ("⏳", "PENDIENTES", lblPendientes = new JLabel("0"), "Sin revisar", new Color(251, 146, 60)), "grow");
        panelKPIs.add(new KPICard ("✓", "REVISADOS", lblRevisados = new JLabel("0"), "Leídos", new Color(34, 197, 94)), "grow");
        panelKPIs.add(new KPICard ("↗", "ENVIADOS", lblEnviados = new JLabel("0"), "Por ti", new Color(168, 85, 247)), "grow");

        // Tabla header
        JPanel panelTablaHeader = new JPanel(new MigLayout("insets 0", "[fill][fill]", "[fill]"));
        panelTablaHeader.setOpaque(false);

        JLabel lblRegistro = new JLabel("Registro de Comunicaciones");
        lblRegistro.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 15));
        lblRegistro.setForeground(new Color(248, 250, 252));

        JPanel panelTablaActions = new JPanel(new MigLayout("insets 0, gap 10", "[]10[]", "[fill]"));
        panelTablaActions.setOpaque(false);

        update = new SecondaryButton ("↻ Actualizar");
        panelTablaActions.add (update);

        panelTablaHeader.add(lblRegistro, "align left");
        panelTablaHeader.add(panelTablaActions, "align right");

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(15, 23, 42));
        scrollPane.setOpaque(false);

        // Layout final
        add(panelHeader, "wrap, growx");
        add(panelKPIs, "wrap, growx");
        add(panelTablaHeader, "wrap, growx");
        add(scrollPane, "grow, wrap");
        add(panelFooter, "growx");
    }
    
    public void cambiarEstado (String id) {
        for (int i = 0; i < tabla.getRowCount (); i ++) {
            if (tabla.getValueAt (i, 0).equals (id)) tabla.setValueAt ("Leído", i, 4);
        }
    }
    
    @Override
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

                if (column == 4 && value != null) {
                    String estado = value.toString();
                    if (estado.equals("Leído")) {
                        lbl.setForeground(new Color(34, 197, 94));
                        lbl.setText("●  " + estado);
                    } else if (estado.equals("Pendiente")) {
                        lbl.setForeground(new Color(251, 146, 60));
                        lbl.setText("●  " + estado);
                    }
                } else {
                    lbl.setForeground(new Color(203, 213, 225));
                }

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
    
    @Override
    public DefaultTableModel crearModel () {
        String[] columnas = {"N°", "REMITENTE", "ASUNTO", "FECHA RECEPCIÓN", "ESTADO"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        return model;
    }
    
    @Override
    public String getSeleccionadoTabla () {
        int row = tabla.getSelectedRow();
        if (row >= 0) {
            return (String) model.getValueAt(row, 0);
        }
        return "";
    }
    
    public void setAccionNuevoOficio (Runnable accion) {
        btnNuevoOficio.addActionListener (e -> accion.run ());
    }
    
    public void setAccionActualizar (Runnable accion) {
        update.addActionListener (e -> accion.run ());
    }

    public JLabel getLblTotal() {
        return lblTotal;
    }

    public JLabel getLblPendientes() {
        return lblPendientes;
    }

    public JLabel getLblRevisados() {
        return lblRevisados;
    }

    public JLabel getLblEnviados() {
        return lblEnviados;
    }

    public JTable getTablaOficios() {
        return tabla;
    }

    public DefaultTableModel getModel() {
        return model;
    }

    public JLabel getLblInfoPaginacion() {
        return lblInfoPaginacion;
    }

    public JButton getBtnNuevoOficio() {
        return btnNuevoOficio;
    }

    public JTextField getTxtBuscar() {
        return txtBuscar;
    }

    public JPanel getPanelPaginacion() {
        return panelPaginacion;
    }

    public int getTotalPaginas() {
        return totalPaginas;
    }

    public int getItemsPorPagina() {
        return itemsPorPagina;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public int getPaginaActual() {
        return paginaActual;
    }
    
    public void setTotal (int total) {
        lblTotal.setText(String.valueOf(total));
    }
    
    public void setPendientes(int total) {
        lblPendientes.setText(String.valueOf(total));
    }

    public void setRevisados(int total) {
        lblRevisados.setText(String.valueOf(total));
    }

    public void setEnviados(int total) {
        lblEnviados.setText(String.valueOf(total));
    }
}
