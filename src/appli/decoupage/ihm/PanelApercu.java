package appli.decoupage.ihm;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import javax.swing.*;

/**
 * Aperçu de la dernière imagette enregistré, agrandi ou réduit pour tenir dans un carré de 96 x 96 pixels
 * sans être déformé. Le fond blanc laisse voir les parties transparentes de l'imagette.
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelApercu extends JPanel
{
	/* ------------- */
	/*  Constantes   */
	/* ------------- */
	private static final int TAILLE = 96;


	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private BufferedImage image;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelApercu()
	{
		this.setPreferredSize( new Dimension( TAILLE, TAILLE ) );
	}


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	public void setImage( BufferedImage image )
	{
		this.image = image;
		this.repaint();
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	/*
	 * L'imagette est dessinée au centre, à l'échelle qui la fait tenir dans le carré :
	 * la plus petite des deux règles de trois (en largeur et en hauteur), pour ne pas la déformer.
	 */
	public void paintComponent( Graphics g )
	{
		double echelle;
		int    largeur, hauteur;

		super.paintComponent( g );

		g.setColor( Color.WHITE );
		g.fillRect( 0, 0, this.getWidth(), this.getHeight() );

		if ( this.image == null ) return;

		echelle = Math.min( (double) this.getWidth () / this.image.getWidth (),
		                    (double) this.getHeight() / this.image.getHeight() );
		largeur = (int) ( this.image.getWidth () * echelle );
		hauteur = (int) ( this.image.getHeight() * echelle );

		g.drawImage( this.image, ( this.getWidth() - largeur ) / 2, ( this.getHeight() - hauteur ) / 2, largeur, hauteur, null );
	}
}
