package com.jogo.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AStar {
	
	/* --- Configurações de Tempo e Ordenação --- */
	public static double lastTime = System.currentTimeMillis();
	
	// Organizador de Nós: Garante que o algoritmo sempre teste o caminho mais barato primeiro
	private static Comparator<Node> nodeSorter = new Comparator<Node>() {
		@Override
		public int compare(Node n0, Node n1) {
			if(n1.fCost < n0.fCost) return + 1;
			if(n1.fCost > n0.fCost) return -1;
			return 0;
		}
	};
	
	/* --- Sistema de Busca de Caminho (Pathfinding) --- */
	public static List<Node> findPath(World world, Vector2i start, Vector2i end){
		lastTime = System.currentTimeMillis();
		
		// Listas de controle: 'Open' (para testar) e 'Closed' (já testados)
		List<Node> openList = new ArrayList<Node>();
		List<Node> closedList = new ArrayList<Node>();
		
		Node current = new Node(start, null, 0, getDistance(start, end));
		openList.add(current);
		
		while(openList.size() > 0) {
			// Ordena a lista para pegar o nó com menor custo total (fCost)
			Collections.sort(openList, nodeSorter);
			current = openList.get(0);
			
			// Se chegamos ao destino, reconstrói o caminho de volta
			if(current.tile.equals(end)) {
				List<Node> path = new ArrayList<Node>();
				while(current.parent != null) {
					path.add(current);
					current = current.parent;
				}
				openList.clear();
				closedList.clear();
				return path; // Caminho encontrado!
			}
			
			openList.remove(current);
			closedList.add(current);
			
			/* --- Verificação de Vizinhos (8 Direções) --- */
			for(int i = 0; i < 9; i++) {
				if(i == 4) continue; // Pula o próprio centro
				
				int x = current.tile.x;
				int y = current.tile.y;
				int xi = (i % 3) - 1;
				int yi = (i / 3) - 1;
				
				// Verifica limites do mapa e paredes
				if(x + xi < 0 || y + yi < 0 || x + xi >= World.WIDTH || y + yi >= World.HEIGHT) continue;
				Tile tile = World.tiles[x + xi + ((y + yi) * World.WIDTH)];
				if(tile == null || tile instanceof WallTile) continue;
				
				/* --- Lógica Anti-Diagonal (Evita atravessar quinas) --- */
				if(i == 0 || i == 2 || i == 6 || i == 8) {
					if(!diagonalLivre(x, y, xi, yi)) continue;
				}
				
				Vector2i a = new Vector2i(x + xi, y + yi);
				double gCost = current.gCost + getDistance(current.tile, a);
				double hCost = getDistance(a , end);
				Node node = new Node(a , current, gCost, hCost);
				
				if(vecInList(closedList, a) && gCost >= current.gCost) continue; 
				
				if(!vecInList(openList, a)) {
					openList.add(node);
				} else if (gCost < current.gCost) {
					openList.remove(current);
					openList.add(node);
				}
			}
		}
		closedList.clear();
		return null; // Caminho impossível
	}
	
	/* --- Métodos Auxiliares de Cálculo --- */

	// Verifica se a diagonal está bloqueada por duas paredes vizinhas
	private static boolean diagonalLivre(int x, int y, int xi, int yi) {
		// Essa lógica impede que o inimigo "corte caminho" por dentro de uma quina de parede
		Tile t1 = World.tiles[x + xi + (y * World.WIDTH)];
		Tile t2 = World.tiles[x + (y + yi) * World.WIDTH];
		if (t1 instanceof WallTile || t2 instanceof WallTile) return false;
		return true;
	}

	// Verifica se uma coordenada já existe na lista de nós
	private static boolean vecInList(List<Node> list, Vector2i vector) {
		for(int i = 0; i < list.size(); i++) {
			if(list.get(i).tile.equals(vector)) return true;
		}
		return false;
	}
	
	// Calcula a distância euclidiana (Linha reta) entre dois pontos
	private static double getDistance(Vector2i tile, Vector2i goal) {
		double dx = tile.x - goal.x;
		double dy = tile.y - goal.y;
		return Math.sqrt(dx * dx + dy * dy);
	}
}