package appli.decoupage.ihm;

import appli.decoupage.Controleur;
import appli.utils.Dialogues;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.*;
import java.io.File;
import javax.swing.*;

/**
 * Nom et numérotation des fichiers, redimensionnement, bouton qui enregistre la sélection
 * et aperçu de la derniere imagette enregistrée
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelEnregistrement extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur   ctrl;
	private FrameDecoupe frameMere;

	private JTextField   txtNomFic;
	private JTextField   txtNumerotation;
	private JCheckBox    cbRedimensionner;
	private JTextField   txtLargeur;
	private JTextField   txtHauteur;
	private JButton      btnEnregistrer;
	private PanelApercu  panelApercu;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelEnregistrement( Controleur ctrl, FrameDecoupe frameMere )
	{
		JPanel panelChamps, panelBas, panelCentreApercu;

		this.ctrl      = ctrl;
		this.frameMere = frameMere;

		this.setLayout( new BorderLayout( 5, 5 ) );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.txtNomFic        = new JTextField( 10 );
		this.txtNumerotation  = new JTextField( "000", 10 );
		this.cbRedimensionner = new JCheckBox ( "Redimensionner" );
		this.txtLargeur       = new JTextField( "64", 4 );
		this.txtHauteur       = new JTextField( "64", 4 );
		this.btnEnregistrer   = new JButton   ( "Enregistrer" );
		this.panelApercu      = new PanelApercu();

		panelChamps = new JPanel( new GridLayout( 0, 2, 5, 5 ) );
		panelBas    = new JPanel( new BorderLayout( 5, 5 ) );
		panelCentreApercu = new JPanel( new FlowLayout( FlowLayout.CENTER ) );

		this.txtLargeur.setEnabled( false );
		this.txtHauteur.setEnabled( false );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		panelChamps.add( new JLabel( "Nom du fichier :" ) );
		panelChamps.add( this.txtNomFic                    );
		panelChamps.add( new JLabel( "Numérotation :"   ) );
		panelChamps.add( this.txtNumerotation              );
		panelChamps.add( this.cbRedimensionner             );
		panelChamps.add( new JLabel()                      );
		panelChamps.add( new JLabel( "Largeur :"        ) );
		panelChamps.add( this.txtLargeur                   );
		panelChamps.add( new JLabel( "Hauteur :"        ) );
		panelChamps.add( this.txtHauteur                   );

		panelCentreApercu.add( this.panelApercu );

		panelBas.add( new JLabel( "Dernière imagette enregistré :" ), BorderLayout.NORTH  );
		panelBas.add( panelCentreApercu                                , BorderLayout.CENTER );

		this.add( panelChamps        , BorderLayout.NORTH  );
		this.add( this.btnEnregistrer, BorderLayout.CENTER );
		this.add( panelBas           , BorderLayout.SOUTH  );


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
	 * Vérifie la saisie puis demande au contrôleur de découper et d'enregistrer la sélection.
	 * La numérotation donne le nombre de chiffres : 000 donne nom001.png, nom002.png...
	 * Sans redimensionnement, la largeur et la hauteur envoyées valent 0.
	 */
	public void enregistrer()
	{
		Point  debut   = this.frameMere.getDebutSelection();
		Point  fin     = this.frameMere.getFinSelection();
		String nom     = this.txtNomFic      .getText().trim();
		String zeros   = this.txtNumerotation.getText().trim();
		int    largeur = 0;
		int    hauteur = 0;
		File   fichier;

		if ( debut == null || debut.x == fin.x || debut.y == fin.y )
		{
			this.erreur( "Tracez d'abord une sélection avec l'outil Sélection." );
			return;
		}

		if ( nom.isEmpty() )
		{
			this.erreur( "Indiquez un nom de fichier." );
			return;
		}

		if ( !zeros.matches( "0+" ) )
		{
			this.erreur( "La numérotation doit être composée de 0 (exemple : 000)." );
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
				this.erreur( "La largeur et la hauteur doivent être des entiers positifs." );
				return;
			}
		}

		try
		{
			fichier = this.ctrl.selectionZone( debut.x, fin.x, debut.y, fin.y, this.frameMere.getCouleurFond(),
			                                   largeur, hauteur, nom, zeros.length(), System.getProperty( "user.dir" ) );

			this.panelApercu.setImage( this.ctrl.getDerniereImagette() );
			this.frameMere.afficherMessage( "Enregistré : " + fichier.getAbsolutePath() + ". Tracez la sélection de l'imagette suivant." );
			this.frameMere.effacerSelection();
		}
		catch ( RuntimeException ex )
		{
			this.erreur( "Impossible de découper la sélection :\n" + ex.getMessage() );
		}
	}

	private void erreur( String message )
	{
		Dialogues.erreur( this.frameMere, message );
	}
}
