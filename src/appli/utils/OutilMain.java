package appli.utils;

import javax.swing.JScrollPane;

import java.awt.event.MouseEvent;

/**
 * Outil Main : glisser la souris fait défiler l'image dans son JScrollPane
 * @author Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class OutilMain
{
	private JScrollPane scroll;

	private int xSourisDebut;
	private int ySourisDebut;
	private int xBarreDebut;
	private int yBarreDebut;


	public OutilMain( JScrollPane scroll )
	{
		this.scroll = scroll;
	}

	/* Position sur l'écran : celle sur le panel change pendant que l'image défile. */
	public void commencer( MouseEvent e )
	{
		this.xSourisDebut = e.getXOnScreen();
		this.ySourisDebut = e.getYOnScreen();
		this.xBarreDebut  = this.scroll.getHorizontalScrollBar().getValue();
		this.yBarreDebut  = this.scroll.getVerticalScrollBar  ().getValue();
	}

	/* Les barres reculent de la distance parcourue par la souris (setValue reste dans leurs bornes). */
	public void deplacer( MouseEvent e )
	{
		this.scroll.getHorizontalScrollBar().setValue( this.xBarreDebut - ( e.getXOnScreen() - this.xSourisDebut ) );
		this.scroll.getVerticalScrollBar  ().setValue( this.yBarreDebut - ( e.getYOnScreen() - this.ySourisDebut ) );
	}
}
