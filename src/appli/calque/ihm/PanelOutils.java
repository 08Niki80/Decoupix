package appli.calque.ihm;

import appli.utils.Couleurs;
import appli.utils.Icones;
import java.awt.Color;
import java.awt.GridLayout;
import java.awt.event.*;
import javax.swing.*;

/**
 * Choix de l'outil (crayon, pot de peinture, gomme, main), bouton pour finir le trait, couleur, épaisseur du trait et zoom
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelOutils extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Constantes   */
	/* ------------- */
	private static final String[] TAILLES = { "1", "2", "4", "6", "8", "10", "12", "14", "16", "18", "20" };


	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameCalque   frameMere;

	private JToggleButton btnCrayon;
	private JToggleButton btnPot;
	private JToggleButton btnGomme;
	private JToggleButton btnMain;
	private JButton       btnFinirTrait;

	private Color         couleur;
	private JButton       btnCouleur;

	private JComboBox<String> cbEpaisseur;

	private JButton       btnZoomMoins;
	private JButton       btnZoomPlus;
	private JLabel        lblZoom;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelOutils( FrameCalque frameMere )
	{
		JPanel      panelCouleur, panelEpaisseur, panelZoom;
		ButtonGroup groupeOutils;

		this.frameMere = frameMere;

		this.setLayout( new GridLayout( 0, 1, 5, 5 ) );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.btnCrayon = new JToggleButton( "Crayon"         , Icones.icone( "crayon.png" ), true );
		this.btnPot    = new JToggleButton( "Pot de peinture", Icones.icone( "pot.png"    )       );
		this.btnGomme  = new JToggleButton( "Gomme"          , Icones.icone( "gomme.png"  )       );
		this.btnMain   = new JToggleButton( "Main"           , Icones.icone( "main.png"   )       );
		groupeOutils   = new ButtonGroup();

		this.btnFinirTrait = new JButton( "Finir le trait (clic droit)" );
		this.btnFinirTrait.setEnabled( false );

		panelCouleur    = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.couleur    = Color.BLACK;
		this.btnCouleur = new JButton();
		this.afficherCouleur( this.couleur );

		panelEpaisseur   = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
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

		panelCouleur.add( new JLabel( "Couleur :" ) );
		panelCouleur.add( this.btnCouleur );

		panelEpaisseur.add( new JLabel( "Épaisseur :" ) );
		panelEpaisseur.add( this.cbEpaisseur            );

		panelZoom.add( this.btnZoomMoins );
		panelZoom.add( this.lblZoom      );
		panelZoom.add( this.btnZoomPlus  );

		this.add( new JLabel( "Outils" ) );
		this.add( this.btnCrayon         );
		this.add( this.btnPot            );
		this.add( this.btnGomme          );
		this.add( this.btnMain           );
		this.add( this.btnFinirTrait     );
		this.add( panelCouleur           );
		this.add( panelEpaisseur         );
		this.add( panelZoom              );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnCrayon   .addActionListener( this );
		this.btnPot      .addActionListener( this );
		this.btnGomme    .addActionListener( this );
		this.btnMain     .addActionListener( this );
		this.btnFinirTrait.addActionListener( this );
		this.btnCouleur  .addActionListener( this );
		this.btnZoomMoins.addActionListener( this );
		this.btnZoomPlus .addActionListener( this );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	/* Couleur du crayon et du pot en RGB, sans la transparence. */
	public int getCouleur() { return this.couleur.getRGB() & 0x00FFFFFF; }

	/*
	 * Épaisseur du trait du crayon et taille de la gomme, en pixels de l'image :
	 * la valeur choisie dans la liste ou tapée à la main (lue dans l'éditeur, même sans appuyer sur Entrée).
	 * Une saisie qui n'est pas un nombre donne 1, et on reste entre 1 et 50.
	 */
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

	public Outil getOutil()
	{
		if ( this.btnPot  .isSelected() ) return Outil.POT;
		if ( this.btnGomme.isSelected() ) return Outil.GOMME;
		if ( this.btnMain .isSelected() ) return Outil.MAIN;
		return Outil.CRAYON;
	}


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	/* "Finir le trait" n'est cliquable que pendant un trait au crayon. */
	public void setTraitEnCours( boolean enCours )
	{
		this.btnFinirTrait.setEnabled( enCours );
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

		if ( e.getSource() == this.btnCrayon || e.getSource() == this.btnPot || e.getSource() == this.btnGomme
		  || e.getSource() == this.btnMain )
			this.frameMere.changerOutil( this.getOutil() );

		if ( e.getSource() == this.btnFinirTrait ) this.frameMere.finirTrait();

		if ( e.getSource() == this.btnZoomMoins ) this.frameMere.zoomArriere();
		if ( e.getSource() == this.btnZoomPlus  ) this.frameMere.zoomAvant  ();

		if ( e.getSource() == this.btnCouleur )
		{
			choix = JColorChooser.showDialog( this.frameMere, "Couleur du crayon et du pot", this.couleur );

			if ( choix != null )
			{
				this.couleur = choix;
				this.afficherCouleur( choix );
			}
		}
	}

	/* Le bouton prend la couleur choisie, avec son code écrit dessus (noir ou blanc pour rester lisible). */
	private void afficherCouleur( Color couleur )
	{
		this.btnCouleur.setBackground( couleur );
		this.btnCouleur.setForeground( Couleurs.contraste( couleur ) );
		this.btnCouleur.setText      ( Couleurs.texte    ( couleur ) );
	}
}
