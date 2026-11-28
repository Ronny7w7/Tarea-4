package vista;

import java.awt.Color;
import javax.swing.JFrame;

/** Clase abstracta para todas las ventanas (HERENCIA + ABSTRACCION + POLIMORFISMO). */
public abstract class VentanaBase extends JFrame {
    protected static final Color COLOR_FONDO = new Color(0xB8, 0xC9, 0xE8);
    protected static final Color COLOR_BOTON = new Color(0x84, 0x96, 0xB0);

    public VentanaBase(String titulo) {
        super(titulo);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    /** Cada ventana construye su propia interfaz. */
    protected abstract void construirInterfaz();

    /** Metodo plantilla: construye, centra y muestra. */
    public final void mostrar() {
        construirInterfaz();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
