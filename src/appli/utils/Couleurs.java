package appli.utils;

import java.awt.Color;

/**
 * Affichage d'une couleur sur un bouton ou un label
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Couleurs
{
	/* "#FF0000" pour du rouge. */
	public static String texte( Color couleur )
	{
		return String.format( "#%06X", couleur.getRGB() & 0xFFFFFF );
	}

	/* Texte blanc sur une couleur sombre, noir sur une couleur claire (luminance du TP2). */
	public static Color contraste( Color couleur )
	{
		int luminance = (int) ( couleur.getRed() * 0.299 + couleur.getGreen() * 0.587 + couleur.getBlue() * 0.114 );

		if ( luminance < 128 ) return Color.WHITE;

		return Color.BLACK;
	}
}
