package com.mictlan.rpg;

import java.util.Arrays;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.Heightmap;

/** Chichén Itzá, la ciudad en la jungla. El centro está en la plaza, a la altura del suelo. */
public final class Mundo {
	public static final int RADIO = 75;
	private static int esperaAldeanos;

	private Mundo() {
	}

	/** Busca una jungla cercana. Si no hay (por ejemplo, en un mundo plano), usa el punto de partida. */
	public static BlockPos buscarJungla(ServerLevel mundo, BlockPos origen) {
		var hallado = mundo.findClosestBiome3d(bioma -> bioma.is(BiomeTags.IS_JUNGLE), origen, 6400, 32, 64);
		return hallado == null ? origen : hallado.getFirst();
	}

	/** Genera el terreno de la zona y calcula a qué altura conviene poner el suelo. */
	public static BlockPos preparar(MinecraftServer s, BlockPos sitio) {
		ServerLevel mundo = s.overworld();
		int x = sitio.getX();
		int z = sitio.getZ();
		Obra.ejecutar(s, "forceload add " + (x - RADIO) + " " + (z - RADIO) + " " + (x + RADIO) + " " + (z + RADIO));
		for (int cx = (x - RADIO) >> 4; cx <= (x + RADIO) >> 4; cx++) {
			for (int cz = (z - RADIO) >> 4; cz <= (z + RADIO) >> 4; cz++) {
				mundo.getChunk(cx, cz);
			}
		}
		int[] alturas = new int[49];
		int i = 0;
		for (int dx = -60; dx <= 60; dx += 20) {
			for (int dz = -60; dz <= 60; dz += 20) {
				alturas[i++] = mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz) - 1;
			}
		}
		Arrays.sort(alturas);
		int suelo = alturas[12];
		// En un mundo plano el suelo está muy abajo: se eleva lo justo para que quepa el cenote
		return new BlockPos(x, suelo < 0 ? Math.max(suelo, -52) : Math.max(63, Math.min(suelo, 110)), z);
	}

	public static void construir(MinecraftServer s, BlockPos centro) {
		Obra o = new Obra(s, centro);
		int r = RADIO;
		bioma(o);
		// Cada orden "fill" admite un máximo de 32768 bloques: se trabaja capa por capa
		for (int y = 1; y <= 40; y++) {
			o.rellenar(-r, y, -r, r, y, r, "air");
		}
		for (int y = -12; y <= -1; y++) {
			o.rellenar(-r, y, -r, r, y, r, "stone");
		}
		o.rellenar(-r, 0, -r, r, 0, r, "grass_block");
		plaza(o);
		murallas(o);
		piramidePrincipal(o);
		piramide(o, 55, -52, 11, 8);
		piramide(o, -55, -52, 11, 8);
		piramide(o, -56, 56, 10, 7);
		templo(o);
		juegoDePelota(o);
		cenote(o);
		observatorio(o, 30, 22);
		tzompantli(o);
		for (int[] c : new int[][] {{-22, 38}, {22, 38}, {-22, 58}, {22, 58}, {-36, 62}, {36, 66}}) {
			casa(o, c[0], c[1]);
		}
		mercado(o, -17, 25, "red_wool");
		mercado(o, 17, 8, "cyan_wool");
		mercado(o, -19, -6, "yellow_wool");
		jardines(o);
		palacio(o);
		plataforma(o, -30, -18);
		for (int p = -65; p <= 65; p += 13) {
			if (Math.abs(p) > 8) {
				arbol(o, p, 71, 7 + Math.floorMod(p, 4));
				arbol(o, 71, p, 8 + Math.floorMod(p, 3));
				arbol(o, -71, p, 9 - Math.floorMod(p, 3));
			}
		}
		for (int p : new int[] {-36, -26, 26, 36}) {
			arbol(o, p, -68, 10);
		}
		vegetacion(o);
	}

	/** El palacio de las columnas, con puertas y crestería. */
	private static void palacio(Obra o) {
		o.rellenar(-66, 1, -32, -44, 2, -10, "stone_bricks");
		o.rellenar(-63, 3, -29, -47, 7, -13, "smooth_sandstone");
		o.rellenar(-62, 3, -28, -48, 6, -14, "air");
		o.rellenar(-63, 6, -29, -47, 6, -29, "cyan_terracotta");
		o.rellenar(-63, 6, -13, -47, 6, -13, "cyan_terracotta");
		o.rellenar(-47, 6, -29, -47, 6, -13, "cyan_terracotta");
		for (int z = -26; z <= -16; z += 5) {
			o.rellenar(-47, 3, z, -47, 5, z + 1, "air");
		}
		for (int x = -62; x <= -48; x += 2) {
			o.rellenar(x, 8, -21, x, 9, -21, "chiseled_sandstone");
		}
		for (int z = -28; z <= -14; z += 7) {
			o.rellenar(-45, 3, z, -45, 5, z, "quartz_pillar");
			o.poner(-45, 6, z, "lantern");
		}
		o.rellenar(-43, 1, -23, -43, 1, -19, "stone_brick_stairs[facing=west]");
		o.rellenar(-44, 2, -23, -44, 2, -19, "stone_brick_stairs[facing=west]");
		o.poner(-55, 2, -21, "ochre_froglight");
		o.poner(-60, 3, -26, "bookshelf");
		o.poner(-60, 3, -16, "decorated_pot");
	}

	/** Plataforma de Venus: altar bajo con escalinatas en los cuatro lados. */
	private static void plataforma(Obra o, int x, int z) {
		o.rellenar(x - 4, 1, z - 4, x + 4, 2, z + 4, "cut_sandstone");
		o.rellenar(x - 1, 1, z - 5, x + 1, 1, z - 5, "sandstone_stairs[facing=south]");
		o.rellenar(x - 1, 2, z - 4, x + 1, 2, z - 4, "sandstone_stairs[facing=south]");
		o.rellenar(x - 1, 1, z + 5, x + 1, 1, z + 5, "sandstone_stairs[facing=north]");
		o.rellenar(x - 1, 2, z + 4, x + 1, 2, z + 4, "sandstone_stairs[facing=north]");
		for (int dx : new int[] {-4, 4}) {
			for (int dz : new int[] {-4, 4}) {
				o.rellenar(x + dx, 3, z + dz, x + dx, 4, z + dz, "chiseled_sandstone");
				o.poner(x + dx, 5, z + dz, "lantern");
			}
		}
		o.poner(x, 3, z, "campfire");
	}

	/** Maleza, flores y enredaderas: la selva se mete en la ciudad. */
	private static void vegetacion(Obra o) {
		String hojas = "jungle_leaves[persistent=true]";
		for (int[] m : new int[][] {{-34, -50}, {-30, -60}, {31, -52}, {37, -45}, {-30, 33}, {-38, 45}, {38, 33},
				{62, 22}, {64, 33}, {22, -66}, {-66, -66}, {66, -68}, {15, 70}, {-18, 68}, {58, 12}}) {
			o.rellenar(m[0] - 1, 1, m[1] - 1, m[0] + 1, 1, m[1] + 1, hojas);
			o.poner(m[0], 2, m[1], hojas);
			o.poner(m[0] + 2, 1, m[1], "fern");
			o.poner(m[0] - 2, 1, m[1] + 1, "fern");
			o.poner(m[0], 1, m[1] + 3, "melon");
		}
		for (int p = -61; p <= 61; p += 7) {
			if (Math.abs(p) > 9) {
				int largo = 2 + Math.floorMod(p, 3);
				o.rellenar(p, 6 - largo, 74, p, 5, 74, "vine[south=true]");
				o.rellenar(p, 6 - largo, -74, p, 5, -74, "vine[north=true]");
				o.rellenar(74, 6 - largo, p, 74, 5, p, "vine[east=true]");
				o.rellenar(-74, 6 - largo, p, -74, 5, p, "vine[west=true]");
			}
		}
		for (int x : new int[] {-8, 8}) {
			o.poner(x, 4, 74, "red_wall_banner[facing=north]");
			o.poner(x, 4, -74, "green_wall_banner[facing=south]");
		}
	}

	private static void bioma(Obra o) {
		for (int x = -RADIO; x <= RADIO; x += 31) {
			for (int z = -RADIO; z <= RADIO; z += 31) {
				for (int y = -4; y <= 40; y += 4) {
					Obra.ejecutar(o.servidor(), "fillbiome " + o.punto(x, y, z) + " "
							+ o.punto(Math.min(x + 30, RADIO), y, Math.min(z + 30, RADIO)) + " minecraft:jungle");
				}
			}
		}
	}

	private static void plaza(Obra o) {
		int r = RADIO;
		o.rellenar(-18, 0, -19, 18, 0, 22, "smooth_sandstone");
		for (int m : new int[] {15, 9}) {
			o.rellenar(-m, 0, 2 - m, m, 0, 2 - m, "orange_terracotta");
			o.rellenar(-m, 0, 2 + m, m, 0, 2 + m, "orange_terracotta");
			o.rellenar(-m, 0, 2 - m, -m, 0, 2 + m, "cyan_terracotta");
			o.rellenar(m, 0, 2 - m, m, 0, 2 + m, "cyan_terracotta");
		}
		// Caminos blancos (sacbé) con orillas de piedra
		o.rellenar(-r, 0, -3, r, 0, 3, "mossy_stone_bricks");
		o.rellenar(-r, 0, -2, r, 0, 2, "smooth_quartz");
		o.rellenar(-3, 0, -19, 3, 0, r, "mossy_stone_bricks");
		o.rellenar(-2, 0, -19, 2, 0, r, "smooth_quartz");
		for (int x = -70; x <= 70; x += 10) {
			for (int z = -70; z <= 70; z += 10) {
				o.poner(x, 0, z, "ochre_froglight");
			}
		}
		// Braseros a los lados del camino sur
		for (int z = 26; z <= 66; z += 10) {
			for (int x : new int[] {-5, 5}) {
				o.rellenar(x, 1, z, x, 2, z, "chiseled_stone_bricks");
				o.poner(x, 3, z, "campfire");
			}
		}
		// Estelas talladas
		for (int x : new int[] {-12, 12}) {
			o.rellenar(x, 1, 20, x, 4, 20, "chiseled_sandstone");
			o.poner(x, 5, 20, "lantern");
		}
	}

	private static void murallas(Obra o) {
		int r = RADIO;
		for (int lado : new int[] {-r, r}) {
			o.rellenar(-r, 1, lado, r, 5, lado, "mossy_stone_bricks");
			o.rellenar(lado, 1, -r, lado, 5, r, "mossy_stone_bricks");
			for (int p = -r; p <= r; p += 2) {
				o.poner(p, 6, lado, "stone_brick_wall");
				o.poner(lado, 6, p, "stone_brick_wall");
			}
		}
		for (int lado : new int[] {-r, r}) {
			o.rellenar(-3, 1, lado, 3, 6, lado, "air");
			o.rellenar(lado, 1, -3, lado, 6, 3, "air");
			for (int p : new int[] {-5, 5}) {
				torre(o, p, lado > 0 ? lado - 1 : lado + 1, 1);
				torre(o, lado > 0 ? lado - 1 : lado + 1, p, 1);
			}
		}
		for (int x : new int[] {-73, 73}) {
			for (int z : new int[] {-73, 73}) {
				torre(o, x, z, 2);
			}
		}
	}

	private static void torre(Obra o, int x, int z, int m) {
		o.rellenar(x - m, 1, z - m, x + m, 8, z + m, "stone_bricks");
		o.rellenar(x - m, 7, z - m, x + m, 7, z + m, "chiseled_stone_bricks");
		o.poner(x, 9, z, "lantern");
	}

	/** El Castillo: catorce niveles, cuatro escalinatas, serpientes, templo y cámara secreta. */
	private static void piramidePrincipal(Obra o) {
		int cz = -40;
		for (int i = 0; i < 14; i++) {
			int m = 20 - i;
			o.rellenar(-m, 1 + i, cz - m, m, 1 + i, cz + m, i % 2 == 0 ? "cut_sandstone" : "smooth_sandstone");
		}
		for (int i = 0; i < 14; i++) {
			int m = 20 - i;
			o.rellenar(-2, 1 + i, cz + m, 2, 1 + i, cz + m, "sandstone_stairs[facing=north]");
			o.rellenar(-2, 1 + i, cz - m, 2, 1 + i, cz - m, "sandstone_stairs[facing=south]");
			o.rellenar(m, 1 + i, cz - 2, m, 1 + i, cz + 2, "sandstone_stairs[facing=west]");
			o.rellenar(-m, 1 + i, cz - 2, -m, 1 + i, cz + 2, "sandstone_stairs[facing=east]");
			for (int x : new int[] {-3, 3}) {
				o.poner(x, 1 + i, cz + m, "mossy_stone_bricks");
			}
		}
		// Cabezas de Kukulcán al pie de la escalinata
		for (int x : new int[] {-4, 4}) {
			o.rellenar(x - 1, 1, -19, x + 1, 2, -18, "green_terracotta");
			o.rellenar(x - 1, 1, -17, x + 1, 1, -17, "red_terracotta");
			o.poner(x - 1, 2, -17, "ochre_froglight");
			o.poner(x + 1, 2, -17, "ochre_froglight");
		}
		o.rellenar(-5, 15, cz - 5, 5, 18, cz + 5, "stone_bricks");
		o.rellenar(-4, 15, cz - 4, 4, 17, cz + 4, "air");
		o.rellenar(-1, 15, cz + 5, 1, 17, cz + 5, "air");
		o.rellenar(-5, 19, cz - 5, 5, 19, cz + 5, "smooth_stone");
		o.rellenar(-3, 20, cz - 3, 3, 20, cz + 3, "red_terracotta");
		for (int x = -4; x <= 4; x += 2) {
			o.poner(x, 20, cz + 5, "stone_brick_wall");
		}
		o.poner(0, 14, cz, "ochre_froglight");
		o.poner(-3, 15, cz - 3, "campfire");
		o.poner(3, 15, cz - 3, "campfire");
		// Cámara secreta, con la entrada disimulada en la cara norte
		o.rellenar(9, 1, -60, 9, 2, -47, "air");
		o.rellenar(4, 1, -46, 10, 4, -40, "air");
		o.poner(9, 1, -60, "mossy_cobblestone");
		o.poner(9, 2, -59, "mossy_cobblestone");
		o.poner(7, 0, -43, "gold_block");
		o.poner(5, 0, -41, "ochre_froglight");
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
		o.poner(x, niveles + 1, z, "ochre_froglight");
		for (int dx : new int[] {-2, 2}) {
			o.poner(x + dx, niveles + 1, z - 2, "campfire");
		}
	}

	/** Templo de los Guerreros: bosque de columnas con altar. */
	private static void templo(Obra o) {
		o.rellenar(30, 0, -34, 66, 0, -8, "cut_sandstone");
		for (int x = 32; x <= 64; x += 4) {
			for (int z = -32; z <= -12; z += 4) {
				o.rellenar(x, 1, z, x, 4, z, "quartz_pillar");
				o.poner(x, 5, z, "chiseled_sandstone");
			}
		}
		o.rellenar(46, 1, -23, 50, 1, -21, "chiseled_stone_bricks");
		o.poner(48, 2, -22, "gold_block");
		o.poner(46, 2, -22, "soul_lantern");
		o.poner(50, 2, -22, "soul_lantern");
	}

	private static void juegoDePelota(Obra o) {
		o.rellenar(-63, 0, 8, -47, 0, 40, "terracotta");
		for (int x : new int[] {-64, -46}) {
			o.rellenar(x, 1, 8, x, 5, 40, "stone_bricks");
			o.rellenar(x, 3, 8, x, 3, 40, "red_terracotta");
		}
		o.poner(-63, 4, 24, "gold_block");
		o.poner(-47, 4, 24, "gold_block");
		for (int i = 0; i < 5; i++) {
			o.poner(-64, 1 + i, 41 + (4 - i), "stone_brick_stairs[facing=north]");
		}
	}

	private static void cenote(Obra o) {
		o.rellenar(43, -10, 41, 57, 0, 55, "mossy_cobblestone");
		o.rellenar(45, -8, 43, 55, 0, 53, "air");
		o.rellenar(45, -8, 43, 55, -4, 53, "water");
		o.poner(50, -9, 48, "gold_block");
		o.rellenar(45, -3, 48, 45, 0, 48, "ladder[facing=east]");
		for (int x = 44; x <= 56; x += 3) {
			o.poner(x, 1, 42, "flowering_azalea");
			o.poner(x, 1, 54, "azalea");
		}
	}

	/** El Caracol: torre del observatorio. */
	private static void observatorio(Obra o, int x, int z) {
		o.rellenar(x - 6, 1, z - 6, x + 6, 2, z + 6, "stone_bricks");
		o.rellenar(x - 1, 1, z - 8, x + 1, 1, z - 8, "stone_brick_stairs[facing=south]");
		o.rellenar(x - 1, 1, z - 7, x + 1, 1, z - 7, "stone_bricks");
		o.rellenar(x - 1, 2, z - 7, x + 1, 2, z - 7, "stone_brick_stairs[facing=south]");
		o.rellenar(x - 3, 3, z - 2, x + 3, 10, z + 2, "smooth_sandstone");
		o.rellenar(x - 2, 3, z - 3, x + 2, 10, z + 3, "smooth_sandstone");
		o.rellenar(x - 2, 3, z - 2, x + 2, 9, z + 2, "air");
		o.rellenar(x, 3, z - 3, x, 4, z - 3, "air");
		o.rellenar(x - 3, 8, z, x + 3, 8, z, "air");
		o.rellenar(x - 2, 11, z - 2, x + 2, 11, z + 2, "cut_sandstone");
		o.rellenar(x - 1, 12, z - 1, x + 1, 12, z + 1, "cut_sandstone");
		o.poner(x, 3, z, "lantern");
	}

	/** Tzompantli: plataforma ceremonial con calaveras. */
	private static void tzompantli(Obra o) {
		o.rellenar(-38, 1, 12, -24, 2, 20, "stone_bricks");
		for (int x = -37; x <= -25; x += 2) {
			o.poner(x, 3, 12, "skeleton_skull");
			o.poner(x, 3, 20, "skeleton_skull");
		}
		o.rellenar(-32, 3, 16, -30, 3, 16, "chiseled_stone_bricks");
	}

	private static void casa(Obra o, int x, int z) {
		o.rellenar(x - 3, 0, z - 3, x + 3, 0, z + 3, "packed_mud");
		o.rellenar(x - 3, 1, z - 3, x + 3, 4, z + 3, "mud_bricks");
		o.rellenar(x - 2, 1, z - 2, x + 2, 4, z + 2, "air");
		for (int dx : new int[] {-3, 3}) {
			for (int dz : new int[] {-3, 3}) {
				o.rellenar(x + dx, 1, z + dz, x + dx, 4, z + dz, "jungle_log");
			}
		}
		o.rellenar(x, 1, z - 3, x, 2, z - 3, "air");
		o.poner(x - 3, 2, z, "jungle_fence");
		o.poner(x + 3, 2, z, "jungle_fence");
		for (int i = 0; i < 4; i++) {
			o.rellenar(x - 4 + i, 5 + i, z - 4 + i, x + 4 - i, 5 + i, z + 4 - i, "hay_block");
		}
		o.poner(x + 2, 1, z + 2, "crafting_table");
		o.poner(x - 2, 1, z + 2, "barrel");
		o.poner(x, 0, z, "ochre_froglight");
	}

	private static void mercado(Obra o, int x, int z, String toldo) {
		for (int dx : new int[] {-2, 2}) {
			for (int dz : new int[] {-1, 1}) {
				o.rellenar(x + dx, 1, z + dz, x + dx, 3, z + dz, "jungle_fence");
			}
		}
		o.rellenar(x - 2, 4, z - 1, x + 2, 4, z + 1, toldo);
		o.poner(x - 1, 1, z + 1, "barrel");
		o.poner(x, 1, z + 1, "melon");
		o.poner(x + 1, 1, z + 1, "pumpkin");
	}

	private static void jardines(Obra o) {
		String[] flores = {"poppy", "blue_orchid", "allium", "orange_tulip", "fern"};
		int i = 0;
		for (int z = 24; z <= 34; z += 2) {
			for (int x = -14; x <= -8; x += 2) {
				o.poner(x, 1, z, flores[i++ % flores.length]);
				o.poner(-x, 1, z, flores[i++ % flores.length]);
			}
		}
		for (int[] a : new int[][] {{-11, 45}, {11, 45}, {-11, 64}, {11, 64}}) {
			arbol(o, a[0], a[1], 6);
		}
	}

	private static void arbol(Obra o, int x, int z, int alto) {
		String hojas = "jungle_leaves[persistent=true]";
		o.rellenar(x - 3, alto - 1, z - 3, x + 3, alto, z + 3, hojas);
		o.rellenar(x - 2, alto + 1, z - 2, x + 2, alto + 1, z + 2, hojas);
		o.rellenar(x - 1, alto + 2, z - 1, x + 1, alto + 2, z + 1, hojas);
		o.rellenar(x, 1, z, x, alto, z, "jungle_log");
	}

	/** Los aldeanos aparecen unos segundos después, cuando la zona ya está activa. */
	public static void revisarAldeanos(MinecraftServer s, BlockPos c) {
		if (MictlanRpg.hayAldeanos(s)) {
			return;
		}
		boolean alguien = s.getPlayerList().getPlayers().stream()
				.anyMatch(j -> j.level() == s.overworld() && j.blockPosition().closerThan(c, 40));
		esperaAldeanos = alguien ? esperaAldeanos + 1 : 0;
		if (esperaAldeanos >= 40) {
			esperaAldeanos = 0;
			Obra o = new Obra(s, c);
			Obra.ejecutar(s, "kill @e[tag=mictlan_npc]");
			npc(o, "Itzel", "tocado_itzel", -5, 6);
			npc(o, "Balam", "tocado_balam", 7, 8);
			npc(o, "Nicté", "tocado_nicte", -8, 14);
			npc(o, "Tonatiuh", "tocado_tonatiuh", 9, 16);
			MictlanRpg.marcarAldeanos(s);
		}
	}

	private static void npc(Obra o, String nombre, String tocado, int x, int z) {
		Obra.ejecutar(o.servidor(), "summon minecraft:villager " + o.punto(x, 1, z)
				+ " {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,CustomNameVisible:1b,CustomName:\"" + nombre
				+ "\",Tags:[\"mictlan_npc\"],VillagerData:{type:\"minecraft:jungle\",profession:\"minecraft:none\",level:1},"
				+ "equipment:{head:{id:\"minecraft:paper\",count:1,components:{\"minecraft:item_model\":\"mictlan_rpg:"
				+ tocado + "\"}}}}");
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
