package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.*;

/**
 * Barre des paramètres de découpe (nom du fichier et numérotation)
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelParametres extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameDecoupe frameMere;

	private JTextField txtNomFic;
	private JTextField txtNumerotation;
	private JButton    btnEnregistrer;
	private JLabel     lblStatut;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelParametres( FrameDecoupe frameMere )
	{
		JPanel panelHaut, panelChamps, panelBas;
		JLabel lblTitre, lblAide;

		this.frameMere = frameMere;

		this.setLayout( new BorderLayout() );
		this.setBorder( BorderFactory.createEmptyBorder( 10, 10, 10, 10 ) );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelHaut = new JPanel( new BorderLayout( 0, 15 ) );
		lblTitre  = new JLabel( "Paramètres" );
		lblTitre.setFont( new Font( "Segoe UI", Font.BOLD, 15 ) );

		panelChamps          = new JPanel( new GridLayout( 2, 2, 5, 5 ) );
		this.txtNomFic       = new JTextField( "sprite", 10 );
		this.txtNumerotation = new JTextField( "000", 10    );

		panelBas            = new JPanel( new GridLayout( 0, 1, 5, 5 ) );
		lblAide             = new JLabel( "<html>Tracez un rectangle autour d'une diapo en partant du fond, "
		                                + "puis enregistrez la sélection.</html>" );
		this.btnEnregistrer = new JButton( "Enregistrer la sélection" );
		this.lblStatut      = new JLabel ( " " );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		panelChamps.add( new JLabel( "Nom du fichier :" ) );
		panelChamps.add( this.txtNomFic                    );
		panelChamps.add( new JLabel( "Numérotation :"   ) );
		panelChamps.add( this.txtNumerotation              );

		panelBas.add( lblAide             );
		panelBas.add( this.btnEnregistrer );
		panelBas.add( this.lblStatut      );

		// Tout est regroupé en haut pour éviter que les champs s'étirent sur toute la hauteur
		panelHaut.add( lblTitre   , BorderLayout.NORTH  );
		panelHaut.add( panelChamps, BorderLayout.CENTER );
		panelHaut.add( panelBas   , BorderLayout.SOUTH  );

		this.add( panelHaut, BorderLayout.NORTH );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnEnregistrer.addActionListener( this );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	public String getNomFichier  () { return this.txtNomFic      .getText().trim(); }
	public String getNumerotation() { return this.txtNumerotation.getText().trim(); }

	public void setStatut( String message )
	{
		this.lblStatut.setText( message );
	}

	public void actionPerformed( ActionEvent e )
	{
		if ( e.getSource() == this.btnEnregistrer ) this.frameMere.enregistrerSelection();
	}
}
