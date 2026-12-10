package vista;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import modelo.Combate;
import modelo.Personaje;

/**
 * Pantalla del combate. Muestra el estado del modelo Combate.
 * Debajo de la arena hay una zona de botones que cambia segun el momento:
 * acciones del combate, confirmacion para abandonar o resultado final.
 */
public class PanelCombate extends JPanel {

    /** Avisa al controlador de lo que ocurre en el combate. */
    public interface Listener {
        /** El combate acaba (K.O.). Sirve para guardar las estadisticas. */
        void alAcabar(boolean victoria);

        /** Boton principal del modo historia (continuar o elegir otro luchador). */
        void alContinuar(boolean victoria);

        /** Boton "Reiniciar combate" del modo enfrentamiento. */
        void alReiniciar();

        /** Volver al menu principal. */
        void alSalir();
    }

    private static final int LADO_IMAGEN = 170;

    // Nombres de las tres zonas de botones (las usa el CardLayout)
    private static final String ACCIONES = "acciones";
    private static final String CONFIRMAR = "confirmar";
    private static final String RESULTADO = "resultado";

    private final Combate combate;
    private final Listener listener;
    private final boolean modoHistoria;
    private final Personaje jugador;
    private final Personaje rival;

    private final JLabel imagenJugador = new JLabel();
    private final JLabel imagenRival = new JLabel();
    private final JLabel nombreJugador;
    private final JLabel nombreRival;
    private final JLabel marcador = new JLabel("", SwingConstants.CENTER);
    private final JProgressBar barraVidaJugador = crearBarra();
    private final JProgressBar barraEnergiaJugador = crearBarra();
    private final JProgressBar barraVidaRival = crearBarra();
    private final JProgressBar barraEnergiaRival = crearBarra();
    private final JTextArea registro = new JTextArea(6, 40);

    private final CardLayout cartas = new CardLayout();
    private final JPanel zonaBotones = new JPanel(cartas);
    private final JPanel botonesResultado = new JPanel(new GridLayout(1, 2, 8, 0));

    /** Es false mientras se pide confirmacion o cuando el combate ya ha acabado. */
    private boolean puedeActuar = true;

    public PanelCombate(Combate combate, Listener listener, boolean modoHistoria) {
        this.combate = combate;
        this.listener = listener;
        this.modoHistoria = modoHistoria;
        this.jugador = combate.getJugador();
        this.rival = combate.getRival();
        setLayout(new BorderLayout(8, 8));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        nombreJugador = crearEtiquetaNombre(jugador.nombre);
        nombreRival = crearEtiquetaNombre(rival.nombre);
        imagenJugador.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        imagenRival.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        marcador.setFont(new Font("SansSerif", Font.BOLD, 44));
        marcador.setForeground(Estilo.ACENTO);

        add(crearArena(), BorderLayout.CENTER);
        add(crearZonaInferior(), BorderLayout.SOUTH);

        asignarTecla("ATACAR", KeyEvent.VK_A, Combate.Accion.ATACAR);
        asignarTecla("DEFENDER", KeyEvent.VK_D, Combate.Accion.DEFENDER);
        asignarTecla("DESCANSAR", KeyEvent.VK_R, Combate.Accion.DESCANSAR);

        actualizarPantalla();
        escribirEnRegistro("¡Comienza el combate: " + jugador.nombre + " vs " + rival.nombre + "!");
    }

