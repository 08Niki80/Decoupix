package appli.calque.ihm;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

import appli.utils.Icones;

/**
 * Liste des calques, dans un JScrollPane. Pour chacun : un oeil (ouvert = calque affiché, fermé = calque caché),
 * son nom (cliquer dessus le rend actif) et un crayon à côté du calque actif, celui qu'on modifie.
 * En haut : ajouter un calque (+), supprimer le calque actif (poubelle), et un oeil pour cacher l'image de fond
 * (pour ne voir que son dessin).
 * En bas : copier, coller (ajoute au dessin du calque actif) et vider le calque actif (balai).
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PanelCalques extends JPanel implements ActionListener
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private FrameCalque         frameMere;

	private int                 calqueActif;

	private JPanel              panelListe;
	private List<JToggleButton> lstBtnOeil;
	private List<JToggleButton> lstBtnCalque;

	private JToggleButton       btnOeilFond;

	private JButton             btnAjouter;
	private JButton             btnSupprimer;
	private JButton             btnCopier;
	private JButton             btnColler;
	private JButton             btnEffacer;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public PanelCalques( FrameCalque frameMere )
	{
		JPanel      panelHaut, panelTitre, panelAjouterSupprimer, panelFond, panelHautListe, panelBas, panelCopierColler;
		JScrollPane scrollListe;

		this.frameMere   = frameMere;
		this.calqueActif = 0;

		this.setLayout( new BorderLayout( 5, 5 ) );

		/* ------------------------- */
		/*  Création des composants  */
		/* ------------------------- */
		panelHaut             = new JPanel( new BorderLayout( 5, 5 ) );
		panelTitre            = new JPanel( new BorderLayout( 5, 5 ) );
		panelAjouterSupprimer = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.btnAjouter       = new JButton( "+" );
		this.btnSupprimer     = new JButton( Icones.icone( "poubelle.png" ) );

		panelFond        = new JPanel( new BorderLayout( 5, 5 ) );
		this.btnOeilFond = new JToggleButton( Icones.icone( "oeil_ferme.png" ), true );
		this.btnOeilFond.setSelectedIcon( Icones.icone( "oeil.png" ) );

		this.panelListe   = new JPanel( new GridLayout( 0, 1, 5, 5 ) );
		this.lstBtnOeil   = new ArrayList<JToggleButton>();
		this.lstBtnCalque = new ArrayList<JToggleButton>();
		panelHautListe    = new JPanel( new BorderLayout() );
		scrollListe       = new JScrollPane( panelHautListe, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
		                                                     JScrollPane.HORIZONTAL_SCROLLBAR_NEVER );

		panelBas          = new JPanel( new BorderLayout( 5, 5 ) );
		panelCopierColler = new JPanel( new GridLayout( 1, 2, 5, 5 ) );
		this.btnCopier    = new JButton( "Copier", Icones.icone( "copier.png" ) );
		this.btnColler    = new JButton( "Coller", Icones.icone( "coller.png" ) );
		this.btnEffacer   = new JButton( Icones.icone( "balai.png" ) );


		/* ------------------------------- */
		/*  Positionnement des composants  */
		/* ------------------------------- */
		panelAjouterSupprimer.add( this.btnAjouter   );
		panelAjouterSupprimer.add( this.btnSupprimer );

		panelTitre.add( new JLabel( "Calques" ), BorderLayout.CENTER );
		panelTitre.add( panelAjouterSupprimer  , BorderLayout.EAST   );

		panelFond.add( this.btnOeilFond             , BorderLayout.WEST   );
		panelFond.add( new JLabel( "Image de fond" ), BorderLayout.CENTER );

		panelHaut.add( panelTitre, BorderLayout.NORTH );
		panelHaut.add( panelFond , BorderLayout.SOUTH );

		panelHautListe.add( this.panelListe, BorderLayout.NORTH );

		panelCopierColler.add( this.btnCopier );
		panelCopierColler.add( this.btnColler );

		panelBas.add( panelCopierColler, BorderLayout.CENTER );
		panelBas.add( this.btnEffacer  , BorderLayout.EAST   );

		this.add( panelHaut  , BorderLayout.NORTH  );
		this.add( scrollListe, BorderLayout.CENTER );
		this.add( panelBas   , BorderLayout.SOUTH  );


		/* --------------------------- */
		/*  Activation des composants  */
		/* --------------------------- */
		this.btnOeilFond .addActionListener( this );
		this.btnAjouter  .addActionListener( this );
		this.btnSupprimer.addActionListener( this );
		this.btnCopier   .addActionListener( this );
		this.btnColler   .addActionListener( this );
		this.btnEffacer  .addActionListener( this );
	}


	/* ----------------- */
	/*  Accesseurs       */
	/* ----------------- */
	/* Numéro du calque actif, à partir de 0. */
	public int getCalqueActif()
	{
		return this.calqueActif;
	}

	/* Oeil de l'image de fond ouvert (bouton enfoncé) : l'image est affichée sous les calques. */
	public boolean isFondVisible()
	{
		return this.btnOeilFond.isSelected();
	}


	/* ----------------- */
	/*  Modificateurs    */
	/* ----------------- */
	/* Rend le calque actif et met la liste à jour (le crayon se déplace à côté de lui). */
	public void setCalqueActif( int numCalque )
	{
		this.calqueActif = numCalque;
		this.majListe();
	}


	/* ----------------- */
	/*  Autres méthodes  */
	/* ----------------- */
	/*
	 * Reconstruit la liste : une ligne par calque, avec son oeil, son nom, et le crayon si c'est le calque actif.
	 * On la refait entièrement après chaque changement (ajout, suppression, autre calque actif) :
	 * c'est plus simple que de modifier les lignes une à une. La visibilité est lue dans le modèle.
	 */
	private void majListe()
	{
		JPanel        panelLigne;
		JToggleButton btnOeil, btnCalque;
		JLabel        lblCrayon;

		this.panelListe  .removeAll();
		this.lstBtnOeil  .clear();
		this.lstBtnCalque.clear();

		for ( int i = 0; i < this.frameMere.getNbCalques(); i++ )
		{
			btnOeil = new JToggleButton( Icones.icone( "oeil_ferme.png" ), this.frameMere.isCalqueVisible( i ) );
			btnOeil.setSelectedIcon( Icones.icone( "oeil.png" ) );

			btnCalque = new JToggleButton( "Calque " + ( i + 1 ), i == this.calqueActif );

			lblCrayon = new JLabel();
			lblCrayon.setPreferredSize( new Dimension( 32, 32 ) );
			if ( i == this.calqueActif ) lblCrayon.setIcon( Icones.icone( "crayon.png" ) );

			panelLigne = new JPanel( new BorderLayout( 5, 5 ) );
			panelLigne.add( btnOeil  , BorderLayout.WEST   );
			panelLigne.add( btnCalque, BorderLayout.CENTER );
			panelLigne.add( lblCrayon, BorderLayout.EAST   );

			this.panelListe  .add( panelLigne );
			this.lstBtnOeil  .add( btnOeil    );
			this.lstBtnCalque.add( btnCalque  );

			btnOeil  .addActionListener( this );
			btnCalque.addActionListener( this );
		}

		this.panelListe.revalidate();
		this.panelListe.repaint();
	}

	public void actionPerformed( ActionEvent e )
	{
		for ( int i = 0; i < this.lstBtnOeil.size(); i++ )
		{
			if ( e.getSource() == this.lstBtnOeil.get( i ) )
				this.frameMere.setCalqueVisible( i, this.lstBtnOeil.get( i ).isSelected() );

			if ( e.getSource() == this.lstBtnCalque.get( i ) )
			{
				this.setCalqueActif( i );
				this.frameMere.majAffichage();
			}
		}

		if ( e.getSource() == this.btnOeilFond  ) this.frameMere.majAffichage   ();
		if ( e.getSource() == this.btnAjouter   ) this.frameMere.ajouterCalque  ();
		if ( e.getSource() == this.btnSupprimer ) this.frameMere.supprimerCalque();
		if ( e.getSource() == this.btnCopier    ) this.frameMere.copier         ();
		if ( e.getSource() == this.btnColler    ) this.frameMere.coller         ();
		if ( e.getSource() == this.btnEffacer   ) this.frameMere.effacer        ();
	}
}
