package appli.menu.ihm;

import javax.swing.*;

import java.awt.event.*;

import appli.decoupage.ihm.FrameDecoupe;

/**
 * Barre de menus du mode Découpage (le menu Mode passe au mode Calque)
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class MenuBarre extends JMenuBar implements ActionListener
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameDecoupe frameMere;

	private JMenu     menuFichier;
	private JMenuItem itemOuvrir;
	private JMenuItem itemEnregistrer;
	private JMenuItem itemQuitter;

	private JMenu     menuEdition;
	private JMenuItem itemAnnuler;

	private JMenu     menuMode;
	private JMenuItem itemDecoupage;
	private JMenuItem itemCalque;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public MenuBarre( FrameDecoupe frameMere )
	{
		this.frameMere = frameMere;

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.menuFichier     = new JMenu    ( "Fichier"                  );
		this.itemOuvrir      = new JMenuItem( "Ouvrir..."                );
		this.itemEnregistrer = new JMenuItem( "Enregistrer la sélection" );
		this.itemQuitter     = new JMenuItem( "Quitter"                  );
		this.menuEdition     = new JMenu    ( "Édition"                  );
		this.itemAnnuler     = new JMenuItem( "Annuler le remplissage"   );
		this.menuMode        = new JMenu    ( "Mode"                     );
		this.itemDecoupage   = new JMenuItem( "Découpage"                );
		this.itemCalque      = new JMenuItem( "Calque"                   );
		this.itemDecoupage.setEnabled( false );

		this.itemOuvrir     .setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK ) );
		this.itemEnregistrer.setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK ) );
		this.itemAnnuler    .setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.menuFichier.add( this.itemOuvrir      );
		this.menuFichier.add( this.itemEnregistrer );
		this.menuFichier.addSeparator();
		this.menuFichier.add( this.itemQuitter );

		this.menuEdition.add( this.itemAnnuler );

		this.menuMode.add( this.itemDecoupage );
		this.menuMode.add( this.itemCalque    );

		this.add( this.menuFichier );
		this.add( this.menuEdition );
		this.add( this.menuMode    );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.itemOuvrir     .addActionListener( this );
		this.itemEnregistrer.addActionListener( this );
		this.itemQuitter    .addActionListener( this );
		this.itemAnnuler    .addActionListener( this );
		this.itemCalque     .addActionListener( this );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed( ActionEvent e )
	{
		if      ( e.getSource() == this.itemOuvrir      ) this.frameMere.choisirImage        ();
		else if ( e.getSource() == this.itemEnregistrer ) this.frameMere.enregistrerSelection();
		else if ( e.getSource() == this.itemAnnuler     ) this.frameMere.annuler             ();
		else if ( e.getSource() == this.itemCalque      ) this.frameMere.changerMode         ();
		else if ( e.getSource() == this.itemQuitter     ) System.exit( 0 );
	}
}
