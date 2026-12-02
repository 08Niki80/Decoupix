package appli.menu.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.*;

import appli.menu.ControleurMenu;
import appli.utils.Icones;
import appli.utils.Style;

/**
 * Accueil : le nom de l'application et les deux boutons de mode
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelMenu extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Attributs    */
	/* ------------- */
	private ControleurMenu ctrl;

	private JButton    btnDecouper;
	private JButton    btnCalquer;


	/* ----------------- */
	/*  Constructeur     */
	/* ----------------- */
	public PanelMenu( ControleurMenu ctrl )
	{
		JPanel panelTitre, panelBoutons, panelContenu;
		JLabel lblNom, lblConsigne;

		this.ctrl = ctrl;

		this.setLayout( new BorderLayout() );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelTitre  = new JPanel( new GridLayout( 2, 1 ) );
		lblNom      = new JLabel( "Découpix", JLabel.CENTER );
		lblConsigne = new JLabel( "Choisissez un mode", JLabel.CENTER );

		lblNom.setFont      ( new Font( "SansSerif", Font.BOLD, 32 ) );
		lblNom.setForeground( Style.COULEUR_TITRE );

		panelBoutons     = new JPanel( new GridLayout( 1, 2, Style.ESPACE * 2, Style.ESPACE ) );
		this.btnDecouper = new JButton( "Découper", Icones.icone( "selection.png" ) );
		this.btnCalquer  = new JButton( "Calquer" , Icones.icone( "crayon.png"    ) );

		this.btnDecouper.setVerticalTextPosition  ( JButton.BOTTOM );
		this.btnDecouper.setHorizontalTextPosition( JButton.CENTER );
		this.btnCalquer .setVerticalTextPosition  ( JButton.BOTTOM );
		this.btnCalquer .setHorizontalTextPosition( JButton.CENTER );

		panelContenu = new JPanel( new BorderLayout( 0, Style.ESPACE * 2 ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		panelTitre.add( lblNom      );
		panelTitre.add( lblConsigne );

		panelBoutons.add( this.btnDecouper );
		panelBoutons.add( this.btnCalquer  );

		panelContenu.add( panelTitre  , BorderLayout.NORTH  );
		panelContenu.add( panelBoutons, BorderLayout.CENTER );

		this.add( Style.marges( Style.marges( panelContenu ) ), BorderLayout.CENTER );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnDecouper.addActionListener( this );
		this.btnCalquer .addActionListener( this );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed( ActionEvent e )
	{
		if ( e.getSource() == this.btnDecouper ) this.ctrl.initDecouper();
		if ( e.getSource() == this.btnCalquer  ) this.ctrl.initCalquer ();
	}
}
