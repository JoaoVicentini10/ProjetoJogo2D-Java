package com.jogo.entidades;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import com.jogo.graficos.UI;
import com.jogo.main.Game;
import com.jogo.world.Camera;
import com.jogo.world.World;

public class Player extends Entity {

	/* --- Variáveis de Movimento e Direção --- */
	public boolean right, left, up, down;
	public int right_dir = 0, left_dir = 1, up_dir = 2, down_dir = 3;
	public int dir = right_dir;
	public int lastDir = right_dir;
	public double normalSpeed = 1.4;
	public double speedRunning = 2.4;

	/* --- Variáveis de Animação (Controle) --- */
	private int frames = 0, maxFrames = 7, index = 0, maxIndex = 3;
	private boolean moved = false;
	public boolean running = false;

	/* --- Estados de Ataque --- */
	public boolean isAttacking = false;
	public int attackFrames = 0;
	private int maxAttackFrames = 4;
	private int attackIndex = 0;
	
	/* --- Controle de Combo --- */
	public int combo = 0;
	private int comboTimer = 0;
	private final int MAX_COMBO_TIME = 30;

	/* --- Movimento e Parado --- */
	private BufferedImage[] rightPlayer, leftPlayer, upPlayer, downPlayer;
	private BufferedImage[] idlePlayerRight, idlePlayerLeft, idlePlayerUp, idlePlayerDown;

	/* --- Movimento e Parado com Espada --- */
	private BufferedImage[] rightPlayerSword, leftPlayerSword, upPlayerSword, downPlayerSword;
	private BufferedImage[] idlePlayerRightSword, idlePlayerLeftSword, idlePlayerUpSword, idlePlayerDownSword;

	/* --- Dano e Ataque --- */
	private BufferedImage danoPlayerRight, danoPlayerLeft, danoPlayerUp, danoPlayerDown;
	private BufferedImage[] attackRight01, attackLeft01, attackUp01, attackDown01;
	private BufferedImage[] attackRight02, attackLeft02, attackUp02, attackDown02;
	private BufferedImage[] attackRight03, attackLeft03, attackUp03, attackDown03;
	
	/* --- Parry --- */
	private BufferedImage ParryRight, ParryLeft, ParryUp, ParryDown;

	/* --- Atributos de Combate e Status --- */
	public boolean arma = false;
	public int poder = 0;
	public int vida = 5;
	public int vidamax = 5;
	private static final int DURACAO_SPRITE_DANO = 10;
	private int framesSpriteDano = 0; // quanto falta mostrando o sprite de dano
	private static final int DURACAO_INVENCIVEL = 60;
	private int framesInvencivel = 0; // pisca e não leva dano depois de um golpe

	/* --- Fôlego da corrida --- */
	public static final int FOLEGO_MAX = 180; // 3 segundos correndo sem parar
	private static final int FOLEGO_PARA_VOLTAR = 60; // quem ficou exausto espera recuperar isto
	public double folego = FOLEGO_MAX;
	public boolean exausto = false;

	/* --- Gatilhos de Ação e Input --- */
	public boolean Poder = false;
	public boolean Atq = false;
	public boolean mouseShoot = false;
	public int mx, my;
	
	public boolean isParrying = false;
	public int parryFrames = 0;
	
	public boolean canParryCooldown = false; 
	public int parryCooldownFrames = 0;       
	public int maxParryCooldown = 30;        

	/* --- Dash (ESPAÇO): atravessa golpes sem levar dano --- */
	private static final int DURACAO_DASH = 9;
	private static final double VELOCIDADE_DASH = 4.5;
	public static final int RECARGA_DASH = 45;
	public boolean dash = false; // pedido do teclado
	private int framesDash = 0;
	public int recargaDash = 0;
	private double dashDx, dashDy;
	private final List<Point> rastro = new ArrayList<>();

	private double knockbackDx = 0;
	private double knockbackDy = 0;
	private double knockbackSpeed = 0;
	private boolean encostadoNaSaida = false; // evita repetir o aviso enquanto segura a tecla

	public Player(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, sprite);

		/* --- Inicialização dos Arrays de Animação --- */
		
		// Movimento
		rightPlayer = new BufferedImage[4];
		leftPlayer = new BufferedImage[4];
		upPlayer = new BufferedImage[4];
		downPlayer = new BufferedImage[4];
		
		// Parado
		idlePlayerRight = new BufferedImage[4];
		idlePlayerLeft = new BufferedImage[4];
		idlePlayerUp = new BufferedImage[4];
		idlePlayerDown = new BufferedImage[4];
		
