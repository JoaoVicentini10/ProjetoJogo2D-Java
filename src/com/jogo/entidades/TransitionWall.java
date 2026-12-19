package com.jogo.entidades;

import java.awt.image.BufferedImage;

public class TransitionWall extends Entity {
    
    public String targetWorld;


    public TransitionWall(int x, int y, int width, int height, BufferedImage sprite, String targetWorld) {
        super(x, y, width, height, sprite);
        this.targetWorld = targetWorld;

    }
}
