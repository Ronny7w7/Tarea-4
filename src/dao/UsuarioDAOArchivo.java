package dao;

import java.io.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import modelo.Usuario;
import util.PasswordUtil;

/** Implementacion alterna de UsuarioDAO: guarda los usuarios en un archivo (usuarios.dat). */
public class UsuarioDAOArchivo implements UsuarioDAO {
    private static final String ARCHIVO = "usuarios.dat";

    @SuppressWarnings("unchecked")
    private synchronized List<Usuario> leer() throws SQLException {
        File f = new File(ARCHIVO);
        if (!f.exists()) {
            return new ArrayList<Usuario>();
        }
        ObjectInputStream in = null;
        try {
            in = new ObjectInputStream(new FileInputStream(f));
            return (List<Usuario>) in.readObject();
        } catch (Exception e) {
            throw new SQLException("No se pudo leer el archivo de datos: " + e.getMessage());
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignorada) { }
            }
        }
    }

    private synchronized void guardar(List<Usuario> lista) throws SQLException {
        ObjectOutputStream out = null;
        try {
            out = new ObjectOutputStream(new FileOutputStream(ARCHIVO));
            out.writeObject(lista);
        } catch (IOException e) {
            throw new SQLException("No se pudo guardar el archivo de datos: " + e.getMessage());
        } finally {
            if (out != null) {
                try { out.close(); } catch (IOException ignorada) { }
            }
        }
    }

    @Override
    public synchronized void registrar(Usuario u) throws SQLException {
        List<Usuario> lista = leer();
        int maxId = 0;
        for (Usuario x : lista) {
            if (x.getId() > maxId) maxId = x.getId();
        }
        lista.add(new Usuario(maxId + 1, u.getNombreUsuario(), u.getNombre(), u.getApellido(),
                u.getTelefono(), u.getCorreo(), PasswordUtil.hash(u.getPassword())));
        guardar(lista);
    }

    @Override
    public synchronized boolean autenticar(String nombreUsuario, String passwordPlano) throws SQLException {
        String hash = PasswordUtil.hash(passwordPlano);
        for (Usuario x : leer()) {
            if (x.getNombreUsuario().equals(nombreUsuario) && x.getPassword().equals(hash)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized boolean existeUsuario(String nombreUsuario, int idExcluido) throws SQLException {
        for (Usuario x : leer()) {
            if (x.getId() != idExcluido && x.getNombreUsuario().equals(nombreUsuario)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public synchronized List<Usuario> listar() throws SQLException {
        return leer();
    }

    @Override
    public synchronized void actualizar(Usuario u, boolean cambiarPassword) throws SQLException {
        List<Usuario> lista = leer();
        for (Usuario x : lista) {
            if (x.getId() == u.getId()) {
                x.setNombreUsuario(u.getNombreUsuario());
                x.setNombre(u.getNombre());
                x.setApellido(u.getApellido());
                x.setTelefono(u.getTelefono());
                x.setCorreo(u.getCorreo());
                if (cambiarPassword) {
                    x.setPassword(PasswordUtil.hash(u.getPassword()));
                }
            }
        }
        guardar(lista);
    }

    @Override
    public synchronized void eliminar(int id) throws SQLException {
        List<Usuario> lista = leer();
        Iterator<Usuario> it = lista.iterator();
        while (it.hasNext()) {
            if (it.next().getId() == id) {
                it.remove();
            }
        }
        guardar(lista);
    }
}