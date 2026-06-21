/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import javax.swing.JPanel;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Vista MVC para la visualización y auditoría técnica de los logs de la Bóveda Digital.
 * Manteniendo la coherencia de paletas oscuras e interfaz elástica de MigLayout.
 * * @author juan
 */
public class PanelRevisionDeLogs extends PanelConTablaPaginada {

    public PanelRevisionDeLogs() {
        super ();
        initComponents();
    }

    private void initComponents() {
        setLayout(new MigLayout("fill, insets 24", "[fill]", "[]16[]20[]14[fill]14[]"));
        setOpaque(true);
        setBackground(new Color(15, 23, 42)); // #0F172A

        // ==================== HEADER ====================
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill] 20 [fill]", "[center]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new LabelForm ("Auditoría de Logs", true);

        JLabel lblSubtitulo = new LabelForm ("Doble click sobre una fila para ver el cuerpo detallado de la traza", false);

        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]3[]"));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lblTitulo, "wrap");
        panelTitulo.add(lblSubtitulo);

        JPanel panelAcciones = new JPanel(new MigLayout("insets 0, gap 10", "[]10[]", "[center]"));
        panelAcciones.setOpaque(false);

        txtBuscar = new CampoTexto ("Filtrar por ID, Operación o Usuario...");
        txtBuscar.setPreferredSize(new Dimension(280, 40));
        
        panelAcciones.add(txtBuscar);
        panelHeader.add(panelTitulo, "align left");
        panelHeader.add(panelAcciones, "align right");

        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 11));
        header.setForeground(new Color(148, 163, 184));
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        header.setPreferredSize(new Dimension(0, 42));

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(new Color(15, 23, 42));

        add(panelHeader, "growx, wrap");
        add(Box.createGlue(), "wrap");
        add(scrollPane, "grow, wrap");
        add (panelFooter, "growx");
    }
    
    @Override
    public DefaultTableModel crearModel () {
        String[] columnas = {"ID", "FECHA EVENTO", "Descripción"};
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
}