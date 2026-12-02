package appli.calque.model;

import java.util.ArrayList;
import java.util.List;

import appli.utils.Point;
import appli.utils.PotDePeinture;
import appli.utils.Source;

/**
 * Un calque : image transparente de la taille du fond, avec son historique pour annuler
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Calque
{
	private static final int NB_ANNULATIONS = 20;

	private String       nom;
	private Source       source;
	private boolean      visible;
	private boolean      modifie;
	private int          opacite;
	private Source       affichage;
	private Point        dernierPoint;
	private Point        pointLibre;
	private List<Source> historique = new ArrayList<Source>();


	public Calque( String nom, int largeur, int hauteur )
	{
		this.nom     = nom;
		this.source  = new Source( largeur, hauteur );
		this.visible = true;
		this.opacite = 100;
	}


	public String  getNom      () { return this.nom;     }
	public Source  getSource   () { return this.source;  }
	public boolean isVisible   () { return this.visible; }

	public boolean isModifie   () { return this.modifie; }

	public Point getDernierPoint() { return this.dernierPoint; }

	public int     getOpacite  () { return this.opacite; }

	public void setVisible( boolean visible ) { this.visible = visible; }

	public void setOpacite( int opacite )
	{
		this.opacite   = opacite;
		this.affichage = null;
	}

	public Source getAffichage()
	{
		if ( this.opacite == 100 ) return this.source;

		if ( this.affichage == null ) this.affichage = this.source.avecOpacite( this.opacite );

		return this.affichage;
	}
	public void setModifie( boolean modifie ) { this.modifie = modifie; }


	public void ajouterPoint( int x, int y, int couleurARGB, int epaisseur )
	{
		this.memoriser( this.source.copier() );

		if ( this.dernierPoint == null ) this.source.tracerPoint( x, y, couleurARGB, epaisseur );
		else                             this.source.tracerLigne( this.dernierPoint.x(), this.dernierPoint.y(), x, y, couleurARGB, epaisseur );

		this.dernierPoint = new Point( x, y );
	}

	public void finirTrait()
	{
		this.dernierPoint = null;
	}

	public void commencerTraitLibre( int x, int y, int couleurARGB, int epaisseur )
	{
		this.memoriser( this.source.copier() );
		this.source.tracerPoint( x, y, couleurARGB, epaisseur );

		this.pointLibre   = new Point( x, y );
		this.dernierPoint = null;
	}

	public void continuerTraitLibre( int x, int y, int couleurARGB, int epaisseur )
	{
		if ( this.pointLibre == null ) return;

		this.source.tracerLigne( this.pointLibre.x(), this.pointLibre.y(), x, y, couleurARGB, epaisseur );
		this.pointLibre = new Point( x, y );
		this.affichage  = null;
	}

	public void dessinerRectangle( int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		this.memoriser( this.source.copier() );
		this.source.tracerRectangle( x1, y1, x2, y2, couleurARGB, epaisseur );
		this.dernierPoint = null;
	}

	public void dessinerCercle( int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		this.memoriser( this.source.copier() );
		this.source.tracerEllipse( x1, y1, x2, y2, couleurARGB, epaisseur );
		this.dernierPoint = null;
	}

	public void gommer( int x, int y, int epaisseur )
	{
		this.memoriser( this.source.copier() );
		this.source.tracerPoint( x, y, 0, epaisseur );
		this.dernierPoint = null;
	}

	public boolean remplir( int x, int y, int couleur )
	{
		Source avant = this.source.copier();

		if ( PotDePeinture.remplir( this.source, x, y, couleur ) == 0 ) return false;

		this.memoriser( avant );
		this.dernierPoint = null;
		return true;
	}

	public void coller( Source copie )
	{
		this.memoriser( this.source.copier() );
		this.source.superposer( copie );
		this.dernierPoint = null;
	}

	public void charger( Source dessin )
	{
		this.memoriser( this.source );
		this.source = new Source( this.source.getLargeur(), this.source.getHauteur() );
		this.source.superposer( dessin );
		this.dernierPoint = null;
	}

	public void effacer()
	{
		this.memoriser( this.source );
		this.source       = new Source( this.source.getLargeur(), this.source.getHauteur() );
		this.dernierPoint = null;
	}

	public boolean annuler()
	{
		if ( this.historique.isEmpty() ) return false;

		this.source       = this.historique.remove( this.historique.size() - 1 );
		this.dernierPoint = null;
		this.modifie      = true;
		this.affichage    = null;
		return true;
	}

	private void memoriser( Source etat )
	{
		this.modifie   = true;
		this.affichage = null;
		this.historique.add( etat );

		if ( this.historique.size() > NB_ANNULATIONS ) this.historique.remove( 0 );
	}
}
