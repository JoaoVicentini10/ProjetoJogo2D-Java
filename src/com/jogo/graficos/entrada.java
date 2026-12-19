package com.jogo.graficos;

import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public class entrada {
	private BufferedImage entrada;
	
		public entrada(String path) {
			try {
				entrada = ImageIO.read(getClass().getResource(path));
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		public BufferedImage getSprite(int x, int y, int width, int height){
			return entrada.getSubimage(x, y, width, height);
		}

}
