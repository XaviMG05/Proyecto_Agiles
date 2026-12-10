package vista;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;

/** Ventana principal: solo muestra el panel que le pida el controlador. */
public class Ventana extends JFrame {

    public Ventana() {
        super("Street Fighter - Beta");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(940, 760);
        setMinimumSize(new Dimension(820, 700));
        setLocationRelativeTo(null);
    }

    public void mostrar(JPanel panel) {
        setContentPane(panel);
        revalidate();
        repaint();
    }
}
