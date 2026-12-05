package com.mictlan.rpg;

/** Un jefe: criatura base del juego con nombre y estadísticas propias, y la distancia de su portal. */
public record Jefe(int numero, String nombre, String criatura, int vida, int dano, int armadura, double escala,
		String arma, String secuaz, int distancia) {
}
