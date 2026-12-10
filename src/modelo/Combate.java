package modelo;

import java.util.ArrayList;
import java.util.Random;

/** Reglas del combate: jugador contra CPU. No sabe nada de la interfaz. */
public class Combate {

    /** Acciones que puede elegir un luchador en cada turno. */
    public enum Accion { ATACAR, DEFENDER, DESCANSAR }

    private static final int VIDA_INICIAL = 100;
    private static final int ENERGIA_MAXIMA = 100;
    /** La CPU defiende mas a menudo contra rivales con esta potencia o mas. */
    private static final int POTENCIA_ALTA = 34;

    /** Resultado de calcular lo que hace un luchador en un turno. */
    private static class Jugada {
        final Accion accion;
        final int valor;
        final int coste;
        final boolean posible;

        Jugada(Accion accion, int valor, int coste, int energiaDisponible) {
            this.accion = accion;
            this.valor = valor;
            this.coste = coste;
            this.posible = energiaDisponible >= coste;
        }
    }

    private final Personaje jugador;
    private final Personaje rival;
    private final Random generadorAleatorio = new Random();
    private final ArrayList<String> mensajes = new ArrayList<String>();

    private int vidaJugador = VIDA_INICIAL;
    private int energiaJugador = ENERGIA_MAXIMA;
    private int vidaRival = VIDA_INICIAL;
    private int energiaRival = ENERGIA_MAXIMA;
    private int numeroTurno;
    private int danoRealizado;
    private int danoRecibido;
    private int golpesBloqueados;
    private int ultimoDanoAlJugador;
    private int ultimoDanoAlRival;
    private boolean terminado;
    private boolean victoria;

    public Combate(Personaje jugador, Personaje rival) {
        this.jugador = jugador;
        this.rival = rival;
    }

    // ---------- consultas ----------
    public Personaje getJugador() { return jugador; }
    public Personaje getRival() { return rival; }
    public int getVidaJugador() { return vidaJugador; }
    public int getEnergiaJugador() { return energiaJugador; }
    public int getVidaRival() { return vidaRival; }
    public int getEnergiaRival() { return energiaRival; }
    public int getNumeroTurno() { return numeroTurno; }
    public int getDanoRealizado() { return danoRealizado; }
    public int getDanoRecibido() { return danoRecibido; }
    public int getGolpesBloqueados() { return golpesBloqueados; }
    public int getUltimoDanoAlJugador() { return ultimoDanoAlJugador; }
    public int getUltimoDanoAlRival() { return ultimoDanoAlRival; }
    public boolean isTerminado() { return terminado; }
    public boolean isVictoria() { return victoria; }

    /** Mensajes generados en el ultimo turno. */
    public ArrayList<String> getMensajes() { return mensajes; }

    // ---------- reglas ----------
    /** Valor entero aleatorio entre el 50% y el 100% del atributo. */
    private int valorAleatorio(int atributo) {
        int minimo = (int) Math.ceil(atributo / 2.0);
        return minimo + generadorAleatorio.nextInt(atributo - minimo + 1);
    }

    private Jugada calcularJugada(Personaje luchador, int energiaDisponible, Accion accion) {
        switch (accion) {
            case ATACAR: {
                int fuerza = valorAleatorio(luchador.potencia);
                return new Jugada(accion, fuerza, fuerza, energiaDisponible);
            }
            case DEFENDER: {
                int defensa = valorAleatorio(luchador.velocidad);
                int coste = (defensa + 1) / 2; // la mitad redondeada al alza
                return new Jugada(accion, defensa, coste, energiaDisponible);
            }
            default:
                return new Jugada(accion, valorAleatorio(luchador.fisico), 0, energiaDisponible);
        }
    }

    /** IA sencilla de la CPU. */
    private Accion elegirAccionCpu() {
        // Un ataque puede costar hasta su Potencia: si no le llega la energia, descansa
        if (energiaRival < rival.potencia) {
            return Accion.DESCANSAR;
        }
        if (jugador.potencia >= POTENCIA_ALTA && generadorAleatorio.nextDouble() < 0.3) {
            return Accion.DEFENDER;
        }
        double sorteo = generadorAleatorio.nextDouble();
        if (sorteo < 0.7) {
            return Accion.ATACAR;
        }
        if (sorteo < 0.85) {
            return Accion.DEFENDER;
        }
        return Accion.DESCANSAR;
    }

