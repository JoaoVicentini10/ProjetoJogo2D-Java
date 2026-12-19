package com.jogo.entidades;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;

import com.jogo.graficos.Sprites;
import com.jogo.main.Game;
import com.jogo.world.AStar;
import com.jogo.world.Camera;
import com.jogo.world.Node;
import com.jogo.world.Vector2i;
import com.jogo.world.World;

public class Enemy extends Entity {

	/* --- Atributos de Status e Física --- */
	public int life = 5;
	private double speed = 1;
	private double knockbackDx = 0, knockbackDy = 0, knockbackSpeed = 0;
	
	/* --- Direções --- */
	public int right_dir = 0, left_dir = 1, up_dir = 2, down_dir = 3;
	public int dir = down_dir;

	/* --- Variáveis de Animação e Máscara de Colisão --- */
	private int frames = 0, maxFrames = 20, index = 0, maxIndex = 1;
	private int maskx = 4, masky = 2, maskw = 8, maskh = 12;
	
	/* --- Variáveis de Ataque --- */
	public boolean isAttacking = false;
	private int attackFrames = 0, maxAttackFrames = 10, attackIndex = 0;
	
	/* --- Sprites --- */ 
	public static BufferedImage ENEMY_EN = null;
	public BufferedImage[] rightEnemy, leftEnemy, upEnemy, downEnemy;
	private BufferedImage[] enemyAttackRight, enemyAttackLeft, enemyAttackUp, enemyAttackDown;
	private BufferedImage enemyBranco;
	private BufferedImage enemyMorto;
	private BufferedImage ATENÇÃO;

	/* --- Estados de Dano e Stun --- */
	public boolean dano = false;
	private int damageFrames = 15; 
	private int damageCurrent = 0;
	
	private boolean sendoArrastado = false;
	private double arrasteDx, arrasteDy, arrasteSpd;

	/* --- Inteligência Artificial --- */
	protected List<Node> path;
	private int timerPath = 0;

	public Enemy(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, null);
		
		/* --- Inicialização de Sprites de Movimento --- */
		rightEnemy = new BufferedImage[2];
		leftEnemy = new BufferedImage[2];
		upEnemy = new BufferedImage[2];
		downEnemy = new BufferedImage[2];
		
		for(int i = 0; i < 2; i++) {
			rightEnemy[i] = Game.spritesheet_Inimigo01.getSprite(0 + (i*16), 48, 16, 16);
			leftEnemy[i] = Game.spritesheet_Inimigo01.getSprite(0 + (i*16), 32, 16, 16);
			upEnemy[i] = Game.spritesheet_Inimigo01.getSprite(0 + (i*16), 16, 16, 16);
			downEnemy[i] = Game.spritesheet_Inimigo01.getSprite(0 + (i*16), 0, 16, 16);
		}

		/* --- Inicialização de Sprites de Ataque (Lógica de 4 frames com 2 desenhos) --- */
		enemyAttackRight = new BufferedImage[4];
		enemyAttackLeft = new BufferedImage[4];
		enemyAttackUp = new BufferedImage[4];
		enemyAttackDown = new BufferedImage[4];
		
		for(int i = 0; i < 4; i++) {
			if(i < 2) { // Primeiros 2 frames (Preparação)
				enemyAttackRight[i] = Game.spritesheet_Inimigo01.getSprite(32, 48, 32, 16);
				enemyAttackLeft[i] = Game.spritesheet_Inimigo01.getSprite(32, 32, 32, 16);
				enemyAttackUp[i] = Game.spritesheet_Inimigo01.getSprite(64, 0, 16, 32);
				enemyAttackDown[i] = Game.spritesheet_Inimigo01.getSprite(32, 0, 16, 32);
			} else { // Últimos 2 frames (Impacto)
				enemyAttackRight[i] = Game.spritesheet_Inimigo01.getSprite(64, 48, 32, 16);
				enemyAttackLeft[i] = Game.spritesheet_Inimigo01.getSprite(64, 32, 32, 16);
				enemyAttackUp[i] = Game.spritesheet_Inimigo01.getSprite(80, 0, 16, 32);
				enemyAttackDown[i] = Game.spritesheet_Inimigo01.getSprite(48, 0, 16, 32);
			}
		}
		
