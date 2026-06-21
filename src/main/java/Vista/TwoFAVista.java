package Vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

public class TwoFAVista extends JFrame {

    private JTextField[] txtDigitos;
    private JButton btnVerificar;
    private JLabel lblError;
    private JPanel panelForm;
    private JLabel lblVolver;
    
    private boolean hover = false;
    private boolean pressed = false;

    public TwoFAVista() {
        initComponents();
        initDigitNavigation();
    }

    private void initComponents() {
        setTitle("Verificación de Seguridad");
        setSize(440, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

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

        // Card con sombra
        panelForm = new JPanel(new MigLayout("fillx, insets 30", "[center]", "[center]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int shadowSize = 20;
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
        panelForm.setPreferredSize(new Dimension(380, 440));
        panelForm.setMinimumSize(new Dimension(380, 440));

        // Logo SVG
        JLabel lblLogo = new JLabel();
        try {
            FlatSVGIcon icon = new FlatSVGIcon("icons/shield-check.svg", 56, 56);
            lblLogo.setIcon(icon);
        } catch (Exception e) {
            lblLogo.setText("🛡️");
            lblLogo.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        }
        lblLogo.setHorizontalAlignment(SwingConstants.CENTER);

        // Título
        JLabel lblTitulo = new JLabel("Verificación en dos pasos");
        lblTitulo.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 20));
        lblTitulo.setForeground(new Color(248, 250, 252));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

        // Subtítulo
        JLabel lblSub = new JLabel("Ingresa el código de 6 dígitos de tu app");
        lblSub.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        lblSub.setForeground(new Color(148, 163, 184));
        lblSub.setHorizontalAlignment(SwingConstants.CENTER);

        // Panel de 6 dígitos estilo OTP
        JPanel panelDigits = new JPanel(new MigLayout("insets 0, gap 6", "[44][44][44][44][44][44]", "[56]"));
        panelDigits.setOpaque(false);

        txtDigitos = new JTextField[6];
        for (int i = 0; i < 6; i++) {
            txtDigitos[i] = createDigitField();
            panelDigits.add(txtDigitos[i], "w 44!, h 56!");
        }

        // Botón Verificar con efectos hover
        btnVerificar = new JButton("Verificar") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color colorBase = new Color(34, 197, 94);
                Color colorHover = new Color(74, 222, 128);
                Color colorPressed = new Color(21, 128, 61);

                Color actualColor;
                if (pressed) {
                    actualColor = colorPressed;
                } else if (hover) {
                    actualColor = colorHover;
                } else {
                    actualColor = colorBase;
                }

                GradientPaint gp = new GradientPaint(
                    0, 0, actualColor,
                    getWidth(), getHeight(), pressed ? new Color(20, 83, 45) : new Color(22, 163, 74)
                );
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                if (!pressed) {
                    GradientPaint shine = new GradientPaint(
                        0, 0, new Color(255, 255, 255, hover ? 40 : 20),
                        0, getHeight() / 2, new Color(255, 255, 255, 0)
                    );
                    g2d.setPaint(shine);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight() / 2, 12, 12);
                }

                if (pressed) {
                    g2d.setColor(new Color(0, 0, 0, 30));
                    g2d.fillRoundRect(0, getHeight() / 2, getWidth(), getHeight() / 2, 12, 12);
                }

                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                
                int textOffsetY = pressed ? 1 : 0;
                
                FontMetrics fm = g2d.getFontMetrics();
                String text = getText();
                int x = (getWidth() - fm.stringWidth(text)) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent() + textOffsetY;
                g2d.drawString(text, x, y);

                g2d.dispose();
            }
        };
        btnVerificar.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 14));
        btnVerificar.setForeground(Color.WHITE);
        btnVerificar.setFocusPainted(false);
        btnVerificar.setBorderPainted(false);
        btnVerificar.setContentAreaFilled(false);
        btnVerificar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVerificar.setPreferredSize(new Dimension(0, 42));

        // Efectos hover
        btnVerificar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                btnVerificar.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                pressed = false;
                btnVerificar.repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                pressed = true;
                btnVerificar.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressed = false;
                btnVerificar.repaint();
            }
        });

        // Error
        lblError = new JLabel(" ");
        lblError.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblError.setForeground(new Color(239, 68, 68));
        lblError.setHorizontalAlignment(SwingConstants.CENTER);

        // Volver link
        lblVolver = new JLabel();
        lblVolver.setFont(new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 12));
        lblVolver.setForeground(new Color(148, 163, 184));
        lblVolver.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblVolver.setHorizontalAlignment(SwingConstants.CENTER);

        // Layout - TODO centrado con growx para que ocupe el ancho disponible
        panelForm.add(lblLogo,      "center, wrap, gapbottom 12");
        panelForm.add(lblTitulo,    "center, growx, wrap, gapbottom 4");
        panelForm.add(lblSub,       "center, growx, wrap, gapbottom 25");
        panelForm.add(panelDigits,  "center, wrap, gapbottom 25");
        panelForm.add(btnVerificar, "center, growx, h 42, wrap, gapbottom 8");
        panelForm.add(lblError,     "center, growx, wrap, gapbottom 8");
        panelForm.add(lblVolver,    "center");

        panelMain.add(panelForm);
        add(panelMain);
    }

    private JTextField createDigitField() {
        JTextField field = new JTextField(1);
        field.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 22));
        field.setHorizontalAlignment(JTextField.CENTER);
        field.putClientProperty(FlatClientProperties.STYLE,
            "arc: 10; focusWidth: 2; innerFocusWidth: 1; background: #1E293B; foreground: #F1F5F9; focusedBorderColor: #3B82F6; borderColor: #334155");
        field.setCaretColor(new Color(241, 245, 249));
        field.setPreferredSize(new Dimension(44, 56));

        field.addKeyListener(new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!Character.isDigit(c) || field.getText().length() >= 1) {
                    e.consume();
                }
            }

            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE && field.getText().isEmpty()) {
                    moveFocusBack(field);
                }
            }
        });

        return field;
    }

    private void initDigitNavigation() {
        for (int i = 0; i < 6; i++) {
            final int index = i;
            txtDigitos[i].addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    if (Character.isDigit(e.getKeyChar()) && index < 5) {
                        txtDigitos[index + 1].requestFocus();
                    }
                    if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                        btnVerificar.doClick();
                    }
                }
            });
        }
    }

    private void moveFocusBack(JTextField current) {
        for (int i = 1; i < 6; i++) {
            if (txtDigitos[i] == current) {
                txtDigitos[i - 1].requestFocus();
                txtDigitos[i - 1].setText("");
                break;
            }
        }
    }
    
    public void setTextoVolver (String txt) {
        lblVolver.setText ("← " + txt);
    }
    
    public void setAccionVolver (Runnable accion) {
        for (MouseListener al : lblVolver.getMouseListeners()) {
            lblVolver.removeMouseListener(al);
        }
        lblVolver.addMouseListener(new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            accion.run ();
        }
        });
    }
    
    public void setAccionVerificar (Runnable accion) {
        btnVerificar.addActionListener (e -> accion.run ());
    }

    // Getters
    public String getCodigo() {
        StringBuilder sb = new StringBuilder();
        for (JTextField field : txtDigitos) {
            sb.append(field.getText());
        }
        return sb.toString();
    }

    public JButton getBtnVerificar() { return btnVerificar; }
    
    public JLabel getLblVolver () {return lblVolver;}

    public void mostrarError(String mensaje) {
        lblError.setText("⚠ " + mensaje);
        shakePanel();
    }

    public void limpiarError() {
        lblError.setText(" ");
    }

    public void limpiarCampos() {
        for (JTextField field : txtDigitos) {
            field.setText("");
        }
        txtDigitos[0].requestFocus();
        limpiarError();
    }

    public void marcarVerificado() {
        btnVerificar.setText("✓ Verificado");
        btnVerificar.setEnabled(false);
        
        for (JTextField field : txtDigitos) {
            field.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; focusWidth: 0; innerFocusWidth: 0; background: #14532D; foreground: #86EFAC; borderColor: #22C55E");
            field.setEditable(false);
        }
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

    public void fadeIn() {
        setOpacity(0);
        Timer timer = new Timer(20, null);
        final float[] alpha = {0};
        timer.addActionListener(e -> {
            alpha[0] += 0.05f;
            if (alpha[0] >= 1) {
                setOpacity(1);
                ((Timer) e.getSource()).stop();
            } else {
                setOpacity(alpha[0]);
            }
        });
        timer.start();
    }
}