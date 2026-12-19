package com.jogo.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jogo.main.Game;

public class Tile {

	/* --- Recursos Visuais Estáticos (Atlas de Tiles) --- */
	
	// Imagem do Menu Principal
	public static BufferedImage Menu = Game.entrada.getSprite(0, 0, 300, 180);
	
	// Variantes de Chão (Grama)
	public static BufferedImage TILE_GRAMA_1 = Game.spritesheet_Tiles.getSprite(0, 0, 16, 16);
	public static BufferedImage TILE_GRAMA_2 = Game.spritesheet_Tiles.getSprite(0, 16, 16, 16);
	public static BufferedImage TILE_GRAMA_3 = Game.spritesheet_Tiles.getSprite(0, 32, 16, 16);
	
	// Variantes de Chão (Pedra)
	public static BufferedImage TILE_CHÃO_PEDRA_1 = Game.spritesheet_Tiles.getSprite(16, 0, 16, 16);
	public static BufferedImage TILE_CHÃO_PEDRA_2 = Game.spritesheet_Tiles.getSprite(16, 16, 16, 16);
	public static BufferedImage TILE_CHÃO_PEDRA_3 = Game.spritesheet_Tiles.getSprite(16, 32, 16, 16);
	
	// Paredes de Pedra (Bordas Retas)
	public static BufferedImage TILE_PAREDE_PEDRA_CIMA  = Game.spritesheet_Tiles.getSprite(48, 0, 16, 16);
	public static BufferedImage TILE_PAREDE_PEDRA_ESQ   = Game.spritesheet_Tiles.getSprite(32, 16, 16, 16);
	public static BufferedImage TILE_PAREDE_PEDRA_BAIXO = Game.spritesheet_Tiles.getSprite(48, 32, 16, 16);
	public static BufferedImage TILE_PAREDE_PEDRA_DIR   = Game.spritesheet_Tiles.getSprite(64, 16, 16, 16);
	
	// Cantos de Parede (Externos)
	public static BufferedImage TILE_PAREDE_PEDRA_CANTO_ESQ_CIMA  = Game.spritesheet_Tiles.getSprite(32, 0, 16, 16);
	public static BufferedImage TILE_PAREDE_PEDRA_CANTO_DIR_CIMA  = Game.spritesheet_Tiles.getSprite(64, 0, 16, 16);
	public static BufferedImage TILE_PAREDE_PEDRA_CANTO_DIR_BAIXO = Game.spritesheet_Tiles.getSprite(64, 32, 16, 16);
	public static BufferedImage TILE_PAREDE_PEDRA_CANTO_ESQ_BAIXO = Game.spritesheet_Tiles.getSprite(32, 32, 16, 16);
	
	// Cantos de Parede (Diagonais/Internos)
	public static BufferedImage TILE_PAREDE_PEDRA_DIAGONAL_ESQ_BAIXO = Game.spritesheet_Tiles.getSprite(80, 16, 16, 16);
	public static BufferedImage TILE_PAREDE_PEDRA_DIAGONAL_DIR_BAIXO = Game.spritesheet_Tiles.getSprite(96, 16, 16, 16);
	public static BufferedImage TILE_PAREDE_PEDRA_DIAGONAL_ESQ_CIMA  = Game.spritesheet_Tiles.getSprite(80, 0, 16, 16);
	public static BufferedImage TILE_PAREDE_PEDRA_DIAGONAL_DIR_CIMA  = Game.spritesheet_Tiles.getSprite(96, 0, 16, 16);
	
	/* --- Atributos da Instância --- */
	private BufferedImage sprite;
	private int x, y;

	/* --- Construtor do Tile --- */
	public Tile(int x, int y, BufferedImage sprite) {
		this.x = x;
		this.y = y;
		this.sprite = sprite;
	}

	/* --- Sistema de Renderização --- */
	public void render(Graphics g) {
		// Desenha o tile considerando o deslocamento da câmera
		g.drawImage(sprite, x - Camera.x, y - Camera.y, null);
	}
}