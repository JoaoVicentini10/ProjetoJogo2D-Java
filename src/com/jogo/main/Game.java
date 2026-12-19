package com.jogo.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.imageio.ImageIO;
import javax.swing.JFrame;

import com.jogo.entidades.Banco;
import com.jogo.entidades.Enemy;
import com.jogo.entidades.Entity;
import com.jogo.entidades.Npc;
import com.jogo.entidades.Player;
import com.jogo.entidades.PoderBasico;
import com.jogo.entidades.PoderUsado;
import com.jogo.graficos.Spritesheet;
import com.jogo.graficos.UI;
import com.jogo.graficos.entrada;
import com.jogo.world.Camera;
import com.jogo.world.World;

public class Game extends Canvas implements Runnable, KeyListener, MouseListener, MouseMotionListener{
	
	/* --- Variaveis principais de programa --- */
	private static final long serialVersionUID = 1L;
	public static JFrame frame;
	private Thread thread;
	private boolean isRunning = true;
	
	/* --- Variaveis do tamanho da janela --- */
	public static final int WIDTH = 300;
	public static final int HEIGHT = 180;
	public static final int SCALE = 3;
	
	public static final int MINIMAPA_WIDTH = 200;
	public static final int MINIMAPA_HEIGHT = 200;
	
	/* --- Varaveis de controle de fases --- */
	public static int CUR_LEVEL = 1;
	public static int MAX_LEVEL = 2;
	
	/* --- Listas de entidades --- */
	public static List<Entity> entities;
	public static List<Enemy> enemies;
	public static List<PoderUsado> poder;
	public static List<PoderBasico> atq;
	
	/* --- Variaveis de objeto de imagem --- */
	private BufferedImage image;
	public static BufferedImage minimapa;
	public static int[] minimapaPixels;
	
	public static Spritesheet spritesheet_Tiles;
	public static Spritesheet spritesheet_Jogador;
	public static Spritesheet spritesheet_Inimigo01;
	public static Spritesheet spritesheet_Inimigo02;
	public static entrada entrada;
	
	/* --- Instancias de classes --- */
	public static World world;		
	public static Player player;
	public static Npc npc;
	public static Random rand;
	public UI ui;
	public Menu menu;
	private CenaFinal cenaFinal;
	// Pedidos do teclado, atendidos no tick para não mexer no mundo no meio de um frame
	private volatile boolean pediuSentar = false;
	private volatile boolean pediuVoltarAoMenu = false;
	
	/* --- Estados e logica de jogo --- */
	public static String gameState = "menu";	//Controla o modo do jogo
	private boolean showMessageGameOver = true;	//Mensagem de morte
	private int framesGameOver = 0;				//Contador de tempo da tela de morte
	
	private boolean restartGame = false;		//Gatilho para resetar o nivel
	public boolean saveGame = false;			//Gatilho para salvar o jogo
	
	public static boolean canParry = false;		////Controla se o jogador pode ou não dar parry 
	
	/* --- Impacto dos golpes --- */
	private static int framesCongelado = 0;		//O mundo para por um instante
	private static int framesTremor = 0;		//A câmera treme
	private static int forcaTremor = 0;
	
	public static void congelar(int frames) {
		framesCongelado = Math.max(framesCongelado, frames);
	}
	
	public static void tremer(int frames, int forca) {
		framesTremor = Math.max(framesTremor, frames);
		forcaTremor = Math.max(forcaTremor, forca);
	}
	
	/* --- Variaveis genericas --- */
	public int pixels[];		//Vetor de cores da tela
	public int xx, yy;			//Coordenadas genéricas de uso temporário
	public int mx,my;			//Coordenadas do Mouse
	
