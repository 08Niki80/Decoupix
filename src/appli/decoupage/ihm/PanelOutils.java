package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.*;

import appli.utils.Couleurs;
import appli.utils.Icones;
import appli.utils.Style;

/**
 * Outils, couleurs du pot et du fond, et zoom
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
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
		JPanel      panelOutils, panelCouleurs, panelZoom;
		ButtonGroup groupeOutils;

		this.frameMere = frameMere;

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelOutils       = new JPanel( new GridLayout( 2, 2, 5, 5 ) );
		this.btnSelection = new JToggleButton( "Sélection", Icones.icone( "selection.png" ), true );
		this.btnPipette   = new JToggleButton( "Pipette"  , Icones.icone( "pipette.png"   )       );
		this.btnPot       = new JToggleButton( "Pot"      , Icones.icone( "pot.png"       )       );
		this.btnMain      = new JToggleButton( "Main"     , Icones.icone( "main.png"      )       );
		groupeOutils      = new ButtonGroup();

		panelCouleurs       = new JPanel( new GridLayout( 2, 2, 5, 5 ) );
		this.couleurPot     = Color.WHITE;
		this.btnCouleurPot  = new JButton();
		this.lblCouleurFond = new JLabel( "", JLabel.CENTER );
		this.lblCouleurFond.setOpaque( true );
		this.afficherCouleurPot();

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

		panelOutils.add( this.btnSelection );
		panelOutils.add( this.btnPipette   );
		panelOutils.add( this.btnPot       );
		panelOutils.add( this.btnMain      );

		panelCouleurs.add( new JLabel( "Pot" ) );
		panelCouleurs.add( this.btnCouleurPot   );
		panelCouleurs.add( new JLabel( "Fond (pipette)" ) );
		panelCouleurs.add( this.lblCouleurFond  );

		panelZoom.add( this.btnZoomMoins );
		panelZoom.add( this.lblZoom      );
		panelZoom.add( this.btnZoomPlus  );

		this.setLayout( new GridLayout( 1, 1 ) );
		this.add( Style.empiler( new JComponent[] { Style.section( "Outils"  , panelOutils   ),
		                                            Style.section( "Couleurs", panelCouleurs ),
		                                            Style.section( "Zoom"    , panelZoom     ) } ) );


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
	public Outil getOutil()
	{
		if ( this.btnPipette.isSelected() ) return Outil.PIPETTE;
		if ( this.btnPot    .isSelected() ) return Outil.POT;
		if ( this.btnMain   .isSelected() ) return Outil.MAIN;
		return Outil.SELECTION;
	}

	public int getCouleurFond() { return this.couleurFond; }

	/* RGB, sans la transparence. */
	public int getCouleurPot () { return this.couleurPot.getRGB() & 0x00FFFFFF; }


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	public void setCouleurFond( int rgb )
	{
		Color couleur = new Color( rgb & 0x00FFFFFF );

		this.couleurFond = rgb & 0x00FFFFFF;
		this.lblCouleurFond.setBackground( couleur );
		this.lblCouleurFond.setForeground( Couleurs.contraste( couleur ) );
		this.lblCouleurFond.setText      ( Couleurs.texte    ( couleur ) );
	}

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

		if ( e.getSource() == this.btnSelection || e.getSource() == this.btnPipette
		  || e.getSource() == this.btnPot       || e.getSource() == this.btnMain )
			this.frameMere.majCurseur( this.getOutil() );

		if ( e.getSource() == this.btnZoomMoins ) this.frameMere.zoomArriere();
		if ( e.getSource() == this.btnZoomPlus  ) this.frameMere.zoomAvant  ();

		if ( e.getSource() == this.btnCouleurPot )
		{
			choix = JColorChooser.showDialog( this.frameMere, "Couleur du pot de peinture", this.couleurPot );

			if ( choix != null )
			{
				this.couleurPot = choix;
				this.afficherCouleurPot();
			}
		}
	}

	private void afficherCouleurPot()
	{
		this.btnCouleurPot.setBackground( this.couleurPot );
		this.btnCouleurPot.setForeground( Couleurs.contraste( this.couleurPot ) );
		this.btnCouleurPot.setText      ( Couleurs.texte    ( this.couleurPot ) );
	}
}
