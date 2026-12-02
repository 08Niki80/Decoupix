package appli.utils;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import java.awt.Cursor;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Icônes des boutons et curseurs, lues dans le dossier "icones" : lancer java depuis la racine du projet
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Icones
{
	private static final String DOSSIER = "icones";


	/* Null si l'image manque : le bouton garde alors seulement son texte. */
	public static ImageIcon icone( String nomFichier )
	{
		BufferedImage image = Icones.charger( nomFichier );

		if ( image == null ) return null;

		return new ImageIcon( image );
	}

	/* Point actif au centre (viseur) ou en bas à gauche (pointe de la pipette, du crayon...). */
	public static Cursor curseur( String nomFichier, boolean auCentre )
	{
		BufferedImage image = Icones.charger( nomFichier );
		Point         pointActif;

		if ( image == null ) return Cursor.getPredefinedCursor( Cursor.CROSSHAIR_CURSOR );

		if ( auCentre ) pointActif = new Point( image.getWidth() / 2, image.getHeight() / 2 );
		else            pointActif = new Point( 0, image.getHeight() - 1 );

		return Toolkit.getDefaultToolkit().createCustomCursor( image, pointActif, nomFichier );
	}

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
