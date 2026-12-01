package appli.utils;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Classe Source (commune aux modes Découpe et Calque).
 * Cette classe permet d'ajouter de la modularité à la manipulation de
 * BufferedImage.
 * L'image est toujours stockée en ARGB : une image à palette (gif, png indexé) est recopiée
 * pixel par pixel au chargement, sinon setRGB mettrait la couleur la plus proche de la palette.
 */
public class Source
{
	private BufferedImage biSource = null;
	private int           largeur;
	private int           hauteur;


	/*
	 * Construit la source courante à partir de l’image contenue dans le fichier sFic.
	 * L'image est recopiée en ARGB pixel par pixel.
	 */
	public Source ( String sFic )
	{
		BufferedImage bi;

		try {
			bi = ImageIO.read(new File(sFic));

			this.biSource = new BufferedImage(bi.getWidth(), bi.getHeight(), BufferedImage.TYPE_INT_ARGB);
			for ( int x = 0; x < bi.getWidth(); x++ )
				for ( int y = 0; y < bi.getHeight(); y++ )
					this.biSource.setRGB(x, y, bi.getRGB(x, y));

			this.largeur = biSource.getWidth();
			this.hauteur = biSource.getHeight();

		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	/* Construit la source courante d'une largeur et hauteur données */
	public Source ( int largeur, int hauteur )
	{
		this.biSource = new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_ARGB);
		this.largeur = this.biSource.getWidth();
		this.hauteur = this.biSource.getHeight();
	}

	/*
	 * retourne la couleur au pixel x y
	 * retourne pour du noir la valeur 0, pour du blanc la valeur 16 777 215 (masque & 0x00FFFFFF)
	 */
	public Integer getCouleur ( int x, int y )
	{

		if (x < 0 || x >= this.largeur || y < 0 || y >= this.hauteur)
			return null;

		return this.biSource.getRGB(x, y) & 0x00FFFFFF;
	}

	/*
	 * retourne la couleur au pixel x y sans enlever l'alpha
	 * (pour ne pas confondre un pixel transparent avec un pixel noir)
	 */
	public Integer getCouleurARGB ( int x, int y )
	{
		if (x < 0 || x >= this.largeur || y < 0 || y >= this.hauteur)
			return null;

		return this.biSource.getRGB(x, y);
	}

	/* retourne la largeur de l'image */
	public Integer getLargeur ()
	{
		return this.largeur;
	}

	/* retourne la hateur de l'image */
	public Integer getHauteur ()
	{
		return this.hauteur;
	}

	/* retourne l'image (null si le chargement a échoué) */
	public BufferedImage getImage ()
	{
		return this.biSource;
	}

	/*
	 * Affecte une couleur au pixel x y.
	 * L'opacité est forcée à 100% (0xFF000000) si aucun canal Alpha n'est fourni.
	 */
	public boolean  setCouleur (int x, int y, int couleur )
	{
		if (x >= 0 && x < this.largeur && y >= 0 && y < this.hauteur)
		{
			int couleurARGB = (couleur & 0xFF000000) == 0 ? (0xFF000000 | couleur) : couleur;
			this.biSource.setRGB(x, y, couleurARGB);
			return true;
		}
		return false;
	}

	/*
	 * retourne une nouvelle source contenant le rectangle qui commence en (xDep, yDep)
	 * pixel par pixel comme TP3 Extraire (sans masque : la transparence est gardée)
	 */
	public Source extraire ( int xDep, int yDep, int largeur, int hauteur )
	{
		Source zone = new Source( largeur, hauteur );

		for ( int x = 0; x < largeur; x++ )
			for ( int y = 0; y < hauteur; y++ )
				zone.biSource.setRGB(x, y, this.biSource.getRGB(x + xDep, y + yDep));

		return zone;
	}

	/*
	 * retourne une nouvelle source redimensionnée en largeur x hauteur
	 * chaque pixel de la nouvelle image prend la couleur du pixel correspondant de l'ancienne
	 * (règle de trois : xSource = x * ancienneLargeur / nouvelleLargeur)
	 */
	public Source redimensionner ( int largeur, int hauteur )
	{
		Source cible = new Source( largeur, hauteur );
		int    xSource, ySource;

		for ( int x = 0; x < largeur; x++ )
			for ( int y = 0; y < hauteur; y++ )
			{
				xSource = x * this.largeur / largeur;
				ySource = y * this.hauteur / hauteur;

				cible.biSource.setRGB(x, y, this.biSource.getRGB(xSource, ySource));
			}

		return cible;
	}

	/*
	 * colorie un carré de côté epaisseur centré sur le pixel (x, y) : c'est la pointe du crayon.
	 * La couleur est en ARGB : une couleur opaque (0xFF......) pour dessiner, 0 (transparent) pour gommer.
	 * Les pixels hors de l'image sont ignorés.
	 */
	public void tracerPoint ( int x, int y, int couleurARGB, int epaisseur )
	{
		int xPixel, yPixel;

		for ( int i = 0; i < epaisseur; i++ )
			for ( int j = 0; j < epaisseur; j++ )
			{
				xPixel = x - epaisseur / 2 + i;
				yPixel = y - epaisseur / 2 + j;

				if ( xPixel >= 0 && xPixel < this.largeur && yPixel >= 0 && yPixel < this.hauteur )
					this.biSource.setRGB( xPixel, yPixel, couleurARGB );
			}
	}

	/*
	 * trace la ligne de (x1, y1) à (x2, y2) avec un trait de l'épaisseur donnée :
	 * on avance d'un pixel sur le plus grand écart (en x ou en y),
	 * l'autre coordonnée suit par une règle de trois, et on pose la pointe du crayon à chaque pas
	 */
	public void tracerLigne ( int x1, int y1, int x2, int y2, int couleurARGB, int epaisseur )
	{
		int nbPas = Math.max( 1, Math.max( Math.abs( x2 - x1 ), Math.abs( y2 - y1 ) ) );

		for ( int i = 0; i <= nbPas; i++ )
			this.tracerPoint( x1 + ( x2 - x1 ) * i / nbPas, y1 + ( y2 - y1 ) * i / nbPas, couleurARGB, epaisseur );
	}

	/*
	 * recopie par-dessus les pixels non transparents d'une autre source de même taille
	 * (sert à empiler les calques pour enregistrer le dessin, et à coller un calque)
	 */
	public void superposer ( Source autre )
	{
		for ( int x = 0; x < this.largeur; x++ )
			for ( int y = 0; y < this.hauteur; y++ )
				if ( ( autre.biSource.getRGB(x, y) & 0xFF000000 ) != 0 )
					this.biSource.setRGB(x, y, autre.biSource.getRGB(x, y));
	}

	/* retourne une copie de la source (utilisée pour pouvoir annuler) */
	public Source copier ()
	{
		return this.extraire( 0, 0, this.largeur, this.hauteur );
	}

	/*
	 * sauvegarde biSource dans un fichier fic au format png
	 * le fichier fic est passé avec son extension
	 */
	public boolean sauvegarder ( String fic )
	{
		try {
			if (ImageIO.write(this.biSource, "png",new File( fic )))
				return true;
		}
		catch (Exception e) {
			System.out.println(e.getMessage());
		}
		return false;
	}

}
