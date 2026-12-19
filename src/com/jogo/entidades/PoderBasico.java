package com.jogo.entidades;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jogo.graficos.Sprites;
import com.jogo.main.Game;
import com.jogo.world.Camera;

public class PoderBasico extends Entity {
	
	/* --- Variáveis de Direção e Tempo de Vida --- */
	private double dx;
	private double dy;
	private int life = 10, curlife = 0; // Duração do ataque em frames

	/* --- Construtor do Ataque --- */
	public PoderBasico(int x, int y, int width, int height, BufferedImage sprite, double dx, double dy) {
		super(x, y, width, height, sprite);
		this.dx = dx;
		this.dy = dy;
	}
	
	/* --- Sistema de Lógica (Posicionamento Relativo) --- */
	public void tick() {
		// Mantém o ataque "colado" no jogador dependendo da direção que ele olha
		if(Game.player.dir == Game.player.right_dir) {
			this.setX(Game.player.getX() + 12);
			this.setY(Game.player.getY());
		} else if(Game.player.dir == Game.player.left_dir){
			this.setX(Game.player.getX() - 12);
			this.setY(Game.player.getY());
		} else if(Game.player.dir == Game.player.up_dir) {
			this.setX(Game.player.getX());
			this.setY(Game.player.getY() - 8);
		} else if(Game.player.dir == Game.player.down_dir) {
			this.setX(Game.player.getX());
			this.setY(Game.player.getY() + 16);
		}

		// Sistema de autodestruição: remove o ataque após 10 frames
		curlife++;
		if(curlife == life) {
			Game.atq.remove(this);
			return;
		}
	}
	
	/* --- Sistema de Renderização (Sprites de Ataque) --- */
	public void render(Graphics g) {
		// Escolhe o sprite correto da espada baseado no eixo de ataque (dx e dy)
		if(dx > 0) {
			g.drawImage(Sprites.ESPADA_DIREITA_ATQ, this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight(), null);
		} else if(dx < 0 ) {
			g.drawImage(Sprites.ESPADA_ESQUERDA_ATQ, this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight(), null);
		} else if(dy < 0) { // Ajustado para seguir o padrão lógico (cima é negativo em Y)
			g.drawImage(Sprites.ESPADA_CIMA_ATQ, this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight(), null);
		} else if(dy > 0) { // Baixo é positivo em Y
			g.drawImage(Sprites.ESPADA_BAIXO_ATQ, this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight(), null);
		}
	}

}