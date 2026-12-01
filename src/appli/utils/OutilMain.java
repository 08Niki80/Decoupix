package appli.utils;

import javax.swing.JScrollPane;

import java.awt.event.MouseEvent;

/**
 * Outil Main, commun aux modes Découpe et Calque : glisser la souris déplace l'image dans la fenêtre.
 * On décale les barres de défilement du JScrollPane de la distance parcourue par la souris.
 * La position de la souris est prise sur l'écran, car celle sur le panel change pendant que l'image bouge.
 * @author équipe 2: Gutu Nichita, Lucas Leprevost, Laurent Descourtis, Yann Agbehonou
 */
public class OutilMain
{
	/* ------------- */
	/*  Attribut(s)  */
	/* ------------- */
	private JScrollPane scroll;

	private int xSourisDebut;
	private int ySourisDebut;
	private int xBarreDebut;
	private int yBarreDebut;


	/* ----------------- */
	/*  Constructeur(s)  */
	/* ----------------- */
	public OutilMain( JScrollPane scroll )
	{
		this.scroll = scroll;
	}


	/* ----------------- */
	/*  Méthodes         */
	/* ----------------- */
	/* Clic : on retient où sont la souris et les deux barres de défilement. */
	public void commencer( MouseEvent e )
	{
		this.xSourisDebut = e.getXOnScreen();
		this.ySourisDebut = e.getYOnScreen();
		this.xBarreDebut  = this.scroll.getHorizontalScrollBar().getValue();
		this.yBarreDebut  = this.scroll.getVerticalScrollBar  ().getValue();
	}

	/*
	 * Glisser : les barres reculent de la distance parcourue par la souris, donc l'image suit la main.
	 * setValue ne sort jamais des bornes de la barre : on ne peut pas déplacer l'image trop loin.
	 */
	public void deplacer( MouseEvent e )
	{
		this.scroll.getHorizontalScrollBar().setValue( this.xBarreDebut - ( e.getXOnScreen() - this.xSourisDebut ) );
		this.scroll.getVerticalScrollBar  ().setValue( this.yBarreDebut - ( e.getYOnScreen() - this.ySourisDebut ) );
	}
}
