package controlador;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import vista.Ventana;

/** Punto de entrada del juego. */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // se usa el aspecto por defecto
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                Ventana ventana = new Ventana();
                new Controlador(ventana).iniciar();
                ventana.setVisible(true);
            }
        });
    }
}
