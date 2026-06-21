/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import net.miginfocom.swing.MigLayout;

/**
 * Vista MVC para el registro de nuevos usuarios en la Bóveda Digital.
 * Incluye contenedor dinámico para la previsualización del QR del 2FA.
 * * @author juan
 */
public class PanelAgregarUsuario extends JPanel {

    private JTextField txtNombre;
    private JTextField txtUserId;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbDependencia;
    private JComboBox<String> cmbTipoUsuario;
    
    private JPanel panelQRContainer;
    private JLabel lblQRImagen;
    
    private JButton btnVolver;
    private JButton btnGuardar;

    public PanelAgregarUsuario() {
        setLayout(new MigLayout("fill, insets 24", "[fill]", "[]10[]10[]"));
        setOpaque(true);
        setBackground(new Color(15, 23, 42)); // #0F172A

        // ===== HEADER =====
        JPanel panelHeader = new JPanel(new MigLayout("insets 0", "[fill][]", "[fill]"));
        panelHeader.setOpaque(false);

        JLabel lblTitulo = new LabelForm ("Registrar Nuevo Usuario", true);

        JPanel panelTitulo = new JPanel(new MigLayout("insets 0", "[fill]", "[]3[]"));
        panelTitulo.setOpaque(false);
        panelTitulo.add(lblTitulo, "wrap");
        panelHeader.add(panelTitulo, "align left");

        // ===== FORMULARIO PRINCIPAL (Dividido en dos bloques usando MigLayout) =====
        JPanel panelForm = new JPanel(new MigLayout("fill, insets 24, gap 20 14", "[grow, fill]10[grow, fill]", "[fill]"));
        panelForm.setOpaque(true);
        panelForm.setBackground(new Color(30, 41, 59)); // #1E293B
        panelForm.putClientProperty(FlatClientProperties.STYLE, "arc: 14");

        // --- Bloque Izquierdo: Campos de Texto ---
        JPanel panelCampos = new JPanel(new MigLayout("insets 0, gap 10 12", "[fill]", "[]12[]12[]12[]12[]12[]12[]12[]12[]"));
        panelCampos.setOpaque(false);

        panelCampos.add(new LabelForm ("Nombre Completo *", false), "wrap");
        txtNombre = new CampoTexto("Ingrese nombres y apellidos...");
        panelCampos.add(txtNombre, "growx, wrap");

        panelCampos.add(new LabelForm ("User ID (Nombre de Usuario) *", false), "wrap");
        txtUserId = new CampoTexto("Ej: juan.perez");
        panelCampos.add(txtUserId, "growx, wrap");

        panelCampos.add(new LabelForm ("Contraseña de Acceso *", false), "wrap");
        panelCampos.add(new LabelSubtitulo ("Debe incluir: un número, letra mayúscula y minúscula y un caractér especial (no espacios)."), "wrap");
        txtPassword = new CampoContraseña ("Defina una contraseña (Entre 8 y 20 caracteres)");
        
        panelCampos.add(txtPassword, "growx, wrap");

        panelCampos.add(new LabelForm ("Dependencia Asignada *", false), "wrap");
        cmbDependencia = new ComboBox ();
        panelCampos.add(cmbDependencia, "growx, wrap");

        panelCampos.add(new LabelForm ("Tipo de Rol / Permisos *", false), "wrap");
        cmbTipoUsuario = new ComboBox ();
        cmbTipoUsuario.addItem("Operativo");
        cmbTipoUsuario.addItem("Firmante");
        cmbTipoUsuario.addItem("Admin");
        panelCampos.add(cmbTipoUsuario, "growx");

        // --- Bloque Derecho: Verificación y QR del 2FA ---
        panelQRContainer = new JPanel(new MigLayout("insets 16, gap 0 10, fill", "[center]", "[][][fill][bottom]"));
        panelQRContainer.setOpaque(true);
        panelQRContainer.setBackground(new Color(15, 23, 42));
        panelQRContainer.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85), 1));
        panelQRContainer.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        JLabel lblQRTitle = new JLabel("Seguridad de Doble Factor");
        lblQRTitle.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 13));
        lblQRTitle.setForeground(new Color(248, 250, 252));
        
        JLabel lblQRSub = new JLabel("Escanee este código con Authenticator");
        lblQRSub.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 11));
        lblQRSub.setForeground(new Color(148, 163, 184));

        lblQRImagen = new JLabel("Generando clave única...", SwingConstants.CENTER);
        lblQRImagen.setFont(new Font(FlatRobotoFont.FAMILY, Font.ITALIC, 12));
        lblQRImagen.setForeground(new Color(100, 116, 139));
        lblQRImagen.setBorder(BorderFactory.createDashedBorder(new Color(51, 65, 85), 2, 2, 1, true));

        panelQRContainer.add(lblQRTitle, "wrap");
        panelQRContainer.add(lblQRSub, "wrap, gap bottom 12");
        panelQRContainer.add(lblQRImagen, "grow, h 200!, w 200!");

        // Unimos ambos bloques al formulario base
        panelForm.add(panelCampos, "grow");
        panelForm.add(panelQRContainer, "growy, width 240:240:240");

        // ===== BOTONES DE ACCIÓN =====
        JPanel panelBotones = new JPanel(new MigLayout("insets 0, gap 12", "[][]", "[fill]"));
        panelBotones.setOpaque(false);

        btnVolver = new SecondaryButton("← Volver a Usuarios");
        btnGuardar = new GradientButton ("💾 Registrar Cuenta"); 
        // Nota: Si ya extrajiste la clase GradientButton, reemplázalo aquí por: 
        // btnGuardar = new GradientButton("💾 Registrar Cuenta");

        panelBotones.add(btnVolver);
        panelBotones.add(btnGuardar);

        // ===== ENSAMBLADO FINAL =====
        add(panelHeader, "wrap, growx");
        add(panelForm, "grow, wrap");
        add(panelBotones, "align right, growx");
    }

    // ==================== MÉTODOS PÚBLICOS MVC PARA EL CONTROLADOR ====================

    public void setAccionVolver(Runnable accion) {
        btnVolver.addActionListener(e -> accion.run());
    }

    public void setAccionGuardar(Runnable accion) {
        btnGuardar.addActionListener(e -> accion.run());
    }

    public void agregarDependencia(String nombreDependencia) {
        cmbDependencia.addItem(nombreDependencia);
    }

