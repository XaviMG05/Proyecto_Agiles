package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import modelo.Combate;
import modelo.Partida;
import modelo.Personaje;
import vista.PanelAyuda;
import vista.PanelCombate;
import vista.PanelEstadisticas;
import vista.PanelFinal;
import vista.PanelMenu;
import vista.PanelPresentacion;
import vista.PanelSeleccion;
import vista.Ventana;

/** Controla el flujo entre pantallas y los modos de juego. */
public class Controlador {

    private final Ventana ventana;
    private final Partida partida = new Partida();

    public Controlador(Ventana ventana) {
        this.ventana = ventana;
    }

    public void iniciar() {
        mostrarMenu();
    }

    // ---------- menu ----------
    private ActionListener alVolverAlMenu() {
        return new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                mostrarMenu();
            }
        };
    }

    private void mostrarMenu() {
        ActionListener alElegirHistoria = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                empezarHistoria();
            }
        };
        ActionListener alElegirEnfrentamiento = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                empezarEnfrentamiento();
            }
        };
        ActionListener alElegirPersonajes = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                mostrarPersonajes();
            }
        };
        ActionListener alElegirEstadisticas = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ventana.mostrar(new PanelEstadisticas(partida, alVolverAlMenu()));
            }
        };
        ActionListener alElegirAyuda = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ventana.mostrar(new PanelAyuda(alVolverAlMenu()));
            }
        };
        ventana.mostrar(new PanelMenu(alElegirHistoria, alElegirEnfrentamiento, alElegirPersonajes,
                alElegirEstadisticas, alElegirAyuda));
    }

    private boolean[] todosDisponibles() {
        boolean[] disponibles = new boolean[Personaje.TODOS.length];
        for (int i = 0; i < disponibles.length; i++) {
            disponibles[i] = true;
        }
        return disponibles;
    }

    private void mostrarPersonajes() {
        PanelSeleccion.AlConfirmar alVolver = new PanelSeleccion.AlConfirmar() {
            public void confirmar(Personaje elegido) {
                mostrarMenu();
            }
        };
        ventana.mostrar(new PanelSeleccion("Personajes", "Consulta la información de cada luchador",
                todosDisponibles(), alVolver, "Menú principal", alVolverAlMenu()));
    }

    // ---------- enfrentamiento 1 vs 1 ----------
    private void empezarEnfrentamiento() {
        PanelSeleccion.AlConfirmar alElegirJugador = new PanelSeleccion.AlConfirmar() {
            public void confirmar(Personaje jugador) {
                elegirRival(jugador);
            }
        };
        ventana.mostrar(new PanelSeleccion("Elige TU luchador", "Modo Enfrentamiento",
                todosDisponibles(), alElegirJugador, "Siguiente >", alVolverAlMenu()));
    }

    private void elegirRival(final Personaje jugador) {
        PanelSeleccion.AlConfirmar alElegirRival = new PanelSeleccion.AlConfirmar() {
            public void confirmar(Personaje rival) {
                combatir(jugador, rival, false);
            }
        };
        ActionListener alVolverAElegirJugador = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                empezarEnfrentamiento();
            }
        };
        ventana.mostrar(new PanelSeleccion("Elige a tu RIVAL", "Modo Enfrentamiento",
                todosDisponibles(), alElegirRival, "¡LUCHAR!", alVolverAElegirJugador));
    }

    // ---------- combate (sirve para los dos modos) ----------
    private void combatir(final Personaje jugador, final Personaje rival, final boolean esModoHistoria) {
        PanelCombate.Listener listener = new PanelCombate.Listener() {
            public void alAcabar(boolean victoria) {
                partida.registrarResultado(jugador.id, victoria);
            }

            public void alContinuar(boolean victoria) {
                continuarHistoria(victoria, rival);
            }

            public void alReiniciar() {
                combatir(jugador, rival, esModoHistoria);
            }

            public void alSalir() {
                mostrarMenu();
            }
        };
        ventana.mostrar(new PanelCombate(new Combate(jugador, rival), listener, esModoHistoria));
    }

    // ---------- modo historia ----------
    private void empezarHistoria() {
        partida.nuevaHistoria();
        elegirLuchadorHistoria("Elige con quién quieres luchar");
    }

    private void elegirLuchadorHistoria(String mensaje) {
        boolean[] disponibles = new boolean[Personaje.TODOS.length];
        for (int i = 0; i < disponibles.length; i++) {
            disponibles[i] = partida.estaDisponible(i);
        }
        PanelSeleccion.AlConfirmar alElegir = new PanelSeleccion.AlConfirmar() {
            public void confirmar(Personaje elegido) {
                partida.elegirLuchador(elegido.id);
                mostrarSiguienteCombate("Vence a 5 rivales y después al jefe final");
            }
        };
        String nota = mensaje + " · Desbloqueados en esta partida: " + partida.getNumeroDesbloqueadosEnPartida();
        ventana.mostrar(new PanelSeleccion("Elige tu luchador", nota, disponibles, alElegir, "Elegir",
                alVolverAlMenu()));
    }

    private void mostrarSiguienteCombate(String aviso) {
        boolean esJefe = partida.esCombateContraJefe();
        final Personaje jugador = Personaje.TODOS[partida.getLuchadorElegido()];
        final Personaje rival = Personaje.TODOS[partida.siguienteRival()];
        ActionListener alLuchar = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                combatir(jugador, rival, true);
            }
        };
        ventana.mostrar(new PanelPresentacion(partida.getVictoriasHistoria() + 1, esJefe, jugador, rival, aviso,
                alLuchar));
    }

    /** Se llama al pulsar el boton principal al acabar un combate del modo historia. */
    private void continuarHistoria(boolean victoria, Personaje rival) {
        if (!victoria) {
            partida.registrarDerrota();
            elegirLuchadorHistoria("Has perdido: el contador de combates vuelve a 0");
        } else if (partida.esCombateContraJefe()) {
            mostrarFinalHistoria();
        } else {
            partida.registrarVictoria(rival.id);
            mostrarSiguienteCombate("¡Victoria! Desbloqueas a " + rival.nombre + " mientras dure esta partida");
        }
    }

    private void mostrarFinalHistoria() {
        Personaje luchador = Personaje.TODOS[partida.getLuchadorElegido()];
        Personaje jefe = Personaje.TODOS[partida.getIdJefe()];
        partida.completarHistoria();
        ventana.mostrar(new PanelFinal(luchador, jefe, alVolverAlMenu()));
    }
}
