package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.*;

/**
 * Barre des paramètres de découpe (pipette, couleur du fond et enregistrement)
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelParametres extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameDecoupe frameMere;

	private JToggleButton btnPipette;
	private JLabel        lblCouleurFond;
	private JButton       btnEnregistrer;
	private JLabel        lblStatut;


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

		panelChamps         = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.btnPipette     = new JToggleButton( "Pipette" );
		this.lblCouleurFond = new JLabel( "aucune", SwingConstants.CENTER );
		this.lblCouleurFond.setBorder( BorderFactory.createLineBorder( Color.GRAY ) );

		panelBas            = new JPanel( new GridLayout( 0, 1, 5, 5 ) );
		lblAide             = new JLabel( "<html>1. Pipette : cliquez sur le fond.<br>"
		                                + "2. Tracez un rectangle autour d'une diapo.<br>"
		                                + "3. Enregistrez la sélection.</html>" );
		this.btnEnregistrer = new JButton( "Enregistrer la sélection" );
		this.lblStatut      = new JLabel ( " " );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		panelChamps.add( this.btnPipette     );
		panelChamps.add( this.lblCouleurFond );

		panelBas.add( lblAide             );
		panelBas.add( this.btnEnregistrer );
		panelBas.add( this.lblStatut      );

		// Tout est regroupé en haut pour éviter que les composants s'étirent sur toute la hauteur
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
	public boolean isPipette() { return this.btnPipette.isSelected(); }

	/**
	 * Affiche la couleur du fond choisie (null = aucune) et désactive la pipette
	 */
	public void setCouleurFond( Color couleur )
	{
		this.btnPipette.setSelected( false );

		if ( couleur == null )
		{
			this.lblCouleurFond.setOpaque( false );
			this.lblCouleurFond.setText  ( "aucune" );
		}
		else
		{
			this.lblCouleurFond.setOpaque    ( true );
			this.lblCouleurFond.setBackground( couleur );
			this.lblCouleurFond.setText      ( String.format( "#%06X", couleur.getRGB() & 0xFFFFFF ) );
			this.lblCouleurFond.setForeground( couleur.getRed() + couleur.getGreen() + couleur.getBlue() < 384
			                                   ? Color.WHITE : Color.BLACK );
		}

		this.lblCouleurFond.repaint();
	}

	public void setStatut( String message )
	{
		this.lblStatut.setText( message );
	}

	public void actionPerformed( ActionEvent e )
	{
		if ( e.getSource() == this.btnEnregistrer ) this.frameMere.enregistrerSelection();
	}
}