    // ---------- construccion de la interfaz ----------
    private JPanel crearArena() {
        JPanel arena = new JPanel(new GridLayout(1, 3, 10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(39, 64, 107), 0, getHeight(), new Color(150, 80, 55)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        arena.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        arena.add(crearPanelLuchador(nombreJugador, imagenJugador, barraVidaJugador, barraEnergiaJugador));
        arena.add(marcador);
        arena.add(crearPanelLuchador(nombreRival, imagenRival, barraVidaRival, barraEnergiaRival));
        return arena;
    }

    private static JProgressBar crearBarra() {
        JProgressBar barra = new JProgressBar(0, 100);
        barra.setStringPainted(true);
        barra.setBackground(new Color(10, 12, 20));
        barra.setMaximumSize(new Dimension(280, 24));
        barra.setAlignmentX(0.5f);
        return barra;
    }

    private static JLabel crearEtiquetaNombre(String texto) {
        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setFont(new Font("SansSerif", Font.BOLD, 20));
        etiqueta.setForeground(Color.WHITE);
        etiqueta.setAlignmentX(0.5f);
        return etiqueta;
    }

    private static JPanel crearPanelLuchador(JLabel nombre, JLabel imagen, JProgressBar barraVida,
            JProgressBar barraEnergia) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        imagen.setAlignmentX(0.5f);
        panel.add(nombre);
        panel.add(imagen);
        panel.add(barraVida);
        panel.add(barraEnergia);
        return panel;
    }

    /** Parte de abajo: zona de botones (arriba) y registro de lo que va pasando (abajo). */
    private JPanel crearZonaInferior() {
        zonaBotones.setOpaque(false);
        zonaBotones.setPreferredSize(new Dimension(100, 56));
        zonaBotones.add(crearBotonesAcciones(), ACCIONES);
        zonaBotones.add(crearBotonesConfirmar(), CONFIRMAR);
        zonaBotones.add(botonesResultado, RESULTADO);

        registro.setEditable(false);
        registro.setBackground(new Color(10, 12, 20));
        registro.setForeground(new Color(220, 224, 240));
        registro.setLineWrap(true);
        registro.setWrapStyleWord(true);

        JPanel zonaInferior = new JPanel(new BorderLayout(6, 6));
        zonaInferior.setOpaque(false);
        zonaInferior.add(zonaBotones, BorderLayout.NORTH);
        zonaInferior.add(new JScrollPane(registro), BorderLayout.CENTER);
        zonaInferior.setPreferredSize(new Dimension(100, 220));
        return zonaInferior;
    }

    private JPanel crearBotonesAcciones() {
        ActionListener alAbandonar = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                puedeActuar = false;
                cartas.show(zonaBotones, CONFIRMAR);
            }
        };
        JPanel panel = new JPanel(new GridLayout(1, 4, 8, 0));
        panel.setOpaque(false);
        panel.add(Estilo.boton("Atacar (A)", true, crearAccion(Combate.Accion.ATACAR)));
        panel.add(Estilo.boton("Defender (D)", false, crearAccion(Combate.Accion.DEFENDER)));
        panel.add(Estilo.boton("Descansar (R)", false, crearAccion(Combate.Accion.DESCANSAR)));
        panel.add(Estilo.boton("Abandonar", false, alAbandonar));
        return panel;
    }

    /** Pregunta antes de abandonar para no perder el combate por un click sin querer. */
    private JPanel crearBotonesConfirmar() {
        ActionListener alSalir = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                listener.alSalir();
            }
        };
        ActionListener alSeguir = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                puedeActuar = true;
                cartas.show(zonaBotones, ACCIONES);
            }
        };
        JLabel pregunta = new JLabel("¿Abandonar el combate?", SwingConstants.CENTER);
        pregunta.setFont(new Font("SansSerif", Font.BOLD, 16));
        pregunta.setForeground(Color.WHITE);

        JPanel panel = new JPanel(new GridLayout(1, 3, 8, 0));
        panel.setOpaque(false);
        panel.add(pregunta);
        panel.add(Estilo.boton("Sí, abandonar", true, alSalir));
        panel.add(Estilo.boton("Seguir luchando", false, alSeguir));
        return panel;
    }

    /** Botones que aparecen al acabar: dependen del modo de juego y de si se ha ganado. */
    private void prepararBotonesResultado(final boolean victoria) {
        ActionListener alContinuar = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                listener.alContinuar(victoria);
            }
        };
        ActionListener alReiniciar = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                listener.alReiniciar();
            }
        };
        ActionListener alSalir = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                listener.alSalir();
            }
        };
        botonesResultado.setOpaque(false);
        botonesResultado.removeAll();
        if (modoHistoria) {
            botonesResultado.add(Estilo.boton(victoria ? "Continuar" : "Elegir otro luchador", true, alContinuar));
        } else {
            botonesResultado.add(Estilo.boton("Reiniciar combate", true, alReiniciar));
        }
        botonesResultado.add(Estilo.boton("Menú principal", false, alSalir));
    }

    private ActionListener crearAccion(final Combate.Accion accion) {
        return new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                jugarTurno(accion);
            }
        };
    }

    private void asignarTecla(String nombre, int tecla, final Combate.Accion accion) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla, 0), nombre);
        getActionMap().put(nombre, new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                jugarTurno(accion);
            }
        });
    }

    // ---------- estado visual ----------
    private static void actualizarBarra(JProgressBar barra, int valor, boolean esVida) {
        int valorVisible = Math.max(0, valor);
        barra.setValue(valorVisible);
        Color color;
        if (esVida) {
            barra.setString("Vida " + valorVisible + "/100");
            if (valorVisible > 50) {
                color = Estilo.VERDE;
            } else if (valorVisible > 25) {
                color = new Color(241, 196, 15);
            } else {
                color = Estilo.ROJO;
            }
        } else {
            barra.setString("Energía " + valorVisible + "/100");
            if (valorVisible > 50) {
                color = new Color(59, 156, 255);
            } else if (valorVisible > 25) {
                color = new Color(230, 126, 34);
            } else {
                color = Estilo.ROJO;
            }
        }
        barra.setForeground(color);
    }

    /** 0 sano, 1 herido, 2 muy herido. */
    private static int estadoDeLaImagen(int vida) {
        if (vida > 60) {
            return 0;
        }
        if (vida > 30) {
            return 1;
        }
        return 2;
    }

    /** Imagen del luchador segun su vida; si ha muerto sale tachado. */
    private static Icon iconoLuchador(Personaje personaje, int vida, boolean voltear) {
        if (vida <= 0) {
            return Estilo.iconoKO(personaje, LADO_IMAGEN, voltear);
        }
        return Estilo.icono(personaje, LADO_IMAGEN, estadoDeLaImagen(vida), voltear);
    }

    private void actualizarPantalla() {
        int vidaJugador = combate.getVidaJugador();
        int vidaRival = combate.getVidaRival();
        actualizarBarra(barraVidaJugador, vidaJugador, true);
        actualizarBarra(barraEnergiaJugador, combate.getEnergiaJugador(), false);
        actualizarBarra(barraVidaRival, vidaRival, true);
        actualizarBarra(barraEnergiaRival, combate.getEnergiaRival(), false);
        imagenJugador.setIcon(iconoLuchador(jugador, vidaJugador, false));
        imagenRival.setIcon(iconoLuchador(rival, vidaRival, true));
        nombreJugador.setText(vidaJugador <= 0 ? jugador.nombre + " - K.O." : jugador.nombre);
        nombreRival.setText(vidaRival <= 0 ? rival.nombre + " - K.O." : rival.nombre);
        if (!combate.isTerminado()) {
            mostrarMarcador("VS", Estilo.ACENTO, 44);
        }
    }

    /** Texto grande del centro de la arena y numero de turnos jugados. */
    private void mostrarMarcador(String titulo, Color color, int tamano) {
        marcador.setFont(new Font("SansSerif", Font.BOLD, tamano));
        marcador.setForeground(color);
        marcador.setText("<html><div style='text-align:center'>" + titulo
                + "<br><span style='font-size:14px'>Turnos: " + combate.getNumeroTurno() + "</span></div></html>");
    }

    /** Marca en rojo la imagen del luchador golpeado durante un instante. */
    private void parpadear(final JLabel imagen) {
        imagen.setBorder(BorderFactory.createLineBorder(Color.RED, 5));
        Timer temporizador = new Timer(250, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                imagen.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            }
        });
        temporizador.setRepeats(false);
        temporizador.start();
    }

    private void escribirEnRegistro(String texto) {
        registro.append(texto + "\n");
        registro.setCaretPosition(registro.getDocument().getLength());
    }

    // ---------- turnos ----------
    private void jugarTurno(Combate.Accion accion) {
        if (!puedeActuar) {
            return;
        }
        combate.jugarTurno(accion);
        for (String mensaje : combate.getMensajes()) {
            escribirEnRegistro(mensaje);
        }
        actualizarPantalla();
        if (combate.getUltimoDanoAlRival() > 0) {
            parpadear(imagenRival);
        }
        if (combate.getUltimoDanoAlJugador() > 0) {
            parpadear(imagenJugador);
        }
        if (combate.isTerminado()) {
            terminarCombate();
        }
    }

    /** Muestra el resultado y el resumen del combate, y cambia los botones. */
    private void terminarCombate() {
        puedeActuar = false;
        boolean victoria = combate.isVictoria();
        listener.alAcabar(victoria);

        if (victoria) {
            mostrarMarcador("¡VICTORIA!", Estilo.VERDE, 30);
        } else {
            mostrarMarcador("DERROTA", Estilo.ROJO, 30);
        }
        escribirEnRegistro("---------- " + (victoria ? "¡VICTORIA!" : "DERROTA") + " ----------");
        escribirEnRegistro("Turnos: " + combate.getNumeroTurno());
        escribirEnRegistro("Daño realizado: " + combate.getDanoRealizado());
        escribirEnRegistro("Daño recibido: " + combate.getDanoRecibido());
        escribirEnRegistro("Golpes bloqueados: " + combate.getGolpesBloqueados());

        prepararBotonesResultado(victoria);
        cartas.show(zonaBotones, RESULTADO);
    }
}
