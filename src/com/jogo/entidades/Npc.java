package com.jogo.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.jogo.graficos.Sprites;
import com.jogo.graficos.UI;
import com.jogo.main.Game;
import com.jogo.world.Camera;
import com.jogo.world.World;

public class Npc extends Entity {

	/* =====================================================================
	 *  FALAS DO NPC: edite os textos aqui.
	 *  Cada item do array é uma "caixa" de diálogo (avança com ENTER).
	 *  Use {inimigos} para mostrar quantos inimigos ainda restam.
	 * ===================================================================== */

	// Level 1: assim que o jogador nasce (ao fechar, os comandos aparecem na tela)
	public static String[] FALAS_INICIO = {
		"Hmmmm, pegue a espada"
	};

	// Level 1: quando o jogador pega a katana (ao fechar, os botões de ataque aparecem na tela)
	public static String[] FALAS_KATANA = {
		"Agora mate todos"
	};

	// Quando o jogador encosta na saída e ainda há inimigos vivos
	public static String[] FALAS_SAIDA_BLOQUEADA = {
		"Ainda restam {inimigos} inimigos."
	};

	// Quando o jogador fala com o velho na saída depois de limpar a fase
	public static String[] FALAS_SAIDA_LIBERADA = {
		"Pode seguir em frente."
	};

	// Level 2: velho que ensina o parry (falas antigas, sem mudança)
	public static String[] FALAS_VELHO_PARRY = {
		"Hmmm, não recebo muitos visitantes por aqui, é um prazer te receber.",
		"As coisas andam perigosas desde que os monstros surgiram.",
		"Aprenda a se defender com essa espada."
	};

	/* --- Etapas do tutorial do level 1 --- */
	private enum Etapa { INICIO, ESPERANDO_KATANA, KATANA, NA_SAIDA }

	// Depois de ver o tutorial uma vez, ele não se repete ao morrer
	public static boolean tutorialConcluido = false;

	private final boolean tutorial;
	private Etapa etapa;
	private int saidaX, saidaY;

	/* --- Estado do diálogo --- */
	public boolean message = false;      // jogador perto o bastante para conversar
	public boolean showMessage = false;  // caixa de diálogo aberta
	public String[] frases = new String[0];
	public int curFrase = 0;
	public int charIndex = 0;
	private int framesText = 0;
	private int maxFramesText = 2;
	private boolean liberaParry = false;

