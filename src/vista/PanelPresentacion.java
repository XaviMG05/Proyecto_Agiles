package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import modelo.Personaje;

/** Pantalla previa a cada combate del modo historia. */
public class PanelPresentacion extends JPanel {

    private static final int TOTAL_COMBATES = 6;

    /** El aviso es un mensaje corto bajo el titulo (por ejemplo, el personaje que se acaba de desbloquear). */
    public PanelPresentacion(int numeroCombate, boolean esJefe, Personaje jugador, Personaje rival,
            String aviso, ActionListener alLuchar) {
        setLayout(new BorderLayout(10, 14));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("<html><div style='text-align:center'>Combate " + numeroCombate + " de "
                + TOTAL_COMBATES + "<br><span style='font-size:14px;color:#c8ccdc'>" + aviso + "</span></div></html>",
                SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 26));
        titulo.setForeground(Estilo.ACENTO);
        add(titulo, BorderLayout.NORTH);

        JLabel versus;
        if (esJefe) {
            versus = new JLabel("¡¡ COMBATE FINAL CONTRA EL JEFE: " + rival.nombre + " !!", SwingConstants.CENTER);
            versus.setForeground(Estilo.ROJO);
        } else {
            versus = new JLabel("VS", SwingConstants.CENTER);
            versus.setForeground(Color.WHITE);
        }
        versus.setFont(new Font("SansSerif", Font.BOLD, 24));

        JPanel centro = new JPanel(new GridLayout(3, 1, 0, 12));
        centro.setOpaque(false);
        centro.add(PanelSeleccion.crearFicha(jugador));
        centro.add(versus);
        centro.add(PanelSeleccion.crearFicha(rival));
        add(centro, BorderLayout.CENTER);

        JButton botonLuchar = Estilo.boton("¡LUCHAR!", true, alLuchar);
        botonLuchar.setPreferredSize(new Dimension(100, 52));
        add(botonLuchar, BorderLayout.SOUTH);
    }
}
