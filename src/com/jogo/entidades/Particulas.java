package com.jogo.entidades;

import java.awt.Color;
import java.awt.Graphics;

import com.jogo.main.Game;
import com.jogo.world.Camera;

public class Particulas extends Entity{
	/* --- Cores --- */
	public static final Color SANGUE_INIMIGO = new Color(80, 0, 105);
	public static final Color SANGUE_JOGADOR = new Color(190, 20, 30);
	public static final Color FAISCA = new Color(255, 225, 90);
	public static final Color FUMACA = new Color(215, 215, 215);
	public static final Color FOGO = new Color(255, 120, 20);
	
	private final Color cor;
	public int lifetime = 10;
	public int curlife = 0;
	
	public int spd;
	public double dx = 0;
	public double dy = 0;

	public Particulas(int x, int y, Color cor) {
		super(x, y, 1, 1, null);
		this.cor = cor;
		lifetime = 10 + Game.rand.nextInt(10);
		
		dx = Game.rand.nextGaussian();
		dy = Game.rand.nextGaussian();
	}
	
	public void tick() {
		x += dx;
		y += dy;
		curlife++;
		if(lifetime == curlife) {
			Game.entities.remove(this);
		}
	}
	
	public void render(Graphics g) {
		g.setColor(cor);
		g.fillRect(getX() - Camera.x,getY() - Camera.y, (int) width,(int) height);
	}

}
