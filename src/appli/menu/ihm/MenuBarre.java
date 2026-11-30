package appli.menu.ihm;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

import appli.decoupage.ihm.FrameDecoupe;

import java.awt.event.*;
import java.io.File;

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


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public MenuBarre(FrameDecoupe frameMere)
	{
		this.frameMere = frameMere;

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		this.menuFichier = new JMenu    ( "Fichier"   );
		this.itemOuvrir  = new JMenuItem( "Ouvrir..." );
		this.itemEnregistrer = new JMenuItem( "Enregistrer la sélection" );
		this.itemQuitter = new JMenuItem( "Quitter"   );

		this.itemOuvrir     .setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK ) );
		this.itemEnregistrer.setAccelerator( KeyStroke.getKeyStroke( KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		this.menuFichier.add( this.itemOuvrir      );
		this.menuFichier.add( this.itemEnregistrer );
		this.menuFichier.addSeparator();
		this.menuFichier.add( this.itemQuitter );

		this.add( this.menuFichier );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.itemOuvrir     .addActionListener( this );
		this.itemEnregistrer.addActionListener( this );
		this.itemQuitter.addActionListener( this );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	public void actionPerformed(ActionEvent e)
	{
		if ( e.getSource() == this.itemOuvrir )
		{
			JFileChooser choix = new JFileChooser( new File( System.getProperty( "user.dir" ) ) );
			choix.setFileFilter( new FileNameExtensionFilter( "Images", ImageIO.getReaderFileSuffixes() ) );

			if ( choix.showOpenDialog( this.frameMere ) == JFileChooser.APPROVE_OPTION )
				this.frameMere.ouvrirImage( choix.getSelectedFile() );
		}
		else if ( e.getSource() == this.itemEnregistrer )
		{
			this.frameMere.enregistrerSelection();
		}
		else if ( e.getSource() == this.itemQuitter )
		{
			System.exit( 0 );
		}
	}
}
