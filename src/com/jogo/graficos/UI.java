package com.jogo.graficos;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import com.jogo.entidades.Banco;
import com.jogo.entidades.Mini_boss;
import com.jogo.entidades.Player;
import com.jogo.main.CenaFinal;
import com.jogo.main.Game;

public class UI {
	
	/* --- Aviso de "Jogo salvo" --- */
	private static final int DURACAO_SALVO = 150; // frames (2,5 s)
	private static final int FADE_SALVO = 30;     // últimos frames somem aos poucos
	private static int framesSalvo = 0;
	
	/* --- Dicas de botões: somem quando o jogador usa o comando --- */
	public static boolean aprendeuAtaque = false; // completou um combo
	public static boolean aprendeuPoder = false;  // lançou um poder
	public static boolean aprendeuDash = false;   // deu um dash
	public static boolean aprendeuParry = false;  // aparou um golpe
	
	/* --- Fontes dos textos dentro do jogo --- */
	public static final Font FONTE_TEXTO = new Font(Font.DIALOG, Font.PLAIN, 12);
	public static final Font FONTE_ENTER = new Font("arial", Font.BOLD, 9);
	

	/* --- Sistema de Renderização da Interface --- */
	public void render(Graphics g) {
		// Configurações de tamanho para ícones
		int width = 12;
		int height = 12;
		
		/* --- Barra de Vida --- */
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
		for (int i = 0; i < Game.player.poder; i++) {
			int x = 10 + i * 12;
			int y = 24;
			g.drawImage(Sprites.PODER_EN, x, y, width, height, null); 
		}
		
		renderFolego(g);
		renderVidaDoBoss(g);
		renderDicas(g);
		renderJogoSalvo(g);
	}
	
	// Barra de corrida (só aparece quando não está cheia)
	private void renderFolego(Graphics g) {
		Player p = Game.player;
		if (p.folego < Player.FOLEGO_MAX) {
			g.setColor(Color.black);
			g.fillRect(10, 40, 52, 5);
			g.setColor(p.exausto ? new Color(170, 60, 50) : new Color(230, 200, 90));
			g.fillRect(11, 41, (int) (50 * p.folego / Player.FOLEGO_MAX), 3);
		}
	}
	
	private void renderVidaDoBoss(Graphics g) {
		for (int i = 0; i < Game.enemies.size(); i++) {
			if (!(Game.enemies.get(i) instanceof Mini_boss)) continue;
			Mini_boss boss = (Mini_boss) Game.enemies.get(i);
			if (!boss.emCombate()) return;
			int x = 82, y = 10, largura = 160;
			g.setColor(Color.black);
			g.fillRect(x - 1, y - 1, largura + 2, 8);
			g.setColor(new Color(70, 15, 20));
			g.fillRect(x, y, largura, 6);
			g.setColor(boss.furia ? new Color(255, 120, 20) : new Color(190, 20, 40));
			g.fillRect(x, y, largura * Math.max(0, boss.life) / Mini_boss.VIDA_MAX, 6);
			g.setColor(Color.black); // marca onde começa a segunda fase
			g.fillRect(x + largura / 2, y, 1, 6);
			return;
		}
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
	
	// Dicas de botões do momento, centralizadas na parte de baixo da tela
	private void renderDicas(Graphics g) {
		if (!"normal".equals(Game.gameState)) return;
		if (Game.npc != null && Game.npc.showMessage) return;
		
		List<String> linhas = new ArrayList<>();
		if (Game.npc != null && Game.npc.esperandoKatana()) {
			linhas.add("Setas: andar");
			linhas.add("Shift: correr");
		} else if (Game.player.arma) {
			if (!aprendeuAtaque) {
				linhas.add("Z: atacar");
			}
			if (!aprendeuPoder && Game.player.poder > 0) linhas.add("X: usar poder");
			if (aprendeuAtaque && !aprendeuDash) linhas.add("Espaço: dash");
			if (Game.canParry && !aprendeuParry) linhas.add("C: parry");
		}
		Banco banco = CenaFinal.bancoDaFase();
		if (banco != null && banco.liberado()) linhas.add(banco.podeSentar() ? "E: sentar" : "Descanse perto da fogueira");
		if (linhas.isEmpty()) return;
		
		g.setFont(FONTE_TEXTO);
		FontMetrics fm = g.getFontMetrics();
		int largura = 0;
		for (String linha : linhas) largura = Math.max(largura, fm.stringWidth(linha));
		
		int alturaLinha = 14;
		int caixaW = largura + 12;
		int caixaH = linhas.size() * alturaLinha + 6;
		int caixaX = (Game.WIDTH - caixaW) / 2;
		int caixaY = Game.HEIGHT - caixaH - 6;
		g.setColor(new Color(0, 0, 0, 150));
		g.fillRect(caixaX, caixaY, caixaW, caixaH);
		
		g.setColor(Color.white);
		for (int i = 0; i < linhas.size(); i++) {
			int x = (Game.WIDTH - fm.stringWidth(linhas.get(i))) / 2;
			g.drawString(linhas.get(i), x, caixaY + 13 + i * alturaLinha);
		}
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