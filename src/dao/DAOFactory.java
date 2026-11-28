package dao;

/** Patron FABRICA: crea el DAO sin que las ventanas conozcan la implementacion concreta. */
public class DAOFactory {
    public static final String ARCHIVO = "ARCHIVO";
    public static final String MYSQL = "MYSQL";

    /** Cambia a MYSQL cuando tengas la base de datos funcionando. */
    private static final String TIPO = ARCHIVO;

    private DAOFactory() { }

    public static UsuarioDAO crearUsuarioDAO() {
        if (MYSQL.equals(TIPO)) {
            return new UsuarioDAOMySQL();
        }
        return new UsuarioDAOArchivo();
    }
}