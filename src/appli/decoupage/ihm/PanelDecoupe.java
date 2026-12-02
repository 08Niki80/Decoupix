package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.*;
import java.awt.image.BufferedImage;

import appli.decoupage.ControleurDecoupe;
import appli.utils.Icones;
import appli.utils.OutilMain;

/**
 * Image à découper, avec zoom, et sélection / pipette / pot à la souris.
 * Coordonnées de l'image = position de la souris / zoom.
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelDecoupe extends JPanel
{
	/* ------------- */
	/*  Attributs  */
	/* ------------- */
	private ControleurDecoupe ctrl;
	private FrameDecoupe      frameMere;
	private OutilMain         outilMain;

	private int   zoom;
	private Point debut;
	private Point fin;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelDecoupe( ControleurDecoupe ctrl, FrameDecoupe frameMere )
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
		switch ( outil )
		{
			case SELECTION -> this.setCursor( Icones.curseur( "selection.png", true  ) );
			case PIPETTE   -> this.setCursor( Icones.curseur( "pipette.png"  , false ) );
			case POT       -> this.setCursor( Icones.curseur( "pot.png"      , false ) );
			case MAIN      -> this.setCursor( Icones.curseur( "main.png"     , true  ) );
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

	/* L'image est relue à chaque fois : elle change avec le pot et l'annulation. */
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

	private void glisser( int x, int y )
	{
		if ( this.debut == null || this.frameMere.getOutil() != Outil.SELECTION ) return;

		this.fin = new Point( x, y );
		this.frameMere.afficherMessage( "Sélection : " + ( Math.abs( this.fin.x - this.debut.x ) + 1 ) + " x "
		                                               + ( Math.abs( this.fin.y - this.debut.y ) + 1 ) + " px."
		                              + " Étape 3 : cliquez sur Enregistrer." );
		this.repaint();
	}


	/* ----------------- */
	/*  Classe interne   */
	/* ----------------- */
	private class GereSouris extends MouseAdapter
	{
		public void mousePressed( MouseEvent e )
		{
			if ( frameMere.getOutil() == Outil.MAIN ) outilMain.commencer( e );
			else                                      appuyer( e.getX() / zoom, e.getY() / zoom );
		}

		public void mouseDragged( MouseEvent e )
		{
			if ( frameMere.getOutil() == Outil.MAIN ) outilMain.deplacer( e );
			else                                      glisser( e.getX() / zoom, e.getY() / zoom );
		}
	}
}
