package appli.decoupage.ihm;

import javax.imageio.ImageIO;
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
import java.io.IOException;

import appli.decoupage.Controleur;

/**
 * Affiche l'image en taille réelle (dans un JScrollPane), gère la pipette et le tracé de la zone à découper
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelDecoupe extends JPanel
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur   ctrl;
	private FrameDecoupe frameMere;

	private BufferedImage image;

	/** Couleur du fond prise avec la pipette (RGB), null tant qu'elle n'est pas choisie. */
	private Integer couleurFond;

	/** Rectangle en cours de tracé. */
	private Point debut;
	private Point courant;

	/** Sélection retenue (de selDebut à selFin), en attente d'enregistrement. */
	private Point selDebut;
	private Point selFin;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelDecoupe(Controleur ctrl, FrameDecoupe frameMere)
	{
		GereSouris gereSouris;

		this.ctrl      = ctrl;
		this.frameMere = frameMere;

		this.setCursor( Cursor.getPredefinedCursor( Cursor.CROSSHAIR_CURSOR ) );

		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		gereSouris = new GereSouris();
		this.addMouseListener      ( gereSouris );
		this.addMouseMotionListener( gereSouris );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void ouvrirImage( File fichier )
	{
		try                     { this.image = ImageIO.read( fichier ); }
		catch ( IOException e ) { this.image = null; }

		if ( this.image == null )
		{
			JOptionPane.showMessageDialog( this.frameMere, "Impossible d'ouvrir l'image : " + fichier.getName(),
			                               "Erreur", JOptionPane.ERROR_MESSAGE );
			return;
		}

		this.ctrl.chargerImage( fichier.getAbsolutePath() );
		this.selDebut    = null;
		this.selFin      = null;
		this.couleurFond = null;
		this.frameMere.afficherCouleurFond( null );

		this.revalidate();   // nouvelle taille -> scrollbars
		this.repaint();
	}

	/**
	 * La taille du panel est celle de l'image : c'est ce qui fait apparaître les scrollbars.
	 */
	public Dimension getPreferredSize()
	{
		if ( this.image == null ) return new Dimension( 0, 0 );
		return new Dimension( this.image.getWidth(), this.image.getHeight() );
	}

	protected void paintComponent( Graphics g )
	{
		Rectangle zone;

		super.paintComponent( g );

		if ( this.image == null ) return;
		g.drawImage( this.image, 0, 0, null );

		// Sélection retenue : en vert
		if ( this.selDebut != null )
		{
			zone = new Rectangle( this.selDebut );
			zone.add( this.selFin );

			g.setColor( Color.GREEN );
			g.drawRect( zone.x, zone.y, zone.width, zone.height );
		}

		// Rectangle en cours de tracé : en rouge
		if ( this.debut != null )
		{
			zone = new Rectangle( this.debut );
			zone.add( this.courant );

			g.setColor( Color.RED );
			g.drawRect( zone.x, zone.y, zone.width, zone.height );
		}
	}

	/**
	 * Demande au contrôleur de découper et d'enregistrer la sélection retenue
	 */
	public void enregistrerSelection()
	{
		File fichier;

		if ( this.couleurFond == null || this.selDebut == null )
		{
			JOptionPane.showMessageDialog( this.frameMere,
			                               "Choisissez d'abord la couleur du fond avec la pipette, "
			                             + "puis tracez un rectangle autour d'une diapo.",
			                               "Erreur", JOptionPane.ERROR_MESSAGE );
			return;
		}

		try
		{
			fichier = this.ctrl.selectionZone( this.selDebut.x, this.selFin.x, this.selDebut.y, this.selFin.y,
			                                   this.couleurFond );
			this.frameMere.afficherStatut( "Enregistré : " + fichier.getName() );

			this.selDebut = null;
			this.selFin   = null;
			this.repaint();
		}
		catch ( RuntimeException e )
		{
			JOptionPane.showMessageDialog( this.frameMere, "Impossible de découper la sélection :\n" + e.getMessage(),
			                               "Erreur", JOptionPane.ERROR_MESSAGE );
		}
	}


	/* ----------------- */
	/*  Classe interne   */
	/* ----------------- */
	private class GereSouris extends MouseAdapter
	{
		public void mousePressed( MouseEvent e )
		{
			BufferedImage image = PanelDecoupe.this.image;

			if ( image == null || !SwingUtilities.isLeftMouseButton( e ) ) return;

			// Pipette : on prend la couleur du pixel cliqué comme couleur du fond
			if ( PanelDecoupe.this.frameMere.isPipette() )
			{
				if ( e.getX() < image.getWidth() && e.getY() < image.getHeight() )
				{
					PanelDecoupe.this.couleurFond = image.getRGB( e.getX(), e.getY() ) & 0x00FFFFFF;
					PanelDecoupe.this.frameMere.afficherCouleurFond( new Color( PanelDecoupe.this.couleurFond ) );
				}
				return;
			}

			PanelDecoupe.this.debut   = e.getPoint();
			PanelDecoupe.this.courant = e.getPoint();
		}

		public void mouseDragged( MouseEvent e )
		{
			if ( PanelDecoupe.this.debut == null ) return;

			PanelDecoupe.this.courant = e.getPoint();
			PanelDecoupe.this.scrollRectToVisible( new Rectangle( e.getX(), e.getY(), 1, 1 ) );
			PanelDecoupe.this.repaint();
		}

		public void mouseReleased( MouseEvent e )
		{
			Point debut = PanelDecoupe.this.debut;

			if ( debut == null ) return;

			PanelDecoupe.this.debut   = null;
			PanelDecoupe.this.courant = null;

			// on retient la sélection si c'est un vrai rectangle
			if ( debut.x != e.getX() && debut.y != e.getY() )
			{
				PanelDecoupe.this.selDebut = debut;
				PanelDecoupe.this.selFin   = e.getPoint();
			}

			PanelDecoupe.this.repaint();
		}
	}
}
