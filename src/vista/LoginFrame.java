package vista;

import dao.DAOFactory;
import dao.UsuarioDAO;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;

public class LoginFrame extends VentanaBase {
    private final UsuarioDAO dao = DAOFactory.crearUsuarioDAO();
    private JTextField txtUsuario;
    private JPasswordField txtPassword;

    public LoginFrame() { super("Login"); }

    @Override
    protected void construirInterfaz() {
        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setPreferredSize(new Dimension(520, 420));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(COLOR_FONDO);
        card.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        JLabel titulo = new JLabel("LOGIN");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));

        txtUsuario = new JTextField(18);
        txtPassword = new JPasswordField(18);   // la contraseña se oculta
        JButton btnEntrar = new JButton("Entrar");
        JButton btnRegistro = new JButton("Registrarse");
        btnEntrar.setBackground(COLOR_BOTON);
        btnEntrar.setForeground(Color.WHITE);
        btnEntrar.setFocusPainted(false);
        btnRegistro.setBorderPainted(false);
        btnRegistro.setContentAreaFilled(false);
        btnRegistro.setForeground(new Color(0x1F, 0x3A, 0x7A));
        btnRegistro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        card.add(titulo);
        card.add(Box.createVerticalStrut(15));
        card.add(new JLabel("Nombre de Usuario"));
        card.add(txtUsuario);
        card.add(Box.createVerticalStrut(10));
        card.add(new JLabel("Contraseña"));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(15));
        card.add(btnEntrar);
        card.add(Box.createVerticalStrut(5));
        card.add(btnRegistro);
        for (Component c : card.getComponents()) ((JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEntrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        fondo.add(card);
        setContentPane(fondo);
        getRootPane().setDefaultButton(btnEntrar);

        btnEntrar.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                iniciarSesion();
            }
        });
        btnRegistro.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                new FormularioUsuarioDialog(LoginFrame.this, null, null).setVisible(true);
            }
        });
    }

    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (usuario.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Debe ingresar su usuario y contraseña, si no está registrado debe registrarse",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            if (dao.autenticar(usuario, pass)) {
                dispose(); // se cierra el login
                new PrincipalFrame(usuario).mostrar();
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de base de datos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}