		// Movimento com Espada
		rightPlayerSword = new BufferedImage[4];
		leftPlayerSword = new BufferedImage[4];
		upPlayerSword = new BufferedImage[4];
		downPlayerSword = new BufferedImage[4];

		// Parado com Espada
		idlePlayerRightSword = new BufferedImage[4];
		idlePlayerLeftSword = new BufferedImage[4];
		idlePlayerUpSword = new BufferedImage[4];
		idlePlayerDownSword = new BufferedImage[4];

		
		// Inicialização do Ataque 01 (você já deve ter)
	    attackRight01 = new BufferedImage[4];
	    attackLeft01 = new BufferedImage[4];
	    attackUp01 = new BufferedImage[4];
	    attackDown01 = new BufferedImage[4];

	    // Inicialização do Ataque 02
	    attackRight02 = new BufferedImage[4];
	    attackLeft02 = new BufferedImage[4];
	    attackUp02 = new BufferedImage[4];
	    attackDown02 = new BufferedImage[4];

	    // Inicialização do Ataque 03
	    attackRight03 = new BufferedImage[4];
	    attackLeft03 = new BufferedImage[4];
	    attackUp03 = new BufferedImage[4];
	    attackDown03 = new BufferedImage[4];
	    
		/* --- Recorte de Sprites: Jogador Normal --- */
		for (int i = 0; i < 4; i++) {
			idlePlayerRight[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 16), 0, 16, 16);
			idlePlayerLeft[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 16), 16, 16, 16);
			idlePlayerUp[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 16), 32, 16, 16);
			idlePlayerDown[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 16), 48, 16, 16);

			rightPlayer[i] = Game.spritesheet_Jogador.getSprite(16 + (i * 16), 0, 16, 16);
			leftPlayer[i] = Game.spritesheet_Jogador.getSprite(16 + (i * 16), 16, 16, 16);
			upPlayer[i] = Game.spritesheet_Jogador.getSprite(16 + (i * 16), 32, 16, 16);
			downPlayer[i] = Game.spritesheet_Jogador.getSprite(16 + (i * 16), 48, 16, 16);
		}

		/* --- Recorte de Sprites: Jogador com Espada --- */
		for (int i = 0; i < 4; i++) {
			idlePlayerRightSword[i] = Game.spritesheet_Jogador.getSprite(144 + (i * 16), 0, 16, 16);
			idlePlayerLeftSword[i] = Game.spritesheet_Jogador.getSprite(144 + (i * 16), 16, 16, 16);
			idlePlayerUpSword[i] = Game.spritesheet_Jogador.getSprite(144 + (i * 16), 32, 16, 16);
			idlePlayerDownSword[i] = Game.spritesheet_Jogador.getSprite(144 + (i * 16), 48, 16, 16);

			rightPlayerSword[i] = Game.spritesheet_Jogador.getSprite(208 + (i * 16), 0, 16, 16);
			leftPlayerSword[i] = Game.spritesheet_Jogador.getSprite(208 + (i * 16), 16, 16, 16);
			upPlayerSword[i] = Game.spritesheet_Jogador.getSprite(208 + (i * 16), 32, 16, 16);
			downPlayerSword[i] = Game.spritesheet_Jogador.getSprite(208 + (i * 16), 48, 16, 16);
		}

		/* --- Recorte de Sprites: Dano e Ataque --- */
		danoPlayerRight = Game.spritesheet_Jogador.getSprite(128, 0, 16, 16);
		danoPlayerLeft = Game.spritesheet_Jogador.getSprite(128, 16, 16, 16);
		danoPlayerUp = Game.spritesheet_Jogador.getSprite(128, 32, 16, 16);
		danoPlayerDown = Game.spritesheet_Jogador.getSprite(128, 48, 16, 16);
		
		for (int i = 0; i < 4; i++) {
			//Primeira animação
			attackRight01[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 32), 64, 32, 16);
			attackLeft01[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 32), 112, 32, 16);
			attackUp01[i] = Game.spritesheet_Jogador.getSprite(128 + (i * 16), 64, 16, 32);
			attackDown01[i] = Game.spritesheet_Jogador.getSprite(192 + (i * 16), 64, 16, 32);
			
			//Segunda animação
			attackRight02[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 32), 80, 32, 16);
			attackLeft02[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 32), 128, 32, 16);
			attackUp02[i] = Game.spritesheet_Jogador.getSprite(128 + (i * 16), 96, 16, 32);
			attackDown02[i] = Game.spritesheet_Jogador.getSprite(192 + (i * 16), 96, 16, 32);
			
			//Segunda animação
			attackRight03[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 32), 96, 32, 16);
			attackLeft03[i] = Game.spritesheet_Jogador.getSprite(0 + (i * 32), 144, 32, 16);
			attackUp03[i] = Game.spritesheet_Jogador.getSprite(128 + (i * 16), 128, 16, 32);
			attackDown03[i] = Game.spritesheet_Jogador.getSprite(192 + (i * 16), 128, 16, 32);
		}
		
		ParryRight = Game.spritesheet_Jogador.getSprite(272, 0, 16, 16);
		ParryLeft = Game.spritesheet_Jogador.getSprite(272, 16, 16, 16);
		ParryUp = Game.spritesheet_Jogador.getSprite(272, 32, 16, 16);
		ParryDown = Game.spritesheet_Jogador.getSprite(272, 48, 16, 16);
	}

	/* --- Sistema de Lógica (Atualização) --- */
	public void tick() {
		if (framesSpriteDano > 0) framesSpriteDano--;
		if (framesInvencivel > 0) framesInvencivel--;
		if (recargaDash > 0) recargaDash--;
		if (!arma) Atq = false; // sem a katana, o ataque não fica guardado para depois
		
		if (dash) {
			dash = false;
			if (framesDash == 0 && recargaDash == 0) iniciarDash();
		}
		
		if (framesDash > 0) {
			/* --- Dash --- */
			rastro.add(new Point(getX(), getY()));
			mover(dashDx * VELOCIDADE_DASH, dashDy * VELOCIDADE_DASH);
			framesDash--;
			checkColisionLifepack();
			checkColisionPoder();
			checkColisionArma();
			checkColisionTransition();
		} else if (!isAttacking) {
			/* --- Lógica de Movimentação (8 direções) --- */
			int mxDir = (right ? 1 : 0) - (left ? 1 : 0);
			int myDir = (down ? 1 : 0) - (up ? 1 : 0);
			boolean querCorrer = running && !exausto && (mxDir != 0 || myDir != 0);
			double passo = querCorrer ? speedRunning : normalSpeed;
			atualizarDirecao(mxDir, myDir);
			// Na diagonal anda a mesma distância que em linha reta
			double fator = (mxDir != 0 && myDir != 0) ? Math.sqrt(0.5) : 1;
			moved = mover(mxDir * passo * fator, myDir * passo * fator);
			atualizarFolego(querCorrer && moved);

			/* --- Saída trancada: o velho avisa quando o jogador encosta --- */
			boolean empurrandoSaida =
					(right && World.bloqueadoPelaSaida((int) (x + normalSpeed), this.getY())) ||
					(left && World.bloqueadoPelaSaida((int) (x - normalSpeed), this.getY())) ||
					(up && World.bloqueadoPelaSaida(this.getX(), (int) (y - normalSpeed))) ||
					(down && World.bloqueadoPelaSaida(this.getX(), (int) (y + normalSpeed)));
			if (empurrandoSaida && !encostadoNaSaida && Game.npc != null) {
				Game.npc.falarSaidaBloqueada();
			}
			encostadoNaSaida = empurrandoSaida;

			/* --- Controle de Frames da Animação --- */
			if (moved) {
				frames++;
				if (frames == maxFrames) {
					frames = 0;
					index++;
					if (index > maxIndex) index = 0;
				}
			}

			/* --- Verificação de Colisões e Gatilhos --- */
			checkColisionLifepack();
			checkColisionPoder();
			checkColisionArma();
			checkColisionTransition();

			/* --- Sistema de Lançamento de Poder --- */
			if (Poder) {
				Poder = false;
				if (arma && poder > 0) {
					poder--;
					UI.aprendeuPoder = true;
					int dx = 0, dy = 0;
					if (dir == right_dir) dx = 1;
					else if (dir == left_dir) dx = -1;
					else if (dir == up_dir) dy = -1;
					else if (dir == down_dir) dy = 1;

					PoderUsado p = new PoderUsado(this.getX(), this.getY(), 16, 16, null, dx, dy);
					Game.poder.add(p);
				}
			}

			/* --- Gatilho de Ataque --- */
			if (Atq && arma && !isAttacking) {
				Atq = false;
				isAttacking = true;
				attackFrames = 0;
				attackIndex = 0;
				
				combo++;
				if(combo > 3) {
					combo = 1;
				}
				if(combo == 3) UI.aprendeuAtaque = true;
				comboTimer = 0;
			}
			
			// Se o jogador não está atacando, o tempo do combo começa a correr
			if (!isAttacking && combo > 0) {
			    comboTimer++;
			    if (comboTimer >= MAX_COMBO_TIME) {
			        combo = 0;      // Perdeu o tempo do combo, volta ao início
			        comboTimer = 0;
			    }
			}

		} else {
			/* --- Lógica da Animação de Ataque --- */
			attackFrames++;
			if (attackFrames >= maxAttackFrames) {
				attackFrames = 0;
				attackIndex++;

				if (attackIndex == 2) verificarColisaoAtaque();

				if (attackIndex >= 4) {
					attackIndex = 0;
					isAttacking = false;
				}
			}
		}
		
		/* --- Lógica de parry --- */
		if(canParryCooldown) {
			parryCooldownFrames--;
			if(parryCooldownFrames <= 0) {
				canParryCooldown = false;
				parryCooldownFrames = 0;
			}
		}
		
		if(isParrying) {
			parryFrames++;
			if(parryFrames > 15) {
				isParrying = false;
			}
		}
		
		if (framesDash == 0 && !rastro.isEmpty()) rastro.remove(0);
		else if (rastro.size() > 5) rastro.remove(0);
		
		/* --- Física do knockback --- */
		if (knockbackSpeed > 0.1) {
			mover(knockbackDx * knockbackSpeed, knockbackDy * knockbackSpeed);
			knockbackSpeed *= 0.85;
		}
		updateCamera();

		/* --- Verificação de Morte --- */
		if (vida <= 0) Game.gameState = "game_over";
	}

	/* --- Movimento --- */
	
	// Anda pixel a pixel em cada eixo, então encosta nas paredes e desliza por elas
	private boolean mover(double dx, double dy) {
		double antesX = x, antesY = y;
		int passos = (int) Math.ceil(Math.max(Math.abs(dx), Math.abs(dy)));
		for (int i = 0; i < passos; i++) {
			if (dx != 0 && World.isFree((int) (x + dx / passos), getY(), 0)) x += dx / passos;
			if (dy != 0 && World.isFree(getX(), (int) (y + dy / passos), 0)) y += dy / passos;
		}
		return x != antesX || y != antesY;
	}
	
	// Na diagonal mantém o lado para onde já olhava, se a tecla continua apertada
	private void atualizarDirecao(int dx, int dy) {
		if (dx == 0 && dy == 0) return;
		boolean continua = (dir == right_dir && dx > 0) || (dir == left_dir && dx < 0) ||
				(dir == up_dir && dy < 0) || (dir == down_dir && dy > 0);
		if (!continua) {
			if (dx != 0) dir = dx > 0 ? right_dir : left_dir;
			else dir = dy > 0 ? down_dir : up_dir;
		}
		lastDir = dir;
	}
	
	private void atualizarFolego(boolean correndo) {
		if (correndo) {
			folego--;
			if (folego <= 0) {
				folego = 0;
				exausto = true;
			}
		} else {
			folego = Math.min(FOLEGO_MAX, folego + 1.5);
			if (folego >= FOLEGO_PARA_VOLTAR) exausto = false;
		}
	}
	
	private void iniciarDash() {
		int dx = (right ? 1 : 0) - (left ? 1 : 0);
		int dy = (down ? 1 : 0) - (up ? 1 : 0);
		atualizarDirecao(dx, dy);
		if (dx == 0 && dy == 0) { // parado: vai para onde está olhando
			dx = dir == right_dir ? 1 : dir == left_dir ? -1 : 0;
			dy = dir == down_dir ? 1 : dir == up_dir ? -1 : 0;
		}
		double fator = (dx != 0 && dy != 0) ? Math.sqrt(0.5) : 1;
		dashDx = dx * fator;
		dashDy = dy * fator;
		framesDash = DURACAO_DASH;
		recargaDash = RECARGA_DASH;
		rastro.clear();
		moved = true;
		index = 1;
		isAttacking = false; // o dash cancela o golpe
		attackIndex = 0;
		attackFrames = 0;
		UI.aprendeuDash = true;
	}
	
	/* --- Métodos de Apoio e Combate --- */
	
	// Um pouco maior que o desenho da lâmina e começa no meio do corpo
	private Rectangle areaDoGolpe() {
		if (dir == right_dir) return new Rectangle(getX() + 8, getY() - 3, 26, 22);
		if (dir == left_dir) return new Rectangle(getX() - 18, getY() - 3, 26, 22);
		if (dir == up_dir) return new Rectangle(getX() - 3, getY() - 18, 22, 26);
		return new Rectangle(getX() - 3, getY() + 8, 22, 26);
	}
	
	public void verificarColisaoAtaque() {
		Rectangle area = areaDoGolpe();
		boolean forte = combo >= 3;
		boolean acertou = false;
		for (int i = 0; i < Game.enemies.size(); i++) {
			Enemy en = Game.enemies.get(i);
			if (area.intersects(new Rectangle(en.getX(), en.getY(), en.getWidth(), en.getHeight()))) {
				en.receberGolpe(forte ? 3 : 1, forte);
				acertou = true;
			}
		}
		if (acertou) {
			Game.congelar(forte ? 5 : 2);
			if (forte) Game.tremer(8, 2);
		}
	}
	
	public boolean invulneravel() {
		return framesInvencivel > 0 || framesDash > 0;
	}
	
	// Golpe de um inimigo: tira vida, empurra e deixa invencível por um instante
	public void receberGolpe(int quantidade, double origemX, double origemY) {
		if (invulneravel()) return;
		levarDano(quantidade);
		double angulo = Math.atan2(getY() + 8 - origemY, getX() + 8 - origemX);
		setKnockback(Math.cos(angulo), Math.sin(angulo), 3.0);
		World.gerarParticulas(12, getX() + 8, getY() + 8, Particulas.SANGUE_JOGADOR);
		Game.congelar(4);
		Game.tremer(10, 2);
	}
	
	// Chamado pelo inimigo que teve o golpe aparado
	public void parryCerto() {
		isParrying = false;
		canParryCooldown = false; // acertou: já pode usar de novo
		parryCooldownFrames = 0;
		UI.aprendeuParry = true;
	}
	
	// Usado na cena final
	public BufferedImage getSpriteFrente() {
		return arma ? idlePlayerDownSword[0] : idlePlayerDown[0];
	}
	
	public void levarDano(int quantidade) {
		vida -= quantidade;
		framesSpriteDano = DURACAO_SPRITE_DANO;
		framesInvencivel = DURACAO_INVENCIVEL;
	}
	
	public void setKnockback(double dx, double dy, double speed) {
		this.knockbackDx = dx;
		this.knockbackDy = dy;
		this.knockbackSpeed = speed;
	}

	public void updateCamera() {
		Camera.x = Camera.clamp(this.getX() - (Game.WIDTH / 2), 0, World.WIDTH * 16 - Game.WIDTH);
		Camera.y = Camera.clamp(this.getY() - (Game.HEIGHT / 2), 0, World.HEIGHT * 16 - Game.HEIGHT);
	}

	/* --- Métodos de Colisão com Itens/Ambiente --- */
	public void checkColisionPoder() {
		for (int i = 0; i < Game.entities.size(); i++) {
			Entity e = Game.entities.get(i);
			if (e instanceof Poder) {
				if (Entity.isColidding(this, e)) {
					poder += 5;
					Game.entities.remove(e);
					return;
				}
			}
		}
	}

	public void checkColisionArma() {
		for (int i = 0; i < Game.entities.size(); i++) {
			Entity e = Game.entities.get(i);
			if (e instanceof Arma) {
				if (Entity.isColidding(this, e)) {
					arma = true;
					Game.entities.remove(e);
					return;
				}
			}
		}
	}

	public void checkColisionTransition() {
		for (int i = 0; i < Game.entities.size(); i++) {
			Entity e = Game.entities.get(i);
			if (e instanceof TransitionWall) {
				if (Entity.isColidding(this, e)) {
					if (World.saidaAberta()) {
						Game.CUR_LEVEL++;
						framesDash = 0;
						rastro.clear();
						knockbackSpeed = 0;
						World.restartGame("level" + Game.CUR_LEVEL + ".png", false);
						return;
					}
				}
			}
		}
	}

	public void checkColisionLifepack() {
		for (int i = 0; i < Game.entities.size(); i++) {
			Entity e = Game.entities.get(i);
			if (e instanceof Lifepack) {
				if (Entity.isColidding(this, e)) {
					if (vida < vidamax) {
						vida += 1;
						Game.entities.remove(e);
						return;
					}
				}
			}
		}
	}

	/* --- Sistema de Renderização --- */
	public void render(Graphics g) {
		// Pisca enquanto está invencível
		if (framesInvencivel > 0 && framesSpriteDano == 0 && (framesInvencivel / 4) % 2 == 0) return;
		
		BufferedImage spriteAtual = null;
		BufferedImage[] animaçãoAtual = null;

		if (isAttacking && framesSpriteDano == 0) {
			/* --- Renderizando Ataque (Sistema de Combo) --- */
			BufferedImage[] comboSprites = null;

			// Seleciona o array de sprites baseado no combo e na direção
			if (dir == right_dir) {
				if(combo == 1) comboSprites = attackRight01;
				else if(combo == 2) comboSprites = attackRight02;
				else comboSprites = attackRight03;
				
				g.drawImage(comboSprites[attackIndex], this.getX() - Camera.x, this.getY() - Camera.y, null);
				
			} else if (dir == left_dir) {
				if(combo == 1) comboSprites = attackLeft01;
				else if(combo == 2) comboSprites = attackLeft02;
				else comboSprites = attackLeft03;
				
				// Recua 16 pixels para a espada aparecer na frente (esquerda)
				g.drawImage(comboSprites[attackIndex], this.getX() - 16 - Camera.x, this.getY() - Camera.y, null);
				
			} else if (dir == up_dir) {
				if(combo == 1) comboSprites = attackUp01;
				else if(combo == 2) comboSprites = attackUp02;
				else comboSprites = attackUp03;
				
				// Sobe 16 pixels para a espada aparecer acima
				g.drawImage(comboSprites[attackIndex], this.getX() - Camera.x, this.getY() - 16 - Camera.y, null);
				
			} else if (dir == down_dir) {
				if(combo == 1) comboSprites = attackDown01;
				else if(combo == 2) comboSprites = attackDown02;
				else comboSprites = attackDown03;
				
				g.drawImage(comboSprites[attackIndex], this.getX() - Camera.x, this.getY() - Camera.y, null);
			}
			
		} else {
			/* --- Selecionando Animação de Movimento ou Idle --- */
			if (!moved) {
				if (arma) {
					if (lastDir == right_dir) animaçãoAtual = idlePlayerRightSword;
					else if (lastDir == left_dir) animaçãoAtual = idlePlayerLeftSword;
					else if (lastDir == up_dir) animaçãoAtual = idlePlayerUpSword;
					else animaçãoAtual = idlePlayerDownSword;
				} else {
					if (lastDir == right_dir) animaçãoAtual = idlePlayerRight;
					else if (lastDir == left_dir) animaçãoAtual = idlePlayerLeft;
					else if (lastDir == up_dir) animaçãoAtual = idlePlayerUp;
					else animaçãoAtual = idlePlayerDown;
				}
			} else {
				if (arma) {
					if (dir == right_dir) animaçãoAtual = rightPlayerSword;
					else if (dir == left_dir) animaçãoAtual = leftPlayerSword;
					else if (dir == up_dir) animaçãoAtual = upPlayerSword;
					else animaçãoAtual = downPlayerSword;
				} else {
					if (dir == right_dir) animaçãoAtual = rightPlayer;
					else if (dir == left_dir) animaçãoAtual = leftPlayer;
					else if (dir == up_dir) animaçãoAtual = upPlayer;
					else animaçãoAtual = downPlayer;
				}
			}

			/* --- Aplicando Sprite de Dano ou Sprite da Animação --- */
			if (framesSpriteDano > 0) {
				if (lastDir == right_dir) spriteAtual = danoPlayerRight;
				else if (lastDir == left_dir) spriteAtual = danoPlayerLeft;
				else if (lastDir == up_dir) spriteAtual = danoPlayerUp;
				else spriteAtual = danoPlayerDown;
			} else if (isParrying) {
				if (lastDir == right_dir) spriteAtual = ParryRight;
				else if (lastDir == left_dir) spriteAtual = ParryLeft;
				else if (lastDir == up_dir) spriteAtual = ParryUp;
				else spriteAtual = ParryDown;
			}
			else {
				spriteAtual = animaçãoAtual[index];
			}

			/* --- Rastro do dash --- */
			if (!rastro.isEmpty()) {
				Graphics2D g2 = (Graphics2D) g;
				Composite original = g2.getComposite();
				for (int i = 0; i < rastro.size(); i++) {
					g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.12f + 0.08f * i));
					g2.drawImage(spriteAtual, rastro.get(i).x - Camera.x, rastro.get(i).y - Camera.y, null);
				}
				g2.setComposite(original);
			}

			g.drawImage(spriteAtual, this.getX() - Camera.x, this.getY() - Camera.y, null);
		}
	}
}