package com.jogo.graficos;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import com.jogo.main.Game;

public class UI {
	
	/* --- Variáveis de Status do Jogador --- */
	public static int poderUsado;
	public static int poder;
	
	/* --- Aviso de "Jogo salvo" --- */
	private static final int DURACAO_SALVO = 150; // frames (2,5 s)
	private static final int FADE_SALVO = 30;     // últimos frames somem aos poucos
	private static int framesSalvo = 0;
	
	/* --- Fontes dos textos dentro do jogo --- */
	public static final Font FONTE_TEXTO = new Font(Font.DIALOG, Font.PLAIN, 12);
	public static final Font FONTE_ENTER = new Font("arial", Font.BOLD, 9);
	

	/* --- Construtor e Inicialização --- */
	public UI() {
		UI.poder = 0;
	}

	/* --- Métodos de Acesso (Getters e Setters) --- */
	public int getPoder() {
		return poder;
	}
	

	public void setPoder(int poder) {
		UI.poder = poder;
	}
	
	
	/* --- Sistema de Renderização da Interface --- */
	public void render(Graphics g) {
		// Configurações de tamanho para ícones
		int width = 12;
		int height = 12;
		
		/* --- Barra de Vida --- */
		// Fundo da barra
		/*
		g.setColor(Color.red);
		g.fillRect(8, 8, 70, 8);
		
		// Barra frontal
		g.setColor(Color.green);
		// O cálculo abaixo faz a barra diminuir proporcionalmente à vida do player
		g.fillRect(8, 8, (int)((Game.player.vida / Game.player.vidamax) * 70), 8);
		
		// Texto da vida
		g.setColor(Color.white);
		g.setFont(new Font("arial", Font.PLAIN, 8));
		g.drawString((int) Game.player.vida + "/" + (int) Game.player.vidamax, 30, 15);*/
		
		for(int i = Game.player.vidamax; i > 0; i--) {
			int x = (-2) + i * 12;
			int y = 8;
			g.drawImage(Sprites.CHAPEU_VIDA_PRETO, x, y, width, height, null);
		}
		
		for(int i = Game.player.vida; i > 0; i--) {
			int x = (-2) + i * 12;
			int y = 8;
			g.drawImage(Sprites.CHAPEU_VIDA, x, y, width, height, null);
		}
		
		/* --- Exibição de Ícones de Poder --- */
		// Desenha um ícone para cada "carga" de poder que o jogador possui
		for (int i = 0; i < poder - poderUsado; i++) {
			int x = 10 + i * 12;
			int y = 24;
			g.drawImage(Sprites.PODER_EN, x, y, width, height, null); 
		}
		
		renderJogoSalvo(g);
	}
	
	public static void mostrarJogoSalvo() {
		framesSalvo = DURACAO_SALVO;
	}
	
	// Chapéu balançando + texto no canto inferior esquerdo, alinhado com as vidas
	private void renderJogoSalvo(Graphics g) {
		if (framesSalvo <= 0) return;
		framesSalvo--;
		
		Graphics2D g2 = (Graphics2D) g;
		Composite original = g2.getComposite();
		float alpha = framesSalvo < FADE_SALVO ? framesSalvo / (float) FADE_SALVO : 1f;
		g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		
		int x = 10;
		int y = Game.HEIGHT - 20;
		int balanco = (int) Math.round(Math.sin(framesSalvo * 0.15) * 2);
		g2.drawImage(Sprites.CHAPEU_VIDA, x, y + balanco, 12, 12, null);
		
		g2.setFont(FONTE_TEXTO);
		g2.setColor(Color.white);
		g2.drawString("Jogo salvo", x + 16, y + 10);
		
		g2.setComposite(original);
	}
	
	/* --- Metodo para escrita de strings --- */
	public static void drawStringWrapped(Graphics g, String text, int x, int y, int maxWidth) {
	    FontMetrics fm = g.getFontMetrics();
	    String[] words = text.split(" "); // Divide a frase em palavras
	    String currentLine = "";

	    for (String word : words) {
	        // Testa se a linha atual + a nova palavra cabe no espaço
	        if (fm.stringWidth(currentLine + word) < maxWidth) {
	            currentLine += word + " ";
	        } else {
	            // Se não couber, desenha a linha atual e pula para a próxima
	            g.drawString(currentLine, x, y);
	            y += fm.getHeight(); // Pula a altura da fonte
	            currentLine = word + " ";
	        }
	    }
	    // Desenha a última linha que sobrou
	    g.drawString(currentLine, x, y);
	}
}