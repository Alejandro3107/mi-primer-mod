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
		Mundo.viajar(jugador, centro);
		Mundo.construir(s, centro);
		Mundo.viajar(jugador, centro);
		Comandos.decir(jugador, "Bienvenido a Chichén Itzá. Habla con Itzel (clic derecho).");
	}

	public static void viajar(ServerPlayer jugador) {
		BlockPos c = MictlanRpg.ciudad(jugador.level().getServer());
		if (MictlanRpg.dentro(jugador) > 0) {
			Comandos.decir(jugador, "No puedes viajar desde una mazmorra.");
		} else if (c != null && MictlanRpg.datos(jugador).guerrero()) {
			Mundo.viajar(jugador, c);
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
		Historia h = MictlanRpg.historia(jugador);
		if (h.terminada()) {
			return;
		}
		if (accion.equals("aceptar") && !h.activa()) {
			MictlanRpg.guardarHistoria(jugador, h.aceptar());
			Comandos.decir(jugador, "Misión aceptada: " + h.actual().titulo());
			rastrear(jugador);
		} else if (accion.equals("entregar") && h.lista()) {
			MictlanRpg.guardarHistoria(jugador, h.avanzar());
			MictlanRpg.darXp(jugador, h.actual().xp());
			premio(jugador, h.etapa());
			Comandos.decir(jugador, "Misión completada: " + h.actual().titulo());
		}
		Menu.npc(jugador, "Itzel");
	}

	public static void rastrear(ServerPlayer jugador) {
		BlockPos c = MictlanRpg.ciudad(jugador.level().getServer());
		Historia h = MictlanRpg.historia(jugador);
		if (c == null || h.terminada() || !h.activa() || h.actual().jefe() == null || h.lista()) {
			return;
		}
		BlockPos a = jugador.blockPosition();
		Comandos.decir(jugador, "El portal de " + h.actual().jefe().nombre() + " está "
				+ Geo.pista(a.getX(), a.getZ(), Geo.destino(c.getX(), c.getZ(), h.etapa())) + ".");
	}

	public static void rumor(ServerPlayer jugador) {
		BlockPos c = MictlanRpg.ciudad(jugador.level().getServer());
		if (c != null) {
			BlockPos a = jugador.blockPosition();
			Comandos.decir(jugador, "Dicen que hay un santuario olvidado "
					+ Geo.pista(a.getX(), a.getZ(), Geo.destino(c.getX(), c.getZ(), Geo.SANTUARIO))
					+ "... y que la cara norte de El Castillo esconde algo.");
		}
	}

	private static void premio(ServerPlayer jugador, int etapa) {
		String[][] premios = {
				{"iron_sword[custom_name=\"Macuahuitl\",enchantments={\"minecraft:sharpness\":2},unbreakable={}]",
						"iron_chestplate", "bread 16"},
				{"bow[custom_name=\"Arco de Mixcóatl\",enchantments={\"minecraft:power\":3,\"minecraft:infinity\":1}]",
						"arrow 1", "iron_helmet", "iron_leggings", "iron_boots"},
				{"trident[custom_name=\"Lanza de Tláloc\",enchantments={\"minecraft:loyalty\":3,\"minecraft:impaling\":3}]"},
				{"diamond_axe[custom_name=\"Hacha de Huitzilopochtli\",enchantments={\"minecraft:sharpness\":4}]",
						"diamond_chestplate[enchantments={\"minecraft:protection\":2}]"},
				{"diamond_helmet[custom_name=\"Yelmo de la Tierra\",enchantments={\"minecraft:protection\":4}]",
						"diamond_leggings[enchantments={\"minecraft:protection\":3}]",
						"diamond_boots[enchantments={\"minecraft:protection\":3}]"},
				{"netherite_axe[custom_name=\"Filo del Espejo Humeante\",enchantments={\"minecraft:sharpness\":5}]",
						"netherite_chestplate[custom_name=\"Coraza de las Sombras\",enchantments={\"minecraft:protection\":4}]",
						"enchanted_golden_apple 2"},
				{"netherite_sword[custom_name=\"Macuahuitl del Sol\",enchantments={\"minecraft:sharpness\":7,\"minecraft:fire_aspect\":2},unbreakable={}]",
						"totem_of_undying"}
		};
		for (String objeto : premios[etapa]) {
			dar(jugador, objeto);
		}
		dar(jugador, "golden_apple " + (2 + etapa));
	}

	static void dar(ServerPlayer jugador, String objeto) {
		Obra.ejecutar(jugador.level().getServer(), "give " + jugador.getScoreboardName() + " minecraft:" + objeto);
	}

	public static void forjar(ServerPlayer jugador, int i) {
		if (!enCiudad(jugador)) {
			return;
		}
		Armeria a = Armeria.CATALOGO[i];
		if (MictlanRpg.datos(jugador).nivel() < a.nivel()) {
			Comandos.decir(jugador, "Necesitas nivel " + a.nivel() + ".");
		} else if (!MictlanRpg.tieneLogro(jugador, 10 + i)) {
			MictlanRpg.marcarLogro(jugador, 10 + i);
			dar(jugador, a.objeto());
			Comandos.decir(jugador, "Tonatiuh te entrega: " + a.nombre());
		} else {
			Comandos.decir(jugador, "Ya recibiste esa arma.");
		}
		Menu.npc(jugador, "Tonatiuh");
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
			Obra.ejecutar(s, "effect give " + n + " minecraft:speed 6 3 true");
			Obra.ejecutar(s, "effect give " + n + " minecraft:jump_boost 6 1 true");
		} else {
			Obra.ejecutar(s, "effect give " + n + " minecraft:strength 10 1");
			for (String efecto : new String[] {"weakness", "slowness"}) {
				Obra.ejecutar(s, "execute at " + n + " run effect give @e[type=!minecraft:player,type=!minecraft:villager,distance=..8] minecraft:"
						+ efecto + " 8 1");
			}
		}
	}
}
