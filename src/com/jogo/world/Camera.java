package com.jogo.world;

public class Camera {
	
	/* --- Coordenadas Globais da Câmera --- */
	public static int x = 0;
	public static int y = 0;
	
	/* --- Funções Matemáticas --- */
	
	// Impede que um valor saia de um intervalo
	public static int clamp(int Atual, int Min, int Max) {
		if (Atual < Min) {
			Atual = Min;
		}
		if(Atual > Max) {
			Atual = Max;
		}
		return Atual;
	}
}