	/* --- Recursos de fonte --- */
	public InputStream stream = ClassLoader.getSystemClassLoader().getResourceAsStream("pixelfont.ttf");
	public Font newfont;

	
	public Game() {
		/* --- Configurações de input e sistema --- */
		rand = new Random();
		addKeyListener(this);
		addMouseListener(this);
		addMouseMotionListener(this);
		
		/* --- Configurações de janela e renderização --- */
		//setPreferredSize(new Dimension(Toolkit.getDefaultToolkit().getScreenSize()));
		this.setPreferredSize(new Dimension(WIDTH*SCALE, HEIGHT*SCALE));
		initFrame();
		image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
		pixels = ((DataBufferInt)image.getRaster().getDataBuffer()).getData();
		
		/* --- Inicialização de listas--- */
		entities = new ArrayList<Entity>();
		enemies = new ArrayList<Enemy>();
		poder = new ArrayList<PoderUsado>();
		atq = new ArrayList<PoderBasico>();
		
		/* --- Carregamento de assets --- */
		entrada = new entrada("/menu.png");
		spritesheet_Tiles = new Spritesheet("/Spritesheet.png");
		spritesheet_Jogador = new Spritesheet("/Spritesheet_Jogador.png");
		spritesheet_Inimigo01 = new Spritesheet("/Spritesheet_Inimigo01.png");
		spritesheet_Inimigo02 = new Spritesheet("/Spritesheet_Inimigo02.png");
		
		try {
			newfont = Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(70f);
		} catch (FontFormatException | IOException e) {
			e.printStackTrace();
		}
		
		/* --- Instanciação de componentes do jogo --- */
		player = new Player(0, 0, 16, 16, spritesheet_Jogador.getSprite(0, 0, 16, 16));
		//npc = new Npc(32, 32, 16, 16, Entity.VELHO);
		entities.add(player);
		world = new World("/level1.png");
		
		minimapa = new BufferedImage(MINIMAPA_WIDTH, MINIMAPA_HEIGHT, BufferedImage.TYPE_INT_RGB);
		minimapaPixels = ((DataBufferInt)minimapa.getRaster().getDataBuffer()).getData();
		
		ui = new UI();
		menu = new Menu();
	}
	
	/* --- Criação da janela ---*/
	public void initFrame() {
		Image imagem = null;
		frame = new JFrame("Katana");
		frame.add(this);
		frame.setResizable(false);
		frame.pack();
		try {
			imagem = ImageIO.read(getClass().getResource("/Icon.png"));
		}catch(IOException e) {
			e.printStackTrace();
		}
		
		frame.setIconImage(imagem);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setVisible(true);
		
		
		
	}
	
	/* --- Controle de Inicialização e encerramento do jogo ---*/
	public synchronized void start() {
		thread = new Thread(this);
		isRunning = true;
		thread.start();
	}
	
