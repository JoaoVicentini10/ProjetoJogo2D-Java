package com.jogo.entidades;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;

import com.jogo.main.Game;
import com.jogo.world.AStar;
import com.jogo.world.Camera;
import com.jogo.world.Node;
import com.jogo.world.Vector2i;
import com.jogo.world.World;

public class Mini_boss extends Enemy {
	
	/* --- Atributos de Status e Física --- */
	public int life = 30;
	private double speed = 0.8; // Um pouco mais lento por ser pesado
	private double knockbackDx = 0, knockbackDy = 0, knockbackSpeed = 0;
	
	/* --- Direções --- */
	// Usamos as mesmas do Enemy para manter compatibilidade
	
	/* --- Variáveis de Animação e Máscara de Colisão --- */
	private int frames = 0, maxFrames = 15, index = 0, maxIndex = 3; 
	private int maskx = 4, masky = 4, maskw = 24, maskh = 28;
	
	/* --- Variáveis de Ataque --- */
	public boolean isAttacking = false;
	private int attackFrames = 0, maxAttackFrames = 10, attackIndex = 0;
	
	/* --- Sprites --- */ 
	public BufferedImage[] rightMBoss, leftMBoss, upMBoss, downMBoss;
	private BufferedImage[] MBossAttackRight, MBossAttackLeft, MBossAttackUp, MBossAttackDown;
	public static BufferedImage MBossBranco, MBossMorto;
	
	/* --- Estados de Dano e Stun --- */
	public boolean dano = false;
	private int damageFrames = 15; 
	private int damageCurrent = 0;

	/* --- Inteligência Artificial --- */
	protected List<Node> path;
	private int timerPath = 0;

	public Mini_boss(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, sprite);
		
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
			MBossAttackRight[i] = Game.spritesheet_Inimigo02.getSprite(0 + (i*48), 64, 48, 32);
			MBossAttackLeft[i] = Game.spritesheet_Inimigo02.getSprite(0 + (i*48), 96, 48, 32);
			// Cima/Baixo: 32x48
			MBossAttackUp[i] = Game.spritesheet_Inimigo02.getSprite(192 + (i*32), 64, 32, 48); 
			MBossAttackDown[i] = Game.spritesheet_Inimigo02.getSprite(0 + (i*32), 128, 32, 48);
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
	            Game.player.vida -= 1;
	            Game.player.dano = true;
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