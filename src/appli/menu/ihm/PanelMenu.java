package appli.menu.ihm;

import javax.swing.*;

import appli.menu.Controleur;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.*;

/**
 * Panel de la frame de lancement de l'application
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelMenu extends JPanel implements ActionListener 
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur     ctrl     ;
	private FrameMenu frameMere;

	private JLabel lblLancement;

	private JButton btnDecouper; 
	private JButton btnCalquer;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */

	/**
	 * Constructeur du panel permettant de choisir entre 2 boutons 
	 * @param ctrl
	 * @param frameMere
	 */
	public PanelMenu(Controleur ctrl, FrameMenu frameMere)
	{
		JPanel panelSud, panelCentre;

		this.ctrl      = ctrl;
		this.frameMere = frameMere;

		this.setLayout( new BorderLayout() );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelSud    = new JPanel ()       ;
		this.btnDecouper = new JButton( "Decouper" );
		this.btnCalquer = new JButton( "Calquer" );

		panelCentre        = new JPanel();
		this.lblLancement  = new JLabel();

		// Créations diverses
		this.lblLancement.setText( "Veuillez choisir un mode pour l'application" );
		this.lblLancement.setFont( new Font( "Segoe UI", Font.BOLD, 15 )         );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		panelSud.add( this.btnDecouper );
		panelSud.add( this.btnCalquer );

		panelCentre.add( this.lblLancement );

		this.add( panelSud   , BorderLayout.SOUTH );
		this.add( panelCentre, BorderLayout.CENTER );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnDecouper.addActionListener( this );
		this.btnCalquer.addActionListener( this );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */

	/**
	 * permet de gérer les événements interactifs de l'application
	 * @param e l'événement à traiter
	 */
	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.btnDecouper )
			this.ctrl.initDecouper();

		/*if ( e.getSource() == this.btnCalquer )
			this.ctrl.initCalquer();*/
	}
}