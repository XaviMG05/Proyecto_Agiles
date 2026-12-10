package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import modelo.Personaje;
import vista.PanelAyuda;
import vista.PanelMenu;
import vista.PanelSeleccion;
import vista.Ventana;

/** Controla el flujo entre pantallas y los modos de juego. */
public class Controlador {

    private final Ventana ventana;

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
        ActionListener alElegirHistoria = null;
        ActionListener alElegirEnfrentamiento = null;
        ActionListener alElegirPersonajes = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                mostrarPersonajes();
            }
        };
        ActionListener alElegirEstadisticas = null;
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
}