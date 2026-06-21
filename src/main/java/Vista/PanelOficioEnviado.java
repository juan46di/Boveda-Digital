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
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan
 */
public class PanelOficioEnviado extends PanelConTablaPaginada {  
    
    private JButton btnNuevoOficio;
    
    public PanelOficioEnviado () {
        super ();
        itemsPorPagina = 11;
        setLayout (new MigLayout("fill, insets 24", "[fill]", "[] 16 [fill, grow] 14 []"));
        setOpaque(true);
        setBackground(new Color(15, 23, 42));

        // Header
        
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill] 20 [fill]", "[fill]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("Bandeja de Salida");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24));
        lblTitulo.setForeground(new Color(248, 250, 252));

        JLabel lblSubtitulo = new JLabel("Comunicaciones oficiales enviadas por tu dependencia");
        lblSubtitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblSubtitulo.setForeground(new Color(148, 163, 184));

        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]3[]"));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lblTitulo, "wrap");
        panelTitulo.add(lblSubtitulo);
        
        JPanel panelAcciones = new JPanel(new MigLayout("insets 0, gap 10", "[]10[]10[]", "[fill]"));
        panelAcciones.setOpaque(false);
        
        txtBuscar.setPlaceHolder ("Buscar por N° de Control o Asunto...");
        
        btnNuevoOficio = new GradientButton ("+ Nuevo Oficio");
        
        panelAcciones.add (txtBuscar);
        panelAcciones.add (btnNuevoOficio);
        
        panelHeader.add(panelTitulo, "align left");
        panelHeader.add(panelAcciones, "align right");

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(new Color(15, 23, 42));
        scroll.setOpaque(false);

        add(panelHeader, "growx, wrap"); 
        add(scroll, "grow, wrap");
        add(panelFooter, "growx");
    }
    
    @Override
    public DefaultTableModel crearModel () {
        String[] columnas = {"N°", "DESTINATARIO", "ASUNTO", "FECHA ENVÍO"};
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

    public JTable getTabla() {
        return tabla;
    }

    public DefaultTableModel getModel() {
        return model;
    }

    public JTextField getTxtBuscarEnviados() {
        return txtBuscar;
    }

    public JButton getBtnNuevoOficio() {
        return btnNuevoOficio;
    }
}
