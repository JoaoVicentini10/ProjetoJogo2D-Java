package com.jogo.entidades;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import com.jogo.graficos.Sprites;
import com.jogo.main.Game;
import com.jogo.world.Camera;
import com.jogo.world.World;

public class PoderUsado extends Entity {
	
	/* --- Atributos de Física e Combate --- */
	private double dx;      // Direção horizontal
	private double dy;      // Direção vertical
	private double spd = 2.8; // Velocidade do projétil
	public int damage = 3;    // Dano causado ao inimigo (uma vez por projétil)
	private final List<Enemy> atingidos = new ArrayList<>();

	/* --- Variáveis de Tempo de Vida --- */
	private int life = 100, curlife = 0; // Ajustei o life para o projétil viajar um pouco

	/* --- Construtor do Projétil --- */
	public PoderUsado(int x, int y, int width, int height, BufferedImage sprite, double dx, double dy) {
		super(x, y, width, height, sprite);
		this.dx = dx;
		this.dy = dy;
	}
	
	/* --- Getters de direção --- */
	public double getDx() { return dx; }
	public double getDy() { return dy; }
	public double getSpd() { return spd; }
	
	/* --- Sistema de Lógica (Movimentação Autônoma) --- */
	public void tick() {
		// O projétil se move sozinho somando a direção multiplicada pela velocidade
		x += dx * spd;
		y += dy * spd;

		// Sistema de autodestruição após um tempo (evita que o projétil viaje infinitamente)
		curlife++;
		if(curlife >= life) {
			Game.poder.remove(this);
			return;
		}
		
		// Lógica de colisão com a parede
		if(!World.isFree((int)(x + (dx *spd)), (int)(y + (dy *spd)), 0)) {
			Game.poder.remove(this);
			return;
		}
		
		for(int i = 0; i < Game.enemies.size(); i++) {
			Enemy en = Game.enemies.get(i);
			if(!atingidos.contains(en) && Entity.isColidding(this, en)) {
				atingidos.add(en);
				en.receberPoder(this);
			}
		}
	}
	
	/* --- Sistema de Renderização (Sprites de Projétil) --- */
	public void render(Graphics g) {
		// Desenha o sprite correspondente à direção do disparo
		if(dx > 0) {
			g.drawImage(Sprites.PODER_DIREITA, this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight(), null);
		} else if(dx < 0 ) {
			g.drawImage(Sprites.PODER_ESQUERDA, this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight(), null);
		} else if(dy > 0) {
			g.drawImage(Sprites.PODER_BAIXO, this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight(), null);
		} else if(dy < 0) {
			g.drawImage(Sprites.PODER_CIMA, this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight(), null);
		}
	}
}