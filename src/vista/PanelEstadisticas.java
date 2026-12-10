package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import modelo.Partida;
import modelo.Personaje;

/** Tabla con las victorias y derrotas de cada luchador. */
public class PanelEstadisticas extends JPanel {

    public PanelEstadisticas(Partida partida, ActionListener alVolver) {
        setLayout(new BorderLayout(10, 10));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel titulo = new JLabel("<html><div style='text-align:center'>Estadísticas"
                + "<br><span style='font-size:13px;color:#c8ccdc'>Resultados de todos tus combates</span></div></html>",
                SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(Estilo.ACENTO);
        add(titulo, BorderLayout.NORTH);

        JScrollPane desplazamiento = new JScrollPane(crearTabla(partida));
        desplazamiento.getViewport().setBackground(Estilo.TARJETA);
        add(desplazamiento, BorderLayout.CENTER);

        add(Estilo.boton("< Volver", false, alVolver), BorderLayout.SOUTH);
    }

    private JTable crearTabla(Partida partida) {
        String[] columnas = {"Luchador", "Combates", "Victorias", "Derrotas", "% victorias"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        for (Personaje personaje : Personaje.TODOS) {
            int victorias = partida.getVictorias(personaje.id);
            int derrotas = partida.getDerrotas(personaje.id);
            int combates = victorias + derrotas;
            String porcentaje = "-";
            if (combates > 0) {
                porcentaje = (100 * victorias / combates) + " %";
            }
            modelo.addRow(new String[] {personaje.nombre, String.valueOf(combates), String.valueOf(victorias),
                    String.valueOf(derrotas), porcentaje});
        }

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tabla.setBackground(Estilo.TARJETA);
        tabla.setForeground(Color.WHITE);
        tabla.setGridColor(Estilo.BORDE);
        tabla.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        tabla.getTableHeader().setBackground(Estilo.FONDO);
        tabla.getTableHeader().setForeground(Estilo.ACENTO);

        // Todas las celdas centradas
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.setDefaultRenderer(Object.class, centrado);
        return tabla;
    }
}
