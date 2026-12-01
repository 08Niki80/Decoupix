package appli.calque.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.event.*;
import java.io.File;

import appli.calque.Controleur;
import appli.utils.Dialogues;
import appli.utils.OutilMain;

/**
 * Frame du mode Calque : l'image et ses calques au centre, les outils et les calques à droite,
 * et une ligne de message en bas
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class FrameCalque extends JFrame
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private Controleur   ctrl;
	private PanelDessin  panelDessin;
	private PanelOutils  panelOutils;
	private PanelCalques panelCalques;
	private JLabel       lblMessage;

	private String       nomImage;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public FrameCalque( Controleur ctrl )
	{
		JPanel      panelDroite;
		JScrollPane scrollImage;

		this.ctrl = ctrl;

		this.setTitle ( "Decoupix - Calque" );
		this.setSize  ( 1280, 800 );
		this.setLayout( new BorderLayout() );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.panelDessin  = new PanelDessin ( this.ctrl, this );
		this.panelOutils  = new PanelOutils ( this );
		this.panelCalques = new PanelCalques( this );
		this.lblMessage   = new JLabel( "Ouvrez une image : menu Fichier > Ouvrir (Ctrl+O)" );

		panelDroite = new JPanel( new BorderLayout() );
		scrollImage = new JScrollPane( this.panelDessin );

		this.panelDessin.setOutilMain( new OutilMain( scrollImage ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.setJMenuBar( new MenuBarre( this ) );

		panelDroite.add( this.panelOutils , BorderLayout.NORTH );
		panelDroite.add( this.panelCalques, BorderLayout.CENTER );

		this.add( scrollImage    , BorderLayout.CENTER );
		this.add( panelDroite    , BorderLayout.EAST   );
		this.add( this.lblMessage, BorderLayout.SOUTH  );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.setDefaultCloseOperation( JFrame.DO_NOTHING_ON_CLOSE );
		this.addWindowListener( new GereFenetre() );
		this.setLocationRelativeTo( null );
		this.setVisible( true );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	public Outil   getOutil       ()               { return this.panelOutils .getOutil       ();          }
	public int     getCouleur     ()               { return this.panelOutils .getCouleur     ();          }
	public int     getEpaisseur   ()               { return this.panelOutils .getEpaisseur   ();          }
	public int     getCalqueActif ()               { return this.panelCalques.getCalqueActif ();          }
	public int     getNbCalques   ()               { return this.ctrl        .getNbCalques   ();          }
	public boolean isCalqueVisible( int numCalque ) { return this.ctrl        .isCalqueVisible( numCalque ); }
	public boolean isFondVisible  ()               { return this.panelCalques.isFondVisible  ();          }


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void zoomAvant   ()              { this.panelDessin.zoomAvant  ();       }
	public void zoomArriere ()              { this.panelDessin.zoomArriere();       }
	public void finirTrait  ()              { this.panelDessin.finirTrait ();       }

	/*
	 * Redessine l'image et ses calques, et rend "Finir le trait" cliquable seulement
	 * s'il y a un trait en cours sur le calque actif.
	 */
	public void majAffichage()
	{
		this.panelDessin.repaint();
		this.panelOutils.setTraitEnCours( this.ctrl.getDernierPoint( this.getCalqueActif() ) != null );
	}

	public void afficherZoom( int zoom )
	{
		this.panelOutils.setZoom( zoom );
	}

	/* Oeil d'un calque : on le montre ou on le cache. */
	public void setCalqueVisible( int numCalque, boolean visible )
	{
		this.ctrl.setCalqueVisible( numCalque, visible );
		this.majAffichage();
	}

	/* Bouton + : ajoute un calque vide à la fin de la liste, et il devient le calque actif. */
	public void ajouterCalque()
	{
		if ( !this.ctrl.ajouterCalque() )
		{
			this.afficherMessage( "Ouvrez d'abord une image." );
			return;
		}

		this.panelCalques.setCalqueActif( this.getNbCalques() - 1 );
		this.majAffichage();
		this.afficherMessage( "Calque " + this.getNbCalques() + " ajouté." );
	}

	/*
	 * Poubelle : supprime le calque actif et son dessin, après confirmation (on ne peut pas l'annuler).
	 * On garde toujours au moins un calque. Le calque d'avant devient le calque actif.
	 */
	public void supprimerCalque()
	{
		int actif = this.getCalqueActif();
		int reponse;

		if ( this.getNbCalques() <= 1 )
		{
			this.afficherMessage( "Il faut garder au moins un calque." );
			return;
		}

		reponse = JOptionPane.showConfirmDialog( this, "Supprimer le calque " + ( actif + 1 ) + " et son dessin ?\n"
		                                             + "On ne pourra pas l'annuler.", "Supprimer un calque",
		                                         JOptionPane.YES_NO_OPTION );
		if ( reponse != JOptionPane.YES_OPTION ) return;

		this.ctrl.supprimerCalque( actif );
		this.panelCalques.setCalqueActif( Math.max( 0, actif - 1 ) );
		this.majAffichage();
		this.afficherMessage( "Calque " + ( actif + 1 ) + " supprimé." );
	}

	/*
	 * Changement d'outil : nouveau curseur, et le trait en cours est terminé
	 * (en revenant au crayon, le premier clic commence un nouveau trait).
	 */
	public void changerOutil( Outil outil )
	{
		this.panelDessin.majCurseur( outil );
		this.ctrl.finirTrait( this.getCalqueActif() );
		this.majAffichage();
	}

	public void afficherMessage( String message )
	{
		this.lblMessage.setText( message );
	}

	/* Ouvre le sélecteur de fichier (menu Fichier > Ouvrir) puis l'image choisie, après avoir prévenu si le dessin n'est pas enregistré. */
	public void choisirImage()
	{
		File fichier;

		if ( !this.confirmerPerte() ) return;

		fichier = Dialogues.choisirImage( this );

		if ( fichier != null ) this.ouvrirImage( fichier );
	}

	/* Charge l'image avec un premier calque vide. On garde son nom sans extension pour nommer le fichier enregistré. */
	private void ouvrirImage( File fichier )
	{
		if ( !this.ctrl.chargerImage( fichier.getAbsolutePath() ) )
		{
			Dialogues.erreur( this, "Impossible d'ouvrir l'image : " + fichier.getName() );
			return;
		}

		this.nomImage = Dialogues.nomSansExtension( fichier );
		this.panelDessin .nouvelleImage();
		this.panelCalques.setCalqueActif( 0 );
		this.afficherMessage( "Image ouverte : " + fichier.getName() + ". Clic gauche : placer un point, clic droit ou \"Finir le trait\" : couper le trait." );
	}

	/*
	 * Enregistre en PNG le ou les calques visibles (menu Fichier > Enregistrer les calques visibles) :
	 * ils sont empilés dans une seule image, sans l'image de fond. Le nom proposé est perso_calques.png
	 */
	public void enregistrer()
	{
		JFileChooser choix;
		File         fichier;

		if ( this.ctrl.getImage() == null )
		{
			this.afficherMessage( "Ouvrez d'abord une image." );
			return;
		}

		choix = new JFileChooser( System.getProperty( "user.dir" ) );
		choix.setSelectedFile( new File( System.getProperty( "user.dir" ), this.nomImage + "_calques.png" ) );

		if ( choix.showSaveDialog( this ) != JFileChooser.APPROVE_OPTION ) return;

		fichier = choix.getSelectedFile();

		if ( this.ctrl.enregistrerDessin( fichier.getAbsolutePath() ) )
			this.afficherMessage( "Enregistré : " + fichier.getAbsolutePath() );
		else
			Dialogues.erreur( this, "Impossible d'enregistrer les calques." );
	}

	/* Annule la dernière modification du calque actif (menu Édition > Annuler). */
	public void annuler()
	{
		if ( this.ctrl.annuler( this.getCalqueActif() ) )
		{
			this.majAffichage();
			this.afficherMessage( "Modification annulée" );
		}
		else
		{
			this.afficherMessage( "Rien à annuler" );
		}
	}

	public void copier()
	{
		this.ctrl.copier( this.getCalqueActif() );
		this.afficherMessage( "Calque " + ( this.getCalqueActif() + 1 ) + " copié : choisissez un autre calque puis Coller." );
	}

	/* Le calque copié est ajouté par-dessus le dessin du calque actif. */
	public void coller()
	{
		if ( this.ctrl.coller( this.getCalqueActif() ) )
		{
			this.majAffichage();
			this.afficherMessage( "Collé dans le calque " + ( this.getCalqueActif() + 1 ) + " (Ctrl+Z pour annuler)" );
		}
		else
		{
			this.afficherMessage( "Rien à coller : copiez d'abord un calque." );
		}
	}

	/* Balai : vide le calque actif (son dessin redevient transparent). */
	public void effacer()
	{
		this.ctrl.effacer( this.getCalqueActif() );
		this.majAffichage();
		this.afficherMessage( "Calque " + ( this.getCalqueActif() + 1 ) + " vidé (Ctrl+Z pour annuler)" );
	}

	/*
	 * Avant de perdre les calques (ouvrir une autre image, quitter) : s'ils ont été modifiés
	 * depuis le dernier enregistrement, on demande confirmation. Retourne vrai si on peut continuer.
	 */
	private boolean confirmerPerte()
	{
		int reponse;

		if ( !this.ctrl.isModifie() ) return true;

		reponse = JOptionPane.showConfirmDialog( this, "Les calques n'ont pas été enregistrés.\n"
		                                             + "Continuer sans enregistrer ?", "Calques non enregistrés",
		                                         JOptionPane.YES_NO_OPTION );

		return reponse == JOptionPane.YES_OPTION;
	}

	/* Menu Fichier > Quitter ou croix de la fenêtre. */
	public void quitter()
	{
		if ( this.confirmerPerte() ) System.exit( 0 );
	}


	/* ----------------- */
	/*  Classe interne   */
	/* ----------------- */
	/* Clic sur la croix de la fenêtre : on passe par quitter(), pour prévenir si le dessin n'est pas enregistré. */
	private class GereFenetre extends WindowAdapter
	{
		public void windowClosing( WindowEvent e )
		{
			quitter();
		}
	}
}
