package com.jogo.entidades;

import java.awt.Graphics;

import com.jogo.graficos.Sprites;
import com.jogo.world.Camera;

public class Fogueira extends Entity {

	private static final int FRAMES_POR_QUADRO = 8;
	private int frames = 0;

	public Fogueira(int x, int y) {
		super(x, y, 16, 16, null);
	}

	public void tick() {
		frames++;
	}

	public void render(Graphics g) {
		int quadro = (frames / FRAMES_POR_QUADRO) % Sprites.FOGUEIRA.length;
		g.drawImage(Sprites.FOGUEIRA[quadro], getX() - Camera.x, getY() - Camera.y, null);
	}
}
