/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 *
 * @author juan
 */
public class PanelGestionUsuarios extends PanelConTablaPaginada {

    private JButton btnAgregar;

    public PanelGestionUsuarios() {
        super ();
        initComponents();
    }

    private void initComponents() {
        setLayout(new MigLayout("fill, insets 24", "[fill]", "[] 16 [fill, grow] 14 []"));
        setOpaque(true);
        setBackground(new Color(15, 23, 42));

        // ==================== HEADER ====================
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill] 20 [fill]", "[center]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("Gestión de Usuarios");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24));
        lblTitulo.setForeground(new Color(248, 250, 252));

        JLabel lblSubtitulo = new JLabel("Doble click para eliminar usuario");
        lblSubtitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblSubtitulo.setForeground(new Color(148, 163, 184));

        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]3[]"));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lblTitulo, "wrap");
        panelTitulo.add(lblSubtitulo);

        JPanel panelAcciones = new JPanel(new MigLayout("insets 0, gap 10", "[]10[]", "[center]"));
        panelAcciones.setOpaque(false);

        txtBuscar.setPlaceHolder ("Buscar por User ID o Nombre...");
        
        btnAgregar = new GradientButton ("+ Nuevo Usuario");

        panelAcciones.add(txtBuscar);
        panelAcciones.add (btnAgregar);
        panelHeader.add(panelTitulo, "align left");
        panelHeader.add(panelAcciones, "align right");

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(15, 23, 42));

        add(panelHeader, "growx, wrap");
        add(scrollPane, "grow, wrap");
        add(panelFooter, "growx");
    }
    
    @Override
    public DefaultTableModel crearModel () {
            String[] columnas = {"USER ID", "NOMBRE", "DEPENDENCIA", "TIPO"};
            DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        return model;
    }
    
    @Override
    public String getSeleccionadoTabla() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow >= 0) {
            int modelRow = tabla.convertRowIndexToModel(viewRow);
            return (String) model.getValueAt(modelRow, 0);
        }
        return "";
    }
    
    public void eliminarFilaSeleccionada() {
        int viewRow = tabla.getSelectedRow();
        if (viewRow >= 0) {
            // 🔧 Convertimos para eliminar exactamente la fila mapeada
            int modelRow = tabla.convertRowIndexToModel(viewRow);
            model.removeRow(modelRow);
        }
    }
    
    public void setAccionAgregar (Runnable accion) {
        btnAgregar.addActionListener (e -> accion.run ());
    }
}
