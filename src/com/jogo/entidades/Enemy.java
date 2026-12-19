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
	protected double speed = 1;
	protected double knockbackDx = 0, knockbackDy = 0, knockbackSpeed = 0;
	
	/* --- Direções --- */
	public int right_dir = 0, left_dir = 1, up_dir = 2, down_dir = 3;
	public int dir = down_dir;

	/* --- Variáveis de Animação e Máscara de Colisão --- */
	protected int frames = 0, maxFrames = 20, index = 0, maxIndex = 1;
	protected int maskx = 4, masky = 2, maskw = 8, maskh = 12;
	
	/* --- Variáveis de Ataque --- */
	public boolean isAttacking = false;
	protected int attackFrames = 0, maxAttackFrames = 10, attackIndex = 0;
	
	/* --- Sprites --- */ 
	public static BufferedImage ENEMY_EN = null;
	public BufferedImage[] rightEnemy, leftEnemy, upEnemy, downEnemy;
	private BufferedImage[] enemyAttackRight, enemyAttackLeft, enemyAttackUp, enemyAttackDown;
	private BufferedImage enemyBranco;
	private BufferedImage enemyMorto;
	protected BufferedImage ATENÇÃO;

	/* --- Estados de Dano e Stun --- */
	public boolean dano = false;
	protected int damageFrames = 15; 
	protected int damageCurrent = 0;
	protected int framesBranco = 0; // clarão branco ao apanhar
	private PoderUsado projetil = null; // poder que está arrastando o inimigo

	/* --- Ritmo do combate (em frames, 60 = 1 segundo) --- */
	protected int esperaDepoisDoAtaque = 60; // descanso depois de cada golpe
	protected int esperaAtaque = 0;
	protected int duracaoAtordoado = 100;    // quanto fica tonto depois de um parry
	public int atordoado = 0;

	/* --- Postura: depois de ser interrompido algumas vezes, aguenta os golpes sem parar --- */
	protected int maxInterrupcoes = 2;
	protected int duracaoPostura = 90;
	protected int framesPostura = 0;
	private int interrupcoes = 0;
	private int framesSemApanhar = 0;

	/* --- Patrulha --- */
	private static final int RAIO_PATRULHA = 40;
	private double origemX, origemY;
	private int passosPatrulha = 0, esperaPatrulha = 0;

	/* --- Inteligência Artificial --- */
	protected List<Node> path;
	protected int timerPath = 30;
	protected int distanciaPerseguir = 100;

	public Enemy(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, null);
		origemX = x;
		origemY = y;
		esperaPatrulha = Game.rand.nextInt(120);
		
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
		if (framesBranco > 0) framesBranco--;
		if (framesPostura > 0) framesPostura--;
		if (++framesSemApanhar > 60) interrupcoes = 0;
		aplicarKnockback();

		if (projetil != null) {
			serArrastado();
		} else if (atordoado > 0) {
			atordoado--;
		} else if (dano) {
			damageCurrent++;
			if (damageCurrent >= damageFrames) { damageCurrent = 0; dano = false; }
		} else if (isAttacking) {
			atacar();
		} else {
			if (esperaAtaque > 0) esperaAtaque--; // descansando: é a hora de contra-atacar
			else pensar();
			animar();
		}

		if (projetil == null) separarDosOutros();
		collidingBullet();
		if (life <= 0) { this.morto(); }
	}

	/* --- Decide o que fazer: perseguir, atacar ou patrulhar --- */
	protected void pensar() {
		if (distanciaDoJogador() >= distanciaPerseguir) {
			patrulhar();
			return;
		}
		origemX = x;
		origemY = y;
		if (isColiddingWhithPlayer()) {
			virarParaJogador();
			isAttacking = true;
			attackIndex = 0;
			attackFrames = 0;
			return;
		}
		timerPath++;
		if (timerPath >= 30 || (path != null && path.isEmpty())) {
			Vector2i start = new Vector2i((int) (x / 16), (int) (y / 16));
			Vector2i end = new Vector2i((Game.player.getX() + 8) / 16, (Game.player.getY() + 8) / 16);
			path = AStar.findPath(Game.world, start, end);
			timerPath = 0;
		}
		followPath(path);
	}

	protected void animar() {
		frames++;
		if (frames >= maxFrames) {
			frames = 0; index++;
			if (index > maxIndex) index = 0;
		}
	}

	private void atacar() {
		attackFrames++;
		if (attackFrames < maxAttackFrames) return;
		attackFrames = 0;
		attackIndex++;
		if (attackIndex == 2) { verificarColisaoAtaqueInimigo(); }
		if (attackIndex >= 4) {
			attackIndex = 0;
			isAttacking = false;
			esperaAtaque = esperaDepoisDoAtaque;
		}
	}

	// Anda devagar em volta de onde estava, com pausas
	protected void patrulhar() {
		if (esperaPatrulha > 0) { esperaPatrulha--; return; }
		if (passosPatrulha <= 0) {
			dir = Game.rand.nextInt(4);
			passosPatrulha = 30 + Game.rand.nextInt(50);
		}
		double passo = speed * 0.4;
		double nx = x + (dir == right_dir ? passo : dir == left_dir ? -passo : 0);
		double ny = y + (dir == down_dir ? passo : dir == up_dir ? -passo : 0);
		if (livre(nx, ny) && Math.abs(nx - origemX) <= RAIO_PATRULHA && Math.abs(ny - origemY) <= RAIO_PATRULHA) {
			x = nx;
			y = ny;
			passosPatrulha--;
		} else {
			passosPatrulha = 0;
		}
		if (passosPatrulha <= 0) esperaPatrulha = 60 + Game.rand.nextInt(120);
	}

	// Empurra de leve quem está em cima de outro inimigo
	protected void separarDosOutros() {
		for (int i = 0; i < Game.enemies.size(); i++) {
			Enemy outro = Game.enemies.get(i);
			if (outro == this) continue;
			double dx = centroX() - outro.centroX();
			double dy = centroY() - outro.centroY();
			double dist = Math.sqrt(dx * dx + dy * dy);
			if (dist >= (getWidth() + outro.getWidth()) * 0.45) continue;
			if (dist < 0.1) { dx = hashCode() < outro.hashCode() ? -1 : 1; dy = 0; dist = 1; }
			double px = dx / dist * 0.7, py = dy / dist * 0.7;
			if (livre(x + px, y)) x += px;
			if (livre(x, y + py)) y += py;
		}
	}

	private void aplicarKnockback() {
		if (knockbackSpeed <= 0.1) return;
		if (livre(x + knockbackDx * knockbackSpeed, y)) x += knockbackDx * knockbackSpeed;
		if (livre(x, y + knockbackDy * knockbackSpeed)) y += knockbackDy * knockbackSpeed;
		knockbackSpeed *= 0.9;
	}

	// Levado pelo poder até ele acabar ou bater numa parede
	private void serArrastado() {
		double nx = x + projetil.getDx() * projetil.getSpd();
		double ny = y + projetil.getDy() * projetil.getSpd();
		if (Game.poder.contains(projetil) && livre(nx, ny)) {
			x = nx;
			y = ny;
		} else {
			projetil = null;
			atordoar(45);
		}
	}

	protected boolean livre(double nx, double ny) {
		return World.isFree((int) nx, (int) ny, 0);
	}

	public double centroX() { return x + width / 2; }
	public double centroY() { return y + height / 2; }

	protected double distanciaDoJogador() {
		return Math.hypot(centroX() - (Game.player.getX() + 8), centroY() - (Game.player.getY() + 8));
	}

	// Ataca na direção em que o jogador está, não na direção em que andava
	protected void virarParaJogador() {
		double dx = (Game.player.getX() + 8) - centroX();
		double dy = (Game.player.getY() + 8) - centroY();
		if (Math.abs(dx) > Math.abs(dy)) dir = dx > 0 ? right_dir : left_dir;
		else dir = dy > 0 ? down_dir : up_dir;
	}

	/* --- Golpe da espada do jogador --- */
	public void receberGolpe(int quantidade, boolean forte) {
		boolean critico = atordoado > 0; // atordoado leva o dobro
		life -= critico ? quantidade * 2 : quantidade;
		framesBranco = 8;
		framesSemApanhar = 0;
		World.gerarParticulas(forte ? 40 : 20, (int) centroX(), (int) centroY());
		if (critico) World.gerarParticulas(10, (int) centroX(), (int) centroY(), Particulas.FAISCA);

		if (!critico && !interrompidoPor(forte)) return;
		if (!critico) {
			dano = true;
			damageCurrent = 0;
			cancelarAcoes();
		}
		if (forte) {
			double angulo = Math.atan2(getY() - Game.player.getY(), getX() - Game.player.getX());
			setKnockback(Math.cos(angulo), Math.sin(angulo), 4.0);
		}
	}

	// False quando a postura aguenta o golpe: leva o dano, mas continua o que estava fazendo
	protected boolean interrompidoPor(boolean forte) {
		if (framesPostura > 0) return false;
		interrupcoes++;
		if (interrupcoes >= maxInterrupcoes) {
			interrupcoes = 0;
			framesPostura = duracaoPostura;
		}
		return true;
	}

	protected void cancelarAcoes() {
		isAttacking = false;
		attackIndex = 0;
		attackFrames = 0;
	}

	/* --- Atordoado: fica parado, com estrelinhas, e leva o dobro de dano --- */
	public void atordoar(int duracao) {
		cancelarAcoes();
		dano = false;
		damageCurrent = 0;
		atordoado = duracao;
	}

	/* --- Poder do jogador: cada projétil acerta uma vez só --- */
	public void receberPoder(PoderUsado p) {
		life -= p.damage;
		framesBranco = 8;
		cancelarAcoes();
		projetil = p;
		World.gerarParticulas(20, (int) centroX(), (int) centroY());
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
		// O golpe alcança 16 pixels à frente do corpo
		int w = getWidth(), h = getHeight();
		Rectangle area = new Rectangle(getX(), getY(), w, h);
		if (dir == right_dir) area.width += 16;
		else if (dir == left_dir) { area.x -= 16; area.width += 16; }
		else if (dir == up_dir) { area.y -= 16; area.height += 16; }
		else area.height += 16;
		golpear(area);
	}

	// Devolve true se a área encostou no jogador (acertando, ou sendo aparado)
	protected boolean golpear(Rectangle area) {
		if (!area.intersects(new Rectangle(Game.player.getX(), Game.player.getY(), 16, 16))) return false;
		if (Game.player.isParrying) sofrerParry();
		else Game.player.receberGolpe(1, centroX(), centroY());
		return true;
	}

	private void sofrerParry() {
		double angulo = Math.atan2(centroY() - (Game.player.getY() + 8), centroX() - (Game.player.getX() + 8));
		atordoar(duracaoAtordoado);
		setKnockback(Math.cos(angulo), Math.sin(angulo), 2.0);
		Game.player.parryCerto();
		int meioX = (int) (Game.player.getX() + 8 + Math.cos(angulo) * 8);
		int meioY = (int) (Game.player.getY() + 8 + Math.sin(angulo) * 8);
		World.gerarParticulas(30, meioX, meioY, Particulas.FAISCA);
		Game.congelar(8);
		Game.tremer(8, 2);
	}

	public void collidingBullet() {
		for (int i = 0; i < Game.atq.size(); i++) {
			Entity e = Game.atq.get(i);
			if (e instanceof PoderBasico && Entity.isColidding(this, e)) {
				receberGolpe(1, false);
				return;
			}
		}
	}

	public void setKnockback(double dx, double dy, double speed) {
		this.knockbackDx = dx;
		this.knockbackDy = dy;
		this.knockbackSpeed = speed;
	}

	public void morto() {
		Game.enemies.remove(this);
		Game.entities.remove(this);
		// No começo da lista para ficar embaixo de todo mundo
		Game.entities.add(0, new Cadaver(this.getX(), this.getY(), 16, downEnemy[0], enemyBranco, enemyMorto));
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

		if (framesBranco > 0) g.drawImage(enemyBranco, getX() - Camera.x, getY() - Camera.y, null);
		else g.drawImage(currentSprite, renderX, renderY, null);
		renderEstrelas(g);
		if (isAttacking && attackIndex < 2) {
			g.drawImage(ATENÇÃO, getX() - Camera.x, getY() - Camera.y - 16, 16, 16, null);
		}
	}

	protected void renderEstrelas(Graphics g) {
		if (atordoado <= 0) return;
		BufferedImage estrela = Sprites.ESTRELAS[(atordoado / 6) % Sprites.ESTRELAS.length];
		g.drawImage(estrela, (int) centroX() - 8 - Camera.x, getY() - Camera.y - 14, null);
	}
}
