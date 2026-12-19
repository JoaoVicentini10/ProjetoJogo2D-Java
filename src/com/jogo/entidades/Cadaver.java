package com.jogo.entidades;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jogo.world.Camera;

// Morte de um inimigo: pisca em branco, "achata" até o chão e deixa o corpo
public class Cadaver extends Entity {

	private static final int DURACAO = 24;
	private final BufferedImage vivo, branco, corpo;
	private int frames = 0;

	public Cadaver(int x, int y, int tamanho, BufferedImage vivo, BufferedImage branco, BufferedImage corpo) {
		super(x, y, tamanho, tamanho, corpo);
		this.vivo = vivo;
		this.branco = branco;
		this.corpo = corpo;
	}

	public void tick() {
		if (frames < DURACAO) frames++;
	}

	public void render(Graphics g) {
		int rx = getX() - Camera.x;
		int ry = getY() - Camera.y;
		if (frames >= DURACAO) {
			g.drawImage(corpo, rx, ry, null);
			return;
		}
		double p = frames / (double) DURACAO;
		int largura = (int) (getWidth() * (1 + 0.3 * p));
		int altura = Math.max(2, (int) (getHeight() * (1 - 0.7 * p)));
		BufferedImage sprite = (frames / 4) % 2 == 0 ? branco : vivo;
		g.drawImage(sprite, rx - (largura - getWidth()) / 2, ry + getHeight() - altura, largura, altura, null);
	}
}
