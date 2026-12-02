package appli.calque.ihm;

import javax.swing.*;

import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.*;

import appli.utils.Couleurs;
import appli.utils.Icones;
import appli.utils.Style;

/**
 * Outils, forme du tracé, couleur, épaisseur et zoom
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelOutils extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Constantes   */
	/* ------------- */
	private static final String[] FORMES_CRAYON = { "Libre", "Points", "Rectangle", "Cercle" };
	private static final String[] FORMES_GOMME  = { "Libre", "Points" };
	private static final String[] TAILLES       = { "1", "2", "4", "6", "8", "10", "12", "14", "16", "18", "20" };


	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameCalque       frameMere;

	private JToggleButton     btnCrayon;
	private JToggleButton     btnPot;
	private JToggleButton     btnGomme;
	private JToggleButton     btnMain;

	private JComboBox<String> cbForme;
	private ImageIcon[]       tabIconesFormes;
	private JButton           btnFinirTrait;

	private Color             couleur;
	private JButton           btnCouleur;
	private JComboBox<String> cbEpaisseur;

	private JButton           btnZoomMoins;
	private JLabel            lblZoom;
	private JButton           btnZoomPlus;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelOutils( FrameCalque frameMere )
	{
		JPanel      panelOutils, panelForme, panelTrait, panelZoom;
		ButtonGroup groupeOutils;

		this.frameMere = frameMere;

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelOutils    = new JPanel( new GridLayout( 2, 2, 5, 5 ) );
		this.btnCrayon = new JToggleButton( "Crayon", Icones.icone( "crayon.png" ), true );
		this.btnPot    = new JToggleButton( "Pot"   , Icones.icone( "pot.png"    )       );
		this.btnGomme  = new JToggleButton( "Gomme" , Icones.icone( "gomme.png"  )       );
		this.btnMain   = new JToggleButton( "Main"  , Icones.icone( "main.png"   )       );
		groupeOutils   = new ButtonGroup();

		panelForme           = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.tabIconesFormes = new ImageIcon[FORMES_CRAYON.length];
		for ( int i = 0; i < FORMES_CRAYON.length; i++ )
			this.tabIconesFormes[i] = Icones.icone( "forme_" + FORMES_CRAYON[i].toLowerCase() + ".png" );

		this.cbForme = new JComboBox<String>( FORMES_CRAYON );
		this.cbForme.setSelectedIndex( Forme.POINTS.ordinal() );
		this.cbForme.setRenderer( new RenduForme( FORMES_CRAYON, this.tabIconesFormes ) );

		this.btnFinirTrait = new JButton( "Finir le trait (clic droit)" );
		this.btnFinirTrait.setEnabled( false );

		panelTrait       = new JPanel( new GridLayout( 2, 2, 5, 5 ) );
		this.couleur     = Color.BLACK;
		this.btnCouleur  = new JButton();
		this.afficherCouleur( this.couleur );
		this.cbEpaisseur = new JComboBox<String>( TAILLES );
		this.cbEpaisseur.setEditable( true );

		panelZoom         = new JPanel( new GridLayout( 1, 3, 5, 5 ) );
		this.btnZoomMoins = new JButton( Icones.icone( "loupe_moins.png" ) );
		this.lblZoom      = new JLabel ( "x 1", JLabel.CENTER );
		this.btnZoomPlus  = new JButton( Icones.icone( "loupe_plus.png"  ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		groupeOutils.add( this.btnCrayon );
		groupeOutils.add( this.btnPot    );
		groupeOutils.add( this.btnGomme  );
		groupeOutils.add( this.btnMain   );

		panelOutils.add( this.btnCrayon );
		panelOutils.add( this.btnPot    );
		panelOutils.add( this.btnGomme  );
		panelOutils.add( this.btnMain   );

		panelForme.add( this.cbForme       );
		panelForme.add( this.btnFinirTrait );

		panelTrait.add( new JLabel( "Couleur"   ) );
		panelTrait.add( this.btnCouleur           );
		panelTrait.add( new JLabel( "Épaisseur" ) );
		panelTrait.add( this.cbEpaisseur          );

		panelZoom.add( this.btnZoomMoins );
		panelZoom.add( this.lblZoom      );
		panelZoom.add( this.btnZoomPlus  );

		this.setLayout( new GridLayout( 1, 1 ) );
		this.add( Style.empiler( new JComponent[] { Style.section( "Outils", panelOutils ),
		                                            Style.section( "Forme" , panelForme  ),
		                                            Style.section( "Trait" , panelTrait  ),
		                                            Style.section( "Zoom"  , panelZoom   ) } ) );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnCrayon    .addActionListener( this );
		this.btnPot       .addActionListener( this );
		this.btnGomme     .addActionListener( this );
		this.btnMain      .addActionListener( this );
		this.cbForme      .addActionListener( this );
		this.btnFinirTrait.addActionListener( this );
		this.btnCouleur   .addActionListener( this );
		this.btnZoomMoins .addActionListener( this );
		this.btnZoomPlus  .addActionListener( this );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	public Outil getOutil()
	{
		if ( this.btnPot  .isSelected() ) return Outil.POT;
		if ( this.btnGomme.isSelected() ) return Outil.GOMME;
		if ( this.btnMain .isSelected() ) return Outil.MAIN;
		return Outil.CRAYON;
	}

	/* La liste a le même ordre que l'enum Forme. */
	public Forme getForme()
	{
		if ( this.cbForme.getSelectedIndex() < 0 ) return Forme.POINTS;

		return Forme.values()[ this.cbForme.getSelectedIndex() ];
	}

	/* RGB, sans la transparence. */
	public int getCouleur() { return this.couleur.getRGB() & 0x00FFFFFF; }

	/* Valeur choisie ou tapée (lue même sans Entrée), entre 1 et 50 ; 1 si ce n'est pas un nombre. */
	public int getEpaisseur()
	{
		int epaisseur;

		try
		{
			epaisseur = Integer.parseInt( this.cbEpaisseur.getEditor().getItem().toString().trim() );
		}
		catch ( NumberFormatException e ) { epaisseur = 1; }

		return Math.max( 1, Math.min( 50, epaisseur ) );
	}


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	public void setTraitEnCours( boolean enCours ) { this.btnFinirTrait.setEnabled( enCours ); }
	public void setZoom        ( int zoom        ) { this.lblZoom.setText( "x " + zoom );       }


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed( ActionEvent e )
	{
		Color choix;

		if ( e.getSource() == this.btnCrayon || e.getSource() == this.btnPot
		  || e.getSource() == this.btnGomme  || e.getSource() == this.btnMain )
			this.majFormes();

		if ( e.getSource() == this.btnCrayon || e.getSource() == this.btnPot  || e.getSource() == this.btnGomme
		  || e.getSource() == this.btnMain   || e.getSource() == this.cbForme )
			this.frameMere.changerOutil( this.getOutil() );

		if ( e.getSource() == this.btnFinirTrait ) this.frameMere.finirTrait ();
		if ( e.getSource() == this.btnZoomMoins  ) this.frameMere.zoomArriere();
		if ( e.getSource() == this.btnZoomPlus   ) this.frameMere.zoomAvant  ();

		if ( e.getSource() == this.btnCouleur )
		{
			choix = JColorChooser.showDialog( this.frameMere, "Couleur du tracé", this.couleur );

			if ( choix != null )
			{
				this.couleur = choix;
				this.afficherCouleur( choix );
			}
		}
	}

	/* La gomme n'a que Libre et Points ; le pot et la main n'ont pas de forme. */
	private void majFormes()
	{
		String[] formes = FORMES_CRAYON;
		int      index  = this.cbForme.getSelectedIndex();

		if ( this.getOutil() == Outil.GOMME ) formes = FORMES_GOMME;

		this.cbForme.removeAllItems();
		for ( String forme : formes )
			this.cbForme.addItem( forme );

		this.cbForme.setSelectedIndex( Math.max( 0, Math.min( index, formes.length - 1 ) ) );
		this.cbForme.setEnabled( this.getOutil() == Outil.CRAYON || this.getOutil() == Outil.GOMME );
	}

	private void afficherCouleur( Color couleur )
	{
		this.btnCouleur.setBackground( couleur );
		this.btnCouleur.setForeground( Couleurs.contraste( couleur ) );
		this.btnCouleur.setText      ( Couleurs.texte    ( couleur ) );
	}
}
