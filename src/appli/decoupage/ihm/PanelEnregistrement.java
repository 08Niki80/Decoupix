package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.*;
import java.io.File;

import appli.decoupage.ControleurDecoupe;
import appli.utils.Dialogues;
import appli.utils.Style;

/**
 * Nom et format des fichiers, redimensionnement, enregistrement de la sélection et aperçu de la dernière imagette enregistrée
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelEnregistrement extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Attributs  */
	/* ------------- */
	private ControleurDecoupe ctrl;
	private FrameDecoupe      frameMere;

	private JTextField        txtNomFic;
	private JTextField        txtNumerotation;
	private JComboBox<String> cbFormat;
	private JCheckBox         cbRedimensionner;
	private JTextField        txtLargeur;
	private JTextField        txtHauteur;
	private JButton           btnEnregistrer;
	private PanelApercu       panelApercu;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelEnregistrement( ControleurDecoupe ctrl, FrameDecoupe frameMere )
	{
		JPanel panelChamps, panelEnregistrement, panelCentreApercu;

		this.ctrl      = ctrl;
		this.frameMere = frameMere;

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.txtNomFic        = new JTextField( 10 );
		this.txtNumerotation  = new JTextField( "000", 10 );
		this.cbFormat         = new JComboBox<String>( new String[] { "png", "gif" } );
		this.cbRedimensionner = new JCheckBox ( "Redimensionner" );
		this.txtLargeur       = new JTextField( "64", 4 );
		this.txtHauteur       = new JTextField( "64", 4 );
		this.btnEnregistrer   = new JButton   ( "Enregistrer la sélection" );
		this.panelApercu      = new PanelApercu();

		this.txtLargeur.setEnabled( false );
		this.txtHauteur.setEnabled( false );

		panelChamps         = new JPanel( new GridLayout( 0, 2, 5, 5 ) );
		panelEnregistrement = new JPanel( new BorderLayout( 5, 10 ) );
		panelCentreApercu   = new JPanel( new FlowLayout( FlowLayout.CENTER ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		panelChamps.add( new JLabel( "Nom du fichier" ) );
		panelChamps.add( this.txtNomFic                  );
		panelChamps.add( new JLabel( "Numérotation"   ) );
		panelChamps.add( this.txtNumerotation            );
		panelChamps.add( new JLabel( "Format"         ) );
		panelChamps.add( this.cbFormat                   );
		panelChamps.add( this.cbRedimensionner           );
		panelChamps.add( new JLabel()                    );
		panelChamps.add( new JLabel( "Largeur"        ) );
		panelChamps.add( this.txtLargeur                 );
		panelChamps.add( new JLabel( "Hauteur"        ) );
		panelChamps.add( this.txtHauteur                 );

		panelEnregistrement.add( panelChamps        , BorderLayout.CENTER );
		panelEnregistrement.add( this.btnEnregistrer, BorderLayout.SOUTH  );

		panelCentreApercu.add( this.panelApercu );

		this.setLayout( new GridLayout( 1, 1 ) );
		this.add( Style.empiler( new JComponent[] { Style.section( "Enregistrement", panelEnregistrement ),
		                                            Style.section( "Dernière imagette", panelCentreApercu   ) } ) );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.cbRedimensionner.addActionListener( this );
		this.btnEnregistrer  .addActionListener( this );
	}


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	public void setNomFichier( String nom )
	{
		this.txtNomFic.setText( nom );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed( ActionEvent e )
	{
		if ( e.getSource() == this.cbRedimensionner )
		{
			this.txtLargeur.setEnabled( this.cbRedimensionner.isSelected() );
			this.txtHauteur.setEnabled( this.cbRedimensionner.isSelected() );
		}

		if ( e.getSource() == this.btnEnregistrer ) this.enregistrer();
	}

	/*
	 * Vérifie la saisie puis découpe et enregistre la sélection.
	 * "000" et png donnent nom001.png, nom002.png... , sans redimensionnement, largeur et hauteur valent 0.
	 */
	public void enregistrer()
	{
		Point  debut   = this.frameMere.getDebutSelection();
		Point  fin     = this.frameMere.getFinSelection();
		String nom     = this.txtNomFic      .getText().trim();
		String zeros   = this.txtNumerotation.getText().trim();
		String format  = (String) this.cbFormat.getSelectedItem();
		int    largeur = 0;
		int    hauteur = 0;
		File   fichier;

		if ( debut == null || debut.x == fin.x || debut.y == fin.y )
		{
			Dialogues.erreur( this.frameMere, "Tracez d'abord une sélection avec l'outil Sélection." );
			return;
		}

		if ( nom.isEmpty() )
		{
			Dialogues.erreur( this.frameMere, "Indiquez un nom de fichier." );
			return;
		}

		if ( !zeros.matches( "0+" ) )
		{
			Dialogues.erreur( this.frameMere, "La numérotation doit être composée de 0 (exemple : 000)." );
			return;
		}

		if ( this.cbRedimensionner.isSelected() )
		{
			try
			{
				largeur = Integer.parseInt( this.txtLargeur.getText().trim() );
				hauteur = Integer.parseInt( this.txtHauteur.getText().trim() );
			}
			catch ( NumberFormatException ex ) { largeur = 0; }

			if ( largeur <= 0 || hauteur <= 0 )
			{
				Dialogues.erreur( this.frameMere, "La largeur et la hauteur doivent être des entiers positifs." );
				return;
			}
		}

		try
		{
			fichier = this.ctrl.decouper( debut.x, debut.y, fin.x, fin.y, this.frameMere.getCouleurFond(),
			                              largeur, hauteur, nom, zeros.length(), format, System.getProperty( "user.dir" ) );

			this.panelApercu.setImage( this.ctrl.getDerniereImagette() );
			this.frameMere.afficherMessage( "Enregistré : " + fichier.getAbsolutePath() + ". Tracez la sélection de l'imagette suivante." );
			this.frameMere.effacerSelection();
		}
		catch ( RuntimeException ex )
		{
			Dialogues.erreur( this.frameMere, "Impossible de découper la sélection :\n" + ex.getMessage() );
		}
	}
}
