package appli.decoupage.model;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import appli.utils.PotDePeinture;
import appli.utils.Source;

/**
 * Image à découper : pot de peinture avec annulation, et découpe des imagettes numérotées
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Decoupeur
{
	private Source       source;
	private Source       derniereImagette;
	private int          numeroImagette;
	private List<Source> historique;


	public Decoupeur( String nomFic )
	{
		this.source         = new Source( nomFic );
		this.numeroImagette = 1;
		this.historique     = new ArrayList<Source>();
	}


	public BufferedImage getImage() { return this.source.getImage(); }

	/* Null si hors de l'image. */
	public Integer getCouleur( int x, int y ) { return this.source.getCouleur( x, y ); }

	public BufferedImage getDerniereImagette()
	{
		if ( this.derniereImagette == null ) return null;

		return this.derniereImagette.getImage();
	}


	/* Vrai si au moins un pixel a changé. */
	public boolean remplir( int x, int y, int couleur )
	{
		Source avant = this.source.copier();

		if ( PotDePeinture.remplir( this.source, x, y, couleur ) == 0 ) return false;

		this.historique.add( avant );
		return true;
	}

	/* Faux s'il n'y a rien à annuler. */
	public boolean annuler()
	{
		if ( this.historique.isEmpty() ) return false;

		this.source = this.historique.remove( this.historique.size() - 1 );
		return true;
	}

	/*
	 * Découpe le plus petit rectangle de la sélection qui contient tous les pixels autres que le fond,
	 * le redimensionne si une taille est demandée (largeurDim et hauteurDim > 0), puis l'enregistre au format demandé ("png" ou "gif").
	 */
	public File decouper( int x1, int y1, int x2, int y2, int couleurFond, int largeurDim, int hauteurDim,
	                      String nomBase, int nbZeros, String format, String dossierSortie )
	{
		int    debutX = Math.max( 0, Math.min( x1, x2 ) );
		int    finX   = Math.min( this.source.getLargeur() - 1, Math.max( x1, x2 ) );
		int    debutY = Math.max( 0, Math.min( y1, y2 ) );
		int    finY   = Math.min( this.source.getHauteur() - 1, Math.max( y1, y2 ) );
		int    minX   = Integer.MAX_VALUE;
		int    minY   = Integer.MAX_VALUE;
		int    maxX   = -1;
		int    maxY   = -1;
		Source imagette;

		if ( debutX > finX || debutY > finY ) throw new IllegalArgumentException( "La sélection est en dehors de l'image." );

		for ( int y = debutY; y <= finY; y++ )
			for ( int x = debutX; x <= finX; x++ )
				if ( this.source.getCouleur( x, y ) != ( couleurFond & 0x00FFFFFF ) )
				{
					minX = Math.min( minX, x );
					maxX = Math.max( maxX, x );
					minY = Math.min( minY, y );
					maxY = Math.max( maxY, y );
				}

		if ( maxX < 0 ) throw new IllegalArgumentException( "La sélection ne contient que la couleur de fond." );

		imagette = this.source.extraire( minX, minY, maxX - minX + 1, maxY - minY + 1 );

		if ( largeurDim > 0 && hauteurDim > 0
		  && ( imagette.getLargeur() != largeurDim || imagette.getHauteur() != hauteurDim ) )
			imagette = imagette.redimensionner( largeurDim, hauteurDim );

		this.derniereImagette = imagette;
		return this.sauvegarder( imagette, nomBase, nbZeros, format, dossierSortie );
	}

	/* nomBase + numéro sur nbZeros chiffres + extension : perso001.png, perso002.gif... */
	private File sauvegarder( Source imagette, String nomBase, int nbZeros, String format, String dossierSortie )
	{
		File fichier = new File( dossierSortie, nomBase + String.format( "%0" + nbZeros + "d", this.numeroImagette ) + "." + format );

		if ( !imagette.sauvegarder( fichier.getPath(), format ) ) throw new IllegalStateException( "Impossible d'écrire " + fichier.getPath() );

		this.numeroImagette++;
		return fichier;
	}
}
