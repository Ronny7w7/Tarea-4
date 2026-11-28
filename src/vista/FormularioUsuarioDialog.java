package vista;

import dao.DAOFactory;
import dao.UsuarioDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import modelo.Usuario;

/** Dialogo reutilizado para REGISTRAR (existente == null) y ACTUALIZAR. */
public class FormularioUsuarioDialog extends JDialog {
    private final UsuarioDAO dao = DAOFactory.crearUsuarioDAO();
    private final Usuario existente;
    private final Runnable alGuardar;

    private final JTextField txtUsuario = new JTextField(18);
    private final JTextField txtNombre = new JTextField(18);
    private final JTextField txtApellido = new JTextField(18);
    private final JTextField txtTelefono = new JTextField(18);
    private final JTextField txtCorreo = new JTextField(18);
    private final JPasswordField txtPass = new JPasswordField(18);
    private final JPasswordField txtConfirmar = new JPasswordField(18);

    public FormularioUsuarioDialog(Frame owner, Usuario existente, Runnable alGuardar) {
        super(owner, existente == null ? "Registro" : "Actualizar usuario", true);
        this.existente = existente;
        this.alGuardar = alGuardar;
        construir();
        pack();
        setLocationRelativeTo(owner);
    }

    private void construir() {
        boolean edicion = existente != null;
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(0xB8, 0xC9, 0xE8));
        p.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 4);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        JLabel titulo = new JLabel(edicion ? "ACTUALIZAR" : "REGISTRO");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        p.add(titulo, g);
        g.gridwidth = 1;

        String sufijo = edicion ? " (vacía = no cambiar)" : "";
        JComponent[][] filas = {
            {new JLabel("Nombre de Usuario"), txtUsuario},
            {new JLabel("Nombre"), txtNombre},
            {new JLabel("Apellido"), txtApellido},
            {new JLabel("Número de teléfono"), txtTelefono},
            {new JLabel("Correo electrónico"), txtCorreo},
            {new JLabel("Contraseña" + sufijo), txtPass},
            {new JLabel("Confirmar contraseña"), txtConfirmar}
        };
        int y = 1;
        for (JComponent[] f : filas) {
            g.gridx = 0; g.gridy = y; p.add(f[0], g);
            g.gridx = 1; p.add(f[1], g);
            y++;
        }

        JButton btn = new JButton(edicion ? "Actualizar" : "Registrar");
        btn.setBackground(new Color(0x84, 0x96, 0xB0));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        g.gridx = 0; g.gridy = y; g.gridwidth = 2;
        p.add(btn, g);
        setContentPane(p);
        getRootPane().setDefaultButton(btn);

        if (edicion) {
            txtUsuario.setText(existente.getNombreUsuario());
            txtNombre.setText(existente.getNombre());
            txtApellido.setText(existente.getApellido());
            txtTelefono.setText(existente.getTelefono());
            txtCorreo.setText(existente.getCorreo());
        }
        btn.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                guardar();
            }
        });
    }

    private void guardar() {
        boolean edicion = existente != null;
        String usuario = txtUsuario.getText().trim();
        String nombre = txtNombre.getText().trim();
        String apellido = txtApellido.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String correo = txtCorreo.getText().trim();
        String pass = new String(txtPass.getPassword());
        String conf = new String(txtConfirmar.getPassword());

        // Validar campos obligatorios y mostrar los faltantes
        List<String> faltan = new ArrayList<>();
        if (usuario.isEmpty()) faltan.add("Nombre de usuario");
        if (nombre.isEmpty()) faltan.add("Nombre");
        if (apellido.isEmpty()) faltan.add("Apellido");
        if (telefono.isEmpty()) faltan.add("Número de teléfono");
        if (correo.isEmpty()) faltan.add("Correo electrónico");
        if (!edicion && pass.isEmpty()) faltan.add("Contraseña");
        if (!edicion && conf.isEmpty()) faltan.add("Confirmar contraseña");
        if (!faltan.isEmpty()) {
            StringBuilder sb = new StringBuilder("Falta llenar el(los) siguiente(s) campo(s):");
            for (String f : faltan) sb.append("\n- ").append(f);
            error(sb.toString());
            return;
        }
        if (!telefono.matches("[0-9+\\-\\s()]{7,20}")) {
            error("El número de teléfono no es válido");
            return;
        }
        if (!correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            error("El correo electrónico no es válido");
            return;
        }
        boolean cambiarPass = !pass.isEmpty() || !conf.isEmpty();
        if (cambiarPass && !pass.equals(conf)) {
            error("La contraseña y la confirmación no coinciden");
            return;
        }

        try {
            int idExcluido = edicion ? existente.getId() : -1;
            if (dao.existeUsuario(usuario, idExcluido)) {
                error("El nombre de usuario ya está en uso");
                return;
            }
            if (edicion) {
                Usuario u = new Usuario(existente.getId(), usuario, nombre, apellido,
                        telefono, correo, pass);
                dao.actualizar(u, cambiarPass);
                JOptionPane.showMessageDialog(this, "Usuario actualizado correctamente");
            } else {
                dao.registrar(new Usuario(0, usuario, nombre, apellido, telefono, correo, pass));
                JOptionPane.showMessageDialog(this, "Usuario registrado correctamente");
            }
            dispose();
            if (alGuardar != null) alGuardar.run(); // refresca la pantalla principal
        } catch (SQLException ex) {
            error("Error de base de datos: " + ex.getMessage());
        }
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}