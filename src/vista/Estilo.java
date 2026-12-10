package vista;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import modelo.Personaje;

/** Colores, botones e imagenes comunes a toda la vista. */
public class Estilo {

    public static final Color FONDO = new Color(20, 22, 31);
    public static final Color TARJETA = new Color(34, 38, 55);
    public static final Color ACENTO = new Color(255, 180, 0);
    public static final Color BORDE = new Color(58, 64, 96);
    public static final Color VERDE = new Color(46, 204, 113);
    public static final Color ROJO = new Color(230, 57, 70);
    public static final Color TEXTO_SUAVE = new Color(154, 160, 184);

    /** Alto en pixeles del sprite mas alto; sirve para escalar a todos los luchadores por igual. */
    private static final double ALTO_REFERENCIA = 120.0;

    /** Imagenes ya leidas, para no cargar el mismo archivo muchas veces. */
    private static final Map<String, BufferedImage> imagenesCargadas = new HashMap<String, BufferedImage>();

    public static JButton boton(String texto, boolean grande, ActionListener accion) {
        JButton boton = new JButton(texto);
        if (grande) {
            boton.setFont(new Font("SansSerif", Font.BOLD, 18));
            boton.setBackground(new Color(200, 30, 45));
        } else {
            boton.setFont(new Font("SansSerif", Font.BOLD, 14));
            boton.setBackground(TARJETA);
        }
        boton.setForeground(Color.WHITE);
        boton.setOpaque(true);
        boton.setFocusPainted(false);
        boton.setBorder(BorderFactory.createLineBorder(BORDE, 2));
        boton.addActionListener(accion);
        return boton;
    }

    /** Lee una imagen de la carpeta img (ej. ken_0.png); devuelve null si no existe. */
    private static BufferedImage cargarImagen(String archivo) {
        if (!imagenesCargadas.containsKey(archivo)) {
            BufferedImage imagen = null;
            try {
                imagen = ImageIO.read(Estilo.class.getResource("/img/" + archivo));
            } catch (Exception e) {
                // si no se encuentra, la imagen queda vacia
            }
            imagenesCargadas.put(archivo, imagen);
        }
        return imagenesCargadas.get(archivo);
    }

    /**
     * Imagen del personaje dentro de un cuadrado lado x lado, centrada y apoyada en el suelo.
     * estado: 0 sano, 1 herido, 2 muy herido. El sprite mira a la derecha (voltear lo gira).
     * Si falta la imagen del estado se usa la del estado 0; si tampoco existe, se dibuja un cuadro con la inicial.
     */
    private static BufferedImage imagenPersonaje(Personaje personaje, int lado, int estado, boolean voltear) {
        BufferedImage origen = cargarImagen(personaje.clave() + "_" + estado + ".png");
        if (origen == null) {
            origen = cargarImagen(personaje.clave() + "_0.png");
        }
        BufferedImage resultado = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = resultado.createGraphics();
        if (origen != null) {
            dibujarSprite(g, origen, lado, voltear);
        } else {
            dibujarMarcador(g, personaje, lado);
        }
        g.dispose();
        return resultado;
    }

    /** Sustituto de una imagen que no existe: un cuadro con la inicial del personaje. */
    private static void dibujarMarcador(Graphics2D g, Personaje personaje, int lado) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(BORDE);
        g.fillRoundRect(lado / 4, lado / 5, lado / 2, lado * 4 / 5, 16, 16);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, lado / 3));
        FontMetrics medidas = g.getFontMetrics();
        String inicial = personaje.nombre.substring(0, 1);
        g.drawString(inicial, (lado - medidas.stringWidth(inicial)) / 2, lado / 2 + medidas.getAscent() / 3);
    }

    private static void dibujarSprite(Graphics2D g, BufferedImage sprite, int lado, boolean voltear) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        // se mantiene la proporcion y nunca se sale del cuadrado
        double escala = Math.min(lado / ALTO_REFERENCIA,
                Math.min((double) lado / sprite.getWidth(), (double) lado / sprite.getHeight()));
        int ancho = (int) Math.round(sprite.getWidth() * escala);
        int alto = (int) Math.round(sprite.getHeight() * escala);
        int x = (lado - ancho) / 2;
        int y = lado - alto;
        if (voltear) {
            g.drawImage(sprite, x + ancho, y, x, y + alto, 0, 0, sprite.getWidth(), sprite.getHeight(), null);
        } else {
            g.drawImage(sprite, x, y, x + ancho, y + alto, 0, 0, sprite.getWidth(), sprite.getHeight(), null);
        }
    }

    /** Icono normal del personaje. */
    public static Icon icono(Personaje personaje, int lado, int estado, boolean voltear) {
        return new ImageIcon(imagenPersonaje(personaje, lado, estado, voltear));
    }

    /** Icono casi transparente para los personajes bloqueados. */
    public static Icon iconoBloqueado(Personaje personaje, int lado) {
        BufferedImage imagen = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
        g.drawImage(imagenPersonaje(personaje, lado, 0, false), 0, 0, null);
        g.dispose();
        return new ImageIcon(imagen);
    }

    /** Icono del luchador derrotado: muy herido y tachado con una X roja. */
    public static Icon iconoKO(Personaje personaje, int lado, boolean voltear) {
        BufferedImage imagen = imagenPersonaje(personaje, lado, 2, voltear);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(ROJO);
        g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int margen = lado / 6;
        g.drawLine(margen, margen, lado - margen, lado - margen);
        g.drawLine(lado - margen, margen, margen, lado - margen);
        g.dispose();
        return new ImageIcon(imagen);
    }
}
