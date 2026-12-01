package appli.menu.ihm;

import javax.swing.*;

import appli.menu.Controleur;

/**
 * Frame de lancement de l'application permettant de choisir entre le mode Decouper et Calquer
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class FrameMenu extends JFrame
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	/**
	 * Contrôleur principal utilisé pour gérer les interactions entre l'interface graphique et la logique métier de l'application.
	 */
	private Controleur ctrl; 

	/**
	 * Panel de lancement contenant les options pour choisir entre Decouper et Calquer.
	 */
	private PanelMenu panelMenu;

	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */

	/**
	 * Constructeur de la classe qui crée la frame
	 * @param ctrl
	 */
	public FrameMenu(Controleur ctrl)
	{
		this.ctrl = ctrl;

		this.setTitle    ( "Sélection" );
		this.setSize     ( 350, 250    );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.panelMenu = new PanelMenu( this.ctrl, this );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.add( this.panelMenu );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */

		this.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );
		this.setLocationRelativeTo( null );
		this.setVisible( true );
	}

	
}