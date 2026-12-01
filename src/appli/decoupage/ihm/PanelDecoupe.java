package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.*;
import java.awt.image.BufferedImage;

import appli.decoupage.Controleur;

/**
 * Affiche l'image avec un zoom et applique l'outil choisi :
 * sélection de la zone à découper, pipette ou pot de peinture.
 * Les points sont en coordonnées de l'image : pixel = position de la souris / zoom.
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelDecoupe extends JPanel
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur   ctrl;
	private FrameDecoupe frameMere;

	private int   zoom;

	private Point debut;
	private Point fin;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelDecoupe( Controleur ctrl, FrameDecoupe frameMere )
	{
		GereSouris gereSouris;

		this.ctrl      = ctrl;
		this.frameMere = frameMere;
		this.zoom      = 1;

		this.majCurseur( Outil.SELECTION );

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
	public Point getDebut() { return this.debut; }
	public Point getFin  () { return this.fin;   }

	/*
	 * La taille du panel est celle de l'image zoomée :
	 * c'est ce qui fait apparaître les barres de défilement du JScrollPane.
	 */
	public Dimension getPreferredSize()
	{
		BufferedImage image = this.ctrl.getImage();

		if ( image == null ) return new Dimension( 0, 0 );

		return new Dimension( image.getWidth() * this.zoom, image.getHeight() * this.zoom );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	/* Une nouvelle image vient d'être ouverte : on repart sans sélection et sans zoom. */
	public void nouvelleImage()
	{
		this.zoom = 1;
		this.effacerSelection();
		this.revalidate();
	}

	public void effacerSelection()
	{
		this.debut = null;
		this.fin   = null;
		this.repaint();
	}

	public void majCurseur( Outil outil )
	{
		this.setCursor( Icones.curseur( outil ) );
	}

	/* Le zoom double à chaque clic, jusqu'à 16 fois la taille réelle. */
	public void zoomAvant()
	{
		if ( this.zoom < 16 ) this.zoom = this.zoom * 2;

		this.frameMere.afficherMessage( "Zoom : x " + this.zoom );
		this.revalidate();
		this.repaint();
	}

	/* Le zoom est divisé par deux à chaque clic, sans descendre sous la taille réelle. */
	public void zoomArriere()
	{
		if ( this.zoom > 1 ) this.zoom = this.zoom / 2;

		this.frameMere.afficherMessage( "Zoom : x " + this.zoom );
		this.revalidate();
		this.repaint();
	}

	/*
	 * Dessine l'image agrandie du zoom, puis le rectangle de sélection en rouge.
	 * L'image est relue dans le contrôleur à chaque fois : elle change avec le pot et l'annulation.
	 */
	public void paintComponent( Graphics g )
	{
		BufferedImage image = this.ctrl.getImage();
		int           x, y, largeur, hauteur;

		super.paintComponent( g );

		if ( image == null ) return;

		g.drawImage( image, 0, 0, image.getWidth() * this.zoom, image.getHeight() * this.zoom, null );

		if ( this.debut != null )
		{
			x       = Math.min( this.debut.x, this.fin.x ) * this.zoom;
			y       = Math.min( this.debut.y, this.fin.y ) * this.zoom;
			largeur = Math.abs( this.fin.x - this.debut.x ) * this.zoom;
			hauteur = Math.abs( this.fin.y - this.debut.y ) * this.zoom;

			g.setColor( Color.RED );
			g.drawRect( x, y, largeur, hauteur );
		}
	}

	/*
	 * Clic sur le pixel (x, y) de l'image : on applique l'outil choisi.
	 * Pipette : la couleur du pixel devient la couleur du fond.
	 * Pot     : la zone autour du pixel est remplie (Ctrl+Z pour annuler).
	 * Sélection : on commence un nouveau rectangle.
	 */
	private void appuyer( int x, int y )
	{
		Integer couleur;

		if ( this.ctrl.getImage() == null ) return;

		switch ( this.frameMere.getOutil() )
		{
			case PIPETTE ->
			{
				couleur = this.ctrl.getCouleur( x, y );
				if ( couleur != null ) this.frameMere.setCouleurFond( couleur );
			}
			case POT ->
			{
				if ( this.ctrl.remplir( x, y, this.frameMere.getCouleurPot() ) ) this.repaint();
			}
			case SELECTION ->
			{
				this.debut = new Point( x, y );
				this.fin   = new Point( x, y );
				this.repaint();
			}
		}
	}

	/* Glisser avec la sélection : le coin opposé du rectangle suit la souris. */
	private void glisser( int x, int y )
	{
		if ( this.debut == null || this.frameMere.getOutil() != Outil.SELECTION ) return;

		this.fin = new Point( x, y );
		this.frameMere.afficherMessage( "Sélection : " + ( Math.abs( this.fin.x - this.debut.x ) + 1 ) + " x "
		                                               + ( Math.abs( this.fin.y - this.debut.y ) + 1 ) + " px" );
		this.repaint();
	}


	/* ----------------- */
	/*  Classe interne   */
	/* ----------------- */
	/* Gestion de la souris : on convertit la position de la souris en pixel de l'image. */
	private class GereSouris extends MouseAdapter
	{
		public void mousePressed( MouseEvent e )
		{
			appuyer( e.getX() / zoom, e.getY() / zoom );
		}

		public void mouseDragged( MouseEvent e )
		{
			glisser( e.getX() / zoom, e.getY() / zoom );
		}
	}
}
