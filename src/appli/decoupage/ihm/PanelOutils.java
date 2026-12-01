package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.*;

/**
 * Choix de l'outil (sélection, pipette, pot de peinture), couleurs du pot et du fond, et zoom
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

	private Color         couleurPot;
	private JButton       btnCouleurPot;

	private int           couleurFond;
	private JLabel        lblCouleurFond;

	private JButton       btnZoomMoins;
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
		this.btnSelection = new JToggleButton( "Sélection"      , Icones.icone( Outil.SELECTION ), true );
		this.btnPipette   = new JToggleButton( "Pipette"        , Icones.icone( Outil.PIPETTE   )       );
		this.btnPot       = new JToggleButton( "Pot de peinture", Icones.icone( Outil.POT       )       );
		groupeOutils      = new ButtonGroup();

		panelPot           = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.couleurPot    = Color.WHITE;
		this.btnCouleurPot = new JButton();
		this.btnCouleurPot.setBackground( this.couleurPot );

		panelFond           = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.lblCouleurFond = new JLabel();
		this.lblCouleurFond.setOpaque( true );

		panelZoom         = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.btnZoomMoins = new JButton( "Zoom -" );
		this.btnZoomPlus  = new JButton( "Zoom +" );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		groupeOutils.add( this.btnSelection );
		groupeOutils.add( this.btnPipette   );
		groupeOutils.add( this.btnPot       );

		panelPot.add( new JLabel( "Couleur du pot :" ) );
		panelPot.add( this.btnCouleurPot );

		panelFond.add( new JLabel( "Couleur du fond :" ) );
		panelFond.add( this.lblCouleurFond );

		panelZoom.add( this.btnZoomMoins );
		panelZoom.add( this.btnZoomPlus  );

		this.add( new JLabel( "Outils" ) );
		this.add( this.btnSelection      );
		this.add( this.btnPipette        );
		this.add( this.btnPot            );
		this.add( panelPot               );
		this.add( panelFond              );
		this.add( panelZoom              );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnSelection .addActionListener( this );
		this.btnPipette   .addActionListener( this );
		this.btnPot       .addActionListener( this );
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
		return Outil.SELECTION;
	}


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	/* La couleur du fond est affichée en fond du label. */
	public void setCouleurFond( int rgb )
	{
		this.couleurFond = rgb & 0x00FFFFFF;
		this.lblCouleurFond.setBackground( new Color( this.couleurFond ) );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed( ActionEvent e )
	{
		Color choix;

		if ( e.getSource() == this.btnSelection || e.getSource() == this.btnPipette || e.getSource() == this.btnPot )
			this.frameMere.majCurseur( this.getOutil() );

		if ( e.getSource() == this.btnZoomMoins ) this.frameMere.zoomArriere();
		if ( e.getSource() == this.btnZoomPlus  ) this.frameMere.zoomAvant  ();

		if ( e.getSource() == this.btnCouleurPot )
		{
			choix = JColorChooser.showDialog( this.frameMere, "Couleur du pot de peinture", this.couleurPot );

			if ( choix != null )
			{
				this.couleurPot = choix;
				this.btnCouleurPot.setBackground( choix );
			}
		}
	}
}
