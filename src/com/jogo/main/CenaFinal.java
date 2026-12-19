package com.jogo.main;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;

import com.jogo.entidades.Banco;
import com.jogo.entidades.Entity;
import com.jogo.entidades.Fogueira;
import com.jogo.entidades.Npc;
import com.jogo.entidades.Particulas;
import com.jogo.graficos.Sprites;
import com.jogo.graficos.UI;
import com.jogo.world.Camera;
import com.jogo.world.World;

// Final do jogo: o jogador senta perto da fogueira, o tempo passa e ele vira o velho
public class CenaFinal {

	/* --- Duração de cada parte, em frames (60 = 1 segundo) --- */
	private static final int SENTANDO = 90;
	private static final int TEMPO_PASSANDO = 960;
	private static final int JA_VELHO = 180;
	private static final int ESCURECENDO = 120;

	private static final int DIAS = 9;            // quantos dias e noites passam
	private static final int ALTURA_SENTADO = 6;  // quanto o personagem fica acima do banco

	private final Banco banco;
	private final Fogueira fogueira;
	private final BufferedImage spriteJovem;
	private final int cameraInicialX, cameraInicialY, cameraFinalX, cameraFinalY;
	private int frames = 0;

	/* --- Banco da fase atual, ou null se ela não tiver --- */
	public static Banco bancoDaFase() {
		for (int i = 0; i < Game.entities.size(); i++) {
			if (Game.entities.get(i) instanceof Banco) return (Banco) Game.entities.get(i);
		}
		return null;
	}

	public CenaFinal(Banco banco) {
		this.banco = banco;
		this.spriteJovem = Game.player.getSpriteFrente();

		Fogueira achada = null;
		for (Entity e : Game.entities) {
			if (e instanceof Fogueira) achada = (Fogueira) e;
		}
		this.fogueira = achada;

		// A cena é só do jogador: nada mais se mexe nem aparece por cima
		Game.entities.removeAll(Game.enemies);
		Game.enemies.clear();
		Game.poder.clear();
		Game.entities.removeIf(e -> e instanceof Particulas);

		int centroX = banco.getX() + 8;
		int centroY = banco.getY() + 8;
		if (fogueira != null) centroX = (centroX + fogueira.getX() + 8) / 2;
		cameraInicialX = Camera.x;
		cameraInicialY = Camera.y;
		cameraFinalX = Camera.clamp(centroX - Game.WIDTH / 2, 0, World.WIDTH * 16 - Game.WIDTH);
		cameraFinalY = Camera.clamp(centroY - Game.HEIGHT / 2, 0, World.HEIGHT * 16 - Game.HEIGHT);
	}

	public void tick() {
		frames++;
		if (fogueira != null) fogueira.tick();

		double p = suavizar(frames / (double) SENTANDO);
		Camera.x = (int) Math.round(cameraInicialX + (cameraFinalX - cameraInicialX) * p);
		Camera.y = (int) Math.round(cameraInicialY + (cameraFinalY - cameraInicialY) * p);
	}

	public boolean terminou() {
		return frames >= SENTANDO + TEMPO_PASSANDO + JA_VELHO + ESCURECENDO;
	}

	/* --- Volta ao menu com tudo zerado, pronto para um jogo novo --- */
	public static void voltarAoMenu() {
		Npc.tutorialConcluido = false;
		UI.aprendeuAtaque = false;
		UI.aprendeuPoder = false;
		UI.aprendeuDash = false;
		UI.aprendeuParry = false;
		Game.canParry = false;
		Game.CUR_LEVEL = 1;
		World.restartGame("level1.png", true);
		Menu.pausa = false;
		Game.gameState = "menu";
	}

	public void render(Graphics g) {
		Graphics2D g2 = (Graphics2D) g;
		double tempo = limitar((frames - SENTANDO) / (double) TEMPO_PASSANDO);

		/* --- Personagem envelhecendo --- */
		double idade = suavizar((tempo - 0.3) / 0.5);
		int x = banco.getX() - Camera.x;
		int y = banco.getY() - Camera.y - ALTURA_SENTADO;
		desenhar(g2, spriteJovem, x, y, idade < 0.5 ? 1 : 2 * (1 - idade));
		desenhar(g2, Sprites.VELHO, x, y, idade);

		/* --- Dias e noites, cada vez mais rápidos no meio da cena --- */
		double noite = (1 - Math.cos(2 * Math.PI * DIAS * suavizar(tempo))) / 2;
		if (noite > 0.01) {
			int luzX = (fogueira != null ? fogueira.getX() : banco.getX()) + 8 - Camera.x;
			int luzY = (fogueira != null ? fogueira.getY() : banco.getY()) + 8 - Camera.y;
			float raio = 85 + (float) Math.sin(frames * 0.2) * 3; // a luz do fogo treme
			g2.setPaint(new RadialGradientPaint(luzX, luzY, raio, new float[] {0f, 1f}, new Color[] {
					new Color(255, 140, 40, (int) (50 * noite)),
					new Color(6, 8, 36, (int) (205 * noite))
			}));
			g2.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
		}

		/* --- Escurece e mostra o fim --- */
		double escuro = limitar((frames - SENTANDO - TEMPO_PASSANDO - JA_VELHO) / (double) ESCURECENDO);
		g2.setColor(new Color(0, 0, 0, (int) (255 * escuro)));
		g2.fillRect(0, 0, Game.WIDTH, Game.HEIGHT);
		if (terminou()) {
			g2.setColor(Color.white);
			escreverNoCentro(g2, "Fim", UI.FONTE_TEXTO.deriveFont(Font.BOLD, 24f), 88);
			escreverNoCentro(g2, "ENTER: voltar ao menu", UI.FONTE_TEXTO, 118);
		}
	}

	private static void escreverNoCentro(Graphics2D g, String texto, Font fonte, int y) {
		g.setFont(fonte);
		g.drawString(texto, (Game.WIDTH - g.getFontMetrics().stringWidth(texto)) / 2, y);
	}

	private static void desenhar(Graphics2D g, BufferedImage sprite, int x, int y, double opacidade) {
		if (opacidade <= 0) return;
		java.awt.Composite original = g.getComposite();
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.min(1, opacidade)));
		g.drawImage(sprite, x, y, null);
		g.setComposite(original);
	}

	private static double limitar(double v) {
		return Math.max(0, Math.min(1, v));
	}

	// 0 a 1, começando e terminando devagar
	private static double suavizar(double v) {
		v = limitar(v);
		return v * v * (3 - 2 * v);
	}
}
