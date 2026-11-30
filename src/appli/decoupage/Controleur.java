package appli.decoupage;

import java.awt.Color;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;

import appli.decoupage.ihm.FrameDecoupe;
import appli.decoupage.metier.Decoupeur;
import appli.menu.ihm.FrameMenu;

public class Controleur 
{
    private FrameMenu frameMenu;
    private FrameDecoupe frameDecoupe;
    private Decoupeur decoupeur;


    public Controleur(FrameMenu frameMenu) 
    {
        this.frameMenu = frameMenu;
        this.decoupeur = new Decoupeur();
    }

    public void initDecouper() 

    {
        this.frameMenu.dispose();
        this.frameDecoupe = new FrameDecoupe(this);
    }


    public BufferedImage chargerImage(String nomFic)
    {
        return this.decoupeur.chargerImage(nomFic);
    }

    public Color getCouleur(int x, int y) 
    {
        return this.decoupeur.getCouleur(x, y);
    }

    public Color utiliserPipette(int x, int y) 
    {
        return this.decoupeur.selectionnerCouleurFond(x, y);
    }

    public BufferedImage appliquerPotDePeinture(int x, int y, Color nouvelleCouleur) 
    {
        return this.decoupeur.remplirZone(x, y, nouvelleCouleur.getRGB());
    }

    public void selectionZone(int x1, int x2, int y1, int y2, int largeur,
                              int hauteur, String nomBase, int nbZeros, String dossierCible) 
    {
        this.decoupeur.selectionZone(x1, x2, y1, y2, largeur, hauteur, nomBase, nbZeros, dossierCible);
    }
}