	public synchronized void stop() {
		isRunning = false;
		try {
			thread.join();
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	
	/* === Main === */
	public static void main(String args[]) {
		Game game = new Game();
		game.start();
	}
	
	/* --- Sistema de lógica --- */
	public void tick() {
		/* --- Controle de estado do jogo --- */
		if(gameState == "normal") {
			// Salvar o jogo
			if(this.saveGame) {
				this.saveGame = false;
				String[] opt1 = {"level", "vida", "poder", "arma", "parry"};
				int [] opt2 = {Game.CUR_LEVEL, player.vida, player.poder, player.arma ? 1 : 0, canParry ? 1 : 0};
				Menu.saveGame(opt1,opt2,10);
				UI.mostrarJogoSalvo();
			}
			this.restartGame = false;
			
			// Com um diálogo aberto, o mundo fica pausado (só o texto anima)
			if(npc != null && npc.showMessage) {
				npc.tick();
				return;
			}
			
			if(framesTremor > 0 && --framesTremor == 0) forcaTremor = 0;
			if(framesCongelado > 0) {
				framesCongelado--;
				return;
			}
			
			if(pediuSentar) {
				pediuSentar = false;
				Banco banco = CenaFinal.bancoDaFase();
				if(banco != null && banco.podeSentar()) {
					cenaFinal = new CenaFinal(banco);
					gameState = "final";
					return;
				}
			}
			
			// Sistema de criar as entidades
			for(int i = 0; i < entities.size(); i++) {
				Entity e = entities.get(i);
				e.tick();
			}
			for(int i = 0;i  < poder.size();i++) {
				poder.get(i).tick();
			}
			for(int i = 0;i  < atq.size();i++) {
				atq.get(i).tick();
			}
			// Game Over	
		}else if(gameState == "game_over") {
			this.framesGameOver++;
			if(this.framesGameOver == 30) {
				this.framesGameOver = 0;
				if(this.showMessageGameOver)
					this.showMessageGameOver = false;
					else
						this.showMessageGameOver = true;
			}
			if(restartGame) {
				restartGame = false;
				gameState = "normal";
				CUR_LEVEL = 1;
				String newWorld = "level"+CUR_LEVEL+".png";
				World.restartGame(newWorld, true);
			}
			// Menu
		}else if(gameState == "final") {
			cenaFinal.tick();
			if(pediuVoltarAoMenu) {
				pediuVoltarAoMenu = false;
				CenaFinal.voltarAoMenu();
			}
		}else if(gameState == "menu") {
			player.updateCamera();
			menu.tick();
		}
		
		
	}
	
	/* --- Sistema de renderização --- */
	public void render() {
		BufferStrategy bs = this.getBufferStrategy();
		if(bs == null) {
			this.createBufferStrategy(3);
			return;
			
		}
		/* --- Renderização interna --- */
		Graphics g = image.getGraphics();
		g.setColor(new Color(0,0,0));
		g.fillRect(0, 0, WIDTH,HEIGHT);
		
		// Tremor: desloca a câmera só enquanto o mundo é desenhado
		int cameraX = Camera.x, cameraY = Camera.y;
		if(framesTremor > 0 && gameState == "normal") {
			Camera.x += rand.nextInt(forcaTremor*2 + 1) - forcaTremor;
			Camera.y += rand.nextInt(forcaTremor*2 + 1) - forcaTremor;
		}
		
		//Renderiza as camadas do jogo
		world.render(g); // Cenário
		for(int i = 0; i < entities.size(); i++) { // Entidades
			Entity e = entities.get(i);
			if(e == player) continue; // desenhado depois, por cima de todos
			e.render(g);
		}
		for(int i = 0;i  < poder.size();i++) { // Poder
			poder.get(i).render(g);
		}
		for(int i = 0;i  < atq.size();i++) { // Ataque
			atq.get(i).render(g);
		}
		
		if(gameState == "final") {
			cenaFinal.render(g); // Desenha o jogador sentado e esconde a interface
		}else {
			player.render(g); // Jogador
			Camera.x = cameraX;
			Camera.y = cameraY;
			ui.render(g); // Interface 
			if(npc != null) {
			    npc.renderUI(g); 
			}
		}
		
		g = bs.getDrawGraphics();
		g.drawImage(image, 0, 0, WIDTH*SCALE, HEIGHT*SCALE, null );
		//g.drawImage(image, 0, 0, Toolkit.getDefaultToolkit().getScreenSize().width, Toolkit.getDefaultToolkit().getScreenSize().height, null );
		if(gameState =="game_over") {
			Graphics2D g2 = (Graphics2D) g;
			g2.setColor(new Color(0,0,0,100));
			g2.fillRect(0, 0, WIDTH*SCALE, HEIGHT*SCALE);
			g.setFont(new Font("arial",Font.BOLD,36));
			g.setColor(Color.white);
			g.drawString("Você Morreu", (WIDTH*SCALE)/2 - 80, (HEIGHT*SCALE)/2);
			g.setFont(new Font("arial",Font.BOLD,30));
			if(showMessageGameOver)
				g.drawString(">Renasça com Enter<", (WIDTH*SCALE)/2 - 130, (HEIGHT*SCALE)/2 + 40);
		}else if(gameState == "menu") {
			menu.render(g);
		}
		
		//Sistema para renderizar o minimapa
		if(gameState != "menu" && gameState != "final") {
			World.renderMiniMapa();
			int tamanho = 96;
			int minimapaX = WIDTH*SCALE - tamanho - 20;
			g.setColor(Color.black);
			g.fillRect(minimapaX - 2, 18, tamanho + 4, tamanho + 4);
			g.drawImage(minimapa, minimapaX, 20, tamanho, tamanho, null);
		}
		
		
		bs.show();
		
	}
	/* --- Game Loop: Controla a taxa de atualização (FPS) --- */
	public void run() {
		long lastTime = System.nanoTime();
		double amountOfTicks = 60.0;
		double ns = 1000000000 / amountOfTicks;
		double delta = 0;
		int frames = 0;
		double timer = System.currentTimeMillis();
		requestFocus();
		while(isRunning) {
			long now = System.nanoTime();
			delta+= (now - lastTime) / ns;
			lastTime = now;
			if(delta >= 1 ) {
				tick();
				render();
				frames++;
				delta--;
			}else {
				// Descansa até o próximo frame em vez de ocupar a CPU inteira
				try {
					Thread.sleep(1);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
			
			if(System.currentTimeMillis() - timer >= 1000) {
				System.out.println( "Fps:" + frames);
				frames = 0;
				timer += 1000;
			}
		}
		
		stop();
	}
	// E ou ENTER: senta no banco do final ou conversa com o NPC
	private void interagir() {
		if(gameState != "normal") return;
		Banco banco = CenaFinal.bancoDaFase();
		if(banco != null && banco.podeSentar()) {
			pediuSentar = true;
		}else if(npc != null) {
			npc.interagir();
		}
	}
	
	/* --- Sistema de inputs do teclado --- */
	@Override
	public void keyTyped(KeyEvent e) {
		
	}
	public void keyPressed(KeyEvent e) {
		if(e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
			player.right = true;
			}else if(e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) {
			player.left = true;
		}
		if(e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W) {
			player.up = true;
			
			if(gameState == "menu") {
				menu.up = true;
			}
		}else if(e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S) {
			player.down = true;
			
			if(gameState == "menu") {
				menu.down = true;
			}
		}
		if(e.getKeyCode() == KeyEvent.VK_SHIFT) {
			player.running = true;
		}
		if(e.getKeyCode() == KeyEvent.VK_X) {
			player.Poder = true;
			
		}if(e.getKeyCode() == KeyEvent.VK_Z) {
			player.Atq = true;
		}
		
		if(e.getKeyCode() == KeyEvent.VK_ENTER) {
			this.restartGame = true;
			if(gameState == "menu") {
				menu.enter = true;
			}
			
			if(gameState == "final") {
				if(cenaFinal.terminou()) pediuVoltarAoMenu = true;
			}else {
				interagir();
			}
		}
		
		if(e.getKeyCode() == KeyEvent.VK_ESCAPE && gameState != "final") {
			gameState = "menu";
			Menu.pausa = true;
		}if(e.getKeyCode() == KeyEvent.VK_SPACE) {
			player.dash = true;
		}if(e.getKeyCode() == KeyEvent.VK_P) {
			if(gameState == "normal") {
				this.saveGame = true;
			}
		}
		
		if(e.getKeyCode() == KeyEvent.VK_E) {
		    interagir();
		}
		
		if(e.getKeyCode() == KeyEvent.VK_C) {
			if(canParry && !player.isParrying && !player.canParryCooldown) {
				player.isParrying = true;
				player.parryFrames = 0;
				player.canParryCooldown = true;
				player.parryCooldownFrames = player.maxParryCooldown;
			}
		}
		
	}

	public void keyReleased(KeyEvent e) {
		if(e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
			player.right = false;
		}else if(e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) {
			player.left = false;
		}
		if(e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W) {
			player.up = false;
		}else if(e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S) {
			player.down = false;
		}
		if(e.getKeyCode() == KeyEvent.VK_SHIFT) {
			player.running = false;
		}
		
	}


	public void mouseClicked(MouseEvent e) {
		
	}

	public void mousePressed(MouseEvent e) {
		/*
		player.mouseShoot = true;
		player.mx = (e.getX() /SCALE);
		player.my = (e.getY() /SCALE);
		if(e.getButton() == MouseEvent.BUTTON1) {
			player.Atq = true;
		}else if(e.getButton() == MouseEvent.BUTTON3) {
			player.Poder = true;
		}
		*/
	}

	public void mouseReleased(MouseEvent e) {
	
		
	}

	public void mouseEntered(MouseEvent e) {

		
	}

	public void mouseExited(MouseEvent e) {
		
	}

	@Override
	public void mouseDragged(MouseEvent e) {
		
	}

	@Override
	public void mouseMoved(MouseEvent e) {
		this.mx = e.getX();
		this.my = e.getY();
	}

}
