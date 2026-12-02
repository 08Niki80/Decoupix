package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

/**
 * Aperçu de la dernière imagette enregistrée, dans un carré de 96 x 96 pixels sur fond blanc
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelApercu extends JPanel
{
	private static final int TAILLE = 96;

	private BufferedImage image;


	public PanelApercu()
	{
		this.setPreferredSize( new Dimension( TAILLE, TAILLE ) );
	}

	public void setImage( BufferedImage image )
	{
		this.image = image;
		this.repaint();
	}

	/* Centré, à la plus petite des deux échelles (largeur, hauteur) pour ne pas le déformer. */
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
