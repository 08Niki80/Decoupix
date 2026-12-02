package appli.calque;

import java.awt.image.BufferedImage;

import appli.calque.ihm.FrameCalque;
import appli.calque.model.Calqueur;
import appli.utils.Point;
import appli.utils.Source;

/**
 * Contrôleur du mode Calque : relie la fenêtre au Calqueur.
 * Tant qu'aucune image n'est ouverte, calqueur vaut null et les méthodes ne font rien.
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Controleur
{
	private appli.menu.Controleur ctrlMenu;
	private FrameCalque           frameCalque;
	private Calqueur              calqueur;


	public Controleur( appli.menu.Controleur ctrlMenu )
	{
		this.ctrlMenu    = ctrlMenu;
		this.frameCalque = new FrameCalque( this );
	}

	/* Menu Mode > Découpage : la fenêtre se ferme et le mode Découpage s'ouvre. */
	public void changerMode()
	{
		this.frameCalque.dispose();
		this.ctrlMenu.initDecouper();
	}


	/* Faux si le fichier n'est pas une image (l'image en cours est gardée). */
	public boolean chargerImage( String nomFic )
	{
		Calqueur nouveau = new Calqueur( nomFic );

		if ( nouveau.getImage() == null ) return false;

		this.calqueur = nouveau;
		return true;
	}

	/* Charge un .calc dans le calque ; sans image ouverte, un fond blanc à sa taille est créé. */
	public boolean ouvrirCalque( String nomFic, int num )
	{
		Source dessin = new Source( nomFic );

		if ( dessin.getImage() == null ) return false;

		if ( this.calqueur == null ) this.calqueur = new Calqueur( dessin.getLargeur(), dessin.getHauteur() );

		this.calqueur.chargerCalque( num, dessin );
		return true;
	}

	public boolean enregistrerCalque( int num, String nomFichier )
	{
		return this.calqueur != null && this.calqueur.enregistrerCalque( num, nomFichier );
	}


	public BufferedImage getImage  () { return this.calqueur == null ? null : this.calqueur.getImage();     }
	public boolean       isModifie () { return this.calqueur != null && this.calqueur.isModifie();           }
	public int           getNbCalques() { return this.calqueur == null ? 0 : this.calqueur.getNbCalques();   }

	public String        getNomCalque   ( int num ) { return this.calqueur == null ? ""   : this.calqueur.getNomCalque   ( num ); }
	public boolean       isCalqueVisible( int num ) { return this.calqueur != null && this.calqueur.isCalqueVisible( num ); }
	public BufferedImage getImageCalque ( int num ) { return this.calqueur == null ? null : this.calqueur.getImageCalque ( num ); }
	public Point         getDernierPoint( int num ) { return this.calqueur == null ? null : this.calqueur.getDernierPoint( num ); }
	public int           getOpacite     ( int num ) { return this.calqueur == null ? 100  : this.calqueur.getOpacite     ( num ); }

	public void setCalqueVisible( int num, boolean visible )
	{
		if ( this.calqueur != null ) this.calqueur.setCalqueVisible( num, visible );
	}

	public void setOpacite( int num, int opacite )
	{
		if ( this.calqueur != null ) this.calqueur.setOpacite( num, opacite );
	}

	public boolean avancerCalque( int num ) { return this.calqueur != null && this.calqueur.avancerCalque( num ); }
	public boolean reculerCalque( int num ) { return this.calqueur != null && this.calqueur.reculerCalque( num ); }


	public void ajouterPoint( int num, int x, int y, int couleurARGB, int epaisseur )
	{
		if ( this.calqueur != null ) this.calqueur.ajouterPoint( num, x, y, couleurARGB, epaisseur );
	}

	public void finirTrait( int num )
	{
		if ( this.calqueur != null ) this.calqueur.finirTrait( num );
	}

	public void commencerTraitLibre( int num, int x, int y, int couleurARGB, int epaisseur )
	{
		if ( this.calqueur != null ) this.calqueur.commencerTraitLibre( num, x, y, couleurARGB, epaisseur );
	}

	public void continuerTraitLibre( int num, int x, int y, int couleurARGB, int epaisseur )
	{
		if ( this.calqueur != null ) this.calqueur.continuerTraitLibre( num, x, y, couleurARGB, epaisseur );
	}

	public void dessinerRectangle( int num, int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		if ( this.calqueur != null ) this.calqueur.dessinerRectangle( num, x1, y1, x2, y2, couleurARGB, epaisseur );
	}

	public void dessinerCercle( int num, int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		if ( this.calqueur != null ) this.calqueur.dessinerCercle( num, x1, y1, x2, y2, couleurARGB, epaisseur );
	}

	public void gommer( int num, int x, int y, int epaisseur )
	{
		if ( this.calqueur != null ) this.calqueur.gommer( num, x, y, epaisseur );
	}

	public boolean remplir( int num, int x, int y, int couleur )
	{
		return this.calqueur != null && this.calqueur.remplir( num, x, y, couleur );
	}

	public boolean annuler( int num )
	{
		return this.calqueur != null && this.calqueur.annuler( num );
	}

	public void effacer( int num )
	{
		if ( this.calqueur != null ) this.calqueur.effacer( num );
	}

	public void copier( int num )
	{
		if ( this.calqueur != null ) this.calqueur.copier( num );
	}

	public boolean coller( int num )
	{
		return this.calqueur != null && this.calqueur.coller( num );
	}
}
