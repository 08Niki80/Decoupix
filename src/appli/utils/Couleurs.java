package appli.utils;

import java.awt.Color;

/**
 * Affichage des couleurs dans les boutons et labels, commun aux modes Découpe et Calque
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Couleurs
{
	/* Code de la couleur, par exemple "#FF0000" pour du rouge. */
	public static String texte( Color couleur )
	{
		return String.format( "#%06X", couleur.getRGB() & 0xFFFFFF );
	}

	/*
	 * Couleur du texte à écrire sur ce fond pour qu'il reste lisible :
	 * blanc sur une couleur sombre, noir sur une couleur claire (luminance du TP2).
	 */
	public static Color contraste( Color couleur )
	{
		int luminance = (int) ( couleur.getRed() * 0.299 + couleur.getGreen() * 0.587 + couleur.getBlue() * 0.114 );

		if ( luminance < 128 ) return Color.WHITE;

		return Color.BLACK;
	}
}
