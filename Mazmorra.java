package com.mictlan.rpg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

/** Portales escondidos por el mundo y las mazmorras de cada jefe. */
public final class Mazmorra {
	private static int reloj;

	private Mazmorra() {
	}

	/** Altura del suelo de la mazmorra: bajo tierra, o en el cielo si el mundo es muy bajo (plano). */
	private static int suelo(BlockPos portal) {
		return portal.getY() > 30 ? -52 : 200;
	}

	public static void tick(MinecraftServer s) {
		reloj++;
		if (reloj % 2 != 0) {
			return;
		}
		BlockPos ciudad = MictlanRpg.ciudad(s);
		if (ciudad == null) {
			return;
		}
		Mundo.revisarAldeanos(s, ciudad);
		for (ServerPlayer j : s.getPlayerList().getPlayers()) {
			if (!MictlanRpg.datos(j).guerrero() || !j.isAlive()) {
				continue;
			}
			int dentro = MictlanRpg.dentro(j);
			if (dentro > 0) {
				dentro(s, j, dentro);
			} else if (j.level() == s.overworld()) {
				fuera(s, j, ciudad);
				if (reloj % 10 == 0) {
					Secretos.revisar(j, ciudad);
				}
			}
		}
	}

	private static void fuera(MinecraftServer s, ServerPlayer j, BlockPos ciudad) {
		Historia h = MictlanRpg.historia(j);
		if (h.terminada() || !h.activa() || h.lista() || h.actual().jefe() == null) {
			return;
		}
		int n = h.etapa();
		BlockPos portal = MictlanRpg.portal(s, n);
		BlockPos aqui = j.blockPosition();
		if (portal == null) {
			int[] d = Geo.destino(ciudad.getX(), ciudad.getZ(), n);
			if (Geo.distancia(aqui.getX(), aqui.getZ(), d[0], d[1]) < 56) {
				ServerLevel mundo = s.overworld();
				int y = mundo.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, d[0], d[1]);
				portal = new BlockPos(d[0], y, d[1]);
				MictlanRpg.guardarPortal(s, n, portal);
				construirPortal(s, portal);
				Comandos.decir(j, "¡Sientes un frío antiguo! El portal está en X " + d[0] + ", Z " + d[1] + ".");
			}
			return;
		}
		if (Math.abs(aqui.getX() - portal.getX()) <= 1 && aqui.getZ() == portal.getZ()
				&& aqui.getY() >= portal.getY() && aqui.getY() <= portal.getY() + 2) {
			entrar(s, j, n, portal);
		} else if (reloj % 20 == 0 && aqui.closerThan(portal, 48)) {
			Obra.ejecutar(s, "particle minecraft:portal " + portal.getX() + " " + (portal.getY() + 2) + " "
					+ portal.getZ() + " 0.8 1.2 0.2 0.6 80");
		}
	}

	private static void construirPortal(MinecraftServer s, BlockPos p) {
		Obra o = new Obra(s, p);
		o.rellenar(-4, 0, -4, 4, 7, 4, "air");
		o.rellenar(-4, -1, -4, 4, -1, 4, "polished_blackstone_bricks");
		o.rellenar(-2, 0, 0, 2, 4, 0, "obsidian");
		o.rellenar(-1, 0, 0, 1, 3, 0, "air");
		o.rellenar(-1, -1, 0, 1, -1, 0, "crying_obsidian");
		o.poner(-2, 5, 0, "soul_lantern");
		o.poner(2, 5, 0, "soul_lantern");
		for (int x = -4; x <= 4; x += 8) {
			for (int z = -4; z <= 4; z += 8) {
				o.rellenar(x, 0, z, x, 3, z, "chiseled_polished_blackstone");
				o.poner(x, 4, z, "soul_lantern");
			}
		}
	}

	private static void entrar(MinecraftServer s, ServerPlayer j, int n, BlockPos portal) {
		boolean ocupada = s.getPlayerList().getPlayers().stream().anyMatch(otro -> MictlanRpg.dentro(otro) == n);
		int f = suelo(portal);
		if (!ocupada) {
			construirSala(s, portal, n);
		}
		MictlanRpg.guardarDentro(j, n);
		Mundo.teletransportar(j, portal.getX(), f, portal.getZ() + 9);
		if (!ocupada) {
			invocarEnemigos(s, portal, n);
		}
		Comandos.decir(j, "Entraste a la mazmorra de " + Mision.PRINCIPALES[n].jefe().nombre()
				+ ". Solo podrás salir si lo derrotas.");
	}

	private static Obra sala(MinecraftServer s, BlockPos portal) {
		return new Obra(s, new BlockPos(portal.getX(), suelo(portal), portal.getZ()));
	}

	private static void construirSala(MinecraftServer s, BlockPos portal, int n) {
		Obra o = sala(s, portal);
		String[] adornos = {"prismarine_bricks", "blackstone", "mossy_cobblestone", "packed_mud", "obsidian", "nether_bricks"};
		String adorno = adornos[n - 1];
		Obra.ejecutar(s, "kill @e[tag=mictlan_m" + n + "]");
		// Capa exterior irrompible y revestimiento interior
		o.rellenar(-14, -2, -30, 14, 12, 14, "bedrock hollow");
		o.rellenar(-13, -1, -29, 13, 11, 13, "deepslate_tiles hollow");
		o.rellenar(-3, -1, -27, 3, -1, 11, adorno);
		for (int x = -9; x <= 9; x += 6) {
			for (int z = -25; z <= 11; z += 6) {
				o.poner(x, -1, z, "sea_lantern");
			}
		}
		for (int x = -8; x <= 8; x += 16) {
			for (int z = -22; z <= 2; z += 8) {
				o.rellenar(x, 0, z, x, 10, z, adorno);
				o.poner(x, 4, z, "shroomlight");
			}
		}
	}

	private static void invocarEnemigos(MinecraftServer s, BlockPos portal, int n) {
		Obra o = sala(s, portal);
		Jefe jefe = Mision.PRINCIPALES[n].jefe();
		String arma = jefe.arma().isEmpty() ? "" : ",equipment:{mainhand:{id:\"minecraft:" + jefe.arma() + "\",count:1}}";
		Obra.ejecutar(s, "summon minecraft:" + jefe.criatura() + " " + o.punto(0, 0, -20)
				+ " {PersistenceRequired:1b,CustomNameVisible:1b,CustomName:\"" + jefe.nombre() + "\",Tags:[\"mictlan_m" + n
				+ "\",\"mictlan_jefe_" + n + "\"],Health:" + jefe.vida() + "f,attributes:[{id:\"minecraft:max_health\",base:"
				+ jefe.vida() + "d},{id:\"minecraft:attack_damage\",base:" + jefe.dano() + "d},{id:\"minecraft:armor\",base:"
				+ jefe.armadura() + "d},{id:\"minecraft:scale\",base:" + jefe.escala() + "d}]" + arma + "}");
		int cuantos = 1 + n / 2;
		for (int i = 0; i < cuantos; i++) {
			Obra.ejecutar(s, "summon minecraft:" + jefe.secuaz() + " " + o.punto(-6 + i * 4, 0, -8)
					+ " {Tags:[\"mictlan_m" + n + "\"]}");
		}
	}

	private static void dentro(MinecraftServer s, ServerPlayer j, int n) {
		BlockPos portal = MictlanRpg.portal(s, n);
		if (portal == null) {
			MictlanRpg.guardarDentro(j, 0);
			return;
		}
		int f = suelo(portal);
		BlockPos aqui = j.blockPosition();
		if (j.level() != s.overworld() || Math.abs(aqui.getX() - portal.getX()) > 15
				|| aqui.getZ() < portal.getZ() - 31 || aqui.getZ() > portal.getZ() + 15
				|| aqui.getY() < f - 3 || aqui.getY() > f + 13) {
			MictlanRpg.guardarDentro(j, 0);
			return;
		}
		Historia h = MictlanRpg.historia(j);
		boolean pendiente = h.etapa() == n && h.activa() && !h.lista();
		if (!pendiente) {
			if (Math.abs(aqui.getX() - portal.getX()) <= 1 && Math.abs(aqui.getZ() - (portal.getZ() - 10)) <= 1) {
				MictlanRpg.guardarDentro(j, 0);
				Mundo.teletransportar(j, portal.getX(), portal.getY(), portal.getZ() + 3);
				Comandos.decir(j, "Escapaste de la mazmorra. Regresa con Itzel (menú: Viajar a Chichén Itzá).");
			} else if (reloj % 20 == 0) {
				abrirSalida(s, portal);
			}
		} else if (reloj % 100 == 0) {
			ataqueDeJefe(s, j, Mision.PRINCIPALES[n].jefe());
		}
	}

	/** Cada jefe suma ataques nuevos conforme avanza la historia. */
	private static void ataqueDeJefe(MinecraftServer s, ServerPlayer j, Jefe jefe) {
		int n = jefe.numero();
		String boss = "execute as @e[tag=mictlan_jefe_" + n + ",limit=1] at @s ";
		Obra.ejecutar(s, boss + "unless entity @e[tag=mictlan_secuaz,distance=..30] run summon minecraft:" + jefe.secuaz()
				+ " ~1 ~ ~1 {Tags:[\"mictlan_m" + n + "\",\"mictlan_secuaz\"]}");
		String nombre = j.getScoreboardName();
		if (n >= 2) {
			Obra.ejecutar(s, boss + "run effect give @s minecraft:speed 3 " + (n >= 5 ? 1 : 0));
		}
		if (n >= 3 && reloj % 200 == 0) {
			Obra.ejecutar(s, "effect give " + nombre + " minecraft:slowness 3 0");
		}
		if (n >= 4 && reloj % 300 == 0) {
			Obra.ejecutar(s, boss + "run effect give @s minecraft:resistance 5 1");
		}
		if (n >= 5 && reloj % 200 == 0) {
			Obra.ejecutar(s, "effect give " + nombre + " minecraft:darkness 4 0");
		}
		if (n >= 6 && reloj % 200 == 0) {
			Obra.ejecutar(s, "execute at " + nombre + " run summon minecraft:lightning_bolt ~2 ~ ~");
		}
	}

	private static void abrirSalida(MinecraftServer s, BlockPos portal) {
		Obra o = sala(s, portal);
		o.rellenar(-1, -1, -11, 1, -1, -9, "crying_obsidian");
		Obra.ejecutar(s, "particle minecraft:end_rod " + o.punto(0, 1, -10) + " 0.6 1 0.6 0.02 40");
	}

	/** Llamado cuando un jugador derrota a un enemigo dentro de una mazmorra. */
	public static void alDerrotar(ServerPlayer asesino, String victima) {
		int n = MictlanRpg.dentro(asesino);
		if (n <= 0 || !Mision.PRINCIPALES[n].jefe().nombre().equals(victima)) {
			return;
		}
		MinecraftServer s = asesino.level().getServer();
		for (ServerPlayer j : s.getPlayerList().getPlayers()) {
			if (MictlanRpg.dentro(j) != n) {
				continue;
			}
			Historia h = MictlanRpg.historia(j);
			if (j != asesino && h.etapa() == n) {
				MictlanRpg.guardarHistoria(j, h.victoria(victima, ""));
			}
			Comandos.decir(j, "¡" + victima + " ha caído! Se abrió el portal de salida en el centro de la sala.");
		}
		BlockPos portal = MictlanRpg.portal(s, n);
		if (portal != null) {
			abrirSalida(s, portal);
		}
	}

	public static void reinvocar(ServerPlayer j) {
		int n = MictlanRpg.dentro(j);
		Historia h = MictlanRpg.historia(j);
		MinecraftServer s = j.level().getServer();
		if (n > 0 && h.etapa() == n && h.activa() && !h.lista()) {
			Obra.ejecutar(s, "kill @e[tag=mictlan_m" + n + "]");
			invocarEnemigos(s, MictlanRpg.portal(s, n), n);
		}
	}
}
