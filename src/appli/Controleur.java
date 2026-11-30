package appli;



import appli.ihm.FrameMenu;

public class Controleur {

    private FrameMenu frameMenu ;

    public Controleur (){
        this.frameMenu = new FrameMenu(this);
    }

    public void initCalquer (){

    }

    public void initDecouper(){

    }

    public static void main(String[] args) {
        Controleur ctrl = new Controleur();
    }
}