/**
     * Inyecta el QR obtenido desde la librería OTP/2FA y lo escala de forma limpia
     * para evitar que se corte por los bordes.
     * @param qrImage Objeto ImageIcon con la matriz renderizada
     */
    public void setImagenQR(ImageIcon qrImage) {
        if (qrImage != null) {
            lblQRImagen.setText(""); // Quita el placeholder de texto
            lblQRImagen.setBorder(null); // Remueve la línea punteada temporal
            
            // 🔧 SOLUCIÓN: Extraemos la imagen y la escalamos al tamaño exacto del JLabel (200x200)
            Image imgOriginal = qrImage.getImage();
            Image imgEscalada = imgOriginal.getScaledInstance(200, 200, Image.SCALE_SMOOTH);
            
            // Asignamos el nuevo icono escalado de forma suavizada
            lblQRImagen.setIcon(new ImageIcon(imgEscalada));
        } else {
            lblQRImagen.setIcon(null);
            lblQRImagen.setText("Error al generar el código QR");
        }
        
        lblQRImagen.revalidate();
        lblQRImagen.repaint();
    }

    public String getNombre() { return txtNombre.getText().trim(); }
    public String getUserId() { return txtUserId.getText().trim(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }
    public String getDependenciaSeleccionada() { return cmbDependencia.getSelectedItem() != null ? cmbDependencia.getSelectedItem().toString() : ""; }
    public int getIndexDependencia() { return cmbDependencia.getSelectedIndex(); }
    public String getTipoUsuario() { return cmbTipoUsuario.getSelectedItem().toString(); }

    public void clear() {
        txtNombre.setText("");
        txtUserId.setText("");
        txtPassword.setText("");
        if (cmbDependencia.getItemCount() > 0) cmbDependencia.setSelectedIndex(0);
        cmbTipoUsuario.setSelectedIndex(0);
        lblQRImagen.setIcon(null);
        lblQRImagen.setText("Generando clave única...");
        lblQRImagen.setBorder(BorderFactory.createDashedBorder(new Color(51, 65, 85), 2, 2, 1, true));
    }
    
    public void setEdicion (boolean x) {
        txtNombre.setEditable(x);
        txtUserId.setEditable(x);
        txtPassword.setEditable(x);
        cmbDependencia.setEnabled(x);
        cmbTipoUsuario.setEnabled(x);
        btnGuardar.setEnabled (x);
    }
}
