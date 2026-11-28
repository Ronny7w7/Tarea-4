package dao;

import java.sql.SQLException;
import java.util.List;
import modelo.Usuario;

/** Interfaz (ABSTRACCION) que define las operaciones sobre usuarios. */
public interface UsuarioDAO {
    void registrar(Usuario u) throws SQLException;
    boolean autenticar(String nombreUsuario, String passwordPlano) throws SQLException;
    boolean existeUsuario(String nombreUsuario, int idExcluido) throws SQLException;
    List<Usuario> listar() throws SQLException;
    void actualizar(Usuario u, boolean cambiarPassword) throws SQLException;
    void eliminar(int id) throws SQLException;
}
