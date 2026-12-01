package appli.decoupage.ihm;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

import java.awt.Cursor;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Icônes des outils, chargées depuis le dossier "icones/" (à la racine du projet, là où on lance java).
 * Elles servent de curseur de souris et d'icône sur les boutons d'outils.
 * Si une image manque, on garde le curseur standard de Java et le bouton n'a pas d'icône.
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
	/* Icône de l'outil pour son bouton (null si l'image manque : le bouton n'a alors que son texte). */
	public static ImageIcon icone( Outil outil )
	{
		BufferedImage image = Icones.charger( outil );

		if ( image == null ) return null;

		return new ImageIcon( image );
	}

	/*
	 * Curseur de la souris pour l'outil.
	 * Le point actif (le pixel qui "clique") est au centre pour la sélection,
	 * et en bas à gauche pour la pointe de la pipette et la goutte du pot.
	 */
	public static Cursor curseur( Outil outil )
	{
		BufferedImage image = Icones.charger( outil );
		Point         pointActif;

		if ( image == null ) return Cursor.getPredefinedCursor( Cursor.CROSSHAIR_CURSOR );

		if ( outil == Outil.SELECTION ) pointActif = new Point( image.getWidth() / 2, image.getHeight() / 2 );
		else                            pointActif = new Point( 0, image.getHeight() - 1 );

		return Toolkit.getDefaultToolkit().createCustomCursor( image, pointActif, outil.name() );
	}

	/* Lit l'image de l'outil dans le dossier des icônes (null si elle manque ou est illisible). */
	private static BufferedImage charger( Outil outil )
	{
		String nomFichier = "selection.png";

		if ( outil == Outil.PIPETTE ) nomFichier = "pipette.png";
		if ( outil == Outil.POT     ) nomFichier = "pot.png";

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
