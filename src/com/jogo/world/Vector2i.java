package com.jogo.world;

public class Vector2i {
	
	/* --- Coordenadas do Vetor --- */
	public int x, y;
	
	/* --- Construtor --- */
	public Vector2i(int x, int y) {
		this.x = x;
		this.y = y;
	}
	
	/* --- Comparações Lógicas --- */
	
	// Sobrescreve o método equals para comparar os valores X e Y, em vez do objeto na memória
	public boolean equals(Object object) {
		Vector2i vec = (Vector2i) object;
		if(vec.x == this.x && vec.y == this.y) {
			return true;
		}
		return false;
	}

}