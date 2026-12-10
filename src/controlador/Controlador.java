package controlador;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import vista.PanelAyuda;
import vista.PanelMenu;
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
        ActionListener alElegirPersonajes = null;
        ActionListener alElegirEstadisticas = null;
        ActionListener alElegirAyuda = new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                ventana.mostrar(new PanelAyuda(alVolverAlMenu()));
                }
};
ventana.mostrar(new PanelMenu(alElegirHistoria, 
alElegirEnfrentamiento, alElegirPersonajes,
alElegirEstadisticas, alElegirAyuda));
}
}