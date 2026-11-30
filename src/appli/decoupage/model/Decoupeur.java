package appli.model;

import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class Decoupeur
{
	private Source source = null;
	
	public Decoupeur( String nomFic )
	{	
		this.source = new Source(nomFic);
	}


	
	
}