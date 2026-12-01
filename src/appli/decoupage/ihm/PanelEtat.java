package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * Barre d'état en bas de la fenêtre : dernier message, pixel sous la souris (position et couleur)
 * et taille de la sélection
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelEtat extends JPanel
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private JLabel lblMessage;
	private JLabel lblPosition;
	private JLabel lblCouleur;
	private JLabel lblApercuCouleur;
	private JLabel lblSelection;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelEtat()
	{
		JPanel panelInfos;

		this.setLayout( new BorderLayout() );
		this.setBorder( BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder( 1, 0, 0, 0, Color.GRAY ),
			BorderFactory.createEmptyBorder( 3, 8, 3, 8 ) ) );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelInfos            = new JPanel( new FlowLayout( FlowLayout.RIGHT, 15, 0 ) );
		this.lblMessage       = new JLabel( "Ouvrez une image pour commencer (Ctrl+O)" );
		this.lblPosition      = new JLabel();
		this.lblCouleur       = new JLabel();
		this.lblApercuCouleur = new JLabel();
		this.lblSelection     = new JLabel();

		this.lblApercuCouleur.setOpaque         ( true );
		this.lblApercuCouleur.setPreferredSize  ( new Dimension( 14, 14 ) );
		this.lblApercuCouleur.setBorder         ( BorderFactory.createLineBorder( Color.GRAY ) );

		this.effacerPixel();
		this.setSelection( 0, 0 );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		panelInfos.add( this.lblSelection     );
		panelInfos.add( this.lblPosition      );
		panelInfos.add( this.lblApercuCouleur );
		panelInfos.add( this.lblCouleur       );

		this.add( this.lblMessage, BorderLayout.CENTER );
		this.add( panelInfos     , BorderLayout.EAST   );
	}


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	public void setMessage( String message )
	{
		this.lblMessage.setText( message );
	}

	/** Pixel sous la souris : position et couleur. */
	public void setPixel( int x, int y, int couleur )
	{
		this.lblPosition     .setText      ( "x : " + x + "   y : " + y );
		this.lblCouleur      .setText      ( String.format( "#%06X", couleur & 0xFFFFFF ) );
		this.lblApercuCouleur.setBackground( new Color( couleur & 0xFFFFFF ) );
		this.lblApercuCouleur.setVisible   ( true );
	}

	/** La souris n'est plus sur l'image. */
	public void effacerPixel()
	{
		this.lblPosition     .setText   ( "x : -   y : -" );
		this.lblCouleur      .setText   ( "#------" );
		this.lblApercuCouleur.setVisible( false );
	}

	/** Taille de la sélection en pixels (0 : aucune sélection). */
	public void setSelection( int largeur, int hauteur )
	{
		if ( largeur == 0 || hauteur == 0 ) this.lblSelection.setText( "Aucune sélection" );
		else                                this.lblSelection.setText( "Sélection : " + largeur + " x " + hauteur + " px" );
	}
}