	/* --- Velho comum (level 2): conversa ao apertar E/ENTER e libera o parry --- */
	public Npc(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, sprite);
		this.tutorial = false;
	}

	/* --- Velho do tutorial (level 1) --- */
	private Npc(int x, int y, int saidaX, int saidaY) {
		super(x, y, 16, 16, Sprites.VELHO);
		this.tutorial = true;
		this.saidaX = saidaX;
		this.saidaY = saidaY;
		if (tutorialConcluido) {
			this.x = saidaX;
			this.y = saidaY;
			this.etapa = Etapa.NA_SAIDA;
		} else {
			this.etapa = Etapa.INICIO;
		}
	}

	public static Npc criarTutorial(int x, int y, int saidaX, int saidaY) {
		return new Npc(x, y, saidaX, saidaY);
	}

	public void tick() {
		message = calculateDistance(getX(), getY(), Game.player.getX(), Game.player.getY()) < 20;

		/* --- Roteiro do tutorial --- */
		if (tutorial && !showMessage) {
			if (etapa == Etapa.INICIO) {
				abrirDialogo(FALAS_INICIO, false);
			} else if (etapa == Etapa.ESPERANDO_KATANA && Game.player.arma) {
				etapa = Etapa.KATANA;
				abrirDialogo(FALAS_KATANA, false);
			}
		}

		/* --- Efeito de digitação --- */
		if (showMessage && charIndex < frases[curFrase].length()) {
			framesText++;
			if (framesText >= maxFramesText) {
				framesText = 0;
				charIndex++;
			}
		}
	}

	// Entre a primeira fala e pegar a katana
	public boolean esperandoKatana() {
		return tutorial && etapa == Etapa.ESPERANDO_KATANA;
	}

	/* --- Chamado ao apertar ENTER ou E --- */
	public void interagir() {
		if (showMessage) {
			avancarDialogo();
		} else if (message) {
			if (!tutorial) {
				abrirDialogo(FALAS_VELHO_PARRY, true);
			} else if (etapa == Etapa.NA_SAIDA) {
				if (Game.enemies.size() > 0) abrirDialogo(FALAS_SAIDA_BLOQUEADA, false);
				else abrirDialogo(FALAS_SAIDA_LIBERADA, false);
			} else if (etapa == Etapa.ESPERANDO_KATANA) {
				abrirDialogo(FALAS_INICIO, false); // repete as instruções
			}
		}
	}

	/* --- Chamado quando o jogador encosta na saída ainda trancada --- */
	public void falarSaidaBloqueada() {
		if (!showMessage && Game.enemies.size() > 0) abrirDialogo(FALAS_SAIDA_BLOQUEADA, false);
	}

	private void abrirDialogo(String[] falas, boolean liberaParry) {
		if (falas == null || falas.length == 0) {
			aoFecharDialogo();
			return;
		}
		String restantes = String.valueOf(Game.enemies.size());
		frases = new String[falas.length];
		for (int i = 0; i < falas.length; i++) {
			frases[i] = falas[i].replace("{inimigos}", restantes);
		}
		this.liberaParry = liberaParry;
		curFrase = 0;
		charIndex = 0;
		framesText = 0;
		showMessage = true;
	}

	private void avancarDialogo() {
		if (charIndex < frases[curFrase].length()) {
			// Ainda digitando: mostra a frase inteira de uma vez
			charIndex = frases[curFrase].length();
			return;
		}
		curFrase++;
		charIndex = 0;
		if (curFrase >= frases.length) {
			showMessage = false;
			curFrase = 0;
			if (liberaParry) Game.canParry = true;
			aoFecharDialogo();
		}
	}

	private void aoFecharDialogo() {
		// Descarta botões apertados durante a conversa
		Game.player.Atq = false;
		Game.player.Poder = false;
		Game.player.dash = false;

		if (!tutorial) return;
		if (etapa == Etapa.INICIO) {
			etapa = Etapa.ESPERANDO_KATANA;
		} else if (etapa == Etapa.KATANA) {
			irParaSaida();
		}
	}

	/* --- Some em partículas e reaparece na frente da saída --- */
	private void irParaSaida() {
		World.gerarParticulas(20, getX() + 8, getY() + 8, Particulas.FUMACA);
		x = saidaX;
		y = saidaY;
		World.gerarParticulas(20, getX() + 8, getY() + 8, Particulas.FUMACA);
		etapa = Etapa.NA_SAIDA;
		tutorialConcluido = true;
	}

	public void render(Graphics g) {
		super.render(g);

		if (message && !showMessage) {
			int flutuar = (int) (Math.sin(System.currentTimeMillis() * 0.005) * 3);
			g.drawImage(Sprites.E, (this.getX() - Camera.x), (this.getY() - Camera.y) - 20 + flutuar, 16, 16, null);
		}
	}

	public void renderUI(Graphics g) {
		if (!showMessage) return;

		/* --- Caixa de diálogo --- */
		int boxX = 5;
		int boxY = 110;
		int boxWidth = Game.WIDTH - 10;
		int boxHeight = Game.HEIGHT / 3;

		g.setColor(new Color(0, 0, 0, 220));
		g.fillRect(boxX, boxY, boxWidth, boxHeight);
		g.setColor(Color.white);
		g.drawRect(boxX, boxY, boxWidth, boxHeight);

		/* --- Rosto e nome --- */
		int faceX = boxX + 5;
		int faceY = boxY + 5;
		int faceSize = 32;
		g.drawImage(Sprites.VELHO_DIALOGO, faceX, faceY, faceSize, faceSize, null);

		g.setFont(UI.FONTE_TEXTO);
		g.drawString("Velho", faceX, faceY + faceSize + 15);

		/* --- Texto com quebra automática --- */
		int textX = faceX + faceSize + 5;
		int textY = boxY + 15;
		int textMaxWidth = boxWidth - faceSize - 15;
		UI.drawStringWrapped(g, frases[curFrase].substring(0, charIndex), textX, textY, textMaxWidth);

		g.setFont(UI.FONTE_ENTER);
		g.drawString("ENTER >", boxX + boxWidth - 45, boxY + boxHeight - 10);
	}
}
