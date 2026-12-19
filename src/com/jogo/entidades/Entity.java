package com.jogo.entidades;

//import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;
import com.jogo.world.Camera;
import com.jogo.world.Node;
import com.jogo.world.Vector2i;

public class Entity {
	
	protected List<Node> path;
	protected double x;
	protected double y;
	protected double z;
	protected double width;
	protected double height;
	public int depth;
	
	private BufferedImage sprite;
	
	protected int maskx;
	protected int masky;
	protected int mwidth;
	protected int mheight;
	
	public Entity(int x, int y, int width, int height, BufferedImage sprite) {
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.sprite = sprite;
		
		this.maskx = 0;
		this.masky = 0;
		this.mwidth = width;
		this.mheight = height;
	}
	
	public void setMask(int maskx, int masky, int mwidth, int mheight) {
		this.maskx = maskx;
		this.masky = masky;
		this.mwidth = mwidth;
		this.mheight = mheight;
	}
	
	
	public void setX(int newX) {
		this.x = newX;
	}
	
	public void setY(int newY) {
		this.y = newY;
	}
	
	public int getX() {
		return (int)this.x;
	}
	public int getY() {
		return (int)this.y;
	}
	public int getWidth() {
		return (int)this.width;
	}
	public int getHeight() {
		return (int)this.height;
	}
	
	public void tick() {
		
	}
	
	public double calculateDistance(int x1,int y1, int x2, int y2) {
		return Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2));
	}
	
	public void followPath(List<Node> path) {
		if(path != null) {
			if(path.size() > 0) {
				Vector2i target = path.get(path.size() - 1).tile;
				if(x < target.x * 16) {
					x++;
				}else if (x > target.x * 16) {
					x--;
				}
	
				if(y < target.y *16) {
					y++;
				}else if (y > target.y * 16) {
					y--;
				}
				
				if(x == target.x *16 && y == target.y * 16) {
					path.remove(path.size() - 1);
				}
			}
		}
	}
	
	public static boolean isColidding(Entity e1, Entity e2) {
		Rectangle e1mask = new Rectangle(e1.getX() + e1.maskx, e1.getY()+e1.masky, e1.mwidth, e1.mheight);
		Rectangle e2mask = new Rectangle(e2.getX() + e2.maskx, e2.getY()+e2.masky, e2.mwidth, e2.mheight);
		if(e1mask.intersects(e2mask) && e1.z == e2.z) {
			return true;
		}
		return false;
	}
	
	public void render(Graphics g) {
		g.drawImage(sprite, this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight(), null);
		/*
		g.setColor(Color.red);
		g.drawRect(this.getX() - Camera.x, this.getY() - Camera.y, this.getWidth(), this.getHeight());
		g.setColor(Color.blue);
		g.drawRect(this.getX() + maskx - Camera.x, this.getY() + masky - Camera.y, mwidth, mheight);
		*/

	}

}
