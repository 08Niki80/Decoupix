package appli.calque.ihm;

import javax.swing.*;

import java.awt.event.*;

/**
 * Barre de menus du mode Calque (le menu Mode passe au mode Découpage)
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class MenuBarre extends JMenuBar implements ActionListener
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameCalque frameMere;

	private JMenu     menuFichier;
	private JMenuItem itemOuvrir;
	private JMenuItem itemEnregistrer;
	private JMenuItem itemQuitter;

	private JMenu     menuMode;
	private JMenuItem itemDecoupage;
	private JMenuItem itemCalque;

	private JMenu     menuEdition;
	private JMenuItem itemAnnuler;
	private JMenuItem itemCopier;
	private JMenuItem itemColler;
	private JMenuItem itemEffacer;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public MenuBarre( FrameCalque frameMere )
	{
		this.frameMere = frameMere;

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.menuFichier     = new JMenu    ( "Fichier" );
		this.itemOuvrir      = new JMenuItem( "Ouvrir une image ou un calque .calc..."  );
		this.itemEnregistrer = new JMenuItem( "Enregistrer le calque actif (.calc)..." );
		this.itemQuitter     = new JMenuItem( "Quitter" );

		this.menuMode        = new JMenu    ( "Mode"       );
		this.itemDecoupage   = new JMenuItem( "Découpage"  );
		this.itemCalque      = new JMenuItem( "Calque"     );
		this.itemCalque.setEnabled( false );

		this.menuEdition     = new JMenu    ( "Édition" );
		this.itemAnnuler     = new JMenuItem( "Annuler"           );
		this.itemCopier      = new JMenuItem( "Copier le calque"  );
		this.itemColler      = new JMenuItem( "Coller le calque"  );
		this.itemEffacer     = new JMenuItem( "Vider le calque"   );

		this.itemOuvrir     .setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK ) );
		this.itemEnregistrer.setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK ) );
		this.itemAnnuler    .setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK ) );
		this.itemCopier     .setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK ) );
		this.itemColler     .setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.menuFichier.add( this.itemOuvrir      );
		this.menuFichier.addSeparator();
		this.menuFichier.add( this.itemEnregistrer );
		this.menuFichier.addSeparator();
		this.menuFichier.add( this.itemQuitter     );

		this.menuEdition.add( this.itemAnnuler );
		this.menuEdition.addSeparator();
		this.menuEdition.add( this.itemCopier  );
		this.menuEdition.add( this.itemColler  );
		this.menuEdition.add( this.itemEffacer );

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
		this.itemDecoupage  .addActionListener( this );
		this.itemAnnuler    .addActionListener( this );
		this.itemCopier     .addActionListener( this );
		this.itemColler     .addActionListener( this );
		this.itemEffacer    .addActionListener( this );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed( ActionEvent e )
	{
		if      ( e.getSource() == this.itemOuvrir      ) this.frameMere.choisirImage     ();
		else if ( e.getSource() == this.itemEnregistrer ) this.frameMere.enregistrerCalque();
		else if ( e.getSource() == this.itemAnnuler     ) this.frameMere.annuler          ();
		else if ( e.getSource() == this.itemCopier      ) this.frameMere.copier           ();
		else if ( e.getSource() == this.itemColler      ) this.frameMere.coller           ();
		else if ( e.getSource() == this.itemEffacer     ) this.frameMere.effacer          ();
		else if ( e.getSource() == this.itemQuitter     ) this.frameMere.quitter          ();
		else if ( e.getSource() == this.itemDecoupage   ) this.frameMere.changerMode      ();
	}
}