		enemyBranco = Game.spritesheet_Inimigo01.getSprite(96, 0, 16, 16);
		enemyMorto = Game.spritesheet_Inimigo01.getSprite(112, 0, 16, 16);
		ATENÇÃO = Game.spritesheet_Inimigo01.getSprite(96, 16, 16, 16);
	}

	/* --- Sistema de Lógica --- */
	public void tick() {
		if (sendoArrastado) {
			if (World.isFree((int)(x + (arrasteDx * arrasteSpd)), (int)(y + (arrasteDy * arrasteSpd)), 0)) {
				x += arrasteDx * arrasteSpd;
				y += arrasteDy * arrasteSpd;
			} else { sendoArrastado = false; }
		} else if (!dano) {
			if (!isAttacking) {
				/* --- Perseguição e IA --- */
				if (this.calculateDistance(this.getX(), this.getY(), Game.player.getX(), Game.player.getY()) < 100) {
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
						// Gatilho de Ataque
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
				knockbackSpeed *= 0.9;
			}
		}

		collidingBullet();
		if (life <= 0) { this.morto(); }
	}

	/* --- Navegação e Combate --- */

	public void followPath(List<Node> path) {
	    if (path != null && path.size() > 0) {
	        Vector2i target = path.get(path.size() - 1).tile;
	        int xTarget = target.x * 16;
	        int yTarget = target.y * 16;

	        // --- Lógica de Estabilização de Sprite ---
	        if (Math.abs(x - xTarget) > 1.0) {
	            if (x < xTarget) dir = right_dir;
	            else if (x > xTarget) dir = left_dir;
	        }
	        
	        // Prioridade vertical: só muda se a horizontal estiver quase alinhada
	        if (Math.abs(y - yTarget) > 1.0) {
	            if (y < yTarget) dir = down_dir;
	            else if (y > yTarget) dir = up_dir;
	        }

	        // --- Movimentação Suave ---
	        if (x < xTarget) x += speed;
	        else if (x > xTarget) x -= speed;

	        if (y < yTarget) y += speed;
	        else if (y > yTarget) y -= speed;

	        // Verifica se chegou no tile para remover da lista
	        if (Math.abs(x - xTarget) < speed && Math.abs(y - yTarget) < speed) {
	            x = xTarget; // Snap para o centro do tile
	            y = yTarget;
	            path.remove(path.size() - 1);
	        }
	    }
	}

	public void verificarColisaoAtaqueInimigo() {
	    Rectangle attackMask = null;
	    if (dir == right_dir) attackMask = new Rectangle(getX(), getY(), 32, 16);
	    else if (dir == left_dir) attackMask = new Rectangle(getX() - 16, getY(), 32, 16);
	    else if (dir == up_dir) attackMask = new Rectangle(getX(), getY() - 16, 16, 32);
	    else if (dir == down_dir) attackMask = new Rectangle(getX(), getY(), 16, 32);

	    if (attackMask != null && attackMask.intersects(new Rectangle(Game.player.getX(), Game.player.getY(), 16, 16))) {
	        
	        // --- LOGICA DO PARRY ---
	        if (Game.player.isParrying) {
	            // Sucesso! O inimigo sofre o impacto do próprio golpe
	            this.dano = true;
	            
	            // Empurra o inimigo para trás 
	            double angle = Math.atan2(getY() - Game.player.getY(), getX() - Game.player.getX());
	            this.setKnockback(Math.cos(angle), Math.sin(angle), 4.0);
	            
	            Game.player.setKnockback(Math.cos(angle + Math.PI), Math.sin(angle + Math.PI), 1.0);
	            
	            // Efeito visual e cancela o ataque do inimigo
	            World.gerarParticulas(15, Game.player.getX() + 8, Game.player.getY() + 8);
	            this.isAttacking = false; 
	            Game.player.isParrying = false; // Consome o parry
	            
	            
	        } else if (!Game.player.dano) { 
	            Game.player.vida -= 1;
	            Game.player.dano = true;
	            World.gerarParticulas(5, Game.player.getX() + 8, Game.player.getY() + 8);
	        }
	    }
	}

	public void collidingBullet() {
		for (int i = 0; i < Game.poder.size(); i++) {
			Entity e = Game.poder.get(i);
			if (e instanceof PoderUsado && Entity.isColidding(this, e)) {
				PoderUsado p = (PoderUsado) e;
				this.setArraste(p.getDx(), p.getDy(), p.getSpd());
				this.life -= 5; return;
			}
		}
		for (int i = 0; i < Game.atq.size(); i++) {
			Entity e = Game.atq.get(i);
			if (e instanceof PoderBasico && Entity.isColidding(this, e)) {
				dano = true; life -= 1;
				double angle = Math.atan2(this.getY() - Game.player.getY(), this.getX() - Game.player.getX());
				this.knockbackDx = Math.cos(angle);
				this.knockbackDy = Math.sin(angle);
				this.knockbackSpeed = 2;
				World.gerarParticulas(5, getX() + 8, getY() + 8);
				return;
			}
		}
	}
	
	/* --- "Construtores" do Arraste e do Knockback --- */
	public void setArraste(double dx, double dy, double spd) {
	    this.sendoArrastado = true;
	    this.arrasteDx = dx;
	    this.arrasteDy = dy;
	    this.arrasteSpd = spd;
	    this.dano = true;
	}
	
	public void setKnockback(double dx, double dy, double speed) {
	    this.knockbackDx = dx;
	    this.knockbackDy = dy;
	    this.knockbackSpeed = speed;
	    this.dano = true;
	}


	public void morto() {
		Game.enemies.remove(this);
		Game.entities.remove(this);
		Game.entities.add(new Entity(this.getX(), this.getY(), 16, 16, enemyMorto));
		int chance = Game.rand.nextInt(100);
		if(chance <= 20) Game.entities.add(new Poder(getX(), getY(), 16, 16, Sprites.PODER_EN));
		else if(chance <= 40) Game.entities.add(new Lifepack(getX(), getY(), 16, 16, Sprites.LIFEPACK_EN));
	}

	/* --- Hitbox e Render --- */

	public boolean isColiddingWhithPlayer() {
		return new Rectangle(getX() + maskx, getY() + masky, maskw, maskh).intersects(new Rectangle(Game.player.getX(), Game.player.getY(), 16, 16));
	}

	public void render(Graphics g) {
		BufferedImage currentSprite = null;
		int renderX = this.getX() - Camera.x;
		int renderY = this.getY() - Camera.y;

		if (!isAttacking) {
			if (dir == right_dir) currentSprite = rightEnemy[index];
			else if (dir == left_dir) currentSprite = leftEnemy[index];
			else if (dir == up_dir) currentSprite = upEnemy[index];
			else if (dir == down_dir) currentSprite = downEnemy[index];
		} else {
			if (dir == right_dir) currentSprite = enemyAttackRight[attackIndex];
			else if (dir == left_dir) { currentSprite = enemyAttackLeft[attackIndex]; renderX -= 16; }
			else if (dir == up_dir) { currentSprite = enemyAttackUp[attackIndex]; renderY -= 16; }
			else if (dir == down_dir) currentSprite = enemyAttackDown[attackIndex];
		}

		if (dano) { g.drawImage(enemyBranco, getX() - Camera.x, getY() - Camera.y, null); } 
		else { g.drawImage(currentSprite, renderX, renderY, null); }
		if(currentSprite == enemyAttackRight[0] || currentSprite == enemyAttackRight[1] ||
				currentSprite == enemyAttackLeft[0] || currentSprite == enemyAttackLeft[1] ||
				currentSprite == enemyAttackUp[0] || currentSprite == enemyAttackUp[1] ||
				currentSprite == enemyAttackDown[0] || currentSprite == enemyAttackDown[1]) {
			g.drawImage(ATENÇÃO, (this.getX() - Camera.x), (this.getY() - Camera.y) - 16, 16, 16, null);
		}
	}
}