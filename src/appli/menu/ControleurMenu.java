package appli.menu;

import appli.decoupage.ControleurDecoupe;
import appli.calque.ControleurCalque;
import appli.menu.ihm.FrameMenu;

/**
 * Contrôleur de l'accueil : ouvre le mode Découpage ou le mode Calque, au lancement ou depuis le menu "Mode"
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class ControleurMenu
{
	private FrameMenu frameMenu;


	public ControleurMenu()
	{
		this.frameMenu = new FrameMenu( this );
	}

	/* Ferme l'accueil s'il est encore ouvert, puis ouvre le mode. */
	public void initDecouper()
	{
		this.frameMenu.dispose();
		new ControleurDecoupe( this );
	}

	public void initCalquer()
	{
		this.frameMenu.dispose();
		new ControleurCalque( this );
	}
}
