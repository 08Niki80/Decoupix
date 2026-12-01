package appli.decoupage.model;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import appli.utils.PotDePeinture;
import appli.utils.Source;

public class Decoupeur
{
	private Source source;
	private File fichierSource;
	private int numeroImagette = 1;
	private Source derniereImagette;

	/** Images avant chaque coup de pot de peinture, pour pouvoir annuler. */
	private List<Source> historique = new ArrayList<Source>();

	public Decoupeur(String nomFic)
	{
		this.source = new Source(nomFic);
		this.fichierSource = new File(nomFic).getAbsoluteFile();
	}

	public BufferedImage getImage()
	{
		return this.source.getImage();
	}

	/* couleur RGB du pixel (x, y), null si hors de l'image (utilisée par la pipette) */
	public Integer getCouleur(int x, int y)
	{
		return this.source.getCouleur(x, y);
	}

	/* Pot de peinture : retourne vrai si au moins un pixel a été modifié */
	public boolean remplir(int x, int y, int couleur)
	{
		Source avant = this.source.copier();

		if (PotDePeinture.remplir(this.source, x, y, couleur) == 0)
			return false;

		this.historique.add(avant);
		return true;
	}

	/* Annule le dernier remplissage : retourne faux s'il n'y a rien à annuler */
	public boolean annuler()
	{
		if (this.historique.isEmpty())
			return false;

		this.source = this.historique.remove(this.historique.size() - 1);
		return true;
	}

	/**
	 * Découpe la plus petite zone de la sélection contenant tous les pixels qui ne sont pas de la couleur de fond
	 * (boîte englobante), puis la redimensionne seulement si sa taille n'est pas celle demandée.
	 * @param couleurFond couleur RGB choisie à la pipette
	 * @param largeurDim  largeur voulue (0 : pas de redimensionnement)
	 * @param hauteurDim  hauteur voulue (0 : pas de redimensionnement)
	 */
	public File Imagette(int x1, int x2, int y1, int y2, int couleurFond, int largeurDim, int hauteurDim, String nomBase, int nbZero, String dossierSortie)
	{
		int largeur = source.getLargeur();
		int hauteur = source.getHauteur();
		if (largeur <= 0 || hauteur <= 0)
		{
			throw new IllegalStateException("L’image source n’a pas pu être chargée.");
		}

		int debutX = Math.max(0, Math.min(x1, x2));
		int finX = Math.min(largeur - 1, Math.max(x1, x2));
		int debutY = Math.max(0, Math.min(y1, y2));
		int finY = Math.min(hauteur - 1, Math.max(y1, y2));
		if (debutX > finX || debutY > finY)
		{
			throw new IllegalArgumentException("La sélection est en dehors de l’image.");
		}

		couleurFond = couleurFond & 0x00FFFFFF;

		int minX = Integer.MAX_VALUE;
		int minY = Integer.MAX_VALUE;
		int maxX = -1;
		int maxY = -1;

		for (int y = debutY; y <= finY; y++)
		{
			for (int x = debutX; x <= finX; x++)
			{
				if (source.getCouleur(x, y) != couleurFond)
				{
					minX = Math.min(minX, x);
					maxX = Math.max(maxX, x);
					minY = Math.min(minY, y);
					maxY = Math.max(maxY, y);
				}
			}
		}

		if (maxX < 0)
		{
			throw new IllegalArgumentException("La sélection ne contient que la couleur de fond.");
		}

		Source imagette = source.extraire(minX, minY, maxX - minX + 1, maxY - minY + 1);

		if (largeurDim > 0 && hauteurDim > 0
		 && (imagette.getLargeur() != largeurDim || imagette.getHauteur() != hauteurDim))
		{
			imagette = imagette.redimensionner(largeurDim, hauteurDim);
		}

		this.derniereImagette = imagette;
		return sauvegarderImagette(imagette, nomBase,  nbZero,  dossierSortie);
	}

	private File sauvegarderImagette(Source imagette, String nomBase, int nbZero, String dossierSortie)
	{
		File fichierImagette;
		int numero;

		numero = numeroImagette++;
		String nomFichier = nomBase + String.format("%0" + nbZero + "d", numero) + ".png";
		fichierImagette = new File(dossierSortie, nomFichier);

		if (!imagette.sauvegarder(fichierImagette.getPath()))
		{
			throw new IllegalStateException("Impossible d’écrire " + fichierImagette.getPath());
		}

		return fichierImagette;
	}

	/* dernière imagette découpée (null si aucune), pour l'aperçu */
	public BufferedImage getDerniereImagette()
	{
		if (this.derniereImagette == null)
			return null;

		return this.derniereImagette.getImage();
	}
}
