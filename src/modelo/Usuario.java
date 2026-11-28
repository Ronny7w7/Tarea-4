package modelo;

/** HERENCIA: Usuario extiende de Persona. */
public class Usuario extends Persona {
    private int id;
    private String nombreUsuario;
    private String password; // se guarda como hash SHA-256

    public Usuario(int id, String nombreUsuario, String nombre, String apellido,
                   String telefono, String correo, String password) {
        super(nombre, apellido, telefono, correo);
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String getTipo() { return "Usuario"; }

    @Override
    public String toString() { return getTipo() + ": " + nombreUsuario + " (" + getNombreCompleto() + ")"; }
}
