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
 * Affiche l'image de fond, puis par-dessus les calques visibles, avec un zoom.
 * Clic gauche : applique l'outil (crayon ou pot) sur le calque actif. Clic droit : termine le trait.
 * Les points sont en coordonnées de l'image : pixel = position de la souris / zoom.
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelDessin extends JPanel
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur  ctrl;
	private FrameCalque frameMere;

	private int zoom;

	private OutilMain outilMain;

	private int xSouris;
	private int ySouris;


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
		this.ySouris   = -1;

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
	/*  Modificateurs    */
	/* ----------------- */
	/* La Main a besoin du JScrollPane créé par la fenêtre, pour en déplacer les barres. */
	public void setOutilMain( OutilMain outilMain )
	{
		this.outilMain = outilMain;
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	/* Une nouvelle image vient d'être ouverte : on repart sans zoom. */
	public void nouvelleImage()
	{
		this.zoom = 1;
		this.frameMere.afficherZoom( this.zoom );
		this.revalidate();
		this.repaint();
	}

	/* Curseur de l'outil : la pointe du crayon et la goutte du pot cliquent en bas à gauche. */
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

	/* Le zoom double à chaque clic, jusqu'à 16 fois la taille réelle. */
	public void zoomAvant()
	{
		if ( this.zoom < 16 ) this.zoom = this.zoom * 2;

		this.frameMere.afficherZoom( this.zoom );
		this.revalidate();
		this.repaint();
	}

	/* Le zoom est divisé par deux à chaque clic, sans descendre sous la taille réelle. */
	public void zoomArriere()
	{
		if ( this.zoom > 1 ) this.zoom = this.zoom / 2;

		this.frameMere.afficherZoom( this.zoom );
		this.revalidate();
		this.repaint();
	}

	/*
	 * Dessine l'image de fond (ou du blanc si elle est cachée), puis les calques visibles par-dessus
	 * (le premier en dessous, le dernier au-dessus) : les pixels transparents laissent voir ce qu'il y a dessous.
	 * Pendant un trait au crayon, le dernier point est entouré en rouge, et un trait "fantôme" rouge
	 * va de ce point jusqu'à la souris pour montrer où ira le prochain trait.
	 * On vise le centre des pixels zoomés : + zoom / 2.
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

		dernier = this.ctrl.getDernierPoint( this.frameMere.getCalqueActif() );

		if ( dernier != null )
		{
			g.setColor( Color.RED );
			g.drawRect( dernier.x() * this.zoom - 3, dernier.y() * this.zoom - 3, this.zoom + 5, this.zoom + 5 );

			if ( this.xSouris >= 0 && this.frameMere.getOutil() == Outil.CRAYON )
				g.drawLine( dernier.x() * this.zoom + this.zoom / 2, dernier.y() * this.zoom + this.zoom / 2,
				            this.xSouris * this.zoom + this.zoom / 2, this.ySouris * this.zoom + this.zoom / 2 );
		}
	}

	/*
	 * Clic gauche sur le pixel (x, y) de l'image : on applique l'outil choisi au calque actif.
	 * Crayon : place un point relié au précédent (couleur rendue opaque avec | 0xFF000000).
	 * Gomme : rend transparente une zone carrée (de la taille de l'épaisseur) autour du pixel.
	 * Pot : remplit la zone fermée.
	 * On refuse de modifier un calque caché, pour ne pas dessiner sans le voir.
	 */
	private void appuyer( int x, int y )
	{
		int actif = this.frameMere.getCalqueActif();

		if ( this.ctrl.getImage() == null ) return;

		if ( !this.frameMere.isCalqueVisible( actif ) )
		{
			this.frameMere.afficherMessage( "Le calque " + ( actif + 1 ) + " est caché : affichez-le (oeil) pour le modifier." );
			return;
		}

		switch ( this.frameMere.getOutil() )
		{
			case CRAYON -> this.ctrl.ajouterPoint( actif, x, y, this.frameMere.getCouleur() | 0xFF000000, this.frameMere.getEpaisseur() );
			case POT    -> this.ctrl.remplir     ( actif, x, y, this.frameMere.getCouleur() );
			case GOMME  -> this.ctrl.gommer      ( actif, x, y, this.frameMere.getEpaisseur() );
		}

		this.frameMere.majAffichage();
	}

	/*
	 * Clic droit ou bouton "Finir le trait" : le trait en cours est terminé,
	 * le prochain point commencera un nouveau trait (les points ne sont plus reliés).
	 */
	public void finirTrait()
	{
		this.ctrl.finirTrait( this.frameMere.getCalqueActif() );
		this.frameMere.afficherMessage( "Trait terminé : le prochain clic commence un nouveau trait." );
		this.frameMere.majAffichage();
	}


	/* ----------------- */
	/*  Classe interne   */
	/* ----------------- */
	/*
	 * Gestion de la souris : clic droit pour finir le trait ; avec la Main, on déplace l'image
	 * (classe commune OutilMain) ; sinon on convertit la position de la souris en pixel de l'image.
	 * Quand la souris bouge ou sort de l'image, on redessine pour mettre à jour le trait fantôme.
	 */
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
