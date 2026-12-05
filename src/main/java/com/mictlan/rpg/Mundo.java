package com.mictlan.rpg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Construye la ciudad antigua de Chichén Itzá. El centro está en la plaza, a la altura del suelo. */
public final class Mundo {
	public static final int RADIO = 60;

	private Mundo() {
	}

	public static void construir(MinecraftServer s, BlockPos centro) {
		Obra o = new Obra(s, centro);
		int r = RADIO;
		// Cada orden "fill" admite un máximo de 32768 bloques: se trabaja por capas
		for (int y = 1; y <= 29; y += 2) {
			o.rellenar(-r, y, -r, r, y + 1, r, "air");
		}
		for (int y = -3; y <= -1; y++) {
			o.rellenar(-r, y, -r, r, y, r, "stone");
		}
		o.rellenar(-r, 0, -r, r, 0, r, "grass_block");
		for (int x = -55; x <= 55; x += 10) {
			for (int z = -55; z <= 55; z += 10) {
				o.poner(x, 0, z, "sea_lantern");
			}
		}
		// Caminos blancos (sacbé) y gran plaza
		o.rellenar(-r, 0, -1, r, 0, 1, "smooth_quartz");
		o.rellenar(-1, 0, -13, 1, 0, r, "smooth_quartz");
		o.rellenar(-14, 0, -12, 14, 0, 20, "smooth_sandstone");
		murallas(o);
		piramidePrincipal(o);
		piramide(o, 44, -42, 10, 7);
		piramide(o, -44, -42, 10, 7);
		piramide(o, -44, 45, 9, 6);
		// Templo de los Guerreros: bosque de columnas
		for (int x = 28; x <= 52; x += 4) {
			for (int z = -22; z <= -6; z += 4) {
				o.rellenar(x, 1, z, x, 4, z, "quartz_pillar");
				o.poner(x, 5, z, "chiseled_sandstone");
			}
		}
		// Juego de pelota
		for (int x : new int[] {-52, -38}) {
			o.rellenar(x, 1, 6, x, 5, 30, "stone_bricks");
		}
		o.poner(-51, 4, 18, "gold_block");
		o.poner(-39, 4, 18, "gold_block");
		for (int i = 0; i < 5; i++) {
			o.poner(-52, 1 + i, 31 + (4 - i), "stone_brick_stairs[facing=north]");
		}
		cenote(o);
		casa(o, -22, 28);
		casa(o, -22, 46);
		casa(o, 18, 28);
		casa(o, 18, 46);
		npc(o, "Itzel", -5, 6);
		npc(o, "Balam", 7, 8);
		npc(o, "Nicté", -8, 14);
		npc(o, "Tonatiuh", 9, 16);
	}

	private static void murallas(Obra o) {
		int r = RADIO;
		o.rellenar(-r, 1, -r, r, 4, -r, "mossy_stone_bricks");
		o.rellenar(-r, 1, r, r, 4, r, "mossy_stone_bricks");
		o.rellenar(-r, 1, -r, -r, 4, r, "mossy_stone_bricks");
		o.rellenar(r, 1, -r, r, 4, r, "mossy_stone_bricks");
		o.rellenar(-3, 1, -r, 3, 4, -r, "air");
		o.rellenar(-3, 1, r, 3, 4, r, "air");
		o.rellenar(-r, 1, -3, -r, 4, 3, "air");
		o.rellenar(r, 1, -3, r, 4, 3, "air");
	}

