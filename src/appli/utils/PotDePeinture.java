package appli.utils;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Pot de peinture : remplit les pixels voisins de même couleur, avec une file comme TP2 RemplirZone
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class PotDePeinture
{
	/*
	 * Retourne le nombre de pixels modifiés (0 si la zone a déjà la couleur ou si le point est hors de l'image).
	 * Les couleurs sont comparées avec la transparence, pour ne pas confondre transparent et noir.
	 */
	public static int remplir( Source source, int x, int y, int coul )
	{
		Queue<Point> file = new LinkedList<Point>();
		Point        pointAct;
		Integer      coulOrig, coulAct;
		int          coulNouv, nbPixels;

		coulOrig = source.getCouleurARGB( x, y );
		coulNouv = ( coul & 0xFFFFFF ) | 0xFF000000;

		if ( coulOrig == null || coulOrig == coulNouv ) return 0;

		nbPixels = 0;
		file.add( new Point( x, y ) );

		while ( !file.isEmpty() )
		{
			pointAct = file.poll();
			coulAct  = source.getCouleurARGB( pointAct.x(), pointAct.y() );

			if ( coulAct != null && coulAct.intValue() == coulOrig.intValue() )
			{
				source.setCouleur( pointAct.x(), pointAct.y(), coulNouv );
				nbPixels++;

				file.add( new Point( pointAct.x() - 1, pointAct.y()     ) );
				file.add( new Point( pointAct.x()    , pointAct.y() - 1 ) );
				file.add( new Point( pointAct.x() + 1, pointAct.y()     ) );
				file.add( new Point( pointAct.x()    , pointAct.y() + 1 ) );
			}
		}

		return nbPixels;
	}
}
