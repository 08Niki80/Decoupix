package appli.calque.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.event.*;
import java.io.File;

import appli.calque.Controleur;
import appli.utils.Dialogues;
import appli.utils.OutilMain;
import appli.utils.Style;

/**
 * Fenêtre du mode Calque : dessin au centre, outils et calques à droite, message en bas
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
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
		JScrollPane scrollImage;

		this.ctrl = ctrl;

		this.setTitle ( "Découpix - Calque" );
		this.setSize  ( 1280, 800 );
		this.setLayout( new BorderLayout() );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.panelDessin  = new PanelDessin ( this.ctrl, this );
		this.panelOutils  = new PanelOutils ( this );
		this.panelCalques = new PanelCalques( this );
		this.lblMessage   = new JLabel( "Ouvrez une image ou un calque .calc : menu Fichier > Ouvrir (Ctrl+O)" );
		scrollImage       = new JScrollPane( this.panelDessin );

		this.panelDessin.setOutilMain( new OutilMain( scrollImage ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.setJMenuBar( new MenuBarre( this ) );

		this.add( scrollImage, BorderLayout.CENTER );
		this.add( Style.panneauLateral( new JComponent[] { this.panelOutils, this.panelCalques } ), BorderLayout.EAST );
		this.add( Style.barreMessage( this.lblMessage ), BorderLayout.SOUTH );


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
	public Forme   getForme       ()               { return this.panelOutils .getForme       ();          }
	public int     getCouleur     ()               { return this.panelOutils .getCouleur     ();          }
	public int     getEpaisseur   ()               { return this.panelOutils .getEpaisseur   ();          }
	public int     getCalqueActif ()               { return this.panelCalques.getCalqueActif ();          }
	public boolean isFondVisible  ()               { return this.panelCalques.isFondVisible  ();          }
	public int     getNbCalques   ()               { return this.ctrl        .getNbCalques   ();          }
	public String  getNomCalque   ( int numCalque ) { return this.ctrl        .getNomCalque   ( numCalque ); }
	public boolean isCalqueVisible( int numCalque ) { return this.ctrl        .isCalqueVisible( numCalque ); }
	public int     getOpacite     ( int numCalque ) { return this.ctrl        .getOpacite     ( numCalque ); }


	/* ----------------- */
	/*  Affichage        */
	/* ----------------- */
	/* Redessine, et "Finir le trait" n'est cliquable que pendant un tracé point par point. */
	public void majAffichage()
	{
		this.panelDessin.repaint();
		this.panelOutils.setTraitEnCours( this.ctrl.getDernierPoint( this.getCalqueActif() ) != null );
	}

	public void afficherMessage( String message ) { this.lblMessage.setText( message ); }
	public void afficherZoom   ( int zoom       ) { this.panelOutils.setZoom( zoom );   }

	public void zoomAvant  () { this.panelDessin.zoomAvant  (); }
	public void zoomArriere() { this.panelDessin.zoomArriere(); }
	public void finirTrait () { this.panelDessin.finirTrait (); }

	/* Changer d'outil ou de forme termine le tracé point par point en cours. */
	public void changerOutil( Outil outil )
	{
		this.panelDessin.majCurseur( outil );
		this.ctrl.finirTrait( this.getCalqueActif() );
		this.majAffichage();
	}


	/* ----------------- */
	/*  Calques          */
	/* ----------------- */
	public void setCalqueVisible( int numCalque, boolean visible )
	{
		this.ctrl.setCalqueVisible( numCalque, visible );
		this.majAffichage();
	}

	public void setOpacite( int numCalque, int opacite )
	{
		if ( opacite == this.ctrl.getOpacite( numCalque ) ) return;

		this.ctrl.setOpacite( numCalque, opacite );
		this.majAffichage();
	}

	public void avancerCalque( int numCalque )
	{
		if ( !this.ctrl.avancerCalque( numCalque ) ) return;

		this.suivreCalqueActif( numCalque, numCalque + 1 );
		this.afficherMessage  ( this.getNomCalque( numCalque + 1 ) + " passe devant." );
	}

	public void reculerCalque( int numCalque )
	{
		if ( !this.ctrl.reculerCalque( numCalque ) ) return;

		this.suivreCalqueActif( numCalque, numCalque - 1 );
		this.afficherMessage  ( this.getNomCalque( numCalque - 1 ) + " passe derrière." );
	}

	/* Après l'échange de deux calques, le calque actif reste le même calque. */
	private void suivreCalqueActif( int num1, int num2 )
	{
		int actif = this.getCalqueActif();

		if      ( actif == num1 ) actif = num2;
		else if ( actif == num2 ) actif = num1;

		this.panelCalques.setCalqueActif( actif );
		this.majAffichage();
	}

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
		this.afficherMessage( this.getNomCalque( this.getCalqueActif() ) + " copié : choisissez un autre calque puis Coller." );
	}

	public void coller()
	{
		if ( !this.ctrl.coller( this.getCalqueActif() ) )
		{
			this.afficherMessage( "Rien à coller : copiez d'abord un calque." );
			return;
		}

		this.majAffichage();
		this.afficherMessage( "Collé dans " + this.getNomCalque( this.getCalqueActif() ) + " (Ctrl+Z pour annuler)" );
	}

	public void effacer()
	{
		this.ctrl.effacer( this.getCalqueActif() );
		this.majAffichage();
		this.afficherMessage( this.getNomCalque( this.getCalqueActif() ) + " vidé (Ctrl+Z pour annuler)" );
	}


	/* ----------------- */
	/*  Fichiers         */
	/* ----------------- */
	/* Fichier > Ouvrir : une image, ou un .calc qui se charge dans le calque actif. */
	public void choisirImage()
	{
		File fichier = Dialogues.choisirImage( this );

		if ( fichier == null ) return;

		if      ( fichier.getName().toLowerCase().endsWith( ".calc" ) ) this.ouvrirCalque( fichier );
		else if ( this.confirmerPerte() )                               this.ouvrirImage ( fichier );
	}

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
		this.majAffichage();
		this.afficherMessage( "Image ouverte : " + fichier.getName() + ". Choisissez un outil et une forme, puis dessinez." );
	}

	/* Sans image ouverte, le .calc s'ouvre sur un fond blanc de sa taille. */
	private void ouvrirCalque( File fichier )
	{
		boolean sansImage = this.ctrl.getImage() == null;

		if ( !this.ctrl.ouvrirCalque( fichier.getAbsolutePath(), this.getCalqueActif() ) )
		{
			Dialogues.erreur( this, "Impossible d'ouvrir le calque : " + fichier.getName() );
			return;
		}

		if ( sansImage )
		{
			this.nomImage = Dialogues.nomSansExtension( fichier );
			this.panelDessin.nouvelleImage();
		}

		this.panelCalques.setCalqueActif( this.getCalqueActif() );
		this.majAffichage();
		this.afficherMessage( fichier.getName() + " chargé dans " + this.getNomCalque( this.getCalqueActif() ) + " (Ctrl+Z pour annuler)" );
	}

	/* Fichier > Enregistrer le calque actif : perso_calque1.calc par défaut. */
	public void enregistrerCalque()
	{
		int  actif   = this.getCalqueActif();
		File fichier = this.choisirEnregistrement( this.getNomCalque( actif ).replace( " ", "" ).toLowerCase(), "calc" );

		if ( fichier == null ) return;

		if ( this.ctrl.enregistrerCalque( actif, fichier.getAbsolutePath() ) )
			this.afficherMessage( this.getNomCalque( actif ) + " enregistré : " + fichier.getAbsolutePath() );
		else
			Dialogues.erreur( this, "Impossible d'enregistrer le calque." );
	}

	/* Nom proposé : nom de l'image + "_" + suffixe ; l'extension est rajoutée si on l'a effacée. Null si annulé. */
	private File choisirEnregistrement( String suffixe, String extension )
	{
		JFileChooser choix;
		File         fichier;

		if ( this.ctrl.getImage() == null )
		{
			this.afficherMessage( "Ouvrez d'abord une image ou un calque." );
			return null;
		}

		choix = new JFileChooser( System.getProperty( "user.dir" ) );
		choix.setSelectedFile( new File( System.getProperty( "user.dir" ), this.nomImage + "_" + suffixe + "." + extension ) );

		if ( choix.showSaveDialog( this ) != JFileChooser.APPROVE_OPTION ) return null;

		fichier = choix.getSelectedFile();
		if ( !fichier.getName().toLowerCase().endsWith( "." + extension ) ) fichier = new File( fichier.getPath() + "." + extension );

		return fichier;
	}

	/* Vrai si rien n'est à perdre, ou si l'utilisateur accepte de perdre ses modifications. */
	private boolean confirmerPerte()
	{
		if ( !this.ctrl.isModifie() ) return true;

		return JOptionPane.showConfirmDialog( this, "Des calques ont été modifiés depuis leur dernier enregistrement.\n"
		                                          + "Continuer sans enregistrer ?", "Calques non enregistrés",
		                                      JOptionPane.YES_NO_OPTION ) == JOptionPane.YES_OPTION;
	}

	public void quitter()
	{
		if ( this.confirmerPerte() ) System.exit( 0 );
	}

	/* Menu Mode > Découpage, après avoir prévenu si des calques ne sont pas enregistrés. */
	public void changerMode()
	{
		if ( this.confirmerPerte() ) this.ctrl.changerMode();
	}


	/* ----------------- */
	/*  Classe interne   */
	/* ----------------- */
	/* La croix de la fenêtre passe par quitter(), pour prévenir avant de perdre le dessin. */
	private class GereFenetre extends WindowAdapter
	{
		public void windowClosing( WindowEvent e )
		{
			quitter();
		}
	}
}
