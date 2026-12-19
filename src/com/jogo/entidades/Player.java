package com.jogo.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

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
	public double speed = 1.4;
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
	public boolean dano = false;
	private int framesDano = 0;
	public int vida = 5;
	public int vidamax = 5;
	private static final int DURACAO_SPRITE_DANO = 10;
	private int framesSpriteDano = 0; // quanto falta mostrando o sprite de dano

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

	/* --- Sistema de Pulo (Eixo Z) --- */
	public boolean jump = false;
	public boolean isJumping = false;
	public int z = 0;
	public int jumpFrames = 20, jumpCur = 0;
	public boolean jumpUp = false, jumpDown = false;
	public int jumpSpd = 1;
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
		if (!arma) Atq = false; // sem a katana, o ataque não fica guardado para depois
		
		if (!isAttacking) {
			/* --- Lógica de Pulo --- */
			if (jump) {
				if (!isJumping) {
					isJumping = true;
					jumpUp = true;
					jumpCur = 0;
				}
				jump = false;
			}

			if (isJumping) {
				if (jumpUp) {
					jumpCur += 2;
					if (jumpCur >= jumpFrames) {
						jumpUp = false;
						jumpDown = true;
					}
				} else if (jumpDown) {
					jumpCur -= 2;
					if (jumpCur <= 0) {
						jumpCur = 0;
						isJumping = false;
						jumpDown = false;
					}
				}
				z = jumpCur;
			}

			/* --- Lógica de Movimentação --- */
			moved = false;

			if (right && World.isFree((int) (x + speed), this.getY(), z)) {
				moved = true;
				dir = right_dir;
				lastDir = right_dir;
				x += (running ? speedRunning : speed);
			} else if (left && World.isFree((int) (x - speed), this.getY(), z)) {
				moved = true;
				dir = left_dir;
				lastDir = left_dir;
				x -= (running ? speedRunning : speed);
			} else if (up && World.isFree(this.getX(), (int) (y - speed), z)) {
				moved = true;
				dir = up_dir;
				lastDir = up_dir;
				y -= (running ? speedRunning : speed);
			} else if (down && World.isFree(this.getX(), (int) (y + speed), z)) {
				moved = true;
				dir = down_dir;
				lastDir = down_dir;
				y += (running ? speedRunning : speed);
			}

			/* --- Saída trancada: o velho avisa quando o jogador encosta --- */
			boolean empurrandoSaida =
					(right && World.bloqueadoPelaSaida((int) (x + speed), this.getY())) ||
					(left && World.bloqueadoPelaSaida((int) (x - speed), this.getY())) ||
					(up && World.bloqueadoPelaSaida(this.getX(), (int) (y - speed))) ||
					(down && World.bloqueadoPelaSaida(this.getX(), (int) (y + speed)));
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
			updateCamera();

			/* --- Sistema de Dano Recebido --- */
			if (dano) {
				this.framesDano++;
				if (this.framesDano == 5) {
					this.framesDano = 0;
					dano = false;
				}
			}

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
		
		/* --- Fisica do kcnockback --- */
		if (knockbackSpeed > 0) {
		    if (World.isFree((int)(x + (knockbackDx * knockbackSpeed)), (int)y, z)) x += knockbackDx * knockbackSpeed;
		    if (World.isFree((int)x, (int)(y + (knockbackDy * knockbackSpeed)), z)) y += knockbackDy * knockbackSpeed;
		    knockbackSpeed *= 0.9;
		}

		/* --- Verificação de Morte --- */
		if (vida <= 0) Game.gameState = "game_over";
	}

	/* --- Métodos de Apoio e Combate --- */
	public void verificarColisaoAtaque() {
		int ox = 0, oy = 0;
		if (dir == right_dir) ox = 16;
		else if (dir == left_dir) ox = -16;
		else if (dir == up_dir) oy = -16;
		else if (dir == down_dir) oy = 16;

		java.awt.Rectangle hitbox = new java.awt.Rectangle(this.getX() + ox, this.getY() + oy, 16, 16);

		for (int i = 0; i < Game.enemies.size(); i++) {
			Enemy en = Game.enemies.get(i);
			if (hitbox.intersects(new java.awt.Rectangle(en.getX(), en.getY(), en.getWidth(), en.getHeight()))) {
				if(combo < 3) {
					en.life -= 1;
					en.dano = true;
					World.gerarParticulas(20, en.getX(), en.getY());
				}else {
					en.life -= 3;
					en.dano = true;
					World.gerarParticulas(40, en.getX(), en.getY());
					
					double angle = Math.atan2(en.getY() - y, en.getX() - x);
	                en.setKnockback(Math.cos(angle), Math.sin(angle), 4.0);
				}
			}
		}
	}
	
	// Usado na cena final
	public BufferedImage getSpriteFrente() {
		return arma ? idlePlayerDownSword[0] : idlePlayerDown[0];
	}
	
	public void levarDano(int quantidade) {
		vida -= quantidade;
		dano = true;
		framesSpriteDano = DURACAO_SPRITE_DANO;
	}
	
	public void setKnockback(double dx, double dy, double speed) {
	    this.knockbackDx = dx;
	    this.knockbackDy = dy;
	    this.knockbackSpeed = speed;
	    // Opcional: deixar o player invulnerável por instantes
	    this.dano = true; 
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
					if (Game.enemies.size() == 0) {
						Game.CUR_LEVEL++;
						if (Game.CUR_LEVEL > Game.MAX_LEVEL) Game.CUR_LEVEL = 1;
						World.restartGame("level" + Game.CUR_LEVEL + ".png", false);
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
				
				g.drawImage(comboSprites[attackIndex], this.getX() - Camera.x, this.getY() - Camera.y - z, null);
				
			} else if (dir == left_dir) {
				if(combo == 1) comboSprites = attackLeft01;
				else if(combo == 2) comboSprites = attackLeft02;
				else comboSprites = attackLeft03;
				
				// Recua 16 pixels para a espada aparecer na frente (esquerda)
				g.drawImage(comboSprites[attackIndex], this.getX() - 16 - Camera.x, this.getY() - Camera.y - z, null);
				
			} else if (dir == up_dir) {
				if(combo == 1) comboSprites = attackUp01;
				else if(combo == 2) comboSprites = attackUp02;
				else comboSprites = attackUp03;
				
				// Sobe 16 pixels para a espada aparecer acima
				g.drawImage(comboSprites[attackIndex], this.getX() - Camera.x, this.getY() - 16 - Camera.y - z, null);
				
			} else if (dir == down_dir) {
				if(combo == 1) comboSprites = attackDown01;
				else if(combo == 2) comboSprites = attackDown02;
				else comboSprites = attackDown03;
				
				g.drawImage(comboSprites[attackIndex], this.getX() - Camera.x, this.getY() - Camera.y - z, null);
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

			g.drawImage(spriteAtual, this.getX() - Camera.x, this.getY() - Camera.y - z, null);

			/* --- Efeito Visual: Sombra do Pulo --- */
			if (isJumping) {
				Graphics2D g2 = (Graphics2D) g;
				g2.setColor(new Color(0, 0, 0, 100));
				if (jumpCur <= 10) g2.fillOval(this.getX() - Camera.x + 3, this.getY() - Camera.y + 14, 8, 4);
				else g2.fillOval(this.getX() - Camera.x, this.getY() - Camera.y + 14, 14, 6);
			}
		}
	}
}