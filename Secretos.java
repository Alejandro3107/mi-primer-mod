package com.mictlan.rpg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

/** Easter eggs: lugares escondidos que premian una sola vez. */
public final class Secretos {
	public static final int TOTAL = 6;

	private Secretos() {
	}

	private static boolean cerca(BlockPos aqui, BlockPos c, int x, int y, int z, int radio) {
		return Math.abs(aqui.getX() - c.getX() - x) <= radio && Math.abs(aqui.getZ() - c.getZ() - z) <= radio
				&& Math.abs(aqui.getY() - c.getY() - y) <= 1;
	}

	public static void revisar(ServerPlayer j, BlockPos c) {
		BlockPos a = j.blockPosition();
		if (cerca(a, c, 7, 1, -43, 1)) {
			hallar(j, 0, "La cámara oculta de El Castillo",
					"golden_sword[item_model=\"mictlan_rpg:cuchillo_obsidiana\",custom_name=\"Cuchillo de Obsidiana\",enchantments={\"minecraft:sharpness\":8},unbreakable={}]");
		}
		if (cerca(a, c, 50, -8, 48, 2)) {
			hallar(j, 1, "El tesoro del cenote sagrado",
					"turtle_helmet[custom_name=\"Corona de Quetzalcóatl\",enchantments={\"minecraft:protection\":4,\"minecraft:respiration\":3},unbreakable={}]");
		}
		if (cerca(a, c, -64, 6, 24, 1)) {
			hallar(j, 2, "El campeón del juego de pelota",
					"slime_ball[item_model=\"mictlan_rpg:pelota_sagrada\",custom_name=\"Pelota Sagrada\",enchantments={\"minecraft:knockback\":5}]");
		}
		if (cerca(a, c, -55, 9, -52, 1)) {
			hallar(j, 3, "La cima del águila", "elytra[custom_name=\"Alas del Águila\"]");
		}
		if (cerca(a, c, 73, 9, 73, 1)) {
			hallar(j, 4, "El rincón del vigía", "golden_carrot[custom_name=\"Tamal Legendario\"] 32");
		}
		santuario(j, c, a);
	}

	private static void santuario(ServerPlayer j, BlockPos c, BlockPos a) {
		MinecraftServer s = j.level().getServer();
		BlockPos p = MictlanRpg.portal(s, Geo.SANTUARIO);
		if (p == null) {
			int[] d = Geo.destino(c.getX(), c.getZ(), Geo.SANTUARIO);
			if (Geo.distancia(a.getX(), a.getZ(), d[0], d[1]) < 56) {
				int y = s.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, d[0], d[1]);
				p = new BlockPos(d[0], y, d[1]);
				MictlanRpg.guardarPortal(s, Geo.SANTUARIO, p);
				Obra o = new Obra(s, p);
				o.rellenar(-3, 0, -3, 3, 6, 3, "air");
				o.rellenar(-3, -1, -3, 3, -1, 3, "mossy_stone_bricks");
				o.poner(0, -1, 0, "gold_block");
				for (int x = -3; x <= 3; x += 6) {
					for (int z = -3; z <= 3; z += 6) {
						o.rellenar(x, 0, z, x, 3, z, "mossy_cobblestone");
						o.poner(x, 4, z, "sea_lantern");
					}
				}
			}
		} else if (cerca(a, p, 0, 0, 0, 1)) {
			hallar(j, 5, "El santuario perdido",
					"mace[item_model=\"mictlan_rpg:mazo_sol\",custom_name=\"Mazo del Quinto Sol\",enchantments={\"minecraft:density\":4},unbreakable={}]");
		}
	}

	private static void hallar(ServerPlayer j, int numero, String titulo, String objeto) {
		if (MictlanRpg.tieneLogro(j, numero)) {
			return;
		}
		MictlanRpg.marcarLogro(j, numero);
		Comandos.decir(j, "★ Secreto descubierto: " + titulo + " ★");
		Acciones.dar(j, objeto);
		MictlanRpg.darXp(j, 100);
	}

	public static int encontrados(ServerPlayer j) {
		int n = 0;
		for (int i = 0; i < TOTAL; i++) {
			if (MictlanRpg.tieneLogro(j, i)) {
				n++;
			}
		}
		return n;
	}
}
