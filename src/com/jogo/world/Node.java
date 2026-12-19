package com.jogo.world;

public class Node {
	
	/* --- Dados de Posicionamento e Árvore --- */
	public Vector2i tile; // Posição do nó no grid
	public Node parent;   // O nó anterior (usado para reconstruir o caminho)
	
	/* --- Cálculos de Custo (Heurística) --- */
	public double gCost; // Distância do ponto de partida até este nó
	public double hCost; // Distância estimada deste nó até o destino
	public double fCost; // Custo Total (G + H)
	
	/* --- Construtor --- */
	public Node(Vector2i tile, Node parent, double gCost, double hCost) {
		this.tile = tile;
		this.parent = parent;
		this.gCost = gCost;
		this.hCost = hCost;
		this.fCost = gCost + hCost; // O fCost é a soma que o A* usa para decidir a rota
	}
}