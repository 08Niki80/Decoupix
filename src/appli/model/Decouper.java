package appli.model;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Classe Source.
 * Cette classe permet d'ajouter de la modularité à la manipulation de
 * BufferedImage.
 * Elle ne gére que le type RGB
 */
public class Decouper
{
	private Source source = null;


	// Construit la source courante à partir de l’image contenu dans le fichier sFic
	public Decouper( String nomFic )
	{	
		this.source = new Source(nomFic);

		
	}

	// Construit la source courante d'une largeur et hauteur données
	public Decouper ( int largeur, int hauteur )
	{
		this.source = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_ARGB);
		this.largeur = this.source.getWidth();
		this.hauteur = this.source.getHeight();
	}

	// retourne la couleur au pixel x y
	// retourne pour du noir la valeur 0, pour du blanc la valeur 16 777 215

	public Integer getCouleur ( int x, int y )
	{ 

		if (x < 0 || x >= this.largeur || y < 0 || y >= this.hauteur)
			return null;

		// Masque & 0x00FFFFFF pour ne garder que RGB (Noir = 0, Blanc = 16 777 215)
		return this.source.getRGB(x, y) & 0x00FFFFFF;
	}

	// retourne la largeur de l'image
	public Integer getLargeur ()
	{
		return this.largeur;
	}

	// retourne la hateur de l'image
	public Integer getHauteur ()
	{
		return this.hauteur;
	}

	// Affecte une couleur au pixel x y
	public boolean  setCouleur (int x, int y, int couleur )
	{
		if (x >= 0 && x < this.largeur && y >= 0 && y < this.hauteur)
		{			
			// Force l'opacité à 100% (0xFF000000) si aucun canal Alpha n'est fourni
			int couleurARGB = (couleur & 0xFF000000) == 0 ? (0xFF000000 | couleur) : couleur;
			this.source.setRGB(x, y, couleurARGB);
			return true;
		}
		return false;
	}

	// sauvegarde biSource dans un fichier fic au format png
	// le fichier fic est passé avec son extension
	public boolean sauvegarder ( String fic )
	{
		try {
			if (ImageIO.write(this.source, "png",new File( fic)))
				return true;
		} 
		catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return false;
	}

}