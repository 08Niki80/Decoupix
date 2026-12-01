package appli.calque.model;

import java.util.ArrayList;
import java.util.List;

import appli.utils.Point;
import appli.utils.PotDePeinture;
import appli.utils.Source;

/**
 * Un calque : une image transparente de la taille de l'image de fond, sur laquelle on décalque.
 * Chaque clic place un point, relié au point précédent par un trait.
 * Les états précédents sont gardés pour pouvoir annuler (20 au maximum, pour ne pas remplir la mémoire).
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Calque
{
	private static final int NB_ANNULATIONS = 20;

	private Source       source;
	private boolean      visible;
	private Point        dernierPoint;
	private List<Source> historique = new ArrayList<Source>();

	public Calque( int largeur, int hauteur )
	{
		this.source  = new Source( largeur, hauteur );
		this.visible = true;
	}

	public Source getSource()
	{
		return this.source;
	}

	/* un calque caché n'est ni affiché, ni enregistré */
	public boolean isVisible()
	{
		return this.visible;
	}

	public void setVisible( boolean visible )
	{
		this.visible = visible;
	}

	/* dernier point placé du trait en cours (null si aucun trait n'est commencé) */
	public Point getDernierPoint()
	{
		return this.dernierPoint;
	}

	/*
	 * Place le point (x, y) et le relie au point précédent par un trait de la couleur et de l'épaisseur données.
	 * Le premier point d'un trait est seulement colorié.
	 * La couleur est en ARGB (opaque).
	 */
	public void ajouterPoint( int x, int y, int couleurARGB, int epaisseur )
	{
		this.memoriser( this.source.copier() );

		if ( this.dernierPoint == null ) this.source.tracerPoint( x, y, couleurARGB, epaisseur );
		else                             this.source.tracerLigne( this.dernierPoint.x(), this.dernierPoint.y(), x, y, couleurARGB, epaisseur );

		this.dernierPoint = new Point( x, y );
	}

	/*
	 * Gomme : rend transparent un carré de côté epaisseur centré sur (x, y).
	 * Chaque clic gomme sa propre zone, sans la relier au clic précédent.
	 */
	public void gommer( int x, int y, int epaisseur )
	{
		this.memoriser( this.source.copier() );
		this.source.tracerPoint( x, y, 0, epaisseur );
		this.dernierPoint = null;
	}

	/* le prochain point commencera un nouveau trait */
	public void finirTrait()
	{
		this.dernierPoint = null;
	}

	/*
	 * Pot de peinture sur le calque : remplit la zone fermée par les traits autour de (x, y).
	 * Retourne vrai si au moins un pixel a été modifié.
	 */
	public boolean remplir( int x, int y, int couleur )
	{
		Source avant = this.source.copier();

		if ( PotDePeinture.remplir( this.source, x, y, couleur ) == 0 )
			return false;

		this.memoriser( avant );
		this.dernierPoint = null;
		return true;
	}

	/* ajoute le calque copié par-dessus le dessin existant (les parties transparentes de la copie ne cachent rien) */
	public void coller( Source copie )
	{
		this.memoriser( this.source.copier() );
		this.source.superposer( copie );
		this.dernierPoint = null;
	}

	/* vide le calque (redevient entièrement transparent) */
	public void effacer()
	{
		this.memoriser( this.source );
		this.source       = new Source( this.source.getLargeur(), this.source.getHauteur() );
		this.dernierPoint = null;
	}

	/* revient à l'état d'avant la dernière modification : retourne faux s'il n'y a rien à annuler */
	public boolean annuler()
	{
		if ( this.historique.isEmpty() )
			return false;

		this.source       = this.historique.remove( this.historique.size() - 1 );
		this.dernierPoint = null;
		return true;
	}

	/* garde un état dans l'historique, en oubliant le plus ancien au-delà de NB_ANNULATIONS */
	private void memoriser( Source etat )
	{
		this.historique.add( etat );

		if ( this.historique.size() > NB_ANNULATIONS )
			this.historique.remove( 0 );
	}
}
