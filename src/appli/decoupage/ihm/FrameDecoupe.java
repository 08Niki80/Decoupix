package appli.decoupage.ihm;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.imageio.ImageIO;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.File;

import appli.decoupage.Controleur;
import appli.menu.ihm.MenuBarre;

/**
 * Frame du mode Découpe : image (3/4 de la largeur), barre des paramètres à droite (1/4)
 * et barre d'état en bas. Tant qu'aucune image n'est ouverte, un écran d'accueil remplace l'image.
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class FrameDecoupe extends JFrame
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur      ctrl;
	private PanelDecoupe    panelDecoupe;
	private PanelAccueil    panelAccueil;
	private PanelParametres panelParametres;
	private PanelEtat       panelEtat;
	private JScrollPane     scrollImage;

	/** Dossier du dernier fichier ouvert, pour rouvrir le sélecteur au même endroit. */
	private File dernierDossier;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public FrameDecoupe(Controleur ctrl)
	{
		GridBagConstraints gbc;

		this.ctrl           = ctrl;
		this.dernierDossier = new File( System.getProperty( "user.dir" ) );

		this.setTitle ( "Decoupix - Découpe" );
		this.setSize  ( 1920, 1080 );
		this.setLayout( new GridBagLayout() );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.panelDecoupe    = new PanelDecoupe   ( this.ctrl, this );
		this.panelAccueil    = new PanelAccueil   ( this );
		this.panelParametres = new PanelParametres( this );
		this.panelEtat       = new PanelEtat      ();
		this.scrollImage     = new JScrollPane    ( this.panelAccueil );   // l'image remplace l'accueil à l'ouverture

		this.scrollImage.getVerticalScrollBar  ().setUnitIncrement( 20 );
		this.scrollImage.getHorizontalScrollBar().setUnitIncrement( 20 );

		// Taille préférée à 0 : la largeur est alors répartie uniquement selon les weightx (3/4 - 1/4)
		this.scrollImage    .setPreferredSize( new Dimension( 0, 0 ) );
		this.panelParametres.setPreferredSize( new Dimension( 0, 0 ) );

		this.panelParametres.setBorder( BorderFactory.createCompoundBorder(
			BorderFactory.createMatteBorder( 0, 1, 0, 0, Color.GRAY ),
			this.panelParametres.getBorder() ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.setJMenuBar( new MenuBarre( this ) );

		gbc         = new GridBagConstraints();
		gbc.fill    = GridBagConstraints.BOTH;
		gbc.gridy   = 0;
		gbc.weighty = 1.0;

		gbc.gridx   = 0;
		gbc.weightx = 0.75;
		this.add( this.scrollImage, gbc );

		gbc.gridx   = 1;
		gbc.weightx = 0.25;
		this.add( this.panelParametres, gbc );

		// Barre d'état sur toute la largeur, en bas
		gbc.gridx     = 0;
		gbc.gridy     = 1;
		gbc.gridwidth = 2;
		gbc.weighty   = 0;
		this.add( this.panelEtat, gbc );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );
		this.setLocationRelativeTo( null );
		this.setVisible( true );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	public String  getNomFichier        () { return this.panelParametres.getNomFichier        (); }
	public String  getNumerotation      () { return this.panelParametres.getNumerotation      (); }
	public boolean isRedimensionner     () { return this.panelParametres.isRedimensionner     (); }
	public String  getLargeurVoulue     () { return this.panelParametres.getLargeurVoulue     (); }
	public String  getHauteurVoulue     () { return this.panelParametres.getHauteurVoulue     (); }
	public Integer getCouleurFond       () { return this.panelParametres.getCouleurFond       (); }
	public int     getCouleurRemplissage() { return this.panelParametres.getCouleurRemplissage(); }
	public Outil   getOutil             () { return this.panelParametres.getOutil             (); }
	public int     getProchainNumero    () { return this.ctrl.getProchainNumero               (); }

	public void setCouleurFond( int rgb    ) { this.panelParametres.setCouleurFond( rgb ); }
	public void setOutil      ( Outil outil ) { this.panelParametres.setOutil( outil );     }


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	/** Ouvre le sélecteur de fichier puis l'image choisie (menu Fichier et bouton de l'accueil). */
	public void choisirImage()
	{
		JFileChooser choix = new JFileChooser( this.dernierDossier );
		choix.setFileFilter( new FileNameExtensionFilter( "Images", ImageIO.getReaderFileSuffixes() ) );

		if ( choix.showOpenDialog( this ) == JFileChooser.APPROVE_OPTION )
		{
			this.dernierDossier = choix.getSelectedFile().getParentFile();
			this.ouvrirImage( choix.getSelectedFile() );
		}
	}

	public void ouvrirImage( File fichier )
	{
		boolean premiere = this.scrollImage.getViewport().getView() != this.panelDecoupe;

		// L'image remplace l'écran d'accueil (avant l'ouverture : le zoom a besoin de la taille de la zone visible)
		if ( premiere )
		{
			this.scrollImage.setViewportView( this.panelDecoupe );
			this.scrollImage.validate();
		}

		if ( this.panelDecoupe.ouvrirImage( fichier ) )
		{
			this.panelParametres.majProchainFichier();
		}
		else if ( premiere )
		{
			this.scrollImage.setViewportView( this.panelAccueil );   // échec : on revient à l'accueil
		}
	}

	public void enregistrerSelection()
	{
		this.panelDecoupe.enregistrerSelection();
		this.panelParametres.majProchainFichier();
	}

	public void annuler()
	{
		this.panelDecoupe.annuler();
	}

	/** Appelé quand l'utilisateur change d'outil : met à jour le curseur sur l'image. */
	public void outilChange( Outil outil )
	{
		this.panelDecoupe.majCurseur( outil );
	}

	/** Taille de la sélection dans la barre d'état (0, 0 : aucune sélection). */
	public void afficherSelection( int largeur, int hauteur )
	{
		this.panelEtat.setSelection( largeur, hauteur );
	}

	/** Une sélection est prête à être enregistrée (active le bouton Enregistrer). */
	public void setSelectionPrete( boolean prete )
	{
		this.panelParametres.setSelectionPrete( prete );
	}

	public void zoomAvant       () { this.panelDecoupe.zoomAvant       (); }
	public void zoomArriere     () { this.panelDecoupe.zoomArriere     (); }
	public void zoomTailleReelle() { this.panelDecoupe.zoomTailleReelle(); }
	public void zoomAjuster     () { this.panelDecoupe.zoomAjuster     (); }

	public void afficherZoom( double zoom )
	{
		this.panelParametres.setZoom( zoom );
	}

	/** Pixel sous la souris (couleur null : la souris n'est pas sur l'image). */
	public void afficherPixel( int x, int y, Integer couleur )
	{
		if ( couleur == null ) this.panelEtat.effacerPixel();
		else                   this.panelEtat.setPixel( x, y, couleur );
	}

	public void afficherStatut( String message )
	{
		this.panelEtat.setMessage( message );
	}
}
