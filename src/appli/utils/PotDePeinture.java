package appli.decoupage.model;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Pot de peinture : remplit la zone de pixels voisins de même couleur que le pixel cliqué.
 * Remplissage avec une file (comme TP2 RemplirZone.peindreFile) plutôt qu'en récursif,
 * qui ferait déborder la pile sur une grande zone.
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PotDePeinture
{
	private PotDePeinture() {}

	/**
	 * Remplit la zone contenant le pixel (x, y) avec la couleur donnée.
	 * On compare les couleurs avec l'alpha : une zone transparente n'est pas confondue avec du noir.
	 * Si la zone a déjà la bonne couleur, on s'arrête tout de suite (sinon la boucle ne finirait jamais).
	 * getCouleurARGB renvoie null hors de l'image : cela vérifie aussi les bornes.
	 * @param source  image à modifier
	 * @param x       abscisse du pixel cliqué
	 * @param y       ordonnée du pixel cliqué
	 * @param coul    couleur de remplissage RGB (rendue opaque)
	 * @return le nombre de pixels modifiés (0 si la zone a déjà cette couleur ou si le point est hors de l'image)
	 */
	public static int remplir( Source source, int x, int y, int coul )
	{
		Queue<Point> file = new LinkedList<Point>();
		Point        pointAct;
		Integer      coulOrig, coulAct;
		int          coulNouv, xAct, yAct, nbPixels;

		coulOrig = source.getCouleurARGB( x, y );
		coulNouv = ( coul & 0xFFFFFF ) | 0xFF000000;

		if ( coulOrig == null || coulOrig == coulNouv ) return 0;

		nbPixels = 0;
		file.add( new Point( x, y ) );

		while ( !file.isEmpty() )
		{
			pointAct = file.poll();

			xAct = pointAct.x();
			yAct = pointAct.y();

			coulAct = source.getCouleurARGB( xAct, yAct );

			if ( coulAct != null && coulAct.intValue() == coulOrig.intValue() )
			{
				source.setCouleur( xAct, yAct, coulNouv );
				nbPixels++;

				file.add( new Point( xAct - 1, yAct     ) );
				file.add( new Point( xAct    , yAct - 1 ) );
				file.add( new Point( xAct + 1, yAct     ) );
				file.add( new Point( xAct    , yAct + 1 ) );
			}
		}

		return nbPixels;
	}
}
