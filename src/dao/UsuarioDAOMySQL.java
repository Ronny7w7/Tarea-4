package dao;

import db.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import modelo.Usuario;
import util.PasswordUtil;

/** Implementacion MySQL de UsuarioDAO (POLIMORFISMO: se usa a traves de la interfaz). */
public class UsuarioDAOMySQL implements UsuarioDAO {

    private Connection con() throws SQLException {
        return ConexionDB.getInstancia().getConexion();
    }

    @Override
    public void registrar(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios(nombre_usuario,nombre,apellido,telefono,correo,password) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, u.getNombreUsuario());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getCorreo());
            ps.setString(6, PasswordUtil.hash(u.getPassword()));
            ps.executeUpdate();
        }
    }

    @Override
    public boolean autenticar(String nombreUsuario, String passwordPlano) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE nombre_usuario=? AND password=?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setString(2, PasswordUtil.hash(passwordPlano));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean existeUsuario(String nombreUsuario, int idExcluido) throws SQLException {
        String sql = "SELECT 1 FROM usuarios WHERE nombre_usuario=? AND id<>?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.setInt(2, idExcluido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public List<Usuario> listar() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY id";
        try (Statement st = con().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(new Usuario(rs.getInt("id"), rs.getString("nombre_usuario"),
                        rs.getString("nombre"), rs.getString("apellido"),
                        rs.getString("telefono"), rs.getString("correo"),
                        rs.getString("password")));
            }
        }
        return lista;
    }

    @Override
    public void actualizar(Usuario u, boolean cambiarPassword) throws SQLException {
        String sql = cambiarPassword
                ? "UPDATE usuarios SET nombre_usuario=?,nombre=?,apellido=?,telefono=?,correo=?,password=? WHERE id=?"
                : "UPDATE usuarios SET nombre_usuario=?,nombre=?,apellido=?,telefono=?,correo=? WHERE id=?";
        try (PreparedStatement ps = con().prepareStatement(sql)) {
            ps.setString(1, u.getNombreUsuario());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getApellido());
            ps.setString(4, u.getTelefono());
            ps.setString(5, u.getCorreo());
            if (cambiarPassword) {
                ps.setString(6, PasswordUtil.hash(u.getPassword()));
                ps.setInt(7, u.getId());
            } else {
                ps.setInt(6, u.getId());
            }
            ps.executeUpdate();
        }
    }

    @Override
    public void eliminar(int id) throws SQLException {
        try (PreparedStatement ps = con().prepareStatement("DELETE FROM usuarios WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
