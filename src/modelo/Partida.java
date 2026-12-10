package modelo;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

/** Progreso del jugador: personajes desbloqueados, modo historia y estadisticas. */
public class Partida {

    private static final int NUMERO_INICIALES = 5;
    private static final int VICTORIAS_PARA_JEFE = 5;

    /** Personajes desbloqueados para siempre (se guardan en disco). */
    private final Set<Integer> desbloqueadosPermanentes = new TreeSet<Integer>();
    /** Rivales derrotados en la partida actual: estan disponibles hasta salir del modo historia. */
    private final ArrayList<Integer> derrotadosEnPartida = new ArrayList<Integer>();
    /** Rivales ya enfrentados desde que se eligio el luchador actual. */
    private final ArrayList<Integer> rivalesEnfrentados = new ArrayList<Integer>();
    /** Estadisticas de cada personaje; la posicion en el array es su id (se guardan en disco). */
    private final int[] victorias = new int[Personaje.TODOS.length];
    private final int[] derrotas = new int[Personaje.TODOS.length];

    private final Random generadorAleatorio = new Random();
    private final File ficheroGuardado = new File(System.getProperty("user.home"), "sf_beta_save.properties");

    private int luchadorElegido;
    private int victoriasHistoria;

    public Partida() {
        for (int id = 0; id < NUMERO_INICIALES; id++) {
            desbloqueadosPermanentes.add(id);
        }
        cargar();
    }

    // ---------- persistencia ----------
    private void cargar() {
        try {
            if (!ficheroGuardado.exists()) {
                return;
            }
            Properties datos = new Properties();
            FileReader lector = new FileReader(ficheroGuardado);
            datos.load(lector);
            lector.close();

            for (String texto : datos.getProperty("desbloqueados", "").split(",")) {
                if (!texto.trim().isEmpty()) {
                    desbloqueadosPermanentes.add(Integer.parseInt(texto.trim()));
                }
            }
            for (int id = 0; id < victorias.length; id++) {
                victorias[id] = Integer.parseInt(datos.getProperty("victorias." + id, "0"));
                derrotas[id] = Integer.parseInt(datos.getProperty("derrotas." + id, "0"));
            }
        } catch (Exception e) {
            // sin partida guardada o fichero corrupto: se usan los valores iniciales
        }
    }

    private void guardar() {
        try {
            StringBuilder desbloqueados = new StringBuilder();
            for (Integer id : desbloqueadosPermanentes) {
                desbloqueados.append(id).append(',');
            }
            Properties datos = new Properties();
            datos.setProperty("desbloqueados", desbloqueados.toString());
            for (int id = 0; id < victorias.length; id++) {
                datos.setProperty("victorias." + id, String.valueOf(victorias[id]));
                datos.setProperty("derrotas." + id, String.valueOf(derrotas[id]));
            }
            FileWriter escritor = new FileWriter(ficheroGuardado);
            datos.store(escritor, "Street Fighter Beta");
            escritor.close();
        } catch (Exception e) {
            // si no se puede guardar, el juego sigue funcionando
        }
    }

    // ---------- consultas ----------
    public int getLuchadorElegido() { return luchadorElegido; }
    public int getVictoriasHistoria() { return victoriasHistoria; }
    public int getNumeroDesbloqueadosEnPartida() { return derrotadosEnPartida.size(); }
    public int getVictorias(int idPersonaje) { return victorias[idPersonaje]; }
    public int getDerrotas(int idPersonaje) { return derrotas[idPersonaje]; }

    public boolean estaDisponible(int idPersonaje) {
        return desbloqueadosPermanentes.contains(idPersonaje) || derrotadosEnPartida.contains(idPersonaje);
    }

    public boolean esCombateContraJefe() {
        return victoriasHistoria >= VICTORIAS_PARA_JEFE;
    }

    /** El jefe final es M.Bison; si juegas con M.Bison, el jefe es Ryu. */
    public int getIdJefe() {
        if (luchadorElegido == Personaje.ID_BISON) {
            return Personaje.ID_RYU;
        }
        return Personaje.ID_BISON;
    }

    // ---------- estadisticas ----------
    /** Se llama al acabar cualquier combate (historia o enfrentamiento). */
    public void registrarResultado(int idPersonaje, boolean victoria) {
        if (victoria) {
            victorias[idPersonaje]++;
        } else {
            derrotas[idPersonaje]++;
        }
        guardar();
    }

    // ---------- modo historia ----------
    public void nuevaHistoria() {
        derrotadosEnPartida.clear();
    }

    public void elegirLuchador(int idPersonaje) {
        luchadorElegido = idPersonaje;
        victoriasHistoria = 0;
        rivalesEnfrentados.clear();
    }

    /** Devuelve el id del siguiente rival (aleatorio, o el jefe al final). */
    public int siguienteRival() {
        int idRival;
        if (esCombateContraJefe()) {
            idRival = getIdJefe();
        } else {
            ArrayList<Integer> candidatos = new ArrayList<Integer>();
            for (Personaje personaje : Personaje.TODOS) {
                boolean esValido = personaje.id != luchadorElegido && personaje.id != getIdJefe()
                        && !rivalesEnfrentados.contains(personaje.id);
                if (esValido) {
                    candidatos.add(personaje.id);
                }
            }
            idRival = candidatos.get(generadorAleatorio.nextInt(candidatos.size()));
        }
        rivalesEnfrentados.add(idRival);
        return idRival;
    }

    public void registrarVictoria(int idRival) {
        victoriasHistoria++;
        if (!estaDisponible(idRival)) {
            derrotadosEnPartida.add(idRival);
        }
    }

    public void registrarDerrota() {
        victoriasHistoria = 0;
    }

    /** Se vence al jefe: tu luchador y el jefe quedan desbloqueados para siempre. */
    public void completarHistoria() {
        desbloqueadosPermanentes.add(luchadorElegido);
        desbloqueadosPermanentes.add(getIdJefe());
        guardar();
    }
}
