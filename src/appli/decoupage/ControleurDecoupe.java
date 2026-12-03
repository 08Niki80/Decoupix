package appli.decoupage;

import appli.menu.ControleurMenu;
import java.awt.image.BufferedImage;
import java.io.File;

import appli.decoupage.ihm.FrameDecoupe;
import appli.decoupage.model.Decoupeur;

/**
 * Contrôleur du mode Découpe : relie la fenêtre au Decoupeur (null tant qu'aucune image n'est ouverte)
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class ControleurDecoupe
{
	private ControleurMenu ctrlMenu;
	private FrameDecoupe          frameDecoupe;
	private Decoupeur             decoupeur;


	public ControleurDecoupe( ControleurMenu ctrlMenu )
	{
		this.ctrlMenu     = ctrlMenu;
		this.frameDecoupe = new FrameDecoupe( this );
	}

	/* Menu Mode > Calque : la fenêtre se ferme et le mode Calque s'ouvre. */
	public void changerMode()
	{
		this.frameDecoupe.dispose();
		this.ctrlMenu.initCalquer();
	}

	/* Faux si le fichier n'est pas une image (l'image en cours est gardée). */
	public boolean chargerImage( String nomFic )
	{
		Decoupeur nouveau = new Decoupeur( nomFic );

		if ( nouveau.getImage() == null ) return false;

		this.decoupeur = nouveau;
		return true;
	}

	public BufferedImage getImage           ()             { return this.decoupeur == null ? null : this.decoupeur.getImage();            }
	public BufferedImage getDerniereImagette()             { return this.decoupeur == null ? null : this.decoupeur.getDerniereImagette(); }
	public Integer       getCouleur         ( int x, int y ) { return this.decoupeur == null ? null : this.decoupeur.getCouleur( x, y );  }

	public boolean remplir( int x, int y, int couleur ) { return this.decoupeur != null && this.decoupeur.remplir( x, y, couleur ); }
	public boolean annuler()                            { return this.decoupeur != null && this.decoupeur.annuler();                }

	public File decouper( int x1, int y1, int x2, int y2, int couleurFond, int largeur, int hauteur,
	                      String nomBase, int nbZeros, String format, String dossierSortie )
	{
		return this.decoupeur.decouper( x1, y1, x2, y2, couleurFond, largeur, hauteur, nomBase, nbZeros, format, dossierSortie );
	}
}