    private int energiaTrasJugada(int energiaActual, Jugada jugada) {
        if (jugada.accion == Accion.DESCANSAR) {
            return Math.min(ENERGIA_MAXIMA, energiaActual + jugada.valor);
        }
        if (jugada.posible) {
            return energiaActual - jugada.coste;
        }
        return energiaActual;
    }

    /** Dano que causa el atacante al defensor en este turno. */
    private int danoCausado(Jugada atacante, Jugada defensor) {
        if (atacante.accion != Accion.ATACAR || !atacante.posible) {
            return 0;
        }
        if (defensor.accion == Accion.DEFENDER && defensor.posible) {
            return Math.max(0, atacante.valor - defensor.valor);
        }
        return atacante.valor;
    }

    private String describir(String nombre, Jugada jugada) {
        if (!jugada.posible) {
            return nombre + " no tiene energía y falla";
        }
        switch (jugada.accion) {
            case DESCANSAR:
                return nombre + " descansa (+" + jugada.valor + " energía)";
            case ATACAR:
                return nombre + " ataca (" + jugada.valor + ")";
            default:
                return nombre + " defiende (" + jugada.valor + ")";
        }
    }

    /** Juega un turno con la accion elegida por el jugador. */
    public void jugarTurno(Accion accionJugador) {
        if (terminado) {
            return;
        }
        mensajes.clear();
        numeroTurno++;
        Jugada jugadaJugador = calcularJugada(jugador, energiaJugador, accionJugador);
        Jugada jugadaRival = calcularJugada(rival, energiaRival, elegirAccionCpu());

        energiaJugador = energiaTrasJugada(energiaJugador, jugadaJugador);
        energiaRival = energiaTrasJugada(energiaRival, jugadaRival);

        int danoAlRival = danoCausado(jugadaJugador, jugadaRival);
        int danoAlJugador = danoCausado(jugadaRival, jugadaJugador);
        vidaRival -= danoAlRival;
        vidaJugador -= danoAlJugador;
        danoRealizado += danoAlRival;
        danoRecibido += danoAlJugador;
        ultimoDanoAlRival = danoAlRival;
        ultimoDanoAlJugador = danoAlJugador;
        if (jugadaRival.accion == Accion.ATACAR && jugadaRival.posible && danoAlJugador == 0) {
            golpesBloqueados++;
        }

        escribirMensajes(jugadaJugador, jugadaRival, danoAlRival, danoAlJugador);
        comprobarFinal(danoAlRival, danoAlJugador);
    }

    private void escribirMensajes(Jugada jugadaJugador, Jugada jugadaRival, int danoAlRival, int danoAlJugador) {
        mensajes.add("Turno " + numeroTurno + ": " + describir(jugador.nombre, jugadaJugador)
                + " | " + describir(rival.nombre, jugadaRival));
        if (danoAlRival > 0) {
            mensajes.add("   -> " + rival.nombre + " pierde " + danoAlRival + " de vida");
        } else if (jugadaJugador.accion == Accion.ATACAR && jugadaJugador.posible) {
            mensajes.add("   -> " + rival.nombre + " bloquea el golpe");
        }
        if (danoAlJugador > 0) {
            mensajes.add("   -> " + jugador.nombre + " pierde " + danoAlJugador + " de vida");
        } else if (jugadaRival.accion == Accion.ATACAR && jugadaRival.posible) {
            mensajes.add("   -> " + jugador.nombre + " bloquea el golpe");
        }
    }

    private void comprobarFinal(int danoAlRival, int danoAlJugador) {
        if (vidaJugador > 0 && vidaRival > 0) {
            return;
        }
        terminado = true;
        if (vidaJugador <= 0 && vidaRival <= 0) {
            // doble K.O.: gana el golpe mas fuerte (o, si empatan, el que tenga mas vida)
            victoria = danoAlRival > danoAlJugador
                    || (danoAlRival == danoAlJugador && vidaRival >= vidaJugador);
        } else {
            victoria = vidaRival <= 0;
        }
    }
}
