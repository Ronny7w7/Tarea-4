package vista;

import dao.DAOFactory;
import dao.UsuarioDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Usuario;

public class PrincipalFrame extends VentanaBase {
    private final UsuarioDAO dao = DAOFactory.crearUsuarioDAO();
    private final String usuarioActual;
    private List<Usuario> usuarios = new ArrayList<>();
    private DefaultTableModel modelo;
    private JTable tabla;

    public PrincipalFrame(String usuarioActual) {
        super("Clientes Registrados");
        this.usuarioActual = usuarioActual;
    }

    @Override
    protected void construirInterfaz() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        root.setPreferredSize(new Dimension(900, 520));

        JLabel titulo = new JLabel("Clientes Registrados");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 24));
        JButton btnNuevo = new JButton("NUEVO");
        estilo(btnNuevo);
        JPanel norte = new JPanel(new BorderLayout());
        norte.add(titulo, BorderLayout.WEST);
        norte.add(btnNuevo, BorderLayout.EAST);

        modelo = new DefaultTableModel(
                new String[]{"Nombre", "Apellido", "Teléfono", "Correo electrónico", "Usuario"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setBackground(COLOR_FONDO);

        JButton btnActualizar = new JButton("ACTUALIZAR");
        JButton btnEliminar = new JButton("ELIMINAR");
        JButton btnCerrar = new JButton("CERRAR SESIÓN");
        estilo(btnActualizar); estilo(btnEliminar); estilo(btnCerrar);
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        sur.add(btnActualizar); sur.add(btnEliminar); sur.add(btnCerrar);

        root.add(norte, BorderLayout.NORTH);
        root.add(new JScrollPane(tabla), BorderLayout.CENTER);
        root.add(sur, BorderLayout.SOUTH);
        setContentPane(root);

        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                new FormularioUsuarioDialog(PrincipalFrame.this, null, refrescador()).setVisible(true);
            }
        });
        btnActualizar.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                actualizar();
            }
        });
        btnEliminar.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                eliminar();
            }
        });
        btnCerrar.addActionListener(new java.awt.event.ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
                new LoginFrame().mostrar(); // vuelve al login
            }
        });

        cargarUsuarios();
    }

    /** Runnable que recarga la tabla (se pasa al formulario). */
    private Runnable refrescador() {
        return new Runnable() {
            @Override
            public void run() {
                cargarUsuarios();
            }
        };
    }

    private void estilo(JButton b) {
        b.setBackground(COLOR_BOTON);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
    }

    /** Recarga la tabla desde la BD (se llama tras registrar/actualizar/eliminar). */
    private void cargarUsuarios() {
        try {
            usuarios = dao.listar();
            modelo.setRowCount(0);
            for (Usuario u : usuarios) {
                modelo.addRow(new Object[]{u.getNombre(), u.getApellido(), u.getTelefono(),
                        u.getCorreo(), u.getNombreUsuario()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de base de datos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Usuario seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario de la tabla",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return usuarios.get(fila);
    }

    private void actualizar() {
        Usuario u = seleccionado();
        if (u != null) {
            new FormularioUsuarioDialog(this, u, refrescador()).setVisible(true);
        }
    }

    private void eliminar() {
        Usuario u = seleccionado();
        if (u == null) return;
        int r = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar a " + u.getNombreCompleto() + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            dao.eliminar(u.getId());
            if (u.getNombreUsuario().equals(usuarioActual)) { // se borró a sí mismo
                JOptionPane.showMessageDialog(this, "Eliminó su propio usuario. Se cerrará la sesión.");
                dispose();
                new LoginFrame().mostrar();
                return;
            }
            cargarUsuarios();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de base de datos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}