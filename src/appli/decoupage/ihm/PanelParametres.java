package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.event.*;

/**
 * Barre des paramètres de découpe, organisée en étapes :
 * outils et zoom, puis 1. couleur du fond, 2. sélection, 3. enregistrement
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelParametres extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Constantes   */
	/* ------------- */
	private static final Color GRIS = new Color( 0x666666 );
	private static final Color VERT = new Color( 0x1E8C3A );


	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameDecoupe frameMere;

	private JToggleButton btnSelection;
	private JToggleButton btnPipette;
	private JToggleButton btnPot;
	private JToggleButton btnMain;

	private Color      couleurRemplissage;
	private JButton    btnCouleurRemplissage;

	private JLabel     lblZoom;
	private JButton    btnZoomMoins;
	private JButton    btnZoomPlus;
	private JButton    btnZoomReel;
	private JButton    btnZoomAjuster;

	/** Couleur de fond choisie à la pipette (null tant qu'aucune image n'est ouverte). */
	private Integer    couleurFond;
	private JLabel     lblCouleurFond;

	private JLabel     lblEtatSelection;

	private JTextField txtNomFic;
	private JTextField txtNumerotation;
	private JCheckBox  cbRedimensionner;
	private JTextField txtLargeur;
	private JTextField txtHauteur;
	private JLabel     lblProchainFichier;
	private JButton    btnEnregistrer;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelParametres( FrameDecoupe frameMere )
	{
		JPanel      panelHaut, panelOutils, panelBoutonsOutils, panelPot, panelZoom, panelBoutonsZoom;
		JPanel      panelFond, panelSelection, panelEnregistrement, panelChamps, panelTailles, panelBouton;
		ButtonGroup groupeOutils;
		GereClavier gereClavier;

		this.frameMere = frameMere;

		this.setLayout( new BorderLayout() );
		this.setBorder( BorderFactory.createEmptyBorder( 10, 10, 10, 10 ) );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelHaut = new JPanel();
		panelHaut.setLayout( new BoxLayout( panelHaut, BoxLayout.Y_AXIS ) );

		// Outils : icône (identique au curseur) + raccourci clavier
		panelOutils        = PanelParametres.section( "Outils", new BorderLayout( 0, 8 ) );
		panelBoutonsOutils = new JPanel( new GridLayout( 4, 1, 0, 4 ) );
		this.btnSelection  = new JToggleButton( PanelParametres.texteOutil( "Sélection"      , "S"      ), Icones.icone( Outil.SELECTION ), true );
		this.btnPipette    = new JToggleButton( PanelParametres.texteOutil( "Pipette"        , "I"      ), Icones.icone( Outil.PIPETTE   )       );
		this.btnPot        = new JToggleButton( PanelParametres.texteOutil( "Pot de peinture", "P"      ), Icones.icone( Outil.POT       )       );
		this.btnMain       = new JToggleButton( PanelParametres.texteOutil( "Main"           , "Espace" ), Icones.icone( Outil.MAIN      )       );

		this.btnSelection.setToolTipText( "Tracer un rectangle autour d'un sprite" );
		this.btnPipette  .setToolTipText( "Cliquer sur l'image pour choisir la couleur du fond" );
		this.btnPot      .setToolTipText( "Cliquer sur une zone pour la remplir avec la couleur du pot" );
		this.btnMain     .setToolTipText( "Glisser pour déplacer l'image (ou maintenir Espace, ou clic molette)" );

		groupeOutils = new ButtonGroup();

		panelPot                   = new JPanel( new GridLayout( 1, 2, 5, 0 ) );
		this.couleurRemplissage    = Color.WHITE;
		this.btnCouleurRemplissage = new JButton();
		this.afficherCouleur( this.btnCouleurRemplissage, this.couleurRemplissage );
		this.btnCouleurRemplissage.setToolTipText( "Choisir la couleur du pot de peinture" );

		// Zoom
		panelZoom           = PanelParametres.section( "Zoom", new BorderLayout( 0, 5 ) );
		panelBoutonsZoom    = new JPanel( new GridLayout( 1, 4, 5, 5 ) );
		this.lblZoom        = new JLabel ( "Zoom : 100 %" );
		this.lblZoom.setToolTipText( "Ctrl + molette, ou touches + et -" );
		this.btnZoomMoins   = new JButton( "-"       );
		this.btnZoomPlus    = new JButton( "+"       );
		this.btnZoomReel    = new JButton( "100 %"   );
		this.btnZoomAjuster = new JButton( "Ajuster" );

		this.btnZoomMoins  .setToolTipText( "Zoom arrière (touche -)" );
		this.btnZoomPlus   .setToolTipText( "Zoom avant (touche +)" );
		this.btnZoomReel   .setToolTipText( "Taille réelle" );
		this.btnZoomAjuster.setToolTipText( "Afficher toute l'image dans la fenêtre" );

		// Étape 1 : couleur du fond
		panelFond           = PanelParametres.section( "1. Couleur du fond", new GridLayout( 0, 1, 0, 4 ) );
		this.lblCouleurFond = new JLabel( "aucune", SwingConstants.CENTER );
		this.lblCouleurFond.setOpaque( true );
		this.lblCouleurFond.setBorder( BorderFactory.createLineBorder( Color.GRAY ) );

		// Étape 2 : sélection
		panelSelection        = PanelParametres.section( "2. Sélection", new GridLayout( 0, 1, 0, 4 ) );
		this.lblEtatSelection = new JLabel();

		// Étape 3 : enregistrement
		panelEnregistrement     = PanelParametres.section( "3. Enregistrement", null );
		panelEnregistrement.setLayout( new BoxLayout( panelEnregistrement, BoxLayout.Y_AXIS ) );
		panelChamps             = new JPanel( new GridLayout( 2, 2, 5, 5 ) );
		this.txtNomFic          = new JTextField( "sprite", 10 );
		this.txtNumerotation    = new JTextField( "000", 10    );
		this.txtNumerotation.setToolTipText( "Autant de 0 que de chiffres voulus : 000 donne sprite001, sprite002..." );

		panelTailles            = new JPanel( new FlowLayout( FlowLayout.LEFT, 4, 0 ) );
		panelBouton             = new JPanel( new GridLayout( 1, 1 ) );   // pour que le bouton prenne toute la largeur
		this.cbRedimensionner   = new JCheckBox( "Redimensionner l'image découpée" );
		this.txtLargeur         = new JTextField( "64", 4 );
		this.txtHauteur         = new JTextField( "64", 4 );
		this.txtLargeur.setEnabled( false );
		this.txtHauteur.setEnabled( false );
		this.txtLargeur.setToolTipText( "Largeur en pixels" );
		this.txtHauteur.setToolTipText( "Hauteur en pixels" );

		this.lblProchainFichier = new JLabel();
		this.btnEnregistrer     = new JButton( "Enregistrer la sélection   (Ctrl+S)" );
		this.btnEnregistrer.setFont( this.btnEnregistrer.getFont().deriveFont( Font.BOLD ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		for ( JToggleButton btn : new JToggleButton[] { this.btnSelection, this.btnPipette, this.btnPot, this.btnMain } )
		{
			btn.setHorizontalAlignment( SwingConstants.LEFT );
			btn.setIconTextGap        ( 10 );
			btn.setMargin             ( new Insets( 3, 8, 3, 8 ) );
			groupeOutils      .add( btn );
			panelBoutonsOutils.add( btn );
		}
		panelPot.add( new JLabel( "Couleur du pot :" ) );
		panelPot.add( this.btnCouleurRemplissage       );

		panelOutils.add( panelBoutonsOutils, BorderLayout.CENTER );
		panelOutils.add( panelPot          , BorderLayout.SOUTH  );

		for ( JButton btn : new JButton[] { this.btnZoomMoins, this.btnZoomPlus, this.btnZoomReel, this.btnZoomAjuster } )
		{
			btn.setMargin( new Insets( 2, 2, 2, 2 ) );
			panelBoutonsZoom.add( btn );
		}
		panelZoom.add( this.lblZoom     , BorderLayout.NORTH  );
		panelZoom.add( panelBoutonsZoom , BorderLayout.CENTER );

		panelFond.add( PanelParametres.aide( "Prenez la Pipette (I) et cliquez sur le fond a retiré :" ) );
		panelFond.add( this.lblCouleurFond );

		panelSelection.add( PanelParametres.aide( "Avec la Sélection (S), tracez un rectangle" ) );
		panelSelection.add( PanelParametres.aide( "autour d'un sprite (le fond est retiré du bord)." ) );
		panelSelection.add( this.lblEtatSelection );

		panelChamps.add( new JLabel( "Nom du fichier :" ) );
		panelChamps.add( this.txtNomFic                    );
		panelChamps.add( new JLabel( "Numérotation :"   ) );
		panelChamps.add( this.txtNumerotation              );

		panelTailles.add( new JLabel( "Taille :" ) );
		panelTailles.add( this.txtLargeur       );
		panelTailles.add( new JLabel( "x"  )    );
		panelTailles.add( this.txtHauteur       );
		panelTailles.add( new JLabel( "px" )    );

		panelBouton.add( this.btnEnregistrer );

		for ( JComponent c : new JComponent[] { panelChamps, this.cbRedimensionner, panelTailles, this.lblProchainFichier, panelBouton } )
		{
			c.setAlignmentX( Component.LEFT_ALIGNMENT );
			panelEnregistrement.add( c );
			panelEnregistrement.add( Box.createVerticalStrut( 6 ) );
		}

		// Tout est empilé en haut pour éviter que les champs s'étirent sur toute la hauteur
		for ( JComponent c : new JComponent[] { panelOutils, panelZoom, panelFond, panelSelection, panelEnregistrement } )
		{
			c.setAlignmentX( Component.LEFT_ALIGNMENT );
			panelHaut.add( c );
			panelHaut.add( Box.createVerticalStrut( 8 ) );
		}

		this.add( panelHaut, BorderLayout.NORTH );

		this.setSelectionPrete( false );
		this.majProchainFichier();


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		// Les boutons ne prennent pas le focus clavier : il reste sur l'image, et les raccourcis (S, I, P...) marchent
		for ( AbstractButton btn : new AbstractButton[] { this.btnSelection, this.btnPipette, this.btnPot, this.btnMain,
		                                                  this.btnCouleurRemplissage, this.btnZoomMoins, this.btnZoomPlus,
		                                                  this.btnZoomReel, this.btnZoomAjuster, this.cbRedimensionner,
		                                                  this.btnEnregistrer } )
		{
			btn.setFocusable( false );
			btn.addActionListener( this );
		}

		gereClavier = new GereClavier();
		this.txtNomFic      .addKeyListener( gereClavier );
		this.txtNumerotation.addKeyListener( gereClavier );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	public String  getNomFichier        () { return this.txtNomFic      .getText().trim(); }
	public String  getNumerotation      () { return this.txtNumerotation.getText().trim(); }
	public boolean isRedimensionner     () { return this.cbRedimensionner.isSelected();    }
	public String  getLargeurVoulue     () { return this.txtLargeur     .getText().trim(); }
	public String  getHauteurVoulue     () { return this.txtHauteur     .getText().trim(); }
	public Integer getCouleurFond       () { return this.couleurFond;                      }
	public int     getCouleurRemplissage() { return this.couleurRemplissage.getRGB() & 0x00FFFFFF; }

	public Outil getOutil()
	{
		if ( this.btnPipette.isSelected() ) return Outil.PIPETTE;
		if ( this.btnPot    .isSelected() ) return Outil.POT;
		if ( this.btnMain   .isSelected() ) return Outil.MAIN;
		return Outil.SELECTION;
	}

	public void setOutil( Outil outil )
	{
		switch ( outil )
		{
			case PIPETTE -> this.btnPipette  .setSelected( true );
			case POT     -> this.btnPot      .setSelected( true );
			case MAIN    -> this.btnMain     .setSelected( true );
			default      -> this.btnSelection.setSelected( true );
		}

		this.frameMere.outilChange( outil );
	}

	public void setCouleurFond( int rgb )
	{
		this.couleurFond = rgb & 0x00FFFFFF;
		this.afficherCouleur( this.lblCouleurFond, new Color( this.couleurFond ) );
	}

	public void setZoom( double zoom )
	{
		this.lblZoom.setText( "Zoom : " + Math.round( zoom * 100 ) + " %" );
	}

	/** Le bouton Enregistrer n'est actif que s'il y a une sélection. */
	public void setSelectionPrete( boolean prete )
	{
		this.btnEnregistrer.setEnabled( prete );

		if ( prete )
		{
			this.lblEtatSelection.setText      ( "Sélection prête : passez à l'étape 3." );
			this.lblEtatSelection.setForeground( VERT );
		}
		else
		{
			this.lblEtatSelection.setText      ( "Aucune sélection pour l'instant." );
			this.lblEtatSelection.setForeground( GRIS );
		}
	}

	/** Affiche le nom du prochain fichier enregistré, ou l'erreur de saisie. */
	public void majProchainFichier()
	{
		String nom   = this.getNomFichier  ();
		String zeros = this.getNumerotation();

		if ( nom.isEmpty() )
		{
			this.lblProchainFichier.setText      ( "Indiquez un nom de fichier." );
			this.lblProchainFichier.setForeground( Color.RED );
		}
		else if ( !zeros.matches( "0+" ) )
		{
			this.lblProchainFichier.setText      ( "La numérotation doit être faite de 0 (ex : 000)." );
			this.lblProchainFichier.setForeground( Color.RED );
		}
		else
		{
			this.lblProchainFichier.setText( "Prochain fichier : " + nom
			                               + String.format( "%0" + zeros.length() + "d", this.frameMere.getProchainNumero() )
			                               + ".png" );
			this.lblProchainFichier.setForeground( GRIS );
		}
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed( ActionEvent e )
	{
		Color choix;

		if ( e.getSource() == this.btnEnregistrer ) this.frameMere.enregistrerSelection();

		if ( e.getSource() == this.btnSelection ) this.frameMere.outilChange( Outil.SELECTION );
		if ( e.getSource() == this.btnPipette   ) this.frameMere.outilChange( Outil.PIPETTE   );
		if ( e.getSource() == this.btnPot       ) this.frameMere.outilChange( Outil.POT       );
		if ( e.getSource() == this.btnMain      ) this.frameMere.outilChange( Outil.MAIN      );

		if ( e.getSource() == this.btnZoomMoins   ) this.frameMere.zoomArriere     ();
		if ( e.getSource() == this.btnZoomPlus    ) this.frameMere.zoomAvant       ();
		if ( e.getSource() == this.btnZoomReel    ) this.frameMere.zoomTailleReelle();
		if ( e.getSource() == this.btnZoomAjuster ) this.frameMere.zoomAjuster     ();

		if ( e.getSource() == this.cbRedimensionner )
		{
			this.txtLargeur.setEnabled( this.cbRedimensionner.isSelected() );
			this.txtHauteur.setEnabled( this.cbRedimensionner.isSelected() );
		}

		if ( e.getSource() == this.btnCouleurRemplissage )
		{
			choix = JColorChooser.showDialog( this.frameMere, "Couleur du pot de peinture", this.couleurRemplissage );
			if ( choix != null )
			{
				this.couleurRemplissage = choix;
				this.afficherCouleur( this.btnCouleurRemplissage, choix );
				this.setOutil( Outil.POT );   // on vient de choisir une couleur : on veut sûrement peindre
			}
		}
	}

	/** Affiche une couleur en fond du label de la couleur de fond. */
	private void afficherCouleur( JLabel lbl, Color couleur )
	{
		lbl.setBackground( couleur );
		lbl.setForeground( PanelParametres.couleurTexte( couleur ) );
		lbl.setText      ( String.format( "#%06X", couleur.getRGB() & 0xFFFFFF ) );
	}

	/** Affiche une couleur en fond du bouton de la couleur de remplissage. */
	private void afficherCouleur( JButton btn, Color couleur )
	{
		btn.setBackground( couleur );
		btn.setForeground( PanelParametres.couleurTexte( couleur ) );
		btn.setText      ( String.format( "#%06X", couleur.getRGB() & 0xFFFFFF ) );
		btn.setOpaque    ( true );
	}

	/** Texte blanc sur une couleur sombre, noir sur une couleur claire (luminance du TP2, algo 3). */
	private static Color couleurTexte( Color couleur )
	{
		int luminance = (int) ( couleur.getRed() * 0.299 + couleur.getGreen() * 0.587 + couleur.getBlue() * 0.114 );

		if ( luminance < 128 ) return Color.WHITE;
		return Color.BLACK;
	}

	/** Crée un panel avec un titre encadré. */
	private static JPanel section( String titre, LayoutManager layout )
	{
		JPanel panel = new JPanel();

		if ( layout != null ) panel.setLayout( layout );

		panel.setBorder( BorderFactory.createCompoundBorder(
			BorderFactory.createTitledBorder( titre ),
			BorderFactory.createEmptyBorder( 2, 5, 5, 5 ) ) );

		return panel;
	}

	/** Texte d'un bouton d'outil : le nom, puis le raccourci clavier en gris. */
	private static String texteOutil( String nom, String raccourci )
	{
		return "<html>" + nom + "  <font color='#888888'>(" + raccourci + ")</font></html>";
	}

	/** Petit texte d'aide grisé. */
	private static JLabel aide( String texte )
	{
		JLabel lbl = new JLabel( texte );

		lbl.setForeground( GRIS );
		lbl.setFont      ( lbl.getFont().deriveFont( Font.PLAIN ) );

		return lbl;
	}


	/* ----------------- */
	/*  Classe interne   */
	/* ----------------- */
	/** Met à jour « Prochain fichier » pendant la saisie du nom et de la numérotation. */
	private class GereClavier extends KeyAdapter
	{
		public void keyReleased( KeyEvent e )
		{
			PanelParametres.this.majProchainFichier();
		}
	}
}
