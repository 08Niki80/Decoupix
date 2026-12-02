package appli.utils;

import javax.swing.*;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Mise en forme commune aux deux modes : titres de section, empilement, marges et panneau de droite
 * (uniquement avec BorderLayout et FlowLayout)
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Style
{
	public  static final int   ESPACE        = 10;
	public  static final Color COULEUR_TITRE = new Color( 0x2F5F9E );


	public static JLabel titre( String texte )
	{
		JLabel lbl = new JLabel( texte );

		lbl.setFont      ( new Font( "SansSerif", Font.BOLD, 14 ) );
		lbl.setForeground( COULEUR_TITRE );

		return lbl;
	}

	public static JPanel section( String titre, JComponent contenu )
	{
		JPanel panel = new JPanel( new BorderLayout( 0, 4 ) );

		panel.add( Style.titre( titre ), BorderLayout.NORTH  );
		panel.add( contenu             , BorderLayout.CENTER );

		return panel;
	}

	/* De haut en bas, chacun à sa hauteur naturelle : chaque composant est au nord du reste de la pile. */
	public static JPanel empiler( JComponent[] composants )
	{
		JPanel pile    = new JPanel( new BorderLayout( 0, ESPACE ) );
		JPanel courant = pile;
		JPanel suite;

		for ( JComponent composant : composants )
		{
			suite = new JPanel( new BorderLayout( 0, ESPACE ) );

			courant.add( composant, BorderLayout.NORTH  );
			courant.add( suite    , BorderLayout.CENTER );

			courant = suite;
		}

		return pile;
	}

	/* Marge vide tout autour : un panel vide de ESPACE pixels de chaque côté. */
	public static JPanel marges( JComponent contenu )
	{
		JPanel panel = new JPanel( new BorderLayout() );

		panel.add( Style.vide(), BorderLayout.NORTH  );
		panel.add( Style.vide(), BorderLayout.SOUTH  );
		panel.add( Style.vide(), BorderLayout.EAST   );
		panel.add( Style.vide(), BorderLayout.WEST   );
		panel.add( contenu     , BorderLayout.CENTER );

		return panel;
	}

	/* Panneau de droite : sections empilées avec des marges ; il défile si la fenêtre est trop petite. */
	public static JScrollPane panneauLateral( JComponent[] composants )
	{
		JScrollPane scroll = new JScrollPane( Style.marges( Style.empiler( composants ) ),
		                                      JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER );

		scroll.getVerticalScrollBar().setUnitIncrement( 16 );

		return scroll;
	}

	public static JPanel barreMessage( JLabel lblMessage )
	{
		JPanel panel = new JPanel( new FlowLayout( FlowLayout.LEFT, ESPACE, 6 ) );

		panel.add( lblMessage );

		return panel;
	}

	private static JPanel vide()
	{
		JPanel panel = new JPanel();

		panel.setPreferredSize( new Dimension( ESPACE, ESPACE ) );

		return panel;
	}
}
