package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class LoginVista extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private JLabel lblError;
    private JPanel panelForm;

    public LoginVista() {
        initFlatLaf();
        initComponents();
    }

    private void initFlatLaf() {
        UIManager.put("defaultFont", new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 14));
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusWidth", 2);
        UIManager.put("Component.innerFocusWidth", 1);
    }

    private void initComponents() {
        setTitle("Sistema de Acceso");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(420, 580);
        setLocationRelativeTo(null);
        setResizable(false);

        // Panel principal con gradiente oscuro
        JPanel panelMain = new JPanel(new MigLayout("fill, insets 0", "[center]", "[center]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(15, 23, 42),
                    0, getHeight(), new Color(30, 41, 59)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };

        // Card con sombra - ALTURA SUFICIENTE PARA TODO
        panelForm = new JPanel(new MigLayout("fillx, insets 35", "[fill]", "[]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int shadowSize = 25;
                for (int i = 0; i < shadowSize; i++) {
                    float alpha = 0.06f * (1 - (float) i / shadowSize);
                    g2d.setColor(new Color(0, 0, 0, (int) (alpha * 255)));
                    g2d.fillRoundRect(
                        i, i + 4,
                        getWidth() - i * 2, getHeight() - i * 2 - 4,
                        24, 24
                    );
                }

                g2d.setColor(new Color(30, 41, 59));
                g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);

                g2d.setColor(new Color(51, 65, 85));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);

                g2d.dispose();
            }
        };
        panelForm.setOpaque(false);
        panelForm.setPreferredSize(new Dimension(360, 500)); // Más alto para que todo quepa
        panelForm.setMinimumSize(new Dimension(360, 500));

        // Logo SVG
        JLabel lblLogo = new JLabel();
        try {
            FlatSVGIcon icon = new FlatSVGIcon("icons/shield-lock.svg", 64, 64);
            lblLogo.setIcon(icon);
        } catch (Exception e) {
            lblLogo.setText("🔐");
            lblLogo.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        }
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);

        // Título
        JLabel lblTitulo = new JLabel("Bienvenido");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 24));
        lblTitulo.setForeground(new Color(248, 250, 252));

        // Subtítulo
        JLabel lblSub = new JLabel("Ingresa tus credenciales para continuar");
        lblSub.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        lblSub.setForeground(new Color(148, 163, 184));

        // Campo Usuario
        txtUsuario = new CampoTexto ("Usuario");
        txtUsuario.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
            new FlatSVGIcon("icons/user.svg", 16, 16));
        txtUsuario.addActionListener (e -> btnIngresar.doClick ());

        // Campo Password
        txtPassword = new CampoContraseña("Contraseña");
        txtPassword.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON,
            new FlatSVGIcon("icons/lock.svg", 16, 16));
        txtPassword.addActionListener (e -> btnIngresar.doClick ());

        // ERROR - Panel con fondo rojo, ARRIBA DEL BOTÓN
        JPanel panelError = new JPanel(new MigLayout("insets 6, fill", "[center]", "[center]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                String text = lblError.getText();
                boolean tieneError = text != null && !text.trim().isEmpty() && !text.equals(" ");
                
                if (tieneError) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    // Fondo rojo semitransparente
                    g2d.setColor(new Color(239, 68, 68, 25));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    
                    // Borde rojo
                    g2d.setColor(new Color(239, 68, 68, 60));
                    g2d.setStroke(new BasicStroke(1));
                    g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                    
                    g2d.dispose();
                }
            }
        };
        panelError.setOpaque(false);
        
        lblError = new JLabel(" ");
        lblError.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));
        lblError.setForeground(new Color(248, 113, 113)); // Rojo más claro para modo oscuro
        lblError.setHorizontalAlignment(SwingConstants.CENTER);
        panelError.add(lblError);

        // Botón Ingresar con efectos hover
        btnIngresar = new GradientButton ("Ingresar");

        // Layout - SIN ALTURAS FIJAS EXCESIVAS, DEJANDO QUE MIGLAYOUT DISTRIBUYA
        // Usamos "grow" para que los campos ocupen espacio proporcional
        panelForm.add(lblLogo,      "center, wrap, gapbottom 15");
        panelForm.add(lblTitulo,    "center, wrap");
        panelForm.add(lblSub,       "center, wrap, gapbottom 25");
        
        panelForm.add(new JLabel("Usuario") {{ 
            setForeground(new Color(148, 163, 184)); 
            setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12)); 
        }}, "wrap, gaptop 5");
        panelForm.add(txtUsuario,   "h 44, growx, wrap, gapbottom 12");
        
        panelForm.add(new JLabel("Contraseña") {{ 
            setForeground(new Color(148, 163, 184)); 
            setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12)); 
        }}, "wrap, gaptop 5");
        panelForm.add(txtPassword,  "h 44, growx, wrap, gapbottom 12");
        
        // Error con altura mínima pero que no aplasta
        panelForm.add(panelError,   "growx, wrap, gapbottom 12");
        
        panelForm.add(btnIngresar,  "h 48, growx, wrap");

        panelMain.add(panelForm);
        add(panelMain);
    }

    // Getters
    public String getUsuario() { return txtUsuario.getText().trim(); }
    public String getPassword() { return new String(txtPassword.getPassword()); }
    public JButton getBtnIngresar() { return btnIngresar; }
    
    public void setAccionBotonLogin (Runnable accion) {
        btnIngresar.addActionListener (e -> accion.run ());
    }

    public void mostrarError(String mensaje) {
        lblError.setText("⚠  " + mensaje);
        lblError.getParent().repaint();
        shakePanel ();
    }
    
    public void mostrarExito(String mensaje) {
        JOptionPane.showMessageDialog(
            this,
            mensaje,
            "Operación Exitosa",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    public void limpiarError() {
        lblError.setText(" ");
        lblError.getParent().repaint();
    }

    public void limpiarCampos() {
        txtUsuario.setText("");
        txtPassword.setText("");
        limpiarError();
    }

    public void fadeOut(Runnable onComplete) {
        Timer timer = new Timer(20, null);
        final float[] alpha = {1.0f};
        timer.addActionListener(e -> {
            alpha[0] -= 0.05f;
            if (alpha[0] <= 0) {
                setOpacity(0);
                ((Timer) e.getSource()).stop();
                onComplete.run();
            } else {
                setOpacity(alpha[0]);
            }
        });
        timer.start();
    }
    
    private void shakePanel() {
        final int originalX = panelForm.getX();
        final int originalY = panelForm.getY();

        Timer timer = new Timer(10, null);
        final int[] count = {0};
        final int[] offsets = {0, -5, 0, 5, 0, -3, 0, 3, 0};

        timer.addActionListener(e -> {
            if (count[0] < offsets.length) {
                panelForm.setLocation(originalX + offsets[count[0]], originalY);
                count[0]++;
            } else {
                panelForm.setLocation(originalX, originalY);
                ((Timer) e.getSource()).stop();
            }
        });
        timer.start();
    }
}