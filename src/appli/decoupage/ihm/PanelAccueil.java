package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.*;

/**
 * Écran affiché à la place de l'image tant qu'aucune image n'est ouverte :
 * explique les étapes et propose d'ouvrir une image
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelAccueil extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameDecoupe frameMere;

	private JButton btnOuvrir;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelAccueil( FrameDecoupe frameMere )
	{
		JPanel panelCentre;
		JLabel lblTitre, lblEtapes;

		this.frameMere = frameMere;

		this.setLayout( new GridBagLayout() );   // GridBagLayout sans contrainte : le contenu est centré

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelCentre = new JPanel();
		panelCentre.setLayout( new BoxLayout( panelCentre, BoxLayout.Y_AXIS ) );
		panelCentre.setOpaque( false );

		lblTitre = new JLabel( "Aucune image ouverte" );
		lblTitre.setFont( new Font( "Segoe UI", Font.BOLD, 22 ) );

		this.btnOuvrir = new JButton( "Ouvrir une image...  (Ctrl+O)" );
		this.btnOuvrir.setFont( this.btnOuvrir.getFont().deriveFont( 15f ) );

		lblEtapes = new JLabel( "<html><b>Comment découper un sprite :</b><br><br>"
		                      + "1. Cliquez sur le fond de l'image avec la <b>Pipette</b> (touche I)<br>"
		                      + "2. Tracez un rectangle autour du sprite avec la <b>Sélection</b> (touche S)<br>"
		                      + "3. Cliquez sur <b>Enregistrer la sélection</b> (Ctrl+S)<br><br>"
		                      + "<font color='gray'>Zoom : Ctrl + molette, se déplacer : maintenir Espace et glisser</font></html>" );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		lblTitre      .setAlignmentX( Component.CENTER_ALIGNMENT );
		this.btnOuvrir.setAlignmentX( Component.CENTER_ALIGNMENT );
		lblEtapes     .setAlignmentX( Component.CENTER_ALIGNMENT );

		panelCentre.add( lblTitre                       );
		panelCentre.add( Box.createVerticalStrut( 20 )  );
		panelCentre.add( this.btnOuvrir                 );
		panelCentre.add( Box.createVerticalStrut( 30 )  );
		panelCentre.add( lblEtapes                      );

		this.add( panelCentre );
		this.setBackground( new Color( 0xF4F4F4 ) );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnOuvrir.addActionListener( this );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed( ActionEvent e )
	{
		if ( e.getSource() == this.btnOuvrir ) this.frameMere.choisirImage();
	}
}
