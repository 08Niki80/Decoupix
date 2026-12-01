package appli.calque.model;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import appli.utils.Point;
import appli.utils.Source;

/**
 * Image de fond à décalquer, la liste de ses calques (un seul au départ, on peut en ajouter autant qu'on veut)
 * et le calque copié (presse-papier).
 * On retient s'il y a des modifications pas encore enregistrées, pour prévenir avant de les perdre.
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Calqueur
{
	private Source       source;
	private List<Calque> lstCalques;
	private Source       pressePapier;
	private boolean      modifie;

	/* charge l'image de fond et crée un premier calque vide de la même taille */
	public Calqueur( String nomFic )
	{
		this.source     = new Source( nomFic );
		this.lstCalques = new ArrayList<Calque>();

		if ( this.source.getImage() == null )
			return;

		this.ajouterCalque();
		this.modifie = false;
	}

	/* vrai si les calques ont changé depuis l'ouverture ou le dernier enregistrement */
	public boolean isModifie()
	{
		return this.modifie;
	}

	/* image de fond (null si le chargement a échoué) */
	public BufferedImage getImage()
	{
		return this.source.getImage();
	}

	public int getNbCalques()
	{
		return this.lstCalques.size();
	}

	/* ajoute un calque vide à la fin de la liste (il sera dessiné au-dessus des autres) */
	public void ajouterCalque()
	{
		this.lstCalques.add( new Calque( this.source.getLargeur(), this.source.getHauteur() ) );
		this.modifie = true;
	}

	/* supprime le calque et son dessin : retourne faux s'il ne reste qu'un calque (on en garde toujours un) */
	public boolean supprimerCalque( int numCalque )
	{
		if ( this.lstCalques.size() <= 1 )
			return false;

		this.lstCalques.remove( numCalque );
		this.modifie = true;
		return true;
	}

	public boolean isCalqueVisible( int numCalque )
	{
		return this.lstCalques.get( numCalque ).isVisible();
	}

	public void setCalqueVisible( int numCalque, boolean visible )
	{
		this.lstCalques.get( numCalque ).setVisible( visible );
	}

	public BufferedImage getImageCalque( int numCalque )
	{
		return this.lstCalques.get( numCalque ).getSource().getImage();
	}

	public Point getDernierPoint( int numCalque )
	{
		return this.lstCalques.get( numCalque ).getDernierPoint();
	}

	public void ajouterPoint( int numCalque, int x, int y, int couleurARGB, int epaisseur )
	{
		this.lstCalques.get( numCalque ).ajouterPoint( x, y, couleurARGB, epaisseur );
		this.modifie = true;
	}

	public void gommer( int numCalque, int x, int y, int epaisseur )
	{
		this.lstCalques.get( numCalque ).gommer( x, y, epaisseur );
		this.modifie = true;
	}

	public void finirTrait( int numCalque )
	{
		this.lstCalques.get( numCalque ).finirTrait();
	}

	public boolean remplir( int numCalque, int x, int y, int couleur )
	{
		if ( !this.lstCalques.get( numCalque ).remplir( x, y, couleur ) )
			return false;

		this.modifie = true;
		return true;
	}

	public boolean annuler( int numCalque )
	{
		if ( !this.lstCalques.get( numCalque ).annuler() )
			return false;

		this.modifie = true;
		return true;
	}

	public void effacer( int numCalque )
	{
		this.lstCalques.get( numCalque ).effacer();
		this.modifie = true;
	}

	/* garde une copie du calque, pour pouvoir la coller dans un autre */
	public void copier( int numCalque )
	{
		this.pressePapier = this.lstCalques.get( numCalque ).getSource().copier();
	}

	/* colle le calque copié : retourne faux si rien n'a encore été copié */
	public boolean coller( int numCalque )
	{
		if ( this.pressePapier == null )
			return false;

		this.lstCalques.get( numCalque ).coller( this.pressePapier );
		this.modifie = true;
		return true;
	}

	/*
	 * Enregistre le dessin en PNG : les calques visibles empilés (le premier en dessous, le dernier au-dessus),
	 * sans l'image de fond (les parties non dessinées restent transparentes).
	 * Une fois enregistré, il n'y a plus de modification à perdre.
	 */
	public boolean enregistrerDessin( String nomFichier )
	{
		Source dessin = new Source( this.source.getLargeur(), this.source.getHauteur() );

		for ( Calque calque : this.lstCalques )
			if ( calque.isVisible() ) dessin.superposer( calque.getSource() );

		if ( !dessin.sauvegarder( nomFichier ) )
			return false;

		this.modifie = false;
		return true;
	}
}
