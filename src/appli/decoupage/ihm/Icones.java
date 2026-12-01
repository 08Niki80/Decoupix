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

	private Icones() {}


	/* ----------------- */
	/*  Méthodes         */
	/* ----------------- */
	/**
	 * Curseur de souris de l'outil.
	 * Point actif = pixel qui "clique", en proportion de la taille de l'image
	 * (0, 0 = coin haut gauche ; 0.5, 0.5 = centre ; 0, 1 = coin bas gauche).
	 */
	public static Cursor curseur( Outil outil )
	{
		return switch ( outil )
		{
			case PIPETTE -> Icones.creerCurseur( "pipette.png"  , 0.0, 1.0, Cursor.CROSSHAIR_CURSOR );   // pointe en bas à gauche
			case POT     -> Icones.creerCurseur( "pot.png"      , 0.0, 1.0, Cursor.HAND_CURSOR      );   // goutte en bas à gauche
			case MAIN    -> Icones.creerCurseur( "main.png"     , 0.5, 0.5, Cursor.HAND_CURSOR      );   // centre
			default      -> Icones.creerCurseur( "selection.png", 0.5, 0.5, Cursor.CROSSHAIR_CURSOR );   // centre du viseur
		};
	}

	/** Curseur pendant qu'on déplace l'image (main fermée). */
	public static Cursor curseurMainFermee()
	{
		return Icones.creerCurseur( "main_fermee.png", 0.5, 0.5, Cursor.MOVE_CURSOR );
	}

	/** Icône de l'outil pour les boutons (null si l'image manque : le bouton n'a alors que son texte). */
	public static ImageIcon icone( Outil outil )
	{
		BufferedImage image = switch ( outil )
		{
			case PIPETTE -> Icones.charger( "pipette.png"   );
			case POT     -> Icones.charger( "pot.png"       );
			case MAIN    -> Icones.charger( "main.png"      );
			default      -> Icones.charger( "selection.png" );
		};

		if ( image == null ) return null;
		return new ImageIcon( image );
	}

	/** Crée un curseur à partir d'une image du dossier, ou retourne le curseur standard si elle manque. */
	private static Cursor creerCurseur( String nomFichier, double xActif, double yActif, int curseurStandard )
	{
		BufferedImage image = Icones.charger( nomFichier );
		Point         pointActif;

		if ( image == null ) return Cursor.getPredefinedCursor( curseurStandard );

		pointActif = new Point( (int) ( xActif * ( image.getWidth () - 1 ) ),
		                        (int) ( yActif * ( image.getHeight() - 1 ) ) );

		return Toolkit.getDefaultToolkit().createCustomCursor( image, pointActif, nomFichier );
	}

	/** Lit une image du dossier des icônes (null si le fichier n'existe pas ou n'est pas une image). */
	private static BufferedImage charger( String nomFichier )
	{
		File fichier = new File( DOSSIER, nomFichier );

		if ( !fichier.exists() ) return null;

		try
		{
			return ImageIO.read( fichier );
		}
		catch ( Exception e )
		{
			System.out.println( "Icône illisible : " + fichier.getPath() );
			return null;
		}
	}
}
