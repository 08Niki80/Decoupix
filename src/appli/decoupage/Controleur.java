package appli.decoupage;

import java.io.File;

import appli.decoupage.ihm.FrameDecoupe;
import appli.menu.ihm.FrameMenu;
import appli.model.Decoupeur;

public class Controleur
{
    private FrameMenu frameMenu;
    private FrameDecoupe frameDecoupe;
    private Decoupeur decoupeur;

    public Controleur(FrameMenu frameMenu)
    {
        this.frameMenu = frameMenu;
    }

    public void initDecouper()
    {
        this.frameMenu.dispose();
        this.frameDecoupe = new FrameDecoupe(this);
    }

    public void chargerImage(String nomFic)
    {
        this.decoupeur = new Decoupeur(nomFic);
    }

    public File selectionZone(int x1, int x2, int y1, int y2, Integer couleurFond)
    {
        return this.decoupeur.Imagette(x1, x2, y1, y2, couleurFond);
    }
}
