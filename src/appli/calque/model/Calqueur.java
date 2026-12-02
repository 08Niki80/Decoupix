package appli.calque.model;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import appli.utils.Point;
import appli.utils.Source;

/**
 * Image de fond et ses 3 calques : le premier de la liste est dessiné derrière, le dernier devant
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Calqueur
{
	public static final int NB_CALQUES = 3;

	private Source       source;
	private List<Calque> lstCalques;
	private Source       pressePapier;


	/* Fond lu dans le fichier (getImage() renvoie null si ce n'est pas une image). */
	public Calqueur( String nomFic )
	{
		this.source = new Source( nomFic );

		if ( this.source.getImage() != null ) this.creerCalques();
	}

	/* Fond blanc, quand on ouvre un .calc sans image. */
	public Calqueur( int largeur, int hauteur )
	{
		this.source = new Source( largeur, hauteur );

		for ( int x = 0; x < largeur; x++ )
			for ( int y = 0; y < hauteur; y++ )
				this.source.setCouleur( x, y, 0xFFFFFF );

		this.creerCalques();
	}

	private void creerCalques()
	{
		this.lstCalques = new ArrayList<Calque>();

		for ( int i = 0; i < NB_CALQUES; i++ )
			this.lstCalques.add( new Calque( "Calque " + ( i + 1 ), this.source.getLargeur(), this.source.getHauteur() ) );
	}


	public BufferedImage getImage   () { return this.source.getImage(); }
	public int           getNbCalques() { return this.lstCalques.size(); }

	/* Au moins un calque modifié depuis son dernier enregistrement. */
	public boolean isModifie()
	{
		for ( Calque calque : this.lstCalques )
			if ( calque.isModifie() ) return true;

		return false;
	}

	public String        getNomCalque    ( int num ) { return this.lstCalques.get( num ).getNom();                }
	public boolean       isCalqueVisible ( int num ) { return this.lstCalques.get( num ).isVisible();            }
	public BufferedImage getImageCalque  ( int num ) { return this.lstCalques.get( num ).getAffichage().getImage(); }
	public int           getOpacite      ( int num ) { return this.lstCalques.get( num ).getOpacite();           }
	public Point         getDernierPoint ( int num ) { return this.lstCalques.get( num ).getDernierPoint();      }

	public void setCalqueVisible( int num, boolean visible )
	{
		this.lstCalques.get( num ).setVisible( visible );
	}

	public void setOpacite( int num, int opacite )
	{
		this.lstCalques.get( num ).setOpacite( opacite );
	}


	/* Faux si le calque est déjà tout devant. */
	public boolean avancerCalque( int num )
	{
		if ( num >= this.lstCalques.size() - 1 ) return false;

		this.echanger( num, num + 1 );
		return true;
	}

	/* Faux si le calque est déjà tout derrière. */
	public boolean reculerCalque( int num )
	{
		if ( num <= 0 ) return false;

		this.echanger( num, num - 1 );
		return true;
	}

	private void echanger( int num1, int num2 )
	{
		Calque calque1 = this.lstCalques.get( num1 );

		this.lstCalques.set( num1, this.lstCalques.get( num2 ) );
		this.lstCalques.set( num2, calque1 );
	}


	public void ajouterPoint( int num, int x, int y, int couleurARGB, int epaisseur )
	{
		this.lstCalques.get( num ).ajouterPoint( x, y, couleurARGB, epaisseur );
	}

	public void finirTrait( int num )
	{
		this.lstCalques.get( num ).finirTrait();
	}

	public void commencerTraitLibre( int num, int x, int y, int couleurARGB, int epaisseur )
	{
		this.lstCalques.get( num ).commencerTraitLibre( x, y, couleurARGB, epaisseur );
	}

	public void continuerTraitLibre( int num, int x, int y, int couleurARGB, int epaisseur )
	{
		this.lstCalques.get( num ).continuerTraitLibre( x, y, couleurARGB, epaisseur );
	}

	public void dessinerRectangle( int num, int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		this.lstCalques.get( num ).dessinerRectangle( x1, y1, x2, y2, couleurARGB, epaisseur );
	}

	public void dessinerCercle( int num, int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		this.lstCalques.get( num ).dessinerCercle( x1, y1, x2, y2, couleurARGB, epaisseur );
	}

	public void gommer( int num, int x, int y, int epaisseur )
	{
		this.lstCalques.get( num ).gommer( x, y, epaisseur );
	}

	public boolean remplir( int num, int x, int y, int couleur )
	{
		return this.lstCalques.get( num ).remplir( x, y, couleur );
	}

	public boolean annuler( int num )
	{
		return this.lstCalques.get( num ).annuler();
	}

	public void effacer( int num )
	{
		this.lstCalques.get( num ).effacer();
	}


	public void copier( int num )
	{
		this.pressePapier = this.lstCalques.get( num ).getSource().copier();
	}

	/* Faux si rien n'a encore été copié. */
	public boolean coller( int num )
	{
		if ( this.pressePapier == null ) return false;

		this.lstCalques.get( num ).coller( this.pressePapier );
		return true;
	}


	public void chargerCalque( int num, Source dessin )
	{
		this.lstCalques.get( num ).charger( dessin );
	}

	/* Fichier .calc : le dessin du calque, au format PNG. */
	public boolean enregistrerCalque( int num, String nomFichier )
	{
		if ( !this.lstCalques.get( num ).getSource().sauvegarder( nomFichier ) ) return false;

		this.lstCalques.get( num ).setModifie( false );
		return true;
	}
}
