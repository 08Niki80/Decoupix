package appli.decoupage.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Point;
import java.io.File;

import appli.decoupage.ControleurDecoupe;
import appli.menu.ihm.MenuBarre;
import appli.utils.Dialogues;
import appli.utils.OutilMain;
import appli.utils.Style;

/**
 * Fenêtre du mode Découpe : image au centre, outils et enregistrement à droite, message en bas
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class FrameDecoupe extends JFrame
{
	/* ------------- */
	/*  Attributs  */
	/* ------------- */
	private ControleurDecoupe   ctrl;
	private PanelDecoupe        panelDecoupe;
	private PanelOutils         panelOutils;
	private PanelEnregistrement panelEnregistrement;
	private JLabel              lblMessage;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public FrameDecoupe( ControleurDecoupe ctrl )
	{
		JScrollPane scrollImage;

		this.ctrl = ctrl;

		this.setTitle ( "Découpix - Découpage" );
		this.setSize  ( 1280, 800 );
		this.setLayout( new BorderLayout() );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.panelDecoupe        = new PanelDecoupe       ( this.ctrl, this );
		this.panelOutils         = new PanelOutils        ( this );
		this.panelEnregistrement = new PanelEnregistrement( this.ctrl, this );
		this.lblMessage          = new JLabel( "Ouvrez une image : menu Fichier > Ouvrir (Ctrl+O)" );
		scrollImage              = new JScrollPane( this.panelDecoupe );

		this.panelDecoupe.setOutilMain( new OutilMain( scrollImage ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.setJMenuBar( new MenuBarre( this ) );

		this.add( scrollImage, BorderLayout.CENTER );
		this.add( Style.panneauLateral( new JComponent[] { this.panelOutils, this.panelEnregistrement } ), BorderLayout.EAST );
		this.add( Style.barreMessage( this.lblMessage ), BorderLayout.SOUTH );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.setDefaultCloseOperation( JFrame.EXIT_ON_CLOSE );
		this.setLocationRelativeTo( null );
		this.setExtendedState( JFrame.MAXIMIZED_BOTH );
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
	public void afficherMessage( String message ) { this.lblMessage.setText( message ); }
	public void afficherZoom   ( int zoom       ) { this.panelOutils.setZoom( zoom );   }

	public void majCurseur          ( Outil outil ) { this.panelDecoupe.majCurseur( outil );   }
	public void zoomAvant           ()              { this.panelDecoupe.zoomAvant();           }
	public void zoomArriere         ()              { this.panelDecoupe.zoomArriere();         }
	public void effacerSelection    ()              { this.panelDecoupe.effacerSelection();    }
	public void enregistrerSelection()              { this.panelEnregistrement.enregistrer();  }
	public void changerMode         ()              { this.ctrl.changerMode();                 }

	public void setCouleurFond( int rgb )
	{
		this.panelOutils.setCouleurFond( rgb );
		this.afficherMessage( String.format( "Couleur du fond : #%06X.", rgb & 0xFFFFFF )
		                    + " Étape 2 : tracez un rectangle autour d'une imagette avec la Sélection." );
	}

	public void choisirImage()
	{
		File fichier = Dialogues.choisirImage( this );

		if ( fichier != null ) this.ouvrirImage( fichier );
	}

	/* Le fond est d'abord la couleur du pixel en haut à gauche, les fichiers prennent le nom de l'image. */
	private void ouvrirImage( File fichier )
	{
		if ( !this.ctrl.chargerImage( fichier.getAbsolutePath() ) )
		{
			Dialogues.erreur( this, "Impossible d'ouvrir l'image : " + fichier.getName() );
			return;
		}

		this.panelDecoupe       .nouvelleImage();
		this.panelEnregistrement.setNomFichier ( Dialogues.nomSansExtension( fichier ) );
		this.panelOutils        .setCouleurFond( this.ctrl.getCouleur( 0, 0 ) );
		this.afficherMessage( "Image ouverte : " + fichier.getName() + ". Étape 1 : vérifiez la couleur du fond"
		                    + " (sinon cliquez sur le fond avec la Pipette), puis tracez une sélection." );
	}

	/* Annule le dernier coup de pot. */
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
