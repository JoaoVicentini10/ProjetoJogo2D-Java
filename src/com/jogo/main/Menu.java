package com.jogo.main;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.jogo.entidades.Npc;
import com.jogo.world.Tile;
import com.jogo.world.World;

public class Menu {

	/* --- Variáveis de Opções e Navegação --- */
	public String[] options = {"Iniciar", "Carregar", "Sair"};
	public int currentOption = 0;
	public int maxOption = options.length - 1;
	public boolean up, down, enter;

	/* --- Estados do Menu e Save --- */
	public static boolean pausa = false;
	public static boolean saveExists = false;
	public static boolean saveGame = false;

	/* --- Lógica de Atualização (Navegação) --- */
	public void tick() {
		// Verifica se o arquivo de save existe para habilitar opções
		File file = new File("save.txt");
		saveExists = file.exists();

		// Navegação para cima
		if (up) {
			up = false;
			currentOption--;
			if (currentOption < 0) currentOption = maxOption;
		}
		
		// Navegação para baixo
		if (down) {
			down = false;
			currentOption++;
			if (currentOption > maxOption) currentOption = 0;
		}
		
		// Seleção de opção
		if (enter) {
			enter = false;
			if (options[currentOption] == "Iniciar" || options[currentOption] == "Continuar") {
				Game.gameState = "normal";
				if (!pausa) {
					file = new File("save.txt");
					file.delete(); // Deleta save só ao iniciar novo jogo, nunca ao continuar
				}
				pausa = false;
			} else if (options[currentOption] == "Carregar") {
				file = new File("save.txt");
				if (file.exists()) {
					String saver = loadGame(10);
					applySave(saver);
				}
			} else if (options[currentOption] == "Sair") {
				System.exit(1);
			}
		}
	}

	/* --- Sistema de Persistência (Save/Load) --- */

	// Aplica os dados carregados ao estado atual do jogo
	public static void applySave(String str) {
		Map<String, Integer> dados = new HashMap<>();
		for (String item : str.split("/")) {
			String[] par = item.split(":");
			if (par.length == 2) dados.put(par[0], Integer.parseInt(par[1]));
		}
		if (!dados.containsKey("level")) return;
		
		int level = dados.get("level");
		// Saves antigos só têm a fase: do level 2 em diante o jogador já tinha a katana
		boolean arma = dados.getOrDefault("arma", level > 1 ? 1 : 0) == 1;
		
		Npc.tutorialConcluido = arma;
		Game.CUR_LEVEL = level;
		World.restartGame("level" + level + ".png", true);
		Game.player.arma = arma;
		Game.player.vida = dados.getOrDefault("vida", Game.player.vidamax);
		Game.player.poder = dados.getOrDefault("poder", 0);
		Game.canParry = dados.getOrDefault("parry", 0) == 1;
		Game.gameState = "normal";
		pausa = false;
	}

	// Lê o arquivo TXT e descriptografa os dados
	public static String loadGame(int encode) {
		String line = "";
		File file = new File("save.txt");
		if (file.exists()) {
			try {
				String singleLine = null;
				BufferedReader reader = new BufferedReader(new FileReader("save.txt"));
				try {
					while ((singleLine = reader.readLine()) != null) {
						String[] trans = singleLine.split(":", 2);
						char[] val = trans[1].toCharArray();
						trans[1] = "";
						for (int i = 0; i < val.length; i++) {
							val[i] -= encode; // Descriptografia simples
							trans[1] += val[i];
						}
						line += trans[0] + ":" + trans[1] + "/";
					}
				} catch (IOException e) {
				} finally {
					// Sem fechar, o Windows não deixa apagar o save depois
					try { reader.close(); } catch (IOException e) {}
				}
			} catch (FileNotFoundException e) {}
		}
		return line;
	}

	// Criptografa e escreve os dados no arquivo TXT
	public static void saveGame(String[] val1, int[] val2, int encode) {
		BufferedWriter write = null;
		try {
			write = new BufferedWriter(new FileWriter("save.txt"));
			for (int i = 0; i < val1.length; i++) {
				String current = val1[i] + ":";
				char[] value = Integer.toString(val2[i]).toCharArray();
				for (int n = 0; n < value.length; n++) {
					value[n] += encode; // Criptografia simples
					current += value[n];
				}
				write.write(current);
				if (i < val1.length - 1) write.newLine();
			}
			write.flush();
			write.close();
		} catch (IOException e) {}
	}

	/* --- Sistema de Renderização --- */
	public void render(Graphics g) {
		// Desenha fundo do menu
		g.drawImage(Tile.Menu, 0, 0, 300 * Game.SCALE, 180 * Game.SCALE, null);
		
		// Título do Jogo
		g.setColor(Color.white);
		g.setFont(new Font("arial", Font.BOLD, 36));
		g.drawString("Katana", (Game.WIDTH * Game.SCALE) / 4 - 100, (Game.HEIGHT * Game.SCALE) / 2 - 160);

		// Desenha Opções dinâmicas (Iniciar vs Continuar)
		g.setFont(new Font("arial", Font.BOLD, 24));
		if (!pausa) g.drawString("Iniciar", (Game.WIDTH * Game.SCALE) / 4 - 80, (Game.HEIGHT * Game.SCALE) / 2);
		else g.drawString("Continuar", (Game.WIDTH * Game.SCALE) / 4 - 80, (Game.HEIGHT * Game.SCALE) / 2);
		
		g.drawString("Carregar", (Game.WIDTH * Game.SCALE) / 4 - 80, (Game.HEIGHT * Game.SCALE) / 2 + 40);
		g.drawString("Sair", (Game.WIDTH * Game.SCALE) / 4 - 80, (Game.HEIGHT * Game.SCALE) / 2 + 80);

		// Desenha o seletor (Cursor ">")
		if (options[currentOption] == "Iniciar") {
			g.drawString(">", (Game.WIDTH * Game.SCALE) / 4 - 100, (Game.HEIGHT * Game.SCALE) / 2);
		} else if (options[currentOption] == "Carregar") {
			g.drawString(">", (Game.WIDTH * Game.SCALE) / 4 - 100, (Game.HEIGHT * Game.SCALE) / 2 + 40);
		} else if (options[currentOption] == "Sair") {
			g.drawString(">", (Game.WIDTH * Game.SCALE) / 4 - 100, (Game.HEIGHT * Game.SCALE) / 2 + 80);
		}
	}
}