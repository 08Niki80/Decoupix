package appli.decoupage;

import appli.decoupage.ihm.FrameDecoupe;
import appli.decoupage.model.Decoupeur;
import appli.menu.ihm.FrameMenu;
import java.awt.image.BufferedImage;
import java.io.File;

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

    /** Charge l'image : retourne faux si ce n'est pas une image lisible (l'image en cours est alors gardée). */
    public boolean chargerImage(String nomFic)
    {
        Decoupeur nouveau = new Decoupeur(nomFic);

        if (nouveau.getImage() == null)
            return false;

        this.decoupeur = nouveau;
        return true;
    }

    /** Image actuellement manipulée (null si aucune image ou chargement raté). */
    public BufferedImage getImage()
    {
        return this.decoupeur == null ? null : this.decoupeur.getImage();
    }

    /** Pipette : couleur RGB du pixel, null si hors de l'image. */
    public Integer getCouleur(int x, int y)
    {
        return this.decoupeur == null ? null : this.decoupeur.getCouleur(x, y);
    }

    /** Pot de peinture : vrai si l'image a été modifiée. */
    public boolean remplir(int x, int y, int couleur)
    {
        return this.decoupeur != null && this.decoupeur.remplir(x, y, couleur);
    }

    /** Annule le dernier coup de pot de peinture : vrai si quelque chose a été annulé. */
    public boolean annuler()
    {
        return this.decoupeur != null && this.decoupeur.annuler();
    }

    public File selectionZone(int x1, int x2, int y1, int y2, int couleurFond, int largeur,
                              int hauteur, String nomBase, int nbZeros, String dossierCible)
    {
        return this.decoupeur.Imagette(x1, x2, y1, y2, couleurFond, largeur, hauteur, nomBase, nbZeros, dossierCible);
    }

    /** Derniere imagette enregistré (null si aucun), pour l'aperçu. */
    public BufferedImage getDerniereImagette()
    {
        return this.decoupeur == null ? null : this.decoupeur.getDerniereImagette();
    }
}
