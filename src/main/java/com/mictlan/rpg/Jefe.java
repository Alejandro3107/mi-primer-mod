package com.mictlan.rpg;

/** Un jefe: criatura base del juego con nombre, vida, daño y tamaño propios. */
public record Jefe(int numero, String nombre, String criatura, int vida, int dano, double escala,
		String arma, int x, int z) {
}
