package com.jogo.entidades;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import com.jogo.main.Game;
import com.jogo.world.Camera;
import com.jogo.world.World;

public class Mini_boss extends Enemy {
	
	// Vida, velocidade, dano, ataque e knockback são os campos herdados de Enemy.
	// Não declare de novo aqui: os golpes do jogador alteram os campos de Enemy.
	
	public static final int VIDA_MAX = 30;
	
	/* --- Segunda fase: com metade da vida fica mais rápido e descansa menos --- */
	public boolean furia = false;
	
	/* --- Investida: prepara, corre em linha reta e fica tonto se bater numa parede --- */
	private enum Investida { NENHUMA, PREPARANDO, CORRENDO }
	private static final int PREPARO = 40;
	private static final int CORRIDA = 45;
	private static final double VELOCIDADE_INVESTIDA = 3.2;
	private Investida investida = Investida.NENHUMA;
	private int framesInvestida = 0;
	private int recargaInvestida = 180;
	private double investidaDx, investidaDy;
	private boolean investidaAcertou = false;
	
	/* --- Sprites --- */ 
	public BufferedImage[] rightMBoss, leftMBoss, upMBoss, downMBoss;
	private BufferedImage[] MBossAttackRight, MBossAttackLeft, MBossAttackUp, MBossAttackDown;
	public static BufferedImage MBossBranco, MBossMorto;
	
	public Mini_boss(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, sprite);
		
