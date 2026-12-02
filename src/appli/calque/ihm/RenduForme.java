package appli.calque.ihm;

import javax.swing.*;

import java.awt.Component;

/**
 * Affichage des lignes de la liste "Forme" : l'icône de la forme devant son nom
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class RenduForme extends DefaultListCellRenderer
{
	private String[]    tabNoms;
	private ImageIcon[] tabIcones;


	public RenduForme( String[] tabNoms, ImageIcon[] tabIcones )
	{
		this.tabNoms   = tabNoms;
		this.tabIcones = tabIcones;
	}

	/* Appelée par Swing pour chaque ligne : on garde le texte et on ajoute l'icône du même rang. */
	public Component getListCellRendererComponent( JList<?> liste, Object valeur, int index, boolean choisi, boolean focus )
	{
		super.getListCellRendererComponent( liste, valeur, index, choisi, focus );

		for ( int i = 0; i < this.tabNoms.length; i++ )
			if ( this.tabNoms[i].equals( valeur ) ) this.setIcon( this.tabIcones[i] );

		return this;
	}
}
