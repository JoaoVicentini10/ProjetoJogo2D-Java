package com.jogo.entidades;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.Random;

import com.jogo.main.Game;
import com.jogo.world.Camera;

public class Particulas extends Entity{
	public int lifetime = 10;
	public int curlife = 0;
	
	public int spd;
	public double dx = 0;
	public double dy = 0;

	public Particulas(int x, int y, int width, int height, BufferedImage sprite) {
		super(x, y, width, height, sprite);
		
		dx = new Random().nextGaussian();
		dy = new Random().nextGaussian();
	}
	
	public void tick() {
		x += dx;
		y += dy;
		curlife++;
		if(lifetime == curlife) {
			Game.entities.remove(this);
		}
	}
	
	public void render(Graphics g) {
		g.setColor(new Color(80,0,105));
		g.fillRect(getX() - Camera.x,getY() - Camera.y, (int) width,(int) height);
	}

}
