package appli.utils;

import javax.swing.*;

import java.awt.Component;
import java.io.File;

/**
 * Boîtes de dialogue communes aux modes Découpe et Calque
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Dialogues
{
	/* Fichier choisi dans le dossier du projet, ou null si on annule. */
	public static File choisirImage( Component parent )
	{
		JFileChooser choix = new JFileChooser( System.getProperty( "user.dir" ) );

		if ( choix.showOpenDialog( parent ) != JFileChooser.APPROVE_OPTION ) return null;

		return choix.getSelectedFile();
	}

	/* "perso.png" donne "perso". */
	public static String nomSansExtension( File fichier )
	{
		String nom = fichier.getName();

		if ( nom.lastIndexOf( '.' ) > 0 ) nom = nom.substring( 0, nom.lastIndexOf( '.' ) );

		return nom;
	}

	public static void erreur( Component parent, String message )
	{
		JOptionPane.showMessageDialog( parent, message, "Erreur", JOptionPane.ERROR_MESSAGE );
	}
}
