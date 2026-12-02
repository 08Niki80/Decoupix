package appli.calque.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.*;
import javax.swing.event.*;
import java.util.ArrayList;
import java.util.List;

import appli.utils.Icones;
import appli.utils.Style;

/**
 * Oeil de l'image de fond, puis les 3 calques du plus proche (en haut) au plus loin,
 * puis l'opacité, la copie, le collage et le vidage du calque actif
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelCalques extends JPanel implements ActionListener, ChangeListener
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameCalque         frameMere;

	private int                 calqueActif;

	private JToggleButton       btnOeilFond;
	private JPanel              panelListe;
	private List<JToggleButton> lstBtnOeil;
	private List<JToggleButton> lstBtnCalque;
	private List<JButton>       lstBtnAvancer;
	private List<JButton>       lstBtnReculer;

	private JLabel              lblOpacite;
	private JSlider             sldOpacite;

	private JButton             btnCopier;
	private JButton             btnColler;
	private JButton             btnEffacer;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelCalques( FrameCalque frameMere )
	{
		JPanel panelContenu, panelFond, panelBas, panelOpacite, panelCopierColler;

		this.frameMere   = frameMere;
		this.calqueActif = 0;

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelFond        = new JPanel( new BorderLayout( 5, 5 ) );
		this.btnOeilFond = new JToggleButton( Icones.icone( "oeil_ferme.png" ), true );
		this.btnOeilFond.setSelectedIcon( Icones.icone( "oeil.png" ) );

		this.panelListe    = new JPanel( new GridLayout( 0, 1, 5, 5 ) );
		this.lstBtnOeil    = new ArrayList<JToggleButton>();
		this.lstBtnCalque  = new ArrayList<JToggleButton>();
		this.lstBtnAvancer = new ArrayList<JButton>();
		this.lstBtnReculer = new ArrayList<JButton>();

		panelOpacite    = new JPanel( new BorderLayout( 5, 5 ) );
		this.lblOpacite = new JLabel( "Opacité : 100 %" );
		this.sldOpacite = new JSlider( 0, 100, 100 );

		panelBas          = new JPanel( new BorderLayout( 5, 5 ) );
		panelCopierColler = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.btnCopier    = new JButton( "Copier", Icones.icone( "copier.png" ) );
		this.btnColler    = new JButton( "Coller", Icones.icone( "coller.png" ) );
		this.btnEffacer   = new JButton( Icones.icone( "balai.png" ) );

		panelContenu = new JPanel( new BorderLayout( 5, 5 ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		panelFond.add( this.btnOeilFond             , BorderLayout.WEST   );
		panelFond.add( new JLabel( "Image de fond" ), BorderLayout.CENTER );

		panelCopierColler.add( this.btnCopier );
		panelCopierColler.add( this.btnColler );

		panelOpacite.add( this.lblOpacite, BorderLayout.WEST   );
		panelOpacite.add( this.sldOpacite, BorderLayout.CENTER );

		panelBas.add( panelOpacite     , BorderLayout.NORTH  );
		panelBas.add( panelCopierColler, BorderLayout.CENTER );
		panelBas.add( this.btnEffacer  , BorderLayout.EAST   );

		panelContenu.add( panelFond      , BorderLayout.NORTH  );
		panelContenu.add( this.panelListe, BorderLayout.CENTER );
		panelContenu.add( panelBas       , BorderLayout.SOUTH  );

		this.setLayout( new GridLayout( 1, 1 ) );
		this.add( Style.section( "Calques", panelContenu ) );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnOeilFond.addActionListener( this );
		this.btnCopier  .addActionListener( this );
		this.btnColler  .addActionListener( this );
		this.btnEffacer .addActionListener( this );
		this.sldOpacite .addChangeListener( this );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	public int     getCalqueActif() { return this.calqueActif;              }
	public boolean isFondVisible () { return this.btnOeilFond.isSelected(); }


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	/* Le curseur d'opacité reprend la valeur du nouveau calque actif. */
	public void setCalqueActif( int numCalque )
	{
		this.calqueActif = numCalque;
		this.majListe();
		this.sldOpacite.setValue( this.frameMere.getOpacite( numCalque ) );
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	/*
	 * Reconstruit les lignes (oeil, nom, crayon du calque actif, flèches devant / derrière).
	 * Les listes de boutons suivent l'ordre des calques ; l'affichage est inversé pour avoir le plus proche en haut.
	 */
	private void majListe()
	{
		List<JPanel>  lstLignes = new ArrayList<JPanel>();
		JPanel        panelLigne, panelDroite, panelFleches;
		JToggleButton btnOeil, btnCalque;
		JButton       btnAvancer, btnReculer;
		JLabel        lblCrayon;
		int           nbCalques = this.frameMere.getNbCalques();

		this.panelListe   .removeAll();
		this.lstBtnOeil   .clear();
		this.lstBtnCalque .clear();
		this.lstBtnAvancer.clear();
		this.lstBtnReculer.clear();

		for ( int i = 0; i < nbCalques; i++ )
		{
			btnOeil = new JToggleButton( Icones.icone( "oeil_ferme.png" ), this.frameMere.isCalqueVisible( i ) );
			btnOeil.setSelectedIcon( Icones.icone( "oeil.png" ) );

			btnCalque = new JToggleButton( this.frameMere.getNomCalque( i ), i == this.calqueActif );

			lblCrayon = new JLabel();
			lblCrayon.setPreferredSize( new Dimension( 32, 32 ) );
			if ( i == this.calqueActif ) lblCrayon.setIcon( Icones.icone( "crayon.png" ) );

			btnAvancer = new JButton( Icones.icone( "fleche_haut.png" ) );
			btnReculer = new JButton( Icones.icone( "fleche_bas.png"  ) );
			btnAvancer.setEnabled( i < nbCalques - 1 );
			btnReculer.setEnabled( i > 0             );

			panelFleches = new JPanel( new GridLayout( 2, 1 ) );
			panelFleches.add( btnAvancer );
			panelFleches.add( btnReculer );

			panelDroite = new JPanel( new BorderLayout( 5, 5 ) );
			panelDroite.add( lblCrayon   , BorderLayout.WEST );
			panelDroite.add( panelFleches, BorderLayout.EAST );

			panelLigne = new JPanel( new BorderLayout( 5, 5 ) );
			panelLigne.add( btnOeil    , BorderLayout.WEST   );
			panelLigne.add( btnCalque  , BorderLayout.CENTER );
			panelLigne.add( panelDroite, BorderLayout.EAST   );

			lstLignes         .add( panelLigne );
			this.lstBtnOeil   .add( btnOeil    );
			this.lstBtnCalque .add( btnCalque  );
			this.lstBtnAvancer.add( btnAvancer );
			this.lstBtnReculer.add( btnReculer );

			btnOeil   .addActionListener( this );
			btnCalque .addActionListener( this );
			btnAvancer.addActionListener( this );
			btnReculer.addActionListener( this );
		}

		for ( int i = nbCalques - 1; i >= 0; i-- )
			this.panelListe.add( lstLignes.get( i ) );

		this.panelListe.revalidate();
		this.panelListe.repaint();
	}

	public void actionPerformed( ActionEvent e )
	{
		for ( int i = 0; i < this.lstBtnOeil.size(); i++ )
		{
			if ( e.getSource() == this.lstBtnOeil   .get( i ) ) this.frameMere.setCalqueVisible( i, this.lstBtnOeil.get( i ).isSelected() );
			if ( e.getSource() == this.lstBtnAvancer.get( i ) ) this.frameMere.avancerCalque   ( i );
			if ( e.getSource() == this.lstBtnReculer.get( i ) ) this.frameMere.reculerCalque   ( i );

			if ( e.getSource() == this.lstBtnCalque.get( i ) )
			{
				this.setCalqueActif( i );
				this.frameMere.majAffichage();
			}
		}

		if ( e.getSource() == this.btnOeilFond ) this.frameMere.majAffichage();
		if ( e.getSource() == this.btnCopier   ) this.frameMere.copier      ();
		if ( e.getSource() == this.btnColler   ) this.frameMere.coller      ();
		if ( e.getSource() == this.btnEffacer  ) this.frameMere.effacer     ();
	}

	/* Curseur d'opacité : appelée à chaque mouvement, l'image se met à jour pendant qu'on glisse. */
	public void stateChanged( ChangeEvent e )
	{
		this.lblOpacite.setText( "Opacité : " + this.sldOpacite.getValue() + " %" );
		this.frameMere.setOpacite( this.calqueActif, this.sldOpacite.getValue() );
	}
}
