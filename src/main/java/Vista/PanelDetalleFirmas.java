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
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import net.miginfocom.swing.MigLayout;

/**
 *
 * @author juan0
 */
public class PanelDetalleFirmas extends JPanel {
    public PanelDetalleFirmas (String [] [] datosFirmas) {
        super (new MigLayout("fill, insets 24", "[fill]", "[]16[fill, grow]"));
        setBackground(new Color(15, 23, 42)); // #0F172A

        // ===== HEADER =====
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill]", "[]4[]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new JLabel("Historial de Firmas");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 18));
        lblTitulo.setForeground(new Color(248, 250, 252));

        JLabel lblSubtitulo = new JLabel("Usuarios que han firmado digitalmente este documento");
        lblSubtitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblSubtitulo.setForeground(new Color(148, 163, 184));

        panelHeader.add(lblTitulo, "wrap");
        panelHeader.add(lblSubtitulo);

        // ===== TABLA DE FIRMAS =====
        String[] columnas = {"USUARIO FIRMANTE", "FECHA Y HORA"};
        DefaultTableModel modelFirmas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        // Llenar la tabla con la matriz que viene del controlador
        for (String[] fila : datosFirmas) {
            modelFirmas.addRow(fila);
        }

        JTable tablaFirmas = new JTable(modelFirmas);
        tablaFirmas.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        tablaFirmas.setRowHeight(42);
        tablaFirmas.setShowGrid(false);
        tablaFirmas.setIntercellSpacing(new Dimension(0, 0));
        tablaFirmas.setSelectionBackground(new Color(30, 41, 59));
        tablaFirmas.setSelectionForeground(new Color(248, 250, 252));
        tablaFirmas.setBackground(new Color(15, 23, 42));
        tablaFirmas.setForeground(new Color(203, 213, 225));
        tablaFirmas.setFillsViewportHeight(true);

        // Estilo del Header de la tabla
        JTableHeader header = tablaFirmas.getTableHeader();
        header.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 11));
        header.setForeground(new Color(148, 163, 184));
        header.setBackground(new Color(15, 23, 42));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85)));
        header.setPreferredSize(new Dimension(0, 36));

        // Renderizador personalizado idéntico a tus otras tablas
        tablaFirmas.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 41, 59)));
                lbl.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
                lbl.setForeground(new Color(203, 213, 225));
                
                lbl.setHorizontalAlignment(SwingConstants.CENTER);

                // Si es la columna del usuario, le ponemos un pequeño prefijo estético
                if (column == 0 && value != null) {
                    lbl.setText("🔑  " + value.toString());
                }

                if (isSelected) {
                    lbl.setBackground(new Color(30, 41, 59));
                } else {
                    lbl.setBackground(row % 2 == 0 ? new Color(15, 23, 42) : new Color(20, 28, 47));
                }
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(tablaFirmas);
        scroll.setBorder(BorderFactory.createMatteBorder(1, 1, 1, 1, new Color(51, 65, 85)));
        scroll.getViewport().setBackground(new Color(15, 23, 42));

        scroll.setBorder(new com.formdev.flatlaf.ui.FlatLineBorder(
            new Insets(1, 1, 1, 1), 
            new Color(51, 65, 85), // El color gris azulado #334155 que usas
            1f,                    // Grosor de la línea
            12                     // ¡Aquí va el ARC (redondeado) de 12px!
        ));

        // Ensamblar todo al panel principal
        add(panelHeader, "wrap, growx");
        add(scroll, "grow");
    }
}
