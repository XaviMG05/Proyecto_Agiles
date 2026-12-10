package vista;

import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JEditorPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/** Pantalla de ayuda. */
public class PanelAyuda extends JPanel {

    private static final String TEXTO = "<html><body style='font-family:SansSerif;font-size:14px;color:#e8e8f0'>"
            + "<h2 style='color:#ffb400'>Ayuda</h2>"
            + "<p><b>Modo Historia:</b> elige un luchador y vence a 5 rivales aleatorios. Después te espera el jefe "
            + "final, M.Bison (si juegas con M.Bison, el jefe es Ryu). Cada rival derrotado se desbloquea mientras "
            + "dure la partida. Si pierdes, el contador vuelve a 0 y eliges luchador otra vez. Si ganas, verás el final "
            + "del personaje y quedará desbloqueado para siempre.</p>"
            + "<p><b>Enfrentamiento:</b> elige tu luchador y tu rival sin limitaciones. Al acabar puedes "
            + "reiniciar el combate o volver al menú.</p>"
            + "<p><b>Acciones</b> (también con el teclado):</p><ul>"
            + "<li><b>Atacar (A):</b> daño aleatorio entre el 50 % y el 100 % de tu Potencia. Gasta esa misma energía.</li>"
            + "<li><b>Defender (D):</b> valor según Velocidad. Si es mayor que el ataque rival solo recibes la diferencia. "
            + "Gasta la mitad de energía (redondeada al alza).</li>"
            + "<li><b>Descansar (R):</b> recuperas energía según tu Físico, pero quedas indefenso.</li></ul>"
            + "<p><b>Estrategia:</b> si no tienes energía suficiente, tu acción falla y pierdes el turno. "
            + "Descansa a tiempo y defiende cuando el rival tenga mucha Potencia. Atacar sin parar no funciona.</p>"
            + "<p><b>Indicadores:</b> las barras de vida y energía cambian de color (verde, amarillo, rojo) al bajar de "
            + "ciertos umbrales, la cara del luchador se va deteriorando con el daño y el luchador derrotado aparece "
            + "tachado. El registro de abajo cuenta qué ha pasado en cada turno.</p>"
            + "<p><b>Abandonar:</b> te pide confirmación antes de salir del combate.</p>"
            + "<p><b>Estadísticas:</b> guardan las victorias y derrotas de cada luchador, aunque cierres el juego.</p>"
            + "</body></html>";

    public PanelAyuda(ActionListener alVolver) {
        setLayout(new BorderLayout(10, 10));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // El texto HTML se ajusta solo al ancho de la ventana
        JEditorPane texto = new JEditorPane("text/html", TEXTO);
        texto.setEditable(false);
        texto.setBackground(Estilo.FONDO);
        texto.setCaretPosition(0);

        JScrollPane desplazamiento = new JScrollPane(texto);
        desplazamiento.setBorder(null);
        add(desplazamiento, BorderLayout.CENTER);
        add(Estilo.boton("< Volver", false, alVolver), BorderLayout.SOUTH);
    }
}
