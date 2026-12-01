package appli.menu;

import appli.menu.ihm.FrameMenu;

/**
 * Contrôleur du menu de lancement : lance le mode Découper ou le mode Calquer
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Controleur {

    private FrameMenu frameMenu ;

    public Controleur (){
        this.frameMenu = new FrameMenu(this);
    }

    public void initDecouper(){
        new appli.decoupage.Controleur(this.frameMenu).initDecouper();
    }

    public void initCalquer(){
        this.frameMenu.dispose();
        new appli.calque.Controleur();
    }
}
