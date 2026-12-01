package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.GridLayout;
import java.awt.Point;
import java.awt.event.*;
import java.io.File;

import appli.decoupage.Controleur;

/**
 * Nom et numérotation des fichiers, redimensionnement, et bouton qui enregistre la sélection
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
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


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelEnregistrement( Controleur ctrl, FrameDecoupe frameMere )
	{
		this.ctrl      = ctrl;
		this.frameMere = frameMere;

		this.setLayout( new GridLayout( 0, 2, 5, 5 ) );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.txtNomFic        = new JTextField( 10 );
		this.txtNumerotation  = new JTextField( "000", 10 );
		this.cbRedimensionner = new JCheckBox ( "Redimensionner" );
		this.txtLargeur       = new JTextField( "64", 4 );
		this.txtHauteur       = new JTextField( "64", 4 );
		this.btnEnregistrer   = new JButton   ( "Enregistrer" );

		this.txtLargeur.setEnabled( false );
		this.txtHauteur.setEnabled( false );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.add( new JLabel( "Nom du fichier :" ) );
		this.add( this.txtNomFic                    );
		this.add( new JLabel( "Numérotation :"   ) );
		this.add( this.txtNumerotation              );
		this.add( this.cbRedimensionner             );
		this.add( new JLabel()                      );
		this.add( new JLabel( "Largeur :"        ) );
		this.add( this.txtLargeur                   );
		this.add( new JLabel( "Hauteur :"        ) );
		this.add( this.txtHauteur                   );
		this.add( new JLabel()                      );
		this.add( this.btnEnregistrer               );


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

			this.frameMere.afficherMessage( "Enregistré : " + fichier.getAbsolutePath() );
			this.frameMere.effacerSelection();
		}
		catch ( RuntimeException ex )
		{
			this.erreur( "Impossible de découper la sélection :\n" + ex.getMessage() );
		}
	}

	private void erreur( String message )
	{
		JOptionPane.showMessageDialog( this.frameMere, message, "Erreur", JOptionPane.ERROR_MESSAGE );
	}
}
