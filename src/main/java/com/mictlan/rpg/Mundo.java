package com.mictlan.rpg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Construye Chichén Itzá, los caminos, los NPC y los jefes usando comandos del juego. */
public final class Mundo {
	private Mundo() {
	}

	public static void ejecutar(MinecraftServer servidor, String comando) {
		servidor.getCommands().performPrefixedCommand(
				servidor.createCommandSourceStack().withSuppressedOutput(), comando);
	}

	private static void rellenar(MinecraftServer s, BlockPos c, int x1, int y1, int z1, int x2, int y2, int z2, String bloque) {
		ejecutar(s, "fill " + (c.getX() + x1) + " " + (c.getY() + y1) + " " + (c.getZ() + z1) + " "
				+ (c.getX() + x2) + " " + (c.getY() + y2) + " " + (c.getZ() + z2) + " minecraft:" + bloque);
	}

	private static String punto(BlockPos c, int x, int y, int z) {
		return (c.getX() + x) + " " + (c.getY() + y) + " " + (c.getZ() + z);
	}

	/** "c" es el centro de la plaza, a la altura del suelo. */
	public static void construir(MinecraftServer s, BlockPos c) {
		// Plaza: despejar, cimientos y suelo
		for (int y = 1; y <= 24; y += 6) {
			rellenar(s, c, -30, y, -30, 30, y + 5, 30, "air");
		}
		rellenar(s, c, -30, -3, -30, 30, -1, 30, "stone");
		rellenar(s, c, -30, 0, -30, 30, 0, 30, "grass_block");
		// Caminos blancos (sacbé) y arenas
		camino(s, c, 31, -2, 48, 2);
		camino(s, c, -48, -2, -31, 2);
		camino(s, c, -2, 31, 2, 48);
		arena(s, c, 56, 0);
		arena(s, c, -56, 0);
		arena(s, c, 0, 56);
		rellenar(s, c, -30, 0, -1, 30, 0, 1, "smooth_quartz");
		rellenar(s, c, -1, 0, 1, 1, 0, 30, "smooth_quartz");
		for (int x = -28; x <= 28; x += 8) {
			for (int z = -28; z <= 28; z += 8) {
				ejecutar(s, "setblock " + punto(c, x, 0, z) + " minecraft:sea_lantern");
			}
		}
		piramide(s, c);
		npc(s, c, "Itzel", -5, 6);
		npc(s, c, "Balam", 7, 8);
		npc(s, c, "Nicté", -8, 14);
	}

	private static void camino(MinecraftServer s, BlockPos c, int x1, int z1, int x2, int z2) {
		rellenar(s, c, x1, 1, z1, x2, 6, z2, "air");
		rellenar(s, c, x1, -3, z1, x2, -1, z2, "stone");
		rellenar(s, c, x1, 0, z1, x2, 0, z2, "smooth_quartz");
	}

	private static void arena(MinecraftServer s, BlockPos c, int x, int z) {
		rellenar(s, c, x - 8, 1, z - 8, x + 8, 10, z + 8, "air");
		rellenar(s, c, x - 8, -3, z - 8, x + 8, -1, z + 8, "stone");
		rellenar(s, c, x - 8, 0, z - 8, x + 8, 0, z + 8, "polished_blackstone_bricks");
		for (int dx = -8; dx <= 8; dx += 16) {
			for (int dz = -8; dz <= 8; dz += 16) {
				rellenar(s, c, x + dx, 1, z + dz, x + dx, 4, z + dz, "chiseled_polished_blackstone");
				ejecutar(s, "setblock " + punto(c, x + dx, 5, z + dz) + " minecraft:sea_lantern");
			}
		}
	}

	/** El Castillo: nueve niveles, escalinata al sur y templo en la cima. */
	private static void piramide(MinecraftServer s, BlockPos c) {
		int cz = -14;
		for (int i = 0; i < 9; i++) {
			int m = 11 - i;
			rellenar(s, c, -m, 1 + i, cz - m, m, 1 + i, cz + m, i % 2 == 0 ? "cut_sandstone" : "smooth_sandstone");
		}
		for (int i = 0; i < 9; i++) {
			rellenar(s, c, -1, 1 + i, cz + 11 - i, 1, 1 + i, cz + 11 - i, "sandstone_stairs[facing=north]");
		}
		rellenar(s, c, -2, 10, cz - 2, 2, 12, cz + 1, "stone_bricks");
		rellenar(s, c, -1, 10, cz - 1, 1, 11, cz, "air");
		rellenar(s, c, 0, 10, cz + 1, 0, 11, cz + 1, "air");
		rellenar(s, c, -2, 13, cz - 2, 2, 13, cz + 1, "smooth_stone");
	}

	private static void npc(MinecraftServer s, BlockPos c, String nombre, int x, int z) {
		ejecutar(s, "summon minecraft:villager " + punto(c, x, 1, z)
				+ " {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,CustomNameVisible:1b,CustomName:\"" + nombre
				+ "\",Tags:[\"mictlan_npc\"]}");
	}

	public static void invocarJefe(MinecraftServer s, BlockPos c, Jefe j) {
		String etiqueta = "mictlan_jefe_" + j.numero();
		ejecutar(s, "kill @e[tag=" + etiqueta + "]");
		String arma = j.arma().isEmpty() ? ""
				: ",equipment:{mainhand:{id:\"minecraft:" + j.arma() + "\",count:1}}";
		ejecutar(s, "summon minecraft:" + j.criatura() + " " + punto(c, j.x(), 1, j.z())
				+ " {PersistenceRequired:1b,CustomNameVisible:1b,CustomName:\"" + j.nombre() + "\",Tags:[\""
				+ etiqueta + "\"],Health:" + j.vida() + "f,attributes:[{id:\"minecraft:max_health\",base:" + j.vida()
				+ "d},{id:\"minecraft:attack_damage\",base:" + j.dano() + "d},{id:\"minecraft:scale\",base:"
				+ j.escala() + "d}]" + arma + "}");
	}

	public static void viajar(MinecraftServer s, ServerPlayer jugador, BlockPos c) {
		String nombre = jugador.getScoreboardName();
		ejecutar(s, "execute in minecraft:overworld run tp " + nombre + " " + punto(c, 0, 1, 14) + " 180 0");
		ejecutar(s, "execute in minecraft:overworld run spawnpoint " + nombre + " " + punto(c, 0, 1, 14));
	}
}
