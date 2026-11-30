package appli;



import appli.ihm.FrameMenu;
import appli.model.Decouper;

public class Controleur 
{

    private FrameMenu frame;
    private Decoupeur decoupeur;

    public Controleur(FrameMenu frame, Decoupeur decoupeur)
    {
        this.frame = new FrameMenu();
        this.decoupeur = new Decoupeur();
        
    }
}
