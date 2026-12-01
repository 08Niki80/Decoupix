package appli.calque;

import java.awt.image.BufferedImage;

import appli.calque.ihm.FrameCalque;
import appli.calque.model.Calqueur;
import appli.utils.Point;
import appli.menu.ihm.FrameMenu;

/**
 * Contrôleur du mode Calque : fait le lien entre la fenêtre et le Calqueur
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class Controleur
{
    private FrameMenu   frameMenu;
    private FrameCalque frameCalque;
    private Calqueur    calqueur;

    public Controleur(FrameMenu frameMenu)
    {
        this.frameMenu = frameMenu;
    }

    public void initCalquer()
    {
        this.frameMenu.dispose();
        this.frameCalque = new FrameCalque(this);
    }

    /** Charge l'image : retourne faux si ce n'est pas une image lisible (l'image en cours est alors gardée). */
    public boolean chargerImage(String nomFic)
    {
        Calqueur nouveau = new Calqueur(nomFic);

        if (nouveau.getImage() == null)
            return false;

        this.calqueur = nouveau;
        return true;
    }

    /** Image de fond (null si aucune image n'est ouverte). */
    public BufferedImage getImage()
    {
        return this.calqueur == null ? null : this.calqueur.getImage();
    }

    /** Vrai s'il y a des modifications pas encore enregistrées. */
    public boolean isModifie()
    {
        return this.calqueur != null && this.calqueur.isModifie();
    }

    /** Nombre de calques (0 tant qu'aucune image n'est ouverte). */
    public int getNbCalques()
    {
        return this.calqueur == null ? 0 : this.calqueur.getNbCalques();
    }

    /** Ajoute un calque vide : faux si aucune image n'est ouverte. */
    public boolean ajouterCalque()
    {
        if (this.calqueur == null) return false;

        this.calqueur.ajouterCalque();
        return true;
    }

    /** Supprime le calque : faux s'il ne reste qu'un calque. */
    public boolean supprimerCalque(int numCalque)
    {
        return this.calqueur != null && this.calqueur.supprimerCalque(numCalque);
    }

    public boolean isCalqueVisible(int numCalque)
    {
        return this.calqueur != null && this.calqueur.isCalqueVisible(numCalque);
    }

    public void setCalqueVisible(int numCalque, boolean visible)
    {
        if (this.calqueur != null) this.calqueur.setCalqueVisible(numCalque, visible);
    }

    public BufferedImage getImageCalque(int numCalque)
    {
        return this.calqueur == null ? null : this.calqueur.getImageCalque(numCalque);
    }

    /** Dernier point du trait en cours sur le calque (null si aucun). */
    public Point getDernierPoint(int numCalque)
    {
        return this.calqueur == null ? null : this.calqueur.getDernierPoint(numCalque);
    }

    /** Crayon : place un point relié au précédent (couleur ARGB opaque). */
    public void ajouterPoint(int numCalque, int x, int y, int couleurARGB, int epaisseur)
    {
        if (this.calqueur != null) this.calqueur.ajouterPoint(numCalque, x, y, couleurARGB, epaisseur);
    }

    /** Gomme : efface une zone carrée autour du pixel. */
    public void gommer(int numCalque, int x, int y, int epaisseur)
    {
        if (this.calqueur != null) this.calqueur.gommer(numCalque, x, y, epaisseur);
    }

    public void finirTrait(int numCalque)
    {
        if (this.calqueur != null) this.calqueur.finirTrait(numCalque);
    }

    /** Pot de peinture : vrai si le calque a été modifié. */
    public boolean remplir(int numCalque, int x, int y, int couleur)
    {
        return this.calqueur != null && this.calqueur.remplir(numCalque, x, y, couleur);
    }

    /** Annule la dernière modification du calque : vrai si quelque chose a été annulé. */
    public boolean annuler(int numCalque)
    {
        return this.calqueur != null && this.calqueur.annuler(numCalque);
    }

    public void effacer(int numCalque)
    {
        if (this.calqueur != null) this.calqueur.effacer(numCalque);
    }

    public void copier(int numCalque)
    {
        if (this.calqueur != null) this.calqueur.copier(numCalque);
    }

    /** Colle le calque copié : faux si rien n'a été copié. */
    public boolean coller(int numCalque)
    {
        return this.calqueur != null && this.calqueur.coller(numCalque);
    }

    /** Enregistre les calques visibles empilés dans un seul PNG (sans l'image de fond). */
    public boolean enregistrerDessin(String nomFichier)
    {
        return this.calqueur != null && this.calqueur.enregistrerDessin(nomFichier);
    }
}
