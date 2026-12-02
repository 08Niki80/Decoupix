package appli.menu.ihm;

import javax.swing.*;

import appli.menu.Controleur;

/**
 * Fenêtre d'accueil de Découpix : choix du mode Découpage ou Calque
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class FrameMenu extends JFrame
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur ctrl;
	private PanelMenu  panelMenu;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public FrameMenu( Controleur ctrl )
	{
		this.ctrl = ctrl;

		this.setTitle( "Découpix" );
		this.setSize ( 460, 300 );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.panelMenu = new PanelMenu( this.ctrl );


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
