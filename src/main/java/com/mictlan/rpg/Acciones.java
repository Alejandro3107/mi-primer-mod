package com.mictlan.rpg;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Lo que ocurre al pulsar los botones. */
public final class Acciones {
	private static final Map<String, Long> ESPERAS = new HashMap<>();
	private static final long ESPERA_TICKS = 20 * 30;

	private Acciones() {
	}

	public static void fundar(ServerPlayer jugador) {
		MinecraftServer s = jugador.level().getServer();
		if (!MictlanRpg.datos(jugador).guerrero() || MictlanRpg.ciudad(s) != null) {
			return;
		}
		if (jugador.level() != s.overworld() || !s.overworld().canSeeSky(jugador.blockPosition())) {
			Comandos.decir(jugador, "Sal a la superficie del mundo normal y usa el menú para fundar Chichén Itzá.");
			return;
		}
		BlockPos aqui = jugador.blockPosition();
		BlockPos centro = new BlockPos(aqui.getX(), aqui.getY() - 1, aqui.getZ());
		MictlanRpg.guardarCiudad(s, centro);
		Mundo.viajar(s, jugador, centro);
		Mundo.construir(s, centro);
		Comandos.decir(jugador, "Bienvenido a Chichén Itzá. Habla con Itzel (clic derecho).");
	}

	public static void viajar(ServerPlayer jugador) {
		MinecraftServer s = jugador.level().getServer();
		BlockPos c = MictlanRpg.ciudad(s);
		if (c != null && MictlanRpg.datos(jugador).guerrero()) {
			Mundo.viajar(s, jugador, c);
		}
	}

	private static boolean enCiudad(ServerPlayer jugador) {
		MinecraftServer s = jugador.level().getServer();
		BlockPos c = MictlanRpg.ciudad(s);
		boolean cerca = c != null && jugador.level() == s.overworld() && jugador.blockPosition().closerThan(c, 32);
		if (!cerca) {
			Comandos.decir(jugador, "Debes estar en la plaza de Chichén Itzá.");
		}
		return cerca && MictlanRpg.datos(jugador).guerrero();
	}

	public static void mision(ServerPlayer jugador, String accion) {
		if (!enCiudad(jugador)) {
			return;
		}
		MinecraftServer s = jugador.level().getServer();
		Historia h = MictlanRpg.historia(jugador);
		if (h.terminada()) {
			return;
		}
		Jefe jefe = h.actual().jefe();
		if (accion.equals("aceptar") && !h.activa()) {
			MictlanRpg.guardarHistoria(jugador, h.aceptar());
			Comandos.decir(jugador, "Misión aceptada: " + h.actual().titulo());
			if (jefe != null) {
				Mundo.invocarJefe(s, MictlanRpg.ciudad(s), jefe);
			}
		} else if (accion.equals("jefe") && h.activa() && !h.lista() && jefe != null) {
			Mundo.invocarJefe(s, MictlanRpg.ciudad(s), jefe);
		} else if (accion.equals("entregar") && h.lista()) {
			MictlanRpg.guardarHistoria(jugador, h.avanzar());
			MictlanRpg.darXp(jugador, h.actual().xp());
			premio(jugador, h.etapa());
			Comandos.decir(jugador, "Misión completada: " + h.actual().titulo());
		}
		Menu.npc(jugador, "Itzel");
	}

	private static void premio(ServerPlayer jugador, int etapa) {
		String objeto = switch (etapa) {
			case 0 -> "iron_sword[custom_name=\"Macuahuitl\",enchantments={\"minecraft:sharpness\":2},unbreakable={}]";
			case 1 -> "bow[custom_name=\"Arco de Mixcóatl\",enchantments={\"minecraft:power\":3,\"minecraft:infinity\":1}]";
			case 2 -> "trident[custom_name=\"Lanza de Tláloc\",enchantments={\"minecraft:loyalty\":3}]";
			case 3 -> "diamond_axe[custom_name=\"Hacha de Huitzilopochtli\",enchantments={\"minecraft:sharpness\":4}]";
			default -> "netherite_sword[custom_name=\"Macuahuitl del Sol\",enchantments={\"minecraft:sharpness\":5,\"minecraft:fire_aspect\":2},unbreakable={}]";
		};
		dar(jugador, objeto + " 1");
		if (etapa == 1) {
			dar(jugador, "arrow 1");
		}
	}

	private static void dar(ServerPlayer jugador, String objeto) {
		Mundo.ejecutar(jugador.level().getServer(), "give " + jugador.getScoreboardName() + " minecraft:" + objeto);
	}

	public static void encargo(ServerPlayer jugador, String id) {
		if (!enCiudad(jugador)) {
			return;
		}
		Historia h = MictlanRpg.historia(jugador);
		boolean caza = id.equals("caza");
		int progreso = caza ? h.caza() : h.aranas();
		int meta = caza ? Historia.META_CAZA : Historia.META_ARANAS;
		if (progreso < 0) {
			MictlanRpg.guardarHistoria(jugador, caza ? h.conCaza(0) : h.conAranas(0));
			Comandos.decir(jugador, "Encargo aceptado.");
		} else if (progreso >= meta) {
			MictlanRpg.guardarHistoria(jugador, caza ? h.conCaza(-1) : h.conAranas(-1));
			MictlanRpg.darXp(jugador, caza ? 80 : 70);
			dar(jugador, caza ? "cooked_beef 8" : "golden_apple 1");
		}
		Menu.npc(jugador, caza ? "Balam" : "Nicté");
	}

	public static void habilidad(ServerPlayer jugador, String id) {
		DatosRpg d = MictlanRpg.datos(jugador);
		boolean carrera = id.equals("carrera");
		int nivel = carrera ? 2 : 5;
		if (!d.guerrero() || d.nivel() < nivel) {
			Comandos.decir(jugador, "Necesitas nivel " + nivel + ".");
			return;
		}
		MinecraftServer s = jugador.level().getServer();
		UUID uuid = jugador.getUUID();
		String clave = uuid + id;
		long ahora = s.overworld().getGameTime();
		long libre = ESPERAS.getOrDefault(clave, 0L);
		// Si el reloj quedó muy atrás (se cambió de mundo), la espera se descarta
		if (ahora < libre && libre - ahora <= ESPERA_TICKS) {
			Comandos.decir(jugador, "Espera " + ((libre - ahora) / 20 + 1) + " segundos.");
			return;
		}
		ESPERAS.put(clave, ahora + ESPERA_TICKS);
		String n = jugador.getScoreboardName();
		if (carrera) {
			Mundo.ejecutar(s, "effect give " + n + " minecraft:speed 6 3 true");
			Mundo.ejecutar(s, "effect give " + n + " minecraft:jump_boost 6 1 true");
		} else {
			Mundo.ejecutar(s, "effect give " + n + " minecraft:strength 10 1");
			for (String efecto : new String[] {"weakness", "slowness"}) {
				Mundo.ejecutar(s, "execute at " + n + " run effect give @e[type=!minecraft:player,type=!minecraft:villager,distance=..8] minecraft:"
						+ efecto + " 8 1");
			}
		}
	}
}
