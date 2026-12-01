package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Point;
import java.io.File;

import appli.decoupage.Controleur;
import appli.menu.ihm.MenuBarre;
import appli.utils.Dialogues;
import appli.utils.OutilMain;

/**
 * Frame du mode Découpe : l'image au centre, les outils et l'enregistrement à droite,
 * et une ligne de message en bas
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class FrameDecoupe extends JFrame
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur          ctrl;
	private PanelDecoupe        panelDecoupe;
	private PanelOutils         panelOutils;
	private PanelEnregistrement panelEnregistrement;
	private JLabel              lblMessage;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public FrameDecoupe( Controleur ctrl )
	{
		JPanel      panelDroite;
		JScrollPane scrollImage;

		this.ctrl = ctrl;

		this.setTitle ( "Decoupix - Découpe" );
		this.setSize  ( 1280, 800 );
		this.setLayout( new BorderLayout() );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.panelDecoupe        = new PanelDecoupe       ( this.ctrl, this );
		this.panelOutils         = new PanelOutils        ( this );
		this.panelEnregistrement = new PanelEnregistrement( this.ctrl, this );
		this.lblMessage          = new JLabel( "Ouvrez une image : menu Fichier > Ouvrir (Ctrl+O)" );

		panelDroite = new JPanel( new BorderLayout() );
		scrollImage = new JScrollPane( this.panelDecoupe );

		this.panelDecoupe.setOutilMain( new OutilMain( scrollImage ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.setJMenuBar( new MenuBarre( this ) );

		panelDroite.add( this.panelOutils        , BorderLayout.NORTH );
		panelDroite.add( this.panelEnregistrement, BorderLayout.SOUTH );

		this.add( scrollImage    , BorderLayout.CENTER );
		this.add( panelDroite    , BorderLayout.EAST   );
		this.add( this.lblMessage, BorderLayout.SOUTH  );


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
	public Outil getOutil         () { return this.panelOutils .getOutil      (); }
	public int   getCouleurFond   () { return this.panelOutils .getCouleurFond(); }
	public int   getCouleurPot    () { return this.panelOutils .getCouleurPot (); }
	public Point getDebutSelection() { return this.panelDecoupe.getDebut      (); }
	public Point getFinSelection  () { return this.panelDecoupe.getFin        (); }


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	/* Pipette : nouvelle couleur du fond, puis on indique l'étape suivante. */
	public void setCouleurFond( int rgb )
	{
		this.panelOutils.setCouleurFond( rgb );
		this.afficherMessage( String.format( "Couleur du fond : #%06X.", rgb & 0xFFFFFF )
		                    + " Étape 2 : tracez un rectangle autour d'un sprite avec la Sélection." );
	}

	public void majCurseur      ( Outil outil ) { this.panelDecoupe.majCurseur( outil ); }
	public void zoomAvant       ()              { this.panelDecoupe.zoomAvant  ();       }
	public void zoomArriere     ()              { this.panelDecoupe.zoomArriere();       }
	public void effacerSelection()              { this.panelDecoupe.effacerSelection();  }

	public void enregistrerSelection()
	{
		this.panelEnregistrement.enregistrer();
	}

	public void afficherMessage( String message )
	{
		this.lblMessage.setText( message );
	}

	public void afficherZoom( int zoom )
	{
		this.panelOutils.setZoom( zoom );
	}

	/* Ouvre le sélecteur de fichier (menu Fichier > Ouvrir) puis l'image choisie. */
	public void choisirImage()
	{
		File fichier = Dialogues.choisirImage( this );

		if ( fichier != null ) this.ouvrirImage( fichier );
	}

	/*
	 * Charge l'image. La couleur du fond est d'abord celle du pixel en haut à gauche,
	 * et le nom des fichiers enregistrés est celui de l'image sans son extension.
	 * La ligne de message guide ensuite l'utilisateur étape par étape.
	 */
	private void ouvrirImage( File fichier )
	{
		if ( !this.ctrl.chargerImage( fichier.getAbsolutePath() ) )
		{
			Dialogues.erreur( this, "Impossible d'ouvrir l'image : " + fichier.getName() );
			return;
		}

		this.panelDecoupe       .nouvelleImage();
		this.panelEnregistrement.setNomFichier( Dialogues.nomSansExtension( fichier ) );
		this.panelOutils        .setCouleurFond( this.ctrl.getCouleur( 0, 0 ) );
		this.afficherMessage( "Image ouverte : " + fichier.getName() + ". Étape 1 : vérifiez la couleur du fond"
		                    + " (sinon cliquez sur le fond avec la Pipette), puis tracez une sélection." );
	}

	/* Annule le dernier coup de pot de peinture (menu Édition > Annuler). */
	public void annuler()
	{
		if ( this.ctrl.annuler() )
		{
			this.panelDecoupe.repaint();
			this.afficherMessage( "Remplissage annulé" );
		}
		else
		{
			this.afficherMessage( "Rien à annuler" );
		}
	}
}
