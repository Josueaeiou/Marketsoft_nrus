package marketsoft.util;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.swing.FontIcon;

import java.awt.Color;

/**
 * Catálogo central de iconos (FontAwesome 5 vía Ikonli). Todas las vistas deben
 * usar esta clase en vez de emojis.
 */
public final class Iconos {

    public static final int SM = 14;
    public static final int MD = 16;
    public static final int LG = 20;
    public static final int XL = 24;

    public static final Color AZUL = new Color(0x1565C0);
    public static final Color VERDE = new Color(0x1B7F3B);
    public static final Color NARANJA = new Color(0xB26A00);
    public static final Color ROJO = new Color(0xC62828);
    public static final Color GRIS = new Color(0x666666);
    public static final Color BLANCO = Color.WHITE;
    public static final Color OSCURO = new Color(0x333333);

    private Iconos() {
    }

    public static FontIcon of(FontAwesomeSolid icon, int size, Color color) {
        return FontIcon.of(icon, size, color != null ? color : OSCURO);
    }

    public static FontIcon azul(FontAwesomeSolid i, int s) {
        return of(i, s, AZUL);
    }

    public static FontIcon verde(FontAwesomeSolid i, int s) {
        return of(i, s, VERDE);
    }

    public static FontIcon naranja(FontAwesomeSolid i, int s) {
        return of(i, s, NARANJA);
    }

    public static FontIcon rojo(FontAwesomeSolid i, int s) {
        return of(i, s, ROJO);
    }

    public static FontIcon gris(FontAwesomeSolid i, int s) {
        return of(i, s, GRIS);
    }

    public static FontIcon blanco(FontAwesomeSolid i, int s) {
        return of(i, s, BLANCO);
    }

    public static FontIcon oscuro(FontAwesomeSolid i, int s) {
        return of(i, s, OSCURO);
    }
}