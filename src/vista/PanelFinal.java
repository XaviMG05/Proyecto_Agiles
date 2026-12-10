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
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import modelo.Personaje;

/** Pantalla final del modo historia: el final del personaje y los desbloqueos. */
public class PanelFinal extends JPanel {

    public PanelFinal(Personaje luchador, Personaje jefe, ActionListener alVolver) {
        setLayout(new BorderLayout(10, 14));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titulo = new JLabel("¡MODO HISTORIA COMPLETADO!", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setForeground(Estilo.VERDE);
        add(titulo, BorderLayout.NORTH);

        // Imagen grande a la izquierda y la historia a la derecha
        JLabel imagen = new JLabel(Estilo.icono(luchador, 300, 0, false), SwingConstants.CENTER);

        JLabel subtitulo = new JLabel("FINAL DE " + luchador.nombre);
        subtitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        subtitulo.setForeground(Estilo.ACENTO);

        JTextArea historia = new JTextArea(luchador.finalHistoria);
        historia.setFont(new Font("SansSerif", Font.PLAIN, 18));
        historia.setForeground(Color.WHITE);
        historia.setEditable(false);
        historia.setLineWrap(true);
        historia.setWrapStyleWord(true);
        historia.setOpaque(false);

        JPanel texto = new JPanel(new BorderLayout(0, 12));
        texto.setOpaque(false);
        texto.add(subtitulo, BorderLayout.NORTH);
        texto.add(historia, BorderLayout.CENTER);

        JPanel centro = new JPanel(new GridLayout(1, 2, 20, 0));
        centro.setBackground(Estilo.TARJETA);
        centro.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        centro.add(imagen);
        centro.add(texto);
        add(centro, BorderLayout.CENTER);

        JLabel desbloqueados = new JLabel("Desbloqueados para siempre: " + luchador.nombre + " y " + jefe.nombre,
                SwingConstants.CENTER);
        desbloqueados.setFont(new Font("SansSerif", Font.BOLD, 16));
        desbloqueados.setForeground(Estilo.ACENTO);

        JButton botonVolver = Estilo.boton("Volver al menú", true, alVolver);
        botonVolver.setPreferredSize(new Dimension(100, 52));

        JPanel sur = new JPanel(new BorderLayout(0, 10));
        sur.setOpaque(false);
        sur.add(desbloqueados, BorderLayout.NORTH);
        sur.add(botonVolver, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
    }
}
