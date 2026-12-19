package com.jogo.graficos;

import java.awt.image.BufferedImage;

import com.jogo.main.Game;

public class Sprites {
	
	//CURA
		public static BufferedImage LIFEPACK_EN = Game.spritesheet_Tiles.getSprite(32, 64, 16, 16);
		//ESPDA NO CHÃO
		public static BufferedImage ESPADA_EN = Game.spritesheet_Tiles.getSprite(64, 64, 16, 16);
		//PODER
		public static BufferedImage PODER_EN = Game.spritesheet_Tiles.getSprite(48, 64, 16, 16);
		
		//PAREDE DE TRANSIÇÃO
		public static BufferedImage TRANSITION = Game.spritesheet_Tiles.getSprite(0, 0, 16, 16);
		//NPC
		public static BufferedImage VELHO = Game.spritesheet_Tiles.getSprite(0, 80, 16, 16);
		public static BufferedImage VELHO_DIALOGO = Game.spritesheet_Tiles.getSprite(16, 80, 16, 16);
		public static BufferedImage E = Game.spritesheet_Tiles.getSprite(32, 80, 16, 16);
		
		//FINAL DO JOGO
		public static BufferedImage[] FOGUEIRA = {
				Game.spritesheet_Tiles.getSprite(0, 96, 16, 16),
				Game.spritesheet_Tiles.getSprite(16, 96, 16, 16),
				Game.spritesheet_Tiles.getSprite(32, 96, 16, 16)
		};
		public static BufferedImage BANCO = Game.spritesheet_Tiles.getSprite(48, 96, 16, 16);
		
		//INIMIGO ATORDOADO (estrelinhas girando)
		public static BufferedImage[] ESTRELAS = {
				Game.spritesheet_Tiles.getSprite(0, 112, 16, 16),
				Game.spritesheet_Tiles.getSprite(16, 112, 16, 16),
				Game.spritesheet_Tiles.getSprite(32, 112, 16, 16)
		};
		
		//VIDA
		public static BufferedImage CHAPEU_VIDA = Game.spritesheet_Tiles.getSprite(0, 64, 16, 16);
		public static BufferedImage CHAPEU_VIDA_PRETO = Game.spritesheet_Tiles.getSprite(16, 64, 16, 16);
		
		//ESPADA
		public static BufferedImage ESPADA_DIREITA = Game.spritesheet_Tiles.getSprite(80, 64, 16, 16);
		public static BufferedImage ESPADA_ESQUERDA = Game.spritesheet_Tiles.getSprite(96, 64, 16, 16);
		public static BufferedImage ESPADA_CIMA = Game.spritesheet_Tiles.getSprite(112, 64, 16, 16);
		public static BufferedImage ESPADA_BAIXO = Game.spritesheet_Tiles.getSprite(128, 64, 16, 16);
		//ESPADA EM BRANCO
		public static BufferedImage ESPADA_DIREITA_BNC = Game.spritesheet_Tiles.getSprite(80, 80, 16, 16);
		public static BufferedImage ESPADA_ESQUERDA_BNC = Game.spritesheet_Tiles.getSprite(96, 80, 16, 16);
		public static BufferedImage ESPADA_CIMA_BNC = Game.spritesheet_Tiles.getSprite(112, 80, 16, 16);
		public static BufferedImage ESPADA_BAIXO_BNC = Game.spritesheet_Tiles.getSprite(128, 80, 16, 16);
		//ESPADA ATACANDO
		public static BufferedImage ESPADA_DIREITA_ATQ = Game.spritesheet_Tiles.getSprite(80, 96, 16, 16);
		public static BufferedImage ESPADA_ESQUERDA_ATQ = Game.spritesheet_Tiles.getSprite(96, 96, 16, 16);
		public static BufferedImage ESPADA_CIMA_ATQ = Game.spritesheet_Tiles.getSprite(112, 96, 16, 16);
		public static BufferedImage ESPADA_BAIXO_ATQ = Game.spritesheet_Tiles.getSprite(128, 96, 16, 16);
		//PODER USADO
		public static BufferedImage PODER_DIREITA = Game.spritesheet_Tiles.getSprite(80, 112, 16, 16);
		public static BufferedImage PODER_ESQUERDA = Game.spritesheet_Tiles.getSprite(96, 112, 16, 16);
		public static BufferedImage PODER_CIMA = Game.spritesheet_Tiles.getSprite(112, 112, 16, 16);
		public static BufferedImage PODER_BAIXO = Game.spritesheet_Tiles.getSprite(128, 112, 16, 16);

}
