package appli.model;

import java.io.File;

public class Decoupeur
{
	private final Source source;
	private final File fichierSource;
	private int numeroImagette = 1;

	public Decoupeur(String nomFic)
	{
		this.source = new Source(nomFic);
		this.fichierSource = new File(nomFic).getAbsoluteFile();
	}

	public File Imagette(int x1, int x2, int y1, int y2, int largeurDim, int hauteurDim, String nomBase, int nbZero, String dossierSortie)
	{
		Integer couleur = source.getCouleur(x1, y1) & 0x00FFFFFF;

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

		int couleurFond = couleur & 0x00FFFFFF;
		int minX = debutX;
		int maxX = debutX;
		int largeurMax = 0;

		for (int y = debutY; y <= finY; y++)
		{
			int x = debutX;
			while (x <= finX)
			{
				while (x <= finX && source.getCouleur(x, y) == couleurFond)
				{
					x++;
				}

				int debutCourse = x;
				while (x <= finX && source.getCouleur(x, y) != couleurFond)
				{
					x++;
				}

				if (x - debutCourse > largeurMax)
				{
					largeurMax = x - debutCourse;
					minX = debutCourse;
					maxX = x - 1;
				}
			}
		}

		int minY = debutY;
		int maxY = debutY;
		int hauteurMax = 0;
		for (int x = debutX; x <= finX; x++)
		{
			int y = debutY;
			while (y <= finY)
			{
				while (y <= finY && source.getCouleur(x, y) == couleurFond)
				{
					y++;
				}

				int debutCourse = y;
				while (y <= finY && source.getCouleur(x, y) != couleurFond)
				{
					y++;
				}

				if (y - debutCourse > hauteurMax)
				{
					hauteurMax = y - debutCourse;
					minY = debutCourse;
					maxY = y - 1;
				}
			}
		}

		if (largeurMax == 0 || hauteurMax == 0)
		{
			throw new IllegalArgumentException("Aucun changement de couleur trouvé dans la sélection.");
		}

		Source imagette = new Source(maxX - minX + 1, maxY - minY + 1);
		for (int y = minY; y <= maxY; y++)
		{
			for (int x = minX; x <= maxX; x++)
			{
				imagette.setCouleur(x - minX, y - minY, source.getCouleur(x, y));
			}
		}

		return sauvegarderImagette(imagette, nomBase,  nbZero,  dossierSortie);
	}

	private File sauvegarderImagette(Source imagette, String nomBase, int nbZero, String dossierSortie)
	{
		File fichierImagette;
		int numero;
		do
		{
			numero = numeroImagette++;
			String nomFichier = nomBase + String.format("%0" + nbZero + "d", numero) + ".png";
			fichierImagette = new File(dossierSortie, nomFichier);
		}
		while (fichierImagette.exists());

		String nomSansNumero = new File(dossierSortie, "imagette").getPath();
		if (!imagette.sauvegarder(nomSansNumero, numero + ".png"))
		{
			throw new IllegalStateException("Impossible de sauvegarder l’imagette : " + fichierImagette);
		}

		return fichierImagette;
	}
}
