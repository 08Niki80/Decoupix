package appli.utils;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import java.awt.Cursor;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Icônes des modes Découpe et Calque, chargées depuis le dossier "icones/"
 * (à la racine du projet, là où on lance java). Elles servent d'icône sur les boutons et de curseur de souris.
 * Si une image manque, le bouton n'a pas d'icône et on garde le curseur standard de Java.
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Icones
{
	/* ------------- */
	/*  Constantes   */
	/* ------------- */
	private static final String DOSSIER = "icones";


	/* ----------------- */
	/*  Méthodes         */
	/* ----------------- */
	/* Icône lue dans le dossier des icônes, par exemple "pot.png" (null si l'image manque). */
	public static ImageIcon icone( String nomFichier )
	{
		BufferedImage image = Icones.charger( nomFichier );

		if ( image == null ) return null;

		return new ImageIcon( image );
	}

	/*
	 * Curseur de la souris fait avec une icône.
	 * Le point actif (le pixel qui "clique") est au centre de l'image si auCentre est vrai (viseur de la sélection),
	 * sinon en bas à gauche (pointe de la pipette ou du crayon, goutte du pot).
	 * Si l'image manque, on garde la croix standard de Java.
	 */
	public static Cursor curseur( String nomFichier, boolean auCentre )
	{
		BufferedImage image = Icones.charger( nomFichier );
		Point         pointActif;

		if ( image == null ) return Cursor.getPredefinedCursor( Cursor.CROSSHAIR_CURSOR );

		if ( auCentre ) pointActif = new Point( image.getWidth() / 2, image.getHeight() / 2 );
		else            pointActif = new Point( 0, image.getHeight() - 1 );

		return Toolkit.getDefaultToolkit().createCustomCursor( image, pointActif, nomFichier );
	}

	/* Lit une image du dossier des icônes (null si elle manque ou est illisible). */
	private static BufferedImage charger( String nomFichier )
	{
		try
		{
			return ImageIO.read( new File( DOSSIER, nomFichier ) );
		}
		catch ( Exception e )
		{
			return null;
		}
	}
}
