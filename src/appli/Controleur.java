package appli;



import appli.ihm.FrameMenu;
import appli.model.Decouper;

public class Controleur 
{
    private FrameMenu frameMenu;
    private Decoupeur decoupeur;

    public Controleur(FrameMenu frame, Decoupeur decoupeur)
    {
        this.frameMenu = new FrameMenu();
        
    }


    /*public void initCalquer (){

    }*/

    public void initDecouper(){
        this.frameMenu.dispose();
        this.frameDecoupe = new FrameDecoupe(this);
    }

    public static void main(String[] args) {
        Controleur ctrl = new Controleur();
    }
}
