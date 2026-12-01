package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;

import appli.decoupage.Controleur;

/**
 * Affiche l'image (dans un JScrollPane) avec un zoom et applique l'outil choisi :
 * sélection de la zone à découper, pipette, pot de peinture ou main (déplacement).
 * Les points retenus (sélection, pipette, pot) sont toujours en coordonnées de l'IMAGE :
 * coordonnée image = coordonnée souris / zoom.
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelDecoupe extends JPanel
{
	/* ------------- */
	/*  Constantes   */
	/* ------------- */
	/** Paliers de zoom utilisés par les boutons + / - et la molette. */
	private static final double[] NIVEAUX_ZOOM = { 0.1, 0.25, 0.33, 0.5, 0.75, 1, 1.5, 2, 3, 4, 6, 8, 12, 16 };
	private static final double   ZOOM_MIN     = 0.05;
	private static final double   ZOOM_MAX     = 16;


	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur   ctrl;
	private FrameDecoupe frameMere;

	private BufferedImage image;

	/** Facteur d'affichage : 1 = taille réelle, 2 = deux fois plus grand, 0.5 = deux fois plus petit. */
	private double zoom;

	/** Rectangle en cours de tracé (coordonnées image). */
	private Point debut;
	private Point courant;

	/** Sélection retenue (de selDebut à selFin, coordonnées image), en attente d'enregistrement. */
	private Point selDebut;
	private Point selFin;

	/** Déplacement à la main : position de la souris (écran) et de la vue au début du glisser. */
	private Point mainDebut;
	private Point vueDebut;

	/** Outil actif avant d'appuyer sur Espace (null si Espace n'est pas enfoncé). */
	private Outil outilAvantEspace;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelDecoupe(Controleur ctrl, FrameDecoupe frameMere)
	{
		GereSouris  gereSouris;
		GereClavier gereClavier;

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
		this.addMouseWheelListener ( gereSouris );

		// Raccourcis clavier : le panel doit pouvoir recevoir le focus
		gereClavier = new GereClavier();
		this.setFocusable  ( true );
		this.addKeyListener( gereClavier );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	/** Ouvre l'image : retourne faux si le fichier n'est pas une image lisible. */
	public boolean ouvrirImage( File fichier )
	{
		if ( !this.ctrl.chargerImage( fichier.getAbsolutePath() ) )
		{
			JOptionPane.showMessageDialog( this.frameMere, "Impossible d'ouvrir l'image : " + fichier.getName(),
			                               "Erreur", JOptionPane.ERROR_MESSAGE );
			return false;
		}

		this.effacerSelection();

		// Couleur de fond par défaut : le pixel en haut à gauche (modifiable avec la pipette)
		this.frameMere.setCouleurFond( this.ctrl.getCouleur( 0, 0 ) );
		this.frameMere.afficherStatut( "Image ouverte : " + fichier.getName() + " (" + this.ctrl.getImage().getWidth()
		                             + " x " + this.ctrl.getImage().getHeight() + " px). Étape 1 : choisissez la couleur du fond." );

		this.rafraichir();

		// Une grosse image est réduite pour tenir dans la fenêtre, une petite reste en taille réelle
		if ( this.zoomAjuste() < 1 ) this.zoomAjuster();
		else                         this.zoomer( 1, null );

		this.requestFocusInWindow();   // pour que les raccourcis clavier marchent tout de suite
		return true;
	}

	/** Efface la sélection retenue et prévient la fenêtre (bouton Enregistrer grisé). */
	private void effacerSelection()
	{
		this.selDebut = null;
		this.selFin   = null;
		this.frameMere.afficherSelection( 0, 0 );
		this.frameMere.setSelectionPrete( false );
		this.repaint();
	}

	/** Largeur en pixels de l'image du rectangle p1-p2 (bornes comprises). */
	private static int largeur( Point p1, Point p2 ) { return Math.abs( p2.x - p1.x ) + 1; }
	private static int hauteur( Point p1, Point p2 ) { return Math.abs( p2.y - p1.y ) + 1; }

	/** Recharge l'image depuis le contrôleur (après ouverture ou annulation). */
	private void rafraichir()
	{
		this.image = this.ctrl.getImage();
		this.revalidate();   // nouvelle taille -> scrollbars
		this.repaint();
	}

	public void majCurseur( Outil outil )
	{
		this.setCursor( Icones.curseur( outil ) );
	}


	/* ----------------- */
	/*  Zoom             */
	/* ----------------- */
	public void zoomAvant()
	{
		this.zoomer( this.niveauSuivant(), null );
	}

	public void zoomArriere()
	{
		this.zoomer( this.niveauPrecedent(), null );
	}

	public void zoomTailleReelle()
	{
		this.zoomer( 1, null );
	}

	/** Zoom pour que toute l'image tienne dans la fenêtre. */
	public void zoomAjuster()
	{
		this.zoomer( this.zoomAjuste(), null );
	}

	/** Zoom avec lequel l'image entière tient dans la partie visible. */
	private double zoomAjuste()
	{
		JViewport vue = (JViewport) SwingUtilities.getAncestorOfClass( JViewport.class, this );

		if ( this.image == null || vue == null || vue.getWidth() == 0 ) return 1;

		return Math.min( (double) vue.getWidth () / this.image.getWidth (),
		                 (double) vue.getHeight() / this.image.getHeight() );
	}

	/**
	 * Change le zoom en gardant immobile le point "ancre" (coordonnées du panel, avant zoom).
	 * Sans ancre, c'est le centre de la partie visible qui reste immobile.
	 */
	private void zoomer( double nouveauZoom, Point ancre )
	{
		JViewport vue = (JViewport) SwingUtilities.getAncestorOfClass( JViewport.class, this );
		Point     pos;
		Dimension taille;
		double    xImage, yImage;
		int       x, y;

		if ( this.image == null || vue == null ) return;

		nouveauZoom = Math.max( ZOOM_MIN, Math.min( ZOOM_MAX, nouveauZoom ) );
		pos         = vue.getViewPosition();

		if ( ancre == null )
			ancre = new Point( pos.x + vue.getExtentSize().width / 2, pos.y + vue.getExtentSize().height / 2 );

		// Pixel de l'image qui est sous l'ancre
		xImage = ancre.x / this.zoom;
		yImage = ancre.y / this.zoom;

		this.zoom = nouveauZoom;
		taille    = this.getPreferredSize();
		vue.setViewSize( taille );

		// On décale la vue pour que ce pixel reste à la même place à l'écran
		x = (int) ( xImage * this.zoom ) - ( ancre.x - pos.x );
		y = (int) ( yImage * this.zoom ) - ( ancre.y - pos.y );
		x = Math.max( 0, Math.min( x, taille.width  - vue.getExtentSize().width  ) );
		y = Math.max( 0, Math.min( y, taille.height - vue.getExtentSize().height ) );
		vue.setViewPosition( new Point( x, y ) );

		this.revalidate();   // nouvelle taille -> scrollbars
		this.repaint();
		this.frameMere.afficherZoom( this.zoom );
	}

	/** Convertit un point de la souris (coordonnées du panel) en pixel de l'image. */
	private Point versImage( MouseEvent e )
	{
		return new Point( (int) ( e.getX() / this.zoom ), (int) ( e.getY() / this.zoom ) );
	}

	/**
	 * La taille du panel est celle de l'image zoomée : c'est ce qui fait apparaître les scrollbars.
	 */
	public Dimension getPreferredSize()
	{
		if ( this.image == null ) return new Dimension( 0, 0 );
		return new Dimension( (int) ( this.image.getWidth () * this.zoom ),
		                      (int) ( this.image.getHeight() * this.zoom ) );
	}

	protected void paintComponent( Graphics g )
	{
		Dimension taille;

		super.paintComponent( g );

		if ( this.image == null ) return;

		taille = this.getPreferredSize();
		g.drawImage( this.image, 0, 0, taille.width, taille.height, null );

		// Sélection retenue : en vert
		if ( this.selDebut != null )
		{
			g.setColor( Color.GREEN );
			this.dessinerRectangle( g, this.selDebut, this.selFin );
		}

		// Rectangle en cours de tracé : en rouge
		if ( this.debut != null )
		{
			g.setColor( Color.RED );
			this.dessinerRectangle( g, this.debut, this.courant );
		}
	}

	/** Dessine le rectangle entre deux points de l'image, à l'échelle du zoom. */
	private void dessinerRectangle( Graphics g, Point p1, Point p2 )
	{
		Rectangle zone = new Rectangle( p1 );
		zone.add( p2 );

		g.drawRect( (int) ( zone.x     * this.zoom ), (int) ( zone.y      * this.zoom ),
		            (int) ( zone.width * this.zoom ), (int) ( zone.height * this.zoom ) );
	}

	/** Annule le dernier coup de pot de peinture. */
	public void annuler()
	{
		if ( this.ctrl.annuler() )
		{
			this.rafraichir();
			this.frameMere.afficherStatut( "Remplissage annulé" );
		}
		else
		{
			this.frameMere.afficherStatut( "Rien à annuler" );
		}
	}

	/**
	 * Demande au contrôleur de découper et d'enregistrer la sélection retenue
	 */
	public void enregistrerSelection()
	{
		String  nom     = this.frameMere.getNomFichier  ();
		String  zeros   = this.frameMere.getNumerotation();
		Integer fond    = this.frameMere.getCouleurFond ();
		int     largeur = 0;
		int     hauteur = 0;
		File    fichier;

		if ( this.selDebut == null ) { this.erreur( "Tracez d'abord une sélection avec l'outil Sélection." ); return; }
		if ( fond == null          ) { this.erreur( "Choisissez la couleur de fond avec la pipette."      ); return; }
		if ( nom.isEmpty()         ) { this.erreur( "Indiquez un nom de fichier."                         ); return; }
		if ( !zeros.matches( "0+" ) )
		{
			this.erreur( "La numérotation doit être composée de 0 (exemple : 000)." );
			return;
		}

		// Redimensionnement : largeur / hauteur à 0 = taille du découpage d'origine
		if ( this.frameMere.isRedimensionner() )
		{
			try
			{
				largeur = Integer.parseInt( this.frameMere.getLargeurVoulue() );
				hauteur = Integer.parseInt( this.frameMere.getHauteurVoulue() );
			}
			catch ( NumberFormatException e ) { largeur = 0; }

			if ( largeur <= 0 || hauteur <= 0 )
			{
				this.erreur( "La largeur et la hauteur doivent être des entiers positifs." );
				return;
			}
		}

		try
		{
			fichier = this.ctrl.selectionZone( this.selDebut.x, this.selFin.x, this.selDebut.y, this.selFin.y, fond,
			                                   largeur, hauteur, nom, zeros.length(), System.getProperty( "user.dir" ) );
			this.frameMere.afficherStatut( "Enregistré : " + fichier.getAbsolutePath()
			                             + ". Tracez la sélection suivante." );
			this.effacerSelection();
		}
		catch ( RuntimeException e )
		{
			this.erreur( "Impossible de découper la sélection :\n" + e.getMessage() );
		}
	}

	private void erreur( String message )
	{
		JOptionPane.showMessageDialog( this.frameMere, message, "Erreur", JOptionPane.ERROR_MESSAGE );
	}


	/* ----------------- */
	/*  Classe interne   */
	/* ----------------- */
	private class GereSouris extends MouseAdapter
	{
		public void mousePressed( MouseEvent e )
		{
			PanelDecoupe p = PanelDecoupe.this;
			Point        pixel;
			Integer      couleur;

			if ( p.image == null ) return;

			p.requestFocusInWindow();   // reprend le focus clavier (s'il était dans un champ texte)

			// Main : outil Main, ou clic molette quel que soit l'outil
			if ( SwingUtilities.isMiddleMouseButton( e )
			  || ( SwingUtilities.isLeftMouseButton( e ) && p.frameMere.getOutil() == Outil.MAIN ) )
			{
				JViewport vue = (JViewport) SwingUtilities.getAncestorOfClass( JViewport.class, p );
				if ( vue == null ) return;

				p.mainDebut = e.getLocationOnScreen();
				p.vueDebut  = vue.getViewPosition();
				p.setCursor( Icones.curseurMainFermee() );
				return;
			}

			if ( !SwingUtilities.isLeftMouseButton( e ) ) return;

			pixel = p.versImage( e );

			switch ( p.frameMere.getOutil() )
			{
				case PIPETTE ->
				{
					couleur = p.ctrl.getCouleur( pixel.x, pixel.y );
					if ( couleur == null ) return;

					p.frameMere.setCouleurFond( couleur );
					p.frameMere.afficherStatut( String.format( "Couleur de fond : #%06X", couleur ) );
					p.frameMere.setOutil( Outil.SELECTION );   // la couleur est choisie : on enchaîne sur la sélection
				}
				case POT ->
				{
					if ( p.ctrl.remplir( pixel.x, pixel.y, p.frameMere.getCouleurRemplissage() ) )
					{
						p.repaint();
						p.frameMere.afficherStatut( "Zone remplie (Ctrl+Z pour annuler)" );
					}
				}
				default ->
				{
					p.effacerSelection();   // on commence une nouvelle sélection
					p.debut   = pixel;
					p.courant = pixel;
				}
			}
		}

		public void mouseDragged( MouseEvent e )
		{
			PanelDecoupe p = PanelDecoupe.this;

			if ( p.mainDebut != null )
			{
				JViewport vue    = (JViewport) SwingUtilities.getAncestorOfClass( JViewport.class, p );
				Point     souris = e.getLocationOnScreen();
				int       maxX   = Math.max( 0, p.getWidth () - vue.getExtentSize().width  );
				int       maxY   = Math.max( 0, p.getHeight() - vue.getExtentSize().height );
				int       x      = p.vueDebut.x - ( souris.x - p.mainDebut.x );
				int       y      = p.vueDebut.y - ( souris.y - p.mainDebut.y );

				vue.setViewPosition( new Point( Math.max( 0, Math.min( x, maxX ) ), Math.max( 0, Math.min( y, maxY ) ) ) );
				return;
			}

			if ( p.debut == null ) return;

			p.courant = p.versImage( e );
			p.afficherPixel( p.courant );
			p.frameMere.afficherSelection( largeur( p.debut, p.courant ), hauteur( p.debut, p.courant ) );
			p.scrollRectToVisible( new Rectangle( e.getX(), e.getY(), 1, 1 ) );
			p.repaint();
		}

		public void mouseReleased( MouseEvent e )
		{
			PanelDecoupe p     = PanelDecoupe.this;
			Point        debut = p.debut;
			Point        fin;

			if ( p.mainDebut != null )
			{
				p.mainDebut = null;
				p.vueDebut  = null;
				p.majCurseur( p.frameMere.getOutil() );
				return;
			}

			if ( debut == null ) return;

			p.debut   = null;
			p.courant = null;
			fin       = p.versImage( e );

			// on retient la sélection si c'est un vrai rectangle
			if ( debut.x != fin.x && debut.y != fin.y )
			{
				p.selDebut = debut;
				p.selFin   = fin;
				p.frameMere.afficherSelection( largeur( debut, fin ), hauteur( debut, fin ) );
				p.frameMere.setSelectionPrete( true );
				p.frameMere.afficherStatut( "Sélection prête. Étape 3 : cliquez sur Enregistrer (Ctrl+S)." );
			}
			else
			{
				p.effacerSelection();   // simple clic : on annule la sélection
			}

			p.repaint();
		}

		/** Barre d'état : position et couleur du pixel sous la souris. */
		public void mouseMoved( MouseEvent e )
		{
			PanelDecoupe.this.afficherPixel( PanelDecoupe.this.versImage( e ) );
		}

		public void mouseExited( MouseEvent e )
		{
			PanelDecoupe.this.frameMere.afficherPixel( 0, 0, null );
		}

		/** Ctrl + molette : zoom centré sur la souris. Molette seule : défilement normal. */
		public void mouseWheelMoved( MouseWheelEvent e )
		{
			PanelDecoupe p = PanelDecoupe.this;
			JScrollPane  scroll;

			if ( e.isControlDown() )
			{
				if      ( e.getPreciseWheelRotation() < 0 ) p.zoomer( p.niveauSuivant  (), e.getPoint() );
				else if ( e.getPreciseWheelRotation() > 0 ) p.zoomer( p.niveauPrecedent(), e.getPoint() );
				return;
			}

			// Le panel écoute la molette : il faut renvoyer l'événement au JScrollPane, sinon il ne défile plus
			scroll = (JScrollPane) SwingUtilities.getAncestorOfClass( JScrollPane.class, p );
			if ( scroll != null ) scroll.dispatchEvent( SwingUtilities.convertMouseEvent( p, e, scroll ) );
		}
	}

	/** Envoie à la barre d'état la position et la couleur d'un pixel de l'image. */
	private void afficherPixel( Point pixel )
	{
		this.frameMere.afficherPixel( pixel.x, pixel.y, this.ctrl.getCouleur( pixel.x, pixel.y ) );
	}

	/**
	 * Raccourcis clavier : S, I, P, H pour les outils, Espace maintenu pour la main,
	 * + et - pour le zoom. Ils ne marchent que quand l'image a le focus (pas pendant la saisie d'un nom).
	 */
	private class GereClavier extends KeyAdapter
	{
		public void keyPressed( KeyEvent e )
		{
			PanelDecoupe p = PanelDecoupe.this;

			if ( e.isControlDown() || e.isAltDown() ) return;   // Ctrl+S, Ctrl+Z... sont gérés par le menu

			switch ( e.getKeyCode() )
			{
				case KeyEvent.VK_S -> p.frameMere.setOutil( Outil.SELECTION );
				case KeyEvent.VK_I -> p.frameMere.setOutil( Outil.PIPETTE   );
				case KeyEvent.VK_P -> p.frameMere.setOutil( Outil.POT       );
				case KeyEvent.VK_H -> p.frameMere.setOutil( Outil.MAIN      );
				case KeyEvent.VK_ESCAPE -> p.effacerSelection();
				case KeyEvent.VK_SPACE ->
				{
					// Main temporaire tant qu'Espace est enfoncé
					if ( p.outilAvantEspace == null && p.frameMere.getOutil() != Outil.MAIN )
					{
						p.outilAvantEspace = p.frameMere.getOutil();
						p.frameMere.setOutil( Outil.MAIN );
					}
				}
				default -> {}
			}
		}

		public void keyReleased( KeyEvent e )
		{
			PanelDecoupe p = PanelDecoupe.this;

			if ( e.getKeyCode() == KeyEvent.VK_SPACE && p.outilAvantEspace != null )
			{
				p.frameMere.setOutil( p.outilAvantEspace );
				p.outilAvantEspace = null;
			}
		}

		/** + et - : on regarde le caractère tapé, qui ne dépend pas de la disposition du clavier (AZERTY...). */
		public void keyTyped( KeyEvent e )
		{
			if ( e.getKeyChar() == '+' ) PanelDecoupe.this.zoomAvant  ();
			if ( e.getKeyChar() == '-' ) PanelDecoupe.this.zoomArriere();
		}
	}

	/** Palier de zoom juste au-dessus du zoom actuel. */
	private double niveauSuivant()
	{
		for ( int i = 0; i < NIVEAUX_ZOOM.length; i++ )
			if ( NIVEAUX_ZOOM[i] > this.zoom + 0.001 ) return NIVEAUX_ZOOM[i];
		return ZOOM_MAX;
	}

	/** Palier de zoom juste en dessous du zoom actuel. */
	private double niveauPrecedent()
	{
		for ( int i = NIVEAUX_ZOOM.length - 1; i >= 0; i-- )
			if ( NIVEAUX_ZOOM[i] < this.zoom - 0.001 ) return NIVEAUX_ZOOM[i];
		return Math.min( this.zoom, NIVEAUX_ZOOM[0] );
	}
}
