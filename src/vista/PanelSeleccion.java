package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import modelo.Personaje;

/**
 * Pantalla para elegir un personaje.
 * Arriba va el titulo, en el centro la rejilla con los 15 luchadores
 * y abajo la ficha del luchador marcado y los botones Volver / Confirmar.
 */
public class PanelSeleccion extends JPanel {

    /** Lo que se ejecuta al pulsar el boton de confirmar. Recibe el personaje elegido. */
    public interface AlConfirmar {
        void confirmar(Personaje elegido);
    }

    private static final int ATRIBUTO_MAXIMO = 40;

    /** Zona donde se muestra la ficha del personaje marcado. */
    private final JPanel panelFicha = new JPanel(new BorderLayout());
    private final JButton botonConfirmar;
    private final String textoConfirmar;
    /** disponibles[id] es true si el personaje con ese id se puede elegir. */
    private final boolean[] disponibles;
    private Personaje seleccionado;

    public PanelSeleccion(String titulo, String nota, boolean[] disponibles,
            final AlConfirmar alConfirmar, String textoConfirmar, ActionListener alVolver) {
        this.disponibles = disponibles;
        this.textoConfirmar = textoConfirmar;

        setLayout(new BorderLayout(10, 10));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // El boton de confirmar se crea antes que la rejilla porque la rejilla lo activa o desactiva.
        botonConfirmar = Estilo.boton(textoConfirmar, true, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                alConfirmar.confirmar(seleccionado);
            }
        });

        add(crearCabecera(titulo, nota), BorderLayout.NORTH);
        add(crearRejilla(), BorderLayout.CENTER);
        add(crearZonaInferior(alVolver), BorderLayout.SOUTH);
    }

    // ---------- partes de la pantalla ----------

    private JLabel crearCabecera(String titulo, String nota) {
        JLabel cabecera = new JLabel("<html><div style='text-align:center'>" + titulo
                + "<br><span style='font-size:13px;color:#c8ccdc'>" + nota + "</span></div></html>",
                SwingConstants.CENTER);
        cabecera.setFont(new Font("SansSerif", Font.BOLD, 22));
        cabecera.setForeground(Estilo.ACENTO);
        return cabecera;
    }

    /** Rejilla de 3 filas x 5 columnas con un boton por personaje. */
    private JPanel crearRejilla() {
        JPanel rejilla = new JPanel(new GridLayout(3, 5, 8, 8));
        rejilla.setOpaque(false);

        // El ButtonGroup hace que solo se pueda marcar un boton a la vez.
        ButtonGroup grupo = new ButtonGroup();
        JToggleButton primeroDisponible = null;

        for (Personaje personaje : Personaje.TODOS) {
            boolean libre = disponibles[personaje.id];
            JToggleButton boton = crearBotonPersonaje(personaje, libre);
            grupo.add(boton);
            rejilla.add(boton);
            if (primeroDisponible == null && libre) {
                primeroDisponible = boton;
            }
        }

        // Al abrir la pantalla ya hay un personaje marcado y su ficha visible.
        if (primeroDisponible != null) {
            primeroDisponible.doClick();
        }
        return rejilla;
    }

    private JToggleButton crearBotonPersonaje(final Personaje personaje, final boolean libre) {
        // Los bloqueados se ven casi transparentes, con el texto en gris y la palabra "bloq."
        Icon icono;
        String texto;
        if (libre) {
            icono = Estilo.icono(personaje, 64, 0, false);
            texto = personaje.nombre;
        } else {
            icono = Estilo.iconoBloqueado(personaje, 64);
            texto = personaje.nombre + " (bloq.)";
        }
        final JToggleButton boton = new JToggleButton(texto, icono);
        boton.setHorizontalTextPosition(SwingConstants.CENTER);
        boton.setVerticalTextPosition(SwingConstants.BOTTOM);
        boton.setBackground(Estilo.TARJETA);
        boton.setForeground(libre ? Color.WHITE : Estilo.TEXTO_SUAVE);
        boton.setFocusPainted(false);
        boton.setBorder(bordeNormal());

        // Cuando el boton se marca o se desmarca, cambia el color del borde.
        boton.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (boton.isSelected()) {
                    boton.setBorder(bordeSeleccionado());
                } else {
                    boton.setBorder(bordeNormal());
                }
            }
        });

        // Cuando se pulsa, se muestra la ficha de ese personaje.
        boton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                mostrarFicha(personaje, libre);
            }
        });
        return boton;
    }

    /** Parte de abajo: ficha del personaje marcado y botones Volver / Confirmar. */
    private JPanel crearZonaInferior(ActionListener alVolver) {
        JPanel botones = new JPanel(new GridLayout(1, 2, 10, 0));
        botones.setOpaque(false);
        botones.add(Estilo.boton("< Volver", false, alVolver));
        botones.add(botonConfirmar);
        botones.setPreferredSize(new Dimension(100, 48));

        panelFicha.setOpaque(false);

        JPanel zonaInferior = new JPanel(new BorderLayout(8, 8));
        zonaInferior.setOpaque(false);
        zonaInferior.add(panelFicha, BorderLayout.CENTER);
        zonaInferior.add(botones, BorderLayout.SOUTH);
        return zonaInferior;
    }

    // ---------- acciones ----------

    /** Guarda el personaje marcado y cambia la ficha. Si esta bloqueado explica por que no se puede elegir. */
    private void mostrarFicha(Personaje personaje, boolean libre) {
        seleccionado = personaje;
        panelFicha.removeAll();
        panelFicha.add(crearFicha(personaje), BorderLayout.CENTER);
        if (libre) {
            botonConfirmar.setText(textoConfirmar);
        } else {
            JLabel aviso = new JLabel("Personaje bloqueado: véncelo en el modo historia para desbloquearlo",
                    SwingConstants.CENTER);
            aviso.setForeground(Estilo.ROJO);
            panelFicha.add(aviso, BorderLayout.SOUTH);
            botonConfirmar.setText("Bloqueado");
        }
        botonConfirmar.setEnabled(libre);
        panelFicha.revalidate();
        panelFicha.repaint();
    }

    private static Border bordeNormal() {
        return BorderFactory.createLineBorder(Estilo.BORDE, 2);
    }

    private static Border bordeSeleccionado() {
        return BorderFactory.createLineBorder(Estilo.ACENTO, 3);
    }

    // ---------- ficha del personaje (tambien la usa PanelPresentacion) ----------

    /** Ficha de un personaje: imagen, datos, barras de atributos y biografia. */
    public static JPanel crearFicha(Personaje personaje) {
        JPanel ficha = new JPanel(new BorderLayout(12, 0));
        ficha.setBackground(Estilo.TARJETA);
        ficha.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ficha.add(new JLabel(Estilo.icono(personaje, 110, 0, false)), BorderLayout.WEST);

        JLabel cabecera = new JLabel("<html><span style='font-size:16px'><b>" + personaje.nombre + "</b></span> · "
                + personaje.nacionalidad + "<br>" + personaje.edad + " años · " + personaje.estatura
                + " · " + personaje.peso + "</html>");
        cabecera.setForeground(Color.WHITE);
        cabecera.setAlignmentX(0f);

        JPanel atributos = new JPanel();
        atributos.setOpaque(false);
        atributos.setLayout(new BoxLayout(atributos, BoxLayout.Y_AXIS));
        atributos.add(cabecera);
        atributos.add(crearBarraAtributo("Potencia", personaje.potencia));
        atributos.add(crearBarraAtributo("Velocidad", personaje.velocidad));
        atributos.add(crearBarraAtributo("Físico", personaje.fisico));

        // La biografia se ajusta sola al ancho disponible
        JTextArea biografia = new JTextArea(personaje.biografia, 2, 30);
        biografia.setEditable(false);
        biografia.setLineWrap(true);
        biografia.setWrapStyleWord(true);
        biografia.setOpaque(false);
        biografia.setForeground(new Color(200, 204, 220));

        JPanel datos = new JPanel(new BorderLayout(0, 6));
        datos.setOpaque(false);
        datos.add(atributos, BorderLayout.NORTH);
        datos.add(biografia, BorderLayout.CENTER);
        ficha.add(datos, BorderLayout.CENTER);
        return ficha;
    }

    private static JProgressBar crearBarraAtributo(String nombre, int valor) {
        JProgressBar barra = new JProgressBar(0, ATRIBUTO_MAXIMO);
        barra.setValue(valor);
        barra.setStringPainted(true);
        barra.setString(nombre + ": " + valor);
        barra.setForeground(Estilo.ACENTO);
        barra.setBackground(new Color(10, 12, 20));
        barra.setMaximumSize(new Dimension(300, 18));
        barra.setAlignmentX(0f);
        return barra;
    }
}
