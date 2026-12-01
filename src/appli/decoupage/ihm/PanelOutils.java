package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.*;

import appli.utils.Couleurs;
import appli.utils.Icones;

/**
 * Choix de l'outil (sélection, pipette, pot de peinture, main), couleurs du pot et du fond, et zoom
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelOutils extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameDecoupe  frameMere;

	private JToggleButton btnSelection;
	private JToggleButton btnPipette;
	private JToggleButton btnPot;
	private JToggleButton btnMain;

	private Color         couleurPot;
	private JButton       btnCouleurPot;

	private int           couleurFond;
	private JLabel        lblCouleurFond;

	private JButton       btnZoomMoins;
	private JLabel        lblZoom;
	private JButton       btnZoomPlus;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelOutils( FrameDecoupe frameMere )
	{
		JPanel      panelPot, panelFond, panelZoom;
		ButtonGroup groupeOutils;

		this.frameMere = frameMere;

		this.setLayout( new GridLayout( 0, 1, 5, 5 ) );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.btnSelection = new JToggleButton( "Sélection"      , Icones.icone( "selection.png" ), true );
		this.btnPipette   = new JToggleButton( "Pipette"        , Icones.icone( "pipette.png"   )       );
		this.btnPot       = new JToggleButton( "Pot de peinture", Icones.icone( "pot.png"       )       );
		this.btnMain      = new JToggleButton( "Main"           , Icones.icone( "main.png"      )       );
		groupeOutils      = new ButtonGroup();

		panelPot           = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.couleurPot    = Color.WHITE;
		this.btnCouleurPot = new JButton();
		this.afficherCouleur( this.btnCouleurPot, this.couleurPot );

		panelFond           = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.lblCouleurFond = new JLabel();
		this.lblCouleurFond.setOpaque( true );

		panelZoom         = new JPanel( new GridLayout( 1, 3, 5, 5 ) );
		this.btnZoomMoins = new JButton( Icones.icone( "loupe_moins.png" ) );
		this.lblZoom      = new JLabel ( "x 1", JLabel.CENTER );
		this.btnZoomPlus  = new JButton( Icones.icone( "loupe_plus.png"  ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		groupeOutils.add( this.btnSelection );
		groupeOutils.add( this.btnPipette   );
		groupeOutils.add( this.btnPot       );
		groupeOutils.add( this.btnMain      );

		panelPot.add( new JLabel( "Couleur du pot :" ) );
		panelPot.add( this.btnCouleurPot );

		panelFond.add( new JLabel( "Fond (pipette) :" ) );
		panelFond.add( this.lblCouleurFond );

		panelZoom.add( this.btnZoomMoins );
		panelZoom.add( this.lblZoom      );
		panelZoom.add( this.btnZoomPlus  );

		this.add( new JLabel( "Outils" ) );
		this.add( this.btnSelection      );
		this.add( this.btnPipette        );
		this.add( this.btnPot            );
		this.add( this.btnMain           );
		this.add( panelPot               );
		this.add( panelFond              );
		this.add( panelZoom              );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnSelection .addActionListener( this );
		this.btnPipette   .addActionListener( this );
		this.btnPot       .addActionListener( this );
		this.btnMain      .addActionListener( this );
		this.btnCouleurPot.addActionListener( this );
		this.btnZoomMoins .addActionListener( this );
		this.btnZoomPlus  .addActionListener( this );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	public int getCouleurFond() { return this.couleurFond; }

	/* Couleur du pot en RGB, sans la transparence. */
	public int getCouleurPot() { return this.couleurPot.getRGB() & 0x00FFFFFF; }

	public Outil getOutil()
	{
		if ( this.btnPipette.isSelected() ) return Outil.PIPETTE;
		if ( this.btnPot    .isSelected() ) return Outil.POT;
		if ( this.btnMain   .isSelected() ) return Outil.MAIN;
		return Outil.SELECTION;
	}


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	/* La couleur du fond est affichée dans le label, avec son code écrit dessus (noir ou blanc pour rester lisible). */
	public void setCouleurFond( int rgb )
	{
		this.couleurFond = rgb & 0x00FFFFFF;
		this.lblCouleurFond.setBackground( new Color( this.couleurFond ) );
		this.lblCouleurFond.setForeground( Couleurs.contraste( new Color( this.couleurFond ) ) );
		this.lblCouleurFond.setText      ( Couleurs.texte    ( new Color( this.couleurFond ) ) );
	}

	/* Niveau de zoom affiché entre les deux loupes. */
	public void setZoom( int zoom )
	{
		this.lblZoom.setText( "x " + zoom );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed( ActionEvent e )
	{
		Color choix;

		if ( e.getSource() == this.btnSelection || e.getSource() == this.btnPipette || e.getSource() == this.btnPot
		  || e.getSource() == this.btnMain )
			this.frameMere.majCurseur( this.getOutil() );

		if ( e.getSource() == this.btnZoomMoins ) this.frameMere.zoomArriere();
		if ( e.getSource() == this.btnZoomPlus  ) this.frameMere.zoomAvant  ();

		if ( e.getSource() == this.btnCouleurPot )
		{
			choix = JColorChooser.showDialog( this.frameMere, "Couleur du pot de peinture", this.couleurPot );

			if ( choix != null )
			{
				this.couleurPot = choix;
				this.afficherCouleur( this.btnCouleurPot, choix );
			}
		}
	}

	/* Le bouton prend la couleur choisie, avec son code écrit dessus (noir ou blanc pour rester lisible). */
	private void afficherCouleur( JButton btn, Color couleur )
	{
		btn.setBackground( couleur );
		btn.setForeground( Couleurs.contraste( couleur ) );
		btn.setText      ( Couleurs.texte    ( couleur ) );
	}
}
