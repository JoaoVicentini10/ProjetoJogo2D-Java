package com.jogo.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import com.jogo.entidades.Arma;
import com.jogo.entidades.Banco;
import com.jogo.entidades.Enemy;
import com.jogo.entidades.Entity;
import com.jogo.entidades.Fogueira;
import com.jogo.entidades.Lifepack;
import com.jogo.entidades.Mini_boss;
import com.jogo.entidades.Npc;
import com.jogo.entidades.Particulas;
import com.jogo.entidades.Player;
import com.jogo.entidades.Poder;
import com.jogo.entidades.PoderBasico;
import com.jogo.entidades.PoderUsado;
import com.jogo.entidades.TransitionWall;
import com.jogo.graficos.Sprites;
import com.jogo.main.Game;

public class World {
	
	/* --- Variáveis e Configurações do Mapa --- */
	public static Tile[] tiles;
	public static int WIDTH, HEIGHT;
	public static final int TILE_SIZE = 16;
	
	/* --- Carregamento do Mundo (Leitura de Pixels) --- */
	public World(String path) {
		try {
			// Carrega o arquivo de imagem do mapa
			BufferedImage map = ImageIO.read(getClass().getResource(path));
			WIDTH = map.getWidth();
			HEIGHT = map.getHeight();
			
			// Inicializa o array de Tiles com o tamanho da imagem
			tiles = new Tile[WIDTH * HEIGHT];
			int[] pixels = new int[WIDTH * HEIGHT];
			map.getRGB(0, 0, WIDTH, HEIGHT, pixels, 0, WIDTH);
			
			// Percorre cada pixel da imagem para criar o cenário
			for (int xx = 0; xx < WIDTH; xx++) {
				for (int yy = 0; yy < HEIGHT; yy++) {
					int pixelAtual = pixels[xx + (yy * WIDTH)];
					
					// Define um chão padrão antes de checar as cores
					tiles[xx + (yy * WIDTH)] = new FloorTile(xx*16, yy*16, Tile.TILE_GRAMA_1);

					/* --- Identificação por Cores (Hexadecimal) --- */
					
					// Chão de Grama (Preto: 000000) com variação aleatória
					if(pixelAtual == 0xFF000000) {
						int chance = Game.rand.nextInt(100);
						if(chance < 40) tiles[xx +(yy * WIDTH)] = new FloorTile(xx*16,yy*16,Tile.TILE_GRAMA_1);
						else if(chance < 70) tiles[xx +(yy * WIDTH)] = new FloorTile(xx*16,yy*16,Tile.TILE_GRAMA_2);
						else tiles[xx +(yy * WIDTH)] = new FloorTile(xx*16,yy*16,Tile.TILE_GRAMA_3);
					}
					
					// Pedra (Cinza: 9BADB7): obstáculo, não dá para andar por cima
					else if (pixelAtual == 0xFF9BADB7){
						int chance = Game.rand.nextInt(100);
						if(chance < 70) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_CHÃO_PEDRA_1);
						else if(chance < 90) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_CHÃO_PEDRA_2);
						else tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_CHÃO_PEDRA_3);
					}
					
					// Paredes
					else if(pixelAtual == 0xFFFFFFFF) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_CIMA);
					else if(pixelAtual == 0xFFFFFFF1) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_ESQ);
					else if(pixelAtual == 0xFFFFFFF2) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_BAIXO);
					else if(pixelAtual == 0xFFFFFFF3) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_DIR);
					
					// Cantos de Paredes
					else if (pixelAtual == 0xFFCBDBFC) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_CANTO_ESQ_CIMA);
					else if (pixelAtual == 0xFFCBDBF1) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_CANTO_DIR_CIMA);
					else if (pixelAtual == 0xFFCBDBF2) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_CANTO_DIR_BAIXO);
					else if (pixelAtual == 0xFFCBDBF3) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_CANTO_ESQ_BAIXO);
					
					// Diagonais de Paredes
					else if (pixelAtual == 0xFF9AADD6) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_DIAGONAL_ESQ_BAIXO);
					else if (pixelAtual == 0xFF9AADD1) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_DIAGONAL_ESQ_CIMA);
					else if (pixelAtual == 0xFF9AADD2) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_DIAGONAL_DIR_BAIXO);
					else if (pixelAtual == 0xFF9AADD3) tiles[xx +(yy * WIDTH)] = new WallTile(xx*16,yy*16,Tile.TILE_PAREDE_PEDRA_DIAGONAL_DIR_CIMA);
					
					/* --- Instanciação de Entidades (Posicionamento) --- */
					
					// Jogador
					else if (pixelAtual == 0xFF847E87) {
						Game.player.setX(xx*16);
						Game.player.setY(yy*16);
					}
					// Inimigos
					else if (pixelAtual == 0xFFFF0000) {
						Enemy en = new Enemy(xx * 16, yy * 16, 16, 16, Enemy.ENEMY_EN);
					    Game.enemies.add(en);
					    Game.entities.add(en);
					}
					
					//Mini-Boss
					else if(pixelAtual == 0xFFb90000) {
						Mini_boss mb = new Mini_boss(xx * 16, yy * 16, 32, 32, Mini_boss.ENEMY_EN);
						Game.enemies.add(mb);
						Game.entities.add(mb);
					}
					
					// Itens e Itens de Coleta
					else if (pixelAtual == 0xFF222034) Game.entities.add(new Arma(xx*16,yy*16, 16, 16, Sprites.ESPADA_EN));
					else if (pixelAtual == 0xFF384401) {
						Lifepack pack = new Lifepack(xx*16,yy*16, 16, 16, Sprites.LIFEPACK_EN);
						pack.setMask(2, 2, 12, 12);
						Game.entities.add(pack);
					}
					else if (pixelAtual == 0xFFD95763) Game.entities.add(new Poder(xx*16,yy*16, 16, 16, Sprites.PODER_EN));
					
					// Final do jogo: fogueira (FF7F00) e banco (7F7F7F)
					else if (pixelAtual == 0xFFFF7F00) Game.entities.add(new Fogueira(xx*16, yy*16));
					else if (pixelAtual == 0xFF7F7F7F) Game.entities.add(new Banco(xx*16, yy*16));
					
					// Parede de Transição
					// Exemplo no loop de pixels do World.java
					if(pixelAtual == 0xFFcfcfcf) { 
					    // Cria a transição: vai pro level2 e coloca o player na posição (50, 50) lá
					    TransitionWall t = new TransitionWall(xx*16, yy*16, 16, 16, null, "level2.png");
					    Game.entities.add(t);
					} else if(pixelAtual == 0xFFcbcbcb) {
					    // Cria a transição: volta pro level1 e coloca o player na posição (400, 300) lá
					    TransitionWall t = new TransitionWall(xx*16, yy*16, 16, 16, null, "level1.png");
					    Game.entities.add(t);
					}
					
					//NPC
					else if(pixelAtual == 0xFFc79d5b) {
						Npc npc = new Npc(xx*16, yy*16, 16, 16, Sprites.VELHO);
					    Game.entities.add(npc);
					    Game.npc = npc;
					}
				}
			}
			
			// Level 1: o velho do tutorial nasce ao lado do jogador
			if (path.equals("/level1.png")) criarNpcTutorial();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/* --- NPC do tutorial --- */
	private void criarNpcTutorial() {
		int px = Game.player.getX() / TILE_SIZE;
		int py = Game.player.getY() / TILE_SIZE;
		int[] inicio = tileLivreVizinho(px, py);
		
		// Centro das paredes de transição (a saída)
		int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1;
		for (Entity e : Game.entities) {
			if (e instanceof TransitionWall) {
				minX = Math.min(minX, e.getX()); maxX = Math.max(maxX, e.getX());
				minY = Math.min(minY, e.getY()); maxY = Math.max(maxY, e.getY());
			}
		}
		int[] saida = inicio;
		if (maxX >= 0) {
			int cx = ((minX + maxX) / 2) / TILE_SIZE;
			int cy = ((minY + maxY) / 2) / TILE_SIZE;
			saida = tileLivreVizinho(cx, cy);
		}
		
		Npc npc = Npc.criarTutorial(inicio[0] * TILE_SIZE, inicio[1] * TILE_SIZE, saida[0] * TILE_SIZE, saida[1] * TILE_SIZE);
		Game.entities.add(npc);
		Game.npc = npc;
	}
	
	// Primeiro tile de chão (sem parede e sem saída) ao redor de (tx, ty)
	private static int[] tileLivreVizinho(int tx, int ty) {
		int[][] vizinhos = {{1, 0}, {0, 1}, {0, -1}, {-1, 0}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}};
		for (int[] v : vizinhos) {
			int nx = tx + v[0], ny = ty + v[1];
			if (nx < 0 || ny < 0 || nx >= WIDTH || ny >= HEIGHT) continue;
			if (tiles[nx + ny * WIDTH] instanceof WallTile) continue;
			if (temSaidaNoTile(nx, ny)) continue;
			return new int[] {nx, ny};
		}
		return new int[] {tx, ty};
	}
	
	private static boolean temSaidaNoTile(int tx, int ty) {
		for (Entity e : Game.entities) {
			if (e instanceof TransitionWall && e.getX() == tx * TILE_SIZE && e.getY() == ty * TILE_SIZE) return true;
		}
		return false;
	}
	
	/* --- Sistema de particulas --- */
	public static void gerarParticulas(int quantidade, int x, int y) {
		gerarParticulas(quantidade, x, y, Particulas.SANGUE_INIMIGO);
	}
	
	public static void gerarParticulas(int quantidade, int x, int y, java.awt.Color cor) {
		for(int i = 0; i < quantidade; i ++) {
			Game.entities.add(new Particulas(x, y, cor));
		}
	}
	
	/* --- Sistema de Física e Colisão --- */
	
	// Verifica se a posição futura está livre de obstáculos
	public static boolean isFree(int xnext, int ynext, int zplayer) {
		// Fora do mapa conta como bloqueado
		if (xnext < 0 || ynext < 0 || xnext + TILE_SIZE > WIDTH * TILE_SIZE || ynext + TILE_SIZE > HEIGHT * TILE_SIZE) return false;
		
		// Calcula os 4 cantos do jogador no grid de Tiles
		int x1 = xnext / TILE_SIZE;
		int y1 = ynext / TILE_SIZE;
		int x2 = (xnext + TILE_SIZE - 1) / TILE_SIZE;
		int y2 = ynext / TILE_SIZE;
		int x3 = xnext / TILE_SIZE;
		int y3 = (ynext + TILE_SIZE - 1) / TILE_SIZE;
		int x4 = (xnext + TILE_SIZE - 1) / TILE_SIZE;
		int y4 = (ynext + TILE_SIZE - 1) / TILE_SIZE;

		// Checa se algum dos cantos bate em um WallTile (Parede sólida)
		boolean colidindoComMapa = (tiles[x1 + (y1 * WIDTH)] instanceof WallTile ||
									tiles[x2 + (y2 * WIDTH)] instanceof WallTile ||
									tiles[x3 + (y3 * WIDTH)] instanceof WallTile ||
									tiles[x4 + (y4 * WIDTH)] instanceof WallTile);

		if (!colidindoComMapa) {
			// Parede invisível: bloqueia a saída se ainda houver inimigos vivos
			return !bloqueadoPelaSaida(xnext, ynext);
		}
		
		// Se o jogador estiver pulando (z > 0), ele ignora colisões de parede
		//if(zplayer > 0) return true;
		
		return false; // Bloqueado
	}
	
	// A saída abre com a fase limpa. Na última fase ela nunca abre: o final é na fogueira
	public static boolean saidaAberta() {
		return Game.enemies.size() == 0 && Game.CUR_LEVEL < Game.MAX_LEVEL;
	}
	
	// True se a posição bate numa saída que ainda está trancada
	public static boolean bloqueadoPelaSaida(int xnext, int ynext) {
		if (saidaAberta()) return false;
		java.awt.Rectangle retanguloPlayer = new java.awt.Rectangle(xnext, ynext, 16, 16);
		for (int i = 0; i < Game.entities.size(); i++) {
			Entity e = Game.entities.get(i);
			if (e instanceof TransitionWall) {
				java.awt.Rectangle retanguloTransicao = new java.awt.Rectangle(e.getX(), e.getY(), e.getWidth(), e.getHeight());
				if (retanguloPlayer.intersects(retanguloTransicao)) return true;
			}
		}
		return false;
	}
	
	/* --- Gerenciamento de Estado do Jogo --- */
	
	// Reseta o mapa e as listas para um novo nível ou reinício
	public static void restartGame(String level, boolean resetPlayer) {
		Game.entities = new ArrayList<Entity>();
		Game.enemies = new ArrayList<Enemy>();
		Game.poder = new ArrayList<PoderUsado>();
		Game.atq = new ArrayList<PoderBasico>();

		if (resetPlayer) {
			Game.player = new Player(0, 0, 16, 16, Game.spritesheet_Jogador.getSprite(0, 0, 16, 16));
		}

		Game.entities.add(Game.player);
		Game.npc = null; // o NPC da fase anterior não pode continuar ativo
		Game.world = new World("/" + level);
	}

	/* --- Renderização Gráfica --- */
	
	// Desenha apenas os Tiles que estão visíveis na câmera
	public void render(Graphics g) {
		// Converte a posição da câmera em índices de Tile (divide por 16)
		int xstart = Camera.x >> 4;
		int ystart = Camera.y >> 4;

		// Calcula o limite final da tela
		int xfinal = xstart + (Game.WIDTH >> 4) + 2;
		int yfinal = ystart + (Game.HEIGHT >> 4) + 2;

		for (int xx = xstart; xx <= xfinal; xx++) {
			for (int yy = ystart; yy <= yfinal; yy++) {
				if (xx >= 0 && yy >= 0 && xx < WIDTH && yy < HEIGHT) {
					Tile tile = tiles[xx + (yy * WIDTH)];
					tile.render(g);
				}
			}
		}
	}
	
	public static void renderMiniMapa() {
	    // 1. Limpa o minimapa com a cor do "vazio" ou uma cor de borda
	    for(int i = 0; i < Game.minimapaPixels.length; i++) {
	        Game.minimapaPixels[i] = 0x111111; 
	    }

	    int zoomArea = 30; 
	    
	    // 2. Localização do Player em Tiles
	    int playerX = Game.player.getX() / 16;
	    int playerY = Game.player.getY() / 16;
	    
	    // Isso impede que a visão do minimapa saia das bordas do mapa real
	    int xStart = playerX - (zoomArea / 2);
	    int yStart = playerY - (zoomArea / 2);

	    xStart = Camera.clamp(xStart, 0, WIDTH - zoomArea);
	    yStart = Camera.clamp(yStart, 0, HEIGHT - zoomArea);

	    // 3. Renderiza o cenário proporcional ao zoom
	    for(int xx = 0; xx < Game.MINIMAPA_WIDTH; xx++) {
	        for(int yy = 0; yy < Game.MINIMAPA_HEIGHT; yy++) {
	            
	            int xWorld = (int)(((xx / (double)Game.MINIMAPA_WIDTH) * zoomArea) + xStart);
	            int yWorld = (int)(((yy / (double)Game.MINIMAPA_HEIGHT) * zoomArea) + yStart);

	            if(xWorld >= 0 && yWorld >= 0 && xWorld < WIDTH && yWorld < HEIGHT) {
	                int worldIndex = xWorld + (yWorld * WIDTH);
	                int targetPixel = xx + (yy * Game.MINIMAPA_WIDTH);

	                if(tiles[worldIndex] instanceof WallTile) {
	                    Game.minimapaPixels[targetPixel] = 0x9badb7;
	                } else {
	                    Game.minimapaPixels[targetPixel] = 0x354e33; 
	                }
	            }
	        }
	    }

	    /* --- 4. Desenha o Jogador --- */
	    // Agora o player não fica só no centro, ele se move se a câmera do mapa travar na borda
	    int px = (int)((((Game.player.getX()/16.0) - xStart) / zoomArea) * Game.MINIMAPA_WIDTH);
	    int py = (int)((((Game.player.getY()/16.0) - yStart) / zoomArea) * Game.MINIMAPA_HEIGHT);

	    // Desenha um bloquinho 2x2 para o player ser mais visível
	    for(int ox = 0; ox < 8; ox++){
	        for(int oy = 0; oy < 8; oy++){
	            int pFinalX = px + ox;
	            int pFinalY = py + oy;
	            if(pFinalX >= 0 && pFinalX < Game.MINIMAPA_WIDTH && pFinalY >= 0 && pFinalY < Game.MINIMAPA_HEIGHT){
	                Game.minimapaPixels[pFinalX + (pFinalY * Game.MINIMAPA_WIDTH)] = 0x8b500c;
	            }
	        }
	    }
	    
	    /* --- 5. Desenha os Inimigos --- */
	    for(int i = 0; i < Game.enemies.size(); i++) {
	        Enemy en = Game.enemies.get(i);
	        
	        // Calcula a posição do inimigo relativa ao início da visualização (xStart, yStart)
	        int ex = (int)((((en.getX()/16.0) - xStart) / zoomArea) * Game.MINIMAPA_WIDTH);
	        int ey = (int)((((en.getY()/16.0) - yStart) / zoomArea) * Game.MINIMAPA_HEIGHT);

	        // Desenha o inimigo apenas se ele estiver dentro da área visível do minimapa
	        if(ex >= 0 && ex < Game.MINIMAPA_WIDTH && ey >= 0 && ey < Game.MINIMAPA_HEIGHT) {
	            
	            // Desenha um ponto 2x2 ou 3x3 (inimigos costumam ser menores que o player no mapa)
	            for(int ox = 0; ox < 8; ox++) {
	                for(int oy = 0; oy < 8; oy++) {
	                    int eFinalX = ex + ox;
	                    int eFinalY = ey + oy;
	                    
	                    if(eFinalX >= 0 && eFinalX < Game.MINIMAPA_WIDTH && eFinalY >= 0 && eFinalY < Game.MINIMAPA_HEIGHT) {
	                        // Cor vermelha para inimigos (0xff0000)
	                        Game.minimapaPixels[eFinalX + (eFinalY * Game.MINIMAPA_WIDTH)] = 0xff0000;
	                    }
	                }
	            }
	        }
	    }
	    
	}
	
	
	
	
	
	
}