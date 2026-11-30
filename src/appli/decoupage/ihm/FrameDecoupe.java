package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.File;

import appli.decoupage.Controleur;
import appli.menu.ihm.MenuBarre;

/**
 * Frame du mode Découpe : image (3/4 de la largeur) et barre des paramètres à droite (1/4)
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class FrameDecoupe extends JFrame
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur      ctrl;
	private PanelDecoupe    panelDecoupe;
	private PanelParametres panelParametres;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public FrameDecoupe(Controleur ctrl)
	{
		GridBagConstraints gbc;
		JScrollPane        scrollImage;

		this.ctrl = ctrl;

		this.setTitle ( "Decoupe"  );
		this.setSize  ( 1920, 1080 );
		this.setLayout( new GridBagLayout() );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.panelDecoupe    = new PanelDecoupe   ( this.ctrl, this );
		this.panelParametres = new PanelParametres( this );
		scrollImage          = new JScrollPane    ( this.panelDecoupe );

		scrollImage.getVerticalScrollBar  ().setUnitIncrement( 20 );
		scrollImage.getHorizontalScrollBar().setUnitIncrement( 20 );

		// Taille préférée à 0 : la largeur est alors répartie uniquement selon les weightx (3/4 - 1/4)
		scrollImage         .setPreferredSize( new Dimension( 0, 0 ) );
		this.panelParametres.setPreferredSize( new Dimension( 0, 0 ) );

		this.panelParametres.setBorder( BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder( 0, 1, 0, 0, Color.GRAY ),
			this.panelParametres.getBorder() ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.setJMenuBar( new MenuBarre( this ) );

		gbc         = new GridBagConstraints();
		gbc.fill    = GridBagConstraints.BOTH;
		gbc.gridy   = 0;
		gbc.weighty = 1.0;

		gbc.gridx   = 0;
		gbc.weightx = 0.75;
		this.add( scrollImage, gbc );

		gbc.gridx   = 1;
		gbc.weightx = 0.25;
		this.add( this.panelParametres, gbc );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );
		this.setLocationRelativeTo( null );
		this.setVisible( true );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	public boolean isPipette() { return this.panelParametres.isPipette(); }


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void ouvrirImage( File fichier )
	{
		this.panelDecoupe.ouvrirImage( fichier );
	}

	public void enregistrerSelection()
	{
		this.panelDecoupe.enregistrerSelection();
	}

	public void afficherCouleurFond( Color couleur )
	{
		this.panelParametres.setCouleurFond( couleur );
	}

	public void afficherStatut( String message )
	{
		this.panelParametres.setStatut( message );
	}
}