	/** El Castillo: doce niveles, cuatro escalinatas, templo y una cámara secreta. */
	private static void piramidePrincipal(Obra o) {
		int cz = -32;
		for (int i = 0; i < 12; i++) {
			int m = 18 - i;
			o.rellenar(-m, 1 + i, cz - m, m, 1 + i, cz + m, i % 2 == 0 ? "cut_sandstone" : "smooth_sandstone");
		}
		for (int i = 0; i < 12; i++) {
			int m = 18 - i;
			o.rellenar(-2, 1 + i, cz + m, 2, 1 + i, cz + m, "sandstone_stairs[facing=north]");
			o.rellenar(-2, 1 + i, cz - m, 2, 1 + i, cz - m, "sandstone_stairs[facing=south]");
			o.rellenar(m, 1 + i, cz - 2, m, 1 + i, cz + 2, "sandstone_stairs[facing=west]");
			o.rellenar(-m, 1 + i, cz - 2, -m, 1 + i, cz + 2, "sandstone_stairs[facing=east]");
		}
		o.rellenar(-4, 13, cz - 4, 4, 16, cz + 4, "stone_bricks");
		o.rellenar(-3, 13, cz - 3, 3, 15, cz + 3, "air");
		o.rellenar(-1, 13, cz + 4, 1, 15, cz + 4, "air");
		o.rellenar(-4, 17, cz - 4, 4, 17, cz + 4, "smooth_stone");
		o.poner(0, 12, cz, "sea_lantern");
		// Cámara secreta, con la entrada disimulada en la cara norte
		o.rellenar(8, 1, -50, 8, 2, -39, "air");
		o.rellenar(3, 1, -38, 9, 4, -32, "air");
		o.poner(8, 1, -50, "mossy_cobblestone");
		o.poner(8, 2, -49, "mossy_cobblestone");
		o.poner(6, 0, -35, "gold_block");
		o.poner(4, 0, -33, "sea_lantern");
	}

	private static void piramide(Obra o, int x, int z, int base, int niveles) {
		for (int i = 0; i < niveles; i++) {
			int m = base - i;
			o.rellenar(x - m, 1 + i, z - m, x + m, 1 + i, z + m, i % 2 == 0 ? "stone_bricks" : "mossy_stone_bricks");
		}
		for (int i = 0; i < niveles; i++) {
			int m = base - i;
			if (z < 0) {
				o.rellenar(x - 1, 1 + i, z + m, x + 1, 1 + i, z + m, "stone_brick_stairs[facing=north]");
			} else {
				o.rellenar(x - 1, 1 + i, z - m, x + 1, 1 + i, z - m, "stone_brick_stairs[facing=south]");
			}
		}
		o.poner(x, niveles + 1, z, "sea_lantern");
	}

	private static void cenote(Obra o) {
		o.rellenar(33, -10, 29, 47, 0, 43, "mossy_cobblestone");
		o.rellenar(35, -8, 31, 45, 0, 41, "air");
		o.rellenar(35, -8, 31, 45, -4, 41, "water");
		o.poner(40, -9, 36, "gold_block");
		o.rellenar(35, -3, 36, 35, 0, 36, "ladder[facing=east]");
	}

	private static void casa(Obra o, int x, int z) {
		o.rellenar(x - 3, 1, z - 3, x + 3, 4, z + 3, "cobblestone");
		o.rellenar(x - 2, 1, z - 2, x + 2, 3, z + 2, "air");
		o.rellenar(x, 1, z - 3, x, 2, z - 3, "air");
		o.rellenar(x - 4, 5, z - 4, x + 4, 5, z + 4, "hay_block");
		o.poner(x, 0, z, "sea_lantern");
	}

	private static void npc(Obra o, String nombre, int x, int z) {
		Obra.ejecutar(o.servidor(), "summon minecraft:villager " + o.punto(x, 1, z)
				+ " {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,CustomNameVisible:1b,CustomName:\"" + nombre
				+ "\",Tags:[\"mictlan_npc\"]}");
	}

	public static void teletransportar(ServerPlayer jugador, int x, int y, int z) {
		Obra.ejecutar(jugador.level().getServer(), "execute in minecraft:overworld run tp "
				+ jugador.getScoreboardName() + " " + x + " " + y + " " + z + " 180 0");
	}

	public static void viajar(ServerPlayer jugador, BlockPos c) {
		teletransportar(jugador, c.getX(), c.getY() + 1, c.getZ() + 14);
		Obra.ejecutar(jugador.level().getServer(), "execute in minecraft:overworld run spawnpoint "
				+ jugador.getScoreboardName() + " " + c.getX() + " " + (c.getY() + 1) + " " + (c.getZ() + 14));
	}
}
