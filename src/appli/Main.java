package appli;

import javax.swing.UIManager;

/**
 * Point d'entrée : ouvre le menu de choix du mode (Découper / Calquer)
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Main
{
	/* Textes en normal plutôt qu'en gras (style par défaut de Swing), avant de créer les fenêtres. */
	public static void main( String[] args )
	{
		UIManager.put( "swing.boldMetal", Boolean.FALSE );

		new appli.menu.ControleurMenu();
	}
}