		/* --- Atributos próprios do mini-boss --- */
		life = VIDA_MAX;
		speed = 0.8; // Um pouco mais lento por ser pesado
		maxFrames = 15;
		maxIndex = 3;
		maskx = 4; masky = 4; maskw = 24; maskh = 28;
		distanciaPerseguir = 150;
		esperaDepoisDoAtaque = 60;
		duracaoAtordoado = 90;
		duracaoPostura = 180;
		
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
		MBossMorto = Game.spritesheet_Inimigo02.getSprite(288, 0, 32, 32);
	}
	
	public void tick() {
		if (recargaInvestida > 0) recargaInvestida--;
		if (!furia && life > 0 && life <= VIDA_MAX / 2) entrarEmFuria();
		super.tick();
	}
	
	private void entrarEmFuria() {
		furia = true;
		speed = 1.1;
		maxFrames = 9;
		maxAttackFrames = 8;
		esperaDepoisDoAtaque = 40;
		recargaInvestida = 60;
		World.gerarParticulas(60, (int) centroX(), (int) centroY(), Particulas.FOGO);
		Game.congelar(10);
		Game.tremer(30, 2);
	}
	
	public boolean emCombate() {
		return life < VIDA_MAX || distanciaDoJogador() < distanciaPerseguir;
	}
	
	protected void pensar() {
		if (investida != Investida.NENHUMA) {
			tickInvestida();
			return;
		}
		double distancia = distanciaDoJogador();
		if (recargaInvestida == 0 && distancia > 45 && distancia < 140 && livre(x, y)) {
			virarParaJogador();
			investida = Investida.PREPARANDO;
			framesInvestida = 0;
			return;
		}
		super.pensar();
	}
	
	private void tickInvestida() {
		framesInvestida++;
		if (investida == Investida.PREPARANDO) {
			if (framesInvestida < PREPARO) return;
			// Mira no jogador só agora: depois disso não muda mais de direção
			double angulo = Math.atan2(Game.player.getY() + 8 - centroY(), Game.player.getX() + 8 - centroX());
			investidaDx = Math.cos(angulo);
			investidaDy = Math.sin(angulo);
			virarParaJogador();
			investida = Investida.CORRENDO;
			framesInvestida = 0;
			investidaAcertou = false;
			return;
		}
		
		double nx = x + investidaDx * VELOCIDADE_INVESTIDA;
		double ny = y + investidaDy * VELOCIDADE_INVESTIDA;
		if (!livre(nx, ny)) {
			Game.tremer(15, 2);
			World.gerarParticulas(25, (int) centroX(), (int) centroY(), Particulas.FUMACA);
			atordoar(duracaoAtordoado);
			return;
		}
		x = nx;
		y = ny;
		if (framesInvestida % 4 == 0) {
			World.gerarParticulas(2, (int) centroX(), getY() + 30, furia ? Particulas.FOGO : Particulas.FUMACA);
		}
		if (!investidaAcertou && golpear(new Rectangle(getX() + maskx, getY() + masky, maskw, maskh))) {
			if (atordoado > 0) return; // foi aparado
			investidaAcertou = true;
		}
		if (framesInvestida >= CORRIDA) {
			cancelarAcoes();
			esperaAtaque = esperaDepoisDoAtaque;
		}
	}
	
	protected void cancelarAcoes() {
		super.cancelarAcoes();
		if (investida != Investida.NENHUMA) {
			investida = Investida.NENHUMA;
			recargaInvestida = furia ? 150 : 300;
			path = null;
			timerPath = 30;
		}
	}
	
	// Só o terceiro golpe do combo interrompe o boss, e não duas vezes seguidas
	protected boolean interrompidoPor(boolean forte) {
		if (!forte || framesPostura > 0) return false;
		framesPostura = duracaoPostura;
		return true;
	}
	
	// Pesado demais para ser arrastado: o projétil se desfaz nele
	public void receberPoder(PoderUsado p) {
		life -= p.damage;
		framesBranco = 8;
		World.gerarParticulas(20, (int) centroX(), (int) centroY());
		Game.poder.remove(p);
	}
	
	public void setKnockback(double dx, double dy, double speed) {
		super.setKnockback(dx, dy, speed * 0.5);
	}
	
	// Espera o jogador parado e não é empurrado pelos outros
	protected void patrulhar() {}
	protected void separarDosOutros() {}
	
	// O boss ocupa 2x2 tiles
	protected boolean livre(double nx, double ny) {
		int px = (int) nx, py = (int) ny;
		return World.isFree(px, py, 0) && World.isFree(px + 16, py, 0) &&
				World.isFree(px, py + 16, 0) && World.isFree(px + 16, py + 16, 0);
	}
	
	public void morto() {
		Game.enemies.remove(this);
		Game.entities.remove(this);
		Game.entities.add(0, new Cadaver(this.getX(), this.getY(), 32, downMBoss[0], MBossBranco, MBossMorto));
		World.gerarParticulas(80, (int) centroX(), (int) centroY());
		World.gerarParticulas(40, (int) centroX(), (int) centroY(), Particulas.FOGO);
		Game.congelar(15);
		Game.tremer(40, 3);
	}

	public void render(Graphics g) {
		int renderX = this.getX() - Camera.x;
		int renderY = this.getY() - Camera.y;
		boolean preparando = investida == Investida.PREPARANDO;
		if (preparando) renderX += (framesInvestida / 3) % 2 == 0 ? 1 : -1; // treme antes de correr
		
		if (framesBranco > 0) {
			g.drawImage(MBossBranco, renderX, renderY, null);
		} else if (isAttacking || investida != Investida.NENHUMA) {
			// Na investida: braço erguido ao preparar, golpe aberto ao correr
			int quadro = isAttacking ? attackIndex : preparando ? 1 : 2 + (framesInvestida / 5) % 2;
			if (dir == right_dir) g.drawImage(MBossAttackRight[quadro], renderX, renderY, null);
			else if (dir == left_dir) g.drawImage(MBossAttackLeft[quadro], renderX - 16, renderY, null);
			else if (dir == up_dir) g.drawImage(MBossAttackUp[quadro], renderX, renderY - 16, null);
			else g.drawImage(MBossAttackDown[quadro], renderX, renderY, null);
		} else {
			BufferedImage[] andando = dir == right_dir ? rightMBoss : dir == left_dir ? leftMBoss : dir == up_dir ? upMBoss : downMBoss;
			g.drawImage(andando[index], renderX, renderY, null);
		}
		
		if (preparando || (isAttacking && attackIndex < 2)) {
			g.drawImage(ATENÇÃO, getX() + 8 - Camera.x, getY() - Camera.y - 18, null);
		}
		renderEstrelas(g);
	}
}
