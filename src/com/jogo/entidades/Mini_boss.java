package com.jogo.entidades;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import com.jogo.main.Game;
import com.jogo.world.AStar;
import com.jogo.world.Camera;
import com.jogo.world.Vector2i;
import com.jogo.world.World;

public class Mini_boss extends Enemy {
	
	// Vida, velocidade, dano, ataque e knockback são os campos herdados de Enemy.
	// Não declare de novo aqui: os golpes do jogador alteram os campos de Enemy.
	
	/* --- Sprites --- */ 
	public BufferedImage[] rightMBoss, leftMBoss, upMBoss, downMBoss;
	private BufferedImage[] MBossAttackRight, MBossAttackLeft, MBossAttackUp, MBossAttackDown;
	public static BufferedImage MBossBranco, MBossMorto;
	
	public Mini_boss(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, sprite);
		
		/* --- Atributos próprios do mini-boss --- */
		life = 30;
		speed = 0.8; // Um pouco mais lento por ser pesado
		maxFrames = 15;
		maxIndex = 3;
		maskx = 4; masky = 4; maskw = 24; maskh = 28;
		
		/* --- Inicialização de Sprites de Movimento (32x32) --- */
		rightMBoss = new BufferedImage[4];
		leftMBoss = new BufferedImage[4];
		upMBoss = new BufferedImage[4];
		downMBoss = new BufferedImage[4];
		
		for(int i = 0; i < 4; i++) {
			rightMBoss[i] = Game.spritesheet_Inimigo02.getSprite(128 + (i*32), 32, 32, 32);
			leftMBoss[i] = Game.spritesheet_Inimigo02.getSprite(128 + (i*32), 0, 32, 32);
			upMBoss[i] = Game.spritesheet_Inimigo02.getSprite(0 + (i*32), 32, 32, 32);
			downMBoss[i] = Game.spritesheet_Inimigo02.getSprite(0 + (i*32), 0, 32, 32);
		}
		
		/* --- Inicialização de Sprites de Ataque (Tamanhos variados) --- */
		MBossAttackRight = new BufferedImage[4];
		MBossAttackLeft = new BufferedImage[4];
		MBossAttackUp = new BufferedImage[4];
		MBossAttackDown = new BufferedImage[4];
		
		for(int i = 0; i < 4; i++) {
			// Laterais: 48x32
			MBossAttackRight[i] = Game.spritesheet_Inimigo02.getSprite(0 + (i*48), 96, 48, 32);
			MBossAttackLeft[i] = Game.spritesheet_Inimigo02.getSprite(0 + (i*48), 64, 48, 32);
			// Cima/Baixo: 32x48
			MBossAttackUp[i] = Game.spritesheet_Inimigo02.getSprite(192 + (i*32), 112, 32, 48);
			MBossAttackDown[i] = Game.spritesheet_Inimigo02.getSprite(192 + (i*32), 64, 32, 48);
		}
		
