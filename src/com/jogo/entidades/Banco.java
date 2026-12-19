package com.jogo.entidades;

import java.awt.Graphics;

import com.jogo.graficos.Sprites;
import com.jogo.main.Game;
import com.jogo.world.Camera;

// Banco do final do jogo: só dá para sentar depois de matar o mini-boss
public class Banco extends Entity {

	private boolean perto = false;

	public Banco(int x, int y) {
		super(x, y, 16, 16, Sprites.BANCO);
	}

	public void tick() {
		perto = calculateDistance(getX(), getY(), Game.player.getX(), Game.player.getY()) < 24;
	}

	public boolean liberado() {
		for (Enemy e : Game.enemies) {
			if (e instanceof Mini_boss) return false;
		}
		return true;
	}

	public boolean podeSentar() {
		return perto && liberado();
	}

	public void render(Graphics g) {
		super.render(g);
		if (podeSentar() && Game.gameState.equals("normal")) {
			int flutuar = (int) (Math.sin(System.currentTimeMillis() * 0.005) * 3);
			g.drawImage(Sprites.E, getX() - Camera.x, getY() - Camera.y - 20 + flutuar, 16, 16, null);
		}
	}
}
