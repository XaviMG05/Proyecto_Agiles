package modelo;

/** Datos de un luchador y lista de los 15 luchadores del juego. */
public class Personaje {

    /** Identificadores de Ryu y del jefe final. */
    public static final int ID_RYU = 0;
    public static final int ID_BISON = 14;

    /** Todos los luchadores; la posicion en el array coincide con su id. */
    public static final Personaje[] TODOS = {
        new Personaje(0, "RYU", "Japón", 26, "1,75 m", "85 kg", 30, 29, 31, "Entrenado por Gouken, famoso por su potente Hadoken.", "Ryu sigue su camino en solitario, buscando superarse sin descanso."),
        new Personaje(1, "KEN", "EEUU", 25, "1,75 m", "86 kg", 32, 31, 27, "Rico discípulo de Gouken que quiere superar a Ryu.", "Ken vuelve a casa como campeón, pero sabe que Ryu le espera."),
        new Personaje(2, "GUILE", "EEUU", 42, "1,85 m", "100 kg", 34, 25, 31, "Busca capturar a M.Bison por el asesinato de su amigo Charlie.", "Guile rinde homenaje a Charlie: la justicia por fin llegó."),
        new Personaje(3, "CHUN-LI", "China", 19, "1,65 m", "58 kg", 20, 35, 35, "Agente de la Interpol que busca venganza por la muerte de su padre.", "Chun-Li cierra una herida y vuelve a proteger a los inocentes."),
        new Personaje(4, "HONDA", "Japón", 40, "1,89 m", "170 kg", 40, 20, 30, "Luchador de sumo que quiere demostrar que su estilo es el mejor.", "Honda demuestra al mundo la grandeza del sumo."),
        new Personaje(5, "DHALSIM", "India", 58, "1,76 m", "65 kg", 27, 34, 29, "Pacifista que lucha para recaudar dinero para su aldea.", "Dhalsim vuelve a su aldea con el dinero para reconstruirla."),
        new Personaje(6, "BLANKA", "Brasil", 27, "1,84 m", "98 kg", 29, 34, 27, "Hombre de la selva infectado de clorofila; ataques eléctricos y rodantes.", "Blanka regresa a la selva, su verdadero hogar."),
        new Personaje(7, "VEGA", "España", 24, "1,86 m", "80 kg", 27, 39, 24, "Esgrimista español contratado por Shadaloo, rápido y de potente garra.", "Vega se mira al espejo: el más bello y letal."),
        new Personaje(8, "ZANGIEF", "Rusia", 44, "2,13 m", "160 kg", 38, 22, 30, "Entrena con osos. Lento, pero si te agarra, estás acabado.", "Zangief vuelve a Rusia con el orgullo de su pueblo."),
        new Personaje(9, "DEE JAY", "Jamaica", 31, "1,89 m", "87 kg", 28, 28, 34, "Cantante que busca fama a través de un torneo de lucha.", "Dee Jay ofrece el concierto de su vida en la final."),
        new Personaje(10, "T.HAWK", "México", 39, "2,06 m", "112 kg", 36, 24, 30, "Venga a su pueblo, destruido por M.Bison.", "T.Hawk recupera las tierras de su pueblo."),
        new Personaje(11, "CAMMY", "Reino Unido", 26, "1,68 m", "65 kg", 23, 40, 27, "Agente de Delta Red con lazos misteriosos con M.Bison.", "Cammy descubre un poco más sobre su pasado."),
        new Personaje(12, "BALROG", "EEUU", 35, "1,98 m", "118 kg", 39, 24, 27, "Ex boxeador al servicio de Shadaloo. Lucha solo con los puños.", "Balrog cobra su gran premio y vuelve al ring."),
        new Personaje(13, "SAGAT", "Tailandia", 49, "2,25 m", "150 kg", 37, 31, 22, "Busca venganza contra Ryu por la cicatriz de su pecho.", "Sagat recupera su honor de rey del Muay Thai."),
        new Personaje(14, "M.BISON", "Desconocida", 51, "2,10 m", "115 kg", 34, 32, 34, "Líder de Shadaloo, contrabandista cegado por el poder.", "M.Bison gobierna desde las sombras... hasta la próxima vez.")
    };

    public final int id;
    public final String nombre;
    public final String nacionalidad;
    public final int edad;
    public final String estatura;
    public final String peso;
    public final int potencia;
    public final int velocidad;
    public final int fisico;
    public final String biografia;
    public final String finalHistoria;

    private Personaje(int id, String nombre, String nacionalidad, int edad, String estatura, String peso,
            int potencia, int velocidad, int fisico, String biografia, String finalHistoria) {
        this.id = id;
        this.nombre = nombre;
        this.nacionalidad = nacionalidad;
        this.edad = edad;
        this.estatura = estatura;
        this.peso = peso;
        this.potencia = potencia;
        this.velocidad = velocidad;
        this.fisico = fisico;
        this.biografia = biografia;
        this.finalHistoria = finalHistoria;
    }

    /** Clave para buscar las imagenes: ryu, chunli, mbison, deejay... */
    public String clave() {
        return nombre.toLowerCase().replaceAll("[^a-z]", "");
    }
}