		MBossBranco = Game.spritesheet_Inimigo02.getSprite(256, 0, 32, 32);
		MBossMorto = Game.spritesheet_Inimigo02.getSprite(256, 32, 32, 32);
	}
	
	public void tick() {
		if(!dano) {
			if (!isAttacking) {
				/* --- Perseguição e IA --- */
				if (this.calculateDistance(this.getX(), this.getY(), Game.player.getX(), Game.player.getY()) < 150) {
					if (!this.isColiddingWhithPlayer()) {
						timerPath++;
						if (path == null || path.size() == 0 || timerPath >= 30) {
							Vector2i start = new Vector2i((int) (x / 16), (int) (y / 16));
							Vector2i end = new Vector2i((int) ((Game.player.getX() + 8) / 16), (int) ((Game.player.getY() + 8) / 16));
							path = AStar.findPath(Game.world, start, end);
							timerPath = 0;
						}
						if (path != null && path.size() > 0) { followPath(path); }
					} else {
						virarParaJogador();
						isAttacking = true;
						attackIndex = 0;
						attackFrames = 0;
					}
				}

				/* --- Animação de Movimento --- */
				frames++;
				if (frames >= maxFrames) {
					frames = 0; index++;
					if (index > maxIndex) index = 0;
				}
			} else {
				/* --- Lógica de Animação de Ataque --- */
				attackFrames++;
				if (attackFrames >= maxAttackFrames) {
					attackFrames = 0;
					attackIndex++;
					if (attackIndex == 2) { verificarColisaoAtaqueInimigo(); }
					if (attackIndex >= 4) { attackIndex = 0; isAttacking = false; }
				}
			}
		} else {
			/* --- Estado de Dano e Knockback --- */
			this.damageCurrent++;
			if (this.damageCurrent >= damageFrames) { this.damageCurrent = 0; this.dano = false; }
			if (knockbackSpeed > 0) {
				if (World.isFree((int)(x + (knockbackDx * knockbackSpeed)), (int)y, 0)) x += knockbackDx * knockbackSpeed;
				if (World.isFree((int)x, (int)(y + (knockbackDy * knockbackSpeed)), 0)) y += knockbackDy * knockbackSpeed;
				knockbackSpeed *= 0.8;
			}
		}
		
		collidingBullet();
		if (life <= 0) { this.morto(); }
	}
	
	// Ataca na direção em que o jogador está, não na direção em que andava
	private void virarParaJogador() {
		int dx = (Game.player.getX() + 8) - (getX() + 16);
		int dy = (Game.player.getY() + 8) - (getY() + 16);
		if (Math.abs(dx) > Math.abs(dy)) dir = dx > 0 ? right_dir : left_dir;
		else dir = dy > 0 ? down_dir : up_dir;
	}
	
	// Cada projétil acerta o boss uma vez só e é destruído
	public void collidingBullet() {
		for (int i = 0; i < Game.poder.size(); i++) {
			PoderUsado p = Game.poder.get(i);
			if (Entity.isColidding(this, p)) {
				life -= 5;
				dano = true;
				World.gerarParticulas(20, getX() + 16, getY() + 16);
				Game.poder.remove(p);
				return;
			}
		}
	}
	
	// Pesado demais para ser arrastado pelo poder
	public void setArraste(double dx, double dy, double spd) {}
	
	public void verificarColisaoAtaqueInimigo() {
	    Rectangle attackMask = null;
	    // Ajuste das máscaras para o tamanho dos sprites de ataque (48x32 ou 32x48)
	    if (dir == right_dir) attackMask = new Rectangle(getX(), getY(), 48, 32);
	    else if (dir == left_dir) attackMask = new Rectangle(getX() - 16, getY(), 48, 32);
	    else if (dir == up_dir) attackMask = new Rectangle(getX(), getY() - 16, 32, 48);
	    else if (dir == down_dir) attackMask = new Rectangle(getX(), getY(), 32, 48);

	    if (attackMask != null && attackMask.intersects(new Rectangle(Game.player.getX(), Game.player.getY(), 16, 16))) {
	        if (Game.player.isParrying) {
	            this.dano = true;
	            double angle = Math.atan2(getY() - Game.player.getY(), getX() - Game.player.getX());
	            this.knockbackDx = Math.cos(angle);
                this.knockbackDy = Math.sin(angle);
                this.knockbackSpeed = 2.0;
	            
	            Game.player.setKnockback(Math.cos(angle + Math.PI), Math.sin(angle + Math.PI), 1.0);
	            World.gerarParticulas(15, Game.player.getX() + 8, Game.player.getY() + 8);
	            this.isAttacking = false; 
	            Game.player.isParrying = false;
	        } else if (!Game.player.dano) { 
	            Game.player.levarDano(1);
	            World.gerarParticulas(5, Game.player.getX() + 8, Game.player.getY() + 8);
	        }
	    }
	}
	
	public void morto() {
		Game.enemies.remove(this);
		Game.entities.remove(this);
		Game.entities.add(new Entity(this.getX(), this.getY(), 32, 32, MBossMorto));
	}

	public void render(Graphics g) {
		BufferedImage currentSprite = null;
		int renderX = this.getX() - Camera.x;
		int renderY = this.getY() - Camera.y;

		if (!isAttacking) {
			if (dir == right_dir) currentSprite = rightMBoss[index];
			else if (dir == left_dir) currentSprite = leftMBoss[index];
			else if (dir == up_dir) currentSprite = upMBoss[index];
			else if (dir == down_dir) currentSprite = downMBoss[index];
			
			if (dano) { g.drawImage(MBossBranco, renderX, renderY, 32, 32, null); } 
			else { g.drawImage(currentSprite, renderX, renderY, 32, 32, null); }
		} else {
			if (dir == right_dir) {
				currentSprite = MBossAttackRight[attackIndex];
			} else if (dir == left_dir) { 
				currentSprite = MBossAttackLeft[attackIndex]; renderX -= 16; 
			} else if (dir == up_dir) { 
				currentSprite = MBossAttackUp[attackIndex]; renderY -= 16; 
			} else if (dir == down_dir) { 
				currentSprite = MBossAttackDown[attackIndex]; 
			}

			if (dano) { g.drawImage(MBossBranco, this.getX() - Camera.x, this.getY() - Camera.y, 32, 32, null); } 
			else { g.drawImage(currentSprite, renderX, renderY, null); }
		}
	}
}