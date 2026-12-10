package vista;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** Menu principal. */
public class PanelMenu extends JPanel {

    public PanelMenu(ActionListener alElegirHistoria, ActionListener alElegirEnfrentamiento,
            ActionListener alElegirPersonajes, ActionListener alElegirEstadisticas,
            ActionListener alElegirAyuda) {
        setLayout(new BorderLayout(10, 24));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(40, 120, 50, 120));

        JLabel titulo = new JLabel("<html><div style='text-align:center'>STREET FIGHTER<br>"
                + "<span style='font-size:12px;color:#9aa0b8'>Versión BETA · simulación de combate</span></div></html>",
                SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 40));
        titulo.setForeground(Estilo.ACENTO);
        add(titulo, BorderLayout.NORTH);

        JPanel botones = new JPanel(new GridLayout(5, 1, 0, 14));
        botones.setOpaque(false);
        botones.add(Estilo.boton("MODO HISTORIA", true, alElegirHistoria));
        botones.add(Estilo.boton("ENFRENTAMIENTO 1 vs 1", true, alElegirEnfrentamiento));
        botones.add(Estilo.boton("PERSONAJES", false, alElegirPersonajes));
        botones.add(Estilo.boton("ESTADÍSTICAS", false, alElegirEstadisticas));
        botones.add(Estilo.boton("AYUDA", false, alElegirAyuda));
        add(botones, BorderLayout.CENTER);
    }
}
