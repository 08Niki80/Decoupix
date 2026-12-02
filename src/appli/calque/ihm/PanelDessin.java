package appli.calque.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.*;
import java.awt.image.BufferedImage;

import appli.calque.Controleur;
import appli.utils.Icones;
import appli.utils.OutilMain;
import appli.utils.Point;

/**
 * Image de fond et calques visibles, avec zoom ; applique l'outil au calque actif.
 * Coordonnées de l'image = position de la souris / zoom.
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelDessin extends JPanel
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur  ctrl;
	private FrameCalque frameMere;
	private OutilMain   outilMain;

	private int     zoom;
	private int     xSouris;
	private int     ySouris;
	private boolean traitLibreEnCours;
	private Point   debutForme;
	private Point   finForme;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelDessin( Controleur ctrl, FrameCalque frameMere )
	{
		GereSouris gereSouris;

		this.ctrl      = ctrl;
		this.frameMere = frameMere;
		this.zoom      = 1;
		this.xSouris   = -1;

		this.majCurseur( Outil.CRAYON );

		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		gereSouris = new GereSouris();
		this.addMouseListener      ( gereSouris );
		this.addMouseMotionListener( gereSouris );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	/* Taille de l'image zoomée : c'est elle qui fait apparaître les barres de défilement. */
	public Dimension getPreferredSize()
	{
		BufferedImage image = this.ctrl.getImage();

		if ( image == null ) return new Dimension( 0, 0 );

		return new Dimension( image.getWidth() * this.zoom, image.getHeight() * this.zoom );
	}


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	public void setOutilMain( OutilMain outilMain ) { this.outilMain = outilMain; }


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void nouvelleImage()
	{
		this.zoom = 1;
		this.frameMere.afficherZoom( this.zoom );
		this.revalidate();
		this.repaint();
	}

	public void majCurseur( Outil outil )
	{
		switch ( outil )
		{
			case CRAYON -> this.setCursor( Icones.curseur( "crayon.png", false ) );
			case POT    -> this.setCursor( Icones.curseur( "pot.png"   , false ) );
			case GOMME  -> this.setCursor( Icones.curseur( "gomme.png" , false ) );
			case MAIN   -> this.setCursor( Icones.curseur( "main.png"  , true  ) );
		}
	}

	/* Zoom de x 1 à x 16. */
	public void zoomAvant()
	{
		if ( this.zoom < 16 ) this.zoom = this.zoom * 2;

		this.majZoom();
	}

	public void zoomArriere()
	{
		if ( this.zoom > 1 ) this.zoom = this.zoom / 2;

		this.majZoom();
	}

	private void majZoom()
	{
		this.frameMere.afficherZoom( this.zoom );
		this.revalidate();
		this.repaint();
	}

	/*
	 * Fond (ou blanc s'il est caché), puis calques visibles du plus loin au plus proche.
	 * En rouge : le tracé point par point en cours (dernier point et trait fantôme vers la souris)
	 * et l'aperçu du rectangle ou du cercle pendant qu'on le glisse.
	 */
	public void paintComponent( Graphics g )
	{
		BufferedImage image = this.ctrl.getImage();
		Point         dernier;
		int           largeur, hauteur;

		super.paintComponent( g );

		if ( image == null ) return;

		largeur = image.getWidth () * this.zoom;
		hauteur = image.getHeight() * this.zoom;

		if ( this.frameMere.isFondVisible() )
		{
			g.drawImage( image, 0, 0, largeur, hauteur, null );
		}
		else
		{
			g.setColor( Color.WHITE );
			g.fillRect( 0, 0, largeur, hauteur );
		}

		for ( int i = 0; i < this.frameMere.getNbCalques(); i++ )
			if ( this.frameMere.isCalqueVisible( i ) )
				g.drawImage( this.ctrl.getImageCalque( i ), 0, 0, largeur, hauteur, null );

		g.setColor( Color.RED );

		dernier = this.ctrl.getDernierPoint( this.frameMere.getCalqueActif() );
		if ( dernier != null )
		{
			g.drawRect( dernier.x() * this.zoom - 3, dernier.y() * this.zoom - 3, this.zoom + 5, this.zoom + 5 );

			if ( this.xSouris >= 0 )
				g.drawLine( this.centre( dernier.x() ), this.centre( dernier.y() ), this.centre( this.xSouris ), this.centre( this.ySouris ) );
		}

		if ( this.debutForme != null ) this.dessinerApercu( g );
	}

	private void dessinerApercu( Graphics g )
	{
		int x       = Math.min( this.debutForme.x(), this.finForme.x() ) * this.zoom;
		int y       = Math.min( this.debutForme.y(), this.finForme.y() ) * this.zoom;
		int largeur = ( Math.abs( this.finForme.x() - this.debutForme.x() ) + 1 ) * this.zoom;
		int hauteur = ( Math.abs( this.finForme.y() - this.debutForme.y() ) + 1 ) * this.zoom;

		if ( this.frameMere.getForme() == Forme.RECTANGLE ) g.drawRect( x, y, largeur, hauteur );
		else                                                g.drawOval( x, y, largeur, hauteur );
	}

	/* Centre du pixel zoomé, sur le panel. */
	private int centre( int coordonnee )
	{
		return coordonnee * this.zoom + this.zoom / 2;
	}

	/* Crayon : couleur choisie, rendue opaque. Gomme : 0, c'est-à-dire transparent. */
	private int couleurTrace()
	{
		if ( this.frameMere.getOutil() == Outil.GOMME ) return 0;

		return this.frameMere.getCouleur() | 0xFF000000;
	}

	/* Un calque caché ne peut pas être modifié : on ne dessinerait pas ce qu'on voit. */
	private void appuyer( int x, int y )
	{
		int actif     = this.frameMere.getCalqueActif();
		int epaisseur = this.frameMere.getEpaisseur();

		if ( this.ctrl.getImage() == null ) return;

		if ( !this.frameMere.isCalqueVisible( actif ) )
		{
			this.frameMere.afficherMessage( this.frameMere.getNomCalque( actif ) + " est caché : affichez-le (oeil) pour le modifier." );
			return;
		}

		if ( this.frameMere.getOutil() == Outil.POT )
		{
			this.ctrl.remplir( actif, x, y, this.frameMere.getCouleur() );
		}
		else
		{
			switch ( this.frameMere.getForme() )
			{
				case LIBRE ->
				{
					this.ctrl.commencerTraitLibre( actif, x, y, this.couleurTrace(), epaisseur );
					this.traitLibreEnCours = true;
				}
				case POINTS ->
				{
					if ( this.frameMere.getOutil() == Outil.GOMME ) this.ctrl.gommer      ( actif, x, y, epaisseur );
					else                                           this.ctrl.ajouterPoint( actif, x, y, this.couleurTrace(), epaisseur );
				}
				default ->
				{
					this.debutForme = new Point( x, y );
					this.finForme   = new Point( x, y );
				}
			}
		}

		this.frameMere.majAffichage();
	}

	private void glisser( int x, int y )
	{
		if ( this.traitLibreEnCours )
			this.ctrl.continuerTraitLibre( this.frameMere.getCalqueActif(), x, y, this.couleurTrace(), this.frameMere.getEpaisseur() );

		if ( this.debutForme != null )
			this.finForme = new Point( x, y );

		this.repaint();
	}

	/* Fin du glisser : le rectangle ou le cercle est tracé pour de bon dans le calque. */
	private void relacher( int x, int y )
	{
		int actif     = this.frameMere.getCalqueActif();
		int epaisseur = this.frameMere.getEpaisseur();

		this.traitLibreEnCours = false;

		if ( this.debutForme == null ) return;

		if ( this.frameMere.getForme() == Forme.RECTANGLE )
			this.ctrl.dessinerRectangle( actif, this.debutForme.x(), this.debutForme.y(), x, y, this.couleurTrace(), epaisseur );
		else
			this.ctrl.dessinerCercle   ( actif, this.debutForme.x(), this.debutForme.y(), x, y, this.couleurTrace(), epaisseur );

		this.debutForme = null;
		this.finForme   = null;
		this.frameMere.majAffichage();
	}

	/* Clic droit ou bouton "Finir le trait" : le prochain point ne sera pas relié au précédent. */
	public void finirTrait()
	{
		this.ctrl.finirTrait( this.frameMere.getCalqueActif() );
		this.frameMere.afficherMessage( "Trait terminé : le prochain clic commence un nouveau trait." );
		this.frameMere.majAffichage();
	}


	/* ----------------- */
	/*  Classe interne   */
	/* ----------------- */
	private class GereSouris extends MouseAdapter
	{
		public void mousePressed( MouseEvent e )
		{
			if      ( e.getButton() == MouseEvent.BUTTON3   ) finirTrait();
			else if ( frameMere.getOutil() == Outil.MAIN ) outilMain.commencer( e );
			else                                           appuyer( e.getX() / zoom, e.getY() / zoom );
		}

		public void mouseDragged( MouseEvent e )
		{
			if ( frameMere.getOutil() == Outil.MAIN ) outilMain.deplacer( e );
			else                                      glisser( e.getX() / zoom, e.getY() / zoom );
		}

		public void mouseReleased( MouseEvent e )
		{
			if ( e.getButton() == MouseEvent.BUTTON1 && frameMere.getOutil() != Outil.MAIN )
				relacher( e.getX() / zoom, e.getY() / zoom );
		}

		public void mouseMoved( MouseEvent e )
		{
			xSouris = e.getX() / zoom;
			ySouris = e.getY() / zoom;
			repaint();
		}

		public void mouseExited( MouseEvent e )
		{
			xSouris = -1;
			repaint();
		}
	}
}
