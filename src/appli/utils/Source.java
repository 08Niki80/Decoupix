package appli.utils;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * Image manipulée pixel par pixel, toujours stockée en ARGB
 * (une image à palette est recopiée pixel par pixel au chargement).
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Source
{
	private static final int NB_COTES_ELLIPSE = 180;

	private BufferedImage biSource;
	private int           largeur;
	private int           hauteur;


	/* Charge le fichier image (biSource reste null si le fichier n'est pas une image lisible). */
	public Source( String sFic )
	{
		BufferedImage bi;

		try
		{
			bi = ImageIO.read( new File( sFic ) );

			this.biSource = new BufferedImage( bi.getWidth(), bi.getHeight(), BufferedImage.TYPE_INT_ARGB );
			for ( int x = 0; x < bi.getWidth(); x++ )
				for ( int y = 0; y < bi.getHeight(); y++ )
					this.biSource.setRGB( x, y, bi.getRGB( x, y ) );

			this.largeur = this.biSource.getWidth ();
			this.hauteur = this.biSource.getHeight();
		}
		catch ( Exception e )
		{
			System.out.println( "Image illisible : " + sFic );
		}
	}

	/* Image vide et transparente. */
	public Source( int largeur, int hauteur )
	{
		this.biSource = new BufferedImage( largeur, hauteur, BufferedImage.TYPE_INT_ARGB );
		this.largeur  = largeur;
		this.hauteur  = hauteur;
	}


	public BufferedImage getImage  () { return this.biSource; }
	public Integer       getLargeur() { return this.largeur;  }
	public Integer       getHauteur() { return this.hauteur;  }

	/* Couleur RGB du pixel, sans la transparence (null hors de l'image). */
	public Integer getCouleur( int x, int y )
	{
		if ( !this.dansImage( x, y ) ) return null;

		return this.biSource.getRGB( x, y ) & 0x00FFFFFF;
	}

	/* Couleur ARGB du pixel, avec la transparence (null hors de l'image). */
	public Integer getCouleurARGB( int x, int y )
	{
		if ( !this.dansImage( x, y ) ) return null;

		return this.biSource.getRGB( x, y );
	}

	/* Une couleur sans transparence (alpha à 0) est rendue opaque. */
	public boolean setCouleur( int x, int y, int couleur )
	{
		if ( !this.dansImage( x, y ) ) return false;

		if ( ( couleur & 0xFF000000 ) == 0 ) couleur = couleur | 0xFF000000;

		this.biSource.setRGB( x, y, couleur );
		return true;
	}

	private boolean dansImage( int x, int y )
	{
		return x >= 0 && x < this.largeur && y >= 0 && y < this.hauteur;
	}

	/* Copie du rectangle qui commence en (xDep, yDep), comme TP3 Extraire. */
	public Source extraire( int xDep, int yDep, int largeur, int hauteur )
	{
		Source zone = new Source( largeur, hauteur );

		for ( int x = 0; x < largeur; x++ )
			for ( int y = 0; y < hauteur; y++ )
				zone.biSource.setRGB( x, y, this.biSource.getRGB( x + xDep, y + yDep ) );

		return zone;
	}

	public Source copier()
	{
		return this.extraire( 0, 0, this.largeur, this.hauteur );
	}

	/* Nouvelle taille : chaque pixel prend la couleur du pixel correspondant (règle de trois). */
	public Source redimensionner( int largeur, int hauteur )
	{
		Source cible = new Source( largeur, hauteur );

		for ( int x = 0; x < largeur; x++ )
			for ( int y = 0; y < hauteur; y++ )
				cible.biSource.setRGB( x, y, this.biSource.getRGB( x * this.largeur / largeur, y * this.hauteur / hauteur ) );

		return cible;
	}

	/* Recopie par-dessus les pixels non transparents de l'autre source (la partie qui dépasse est ignorée). */
	public void superposer( Source autre )
	{
		for ( int x = 0; x < Math.min( this.largeur, autre.largeur ); x++ )
			for ( int y = 0; y < Math.min( this.hauteur, autre.hauteur ); y++ )
				if ( ( autre.biSource.getRGB( x, y ) & 0xFF000000 ) != 0 )
					this.biSource.setRGB( x, y, autre.biSource.getRGB( x, y ) );
	}

	/* Copie dont la transparence de chaque pixel est multipliée par opacite / 100 (0 : invisible, 100 : inchangée). */
	public Source avecOpacite( int opacite )
	{
		Source copie = new Source( this.largeur, this.hauteur );
		Color  coul;

		for ( int x = 0; x < this.largeur; x++ )
			for ( int y = 0; y < this.hauteur; y++ )
			{
				coul = new Color( this.biSource.getRGB( x, y ), true );
				coul = new Color( coul.getRed(), coul.getGreen(), coul.getBlue(), coul.getAlpha() * opacite / 100 );

				copie.biSource.setRGB( x, y, coul.getRGB() );
			}

		return copie;
	}

	/* Carré de côté epaisseur centré sur (x, y). Couleur ARGB : opaque pour dessiner, 0 pour gommer. */
	public void tracerPoint( int x, int y, int couleurARGB, int epaisseur )
	{
		int xPixel, yPixel;

		for ( int i = 0; i < epaisseur; i++ )
			for ( int j = 0; j < epaisseur; j++ )
			{
				xPixel = x - epaisseur / 2 + i;
				yPixel = y - epaisseur / 2 + j;

				if ( this.dansImage( xPixel, yPixel ) ) this.biSource.setRGB( xPixel, yPixel, couleurARGB );
			}
	}

	/* Avance d'un pixel sur le plus grand écart ; l'autre coordonnée suit par une règle de trois. */
	public void tracerLigne( int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		int nbPas = Math.max( 1, Math.max( Math.abs( x2 - x1 ), Math.abs( y2 - y1 ) ) );

		for ( int i = 0; i <= nbPas; i++ )
			this.tracerPoint( x1 + ( x2 - x1 ) * i / nbPas, y1 + ( y2 - y1 ) * i / nbPas, couleurARGB, epaisseur );
	}

	public void tracerRectangle( int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		this.tracerLigne( x1, y1, x2, y1, couleurARGB, epaisseur );
		this.tracerLigne( x2, y1, x2, y2, couleurARGB, epaisseur );
		this.tracerLigne( x2, y2, x1, y2, couleurARGB, epaisseur );
		this.tracerLigne( x1, y2, x1, y1, couleurARGB, epaisseur );
	}

	/* Ellipse inscrite dans le rectangle (x1, y1) - (x2, y2), tracée comme un polygone de petits segments. */
	public void tracerEllipse( int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		double centreX = ( x1 + x2 ) / 2.0;
		double centreY = ( y1 + y2 ) / 2.0;
		double rayonX  = Math.abs( x2 - x1 ) / 2.0;
		double rayonY  = Math.abs( y2 - y1 ) / 2.0;
		int    xAvant  = (int) Math.round( centreX + rayonX );
		int    yAvant  = (int) Math.round( centreY );
		int    x, y;
		double angle;

		for ( int i = 1; i <= NB_COTES_ELLIPSE; i++ )
		{
			angle = 2 * Math.PI * i / NB_COTES_ELLIPSE;
			x     = (int) Math.round( centreX + rayonX * Math.cos( angle ) );
			y     = (int) Math.round( centreY + rayonY * Math.sin( angle ) );

			this.tracerLigne( xAvant, yAvant, x, y, couleurARGB, epaisseur );

			xAvant = x;
			yAvant = y;
		}
	}

	/* Enregistre au format donné ("png" ou "gif"), quelle que soit l'extension du fichier (.png, .calc...). */
	public boolean sauvegarder( String fic, String format )
	{
		try
		{
			return ImageIO.write( this.biSource, format, new File( fic ) );
		}
		catch ( Exception e )
		{
			return false;
		}
	}
}
