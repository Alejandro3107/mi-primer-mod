package com.mictlan.rpg;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;

/** Poderes de las armas únicas: uno al golpear y otro con la tecla del arma. */
public final class Poderes {
	private static final Map<String, Long> ESPERAS = new HashMap<>();

	private record Poder(String nombre, int segundos, double alcance) {
	}

	private Poderes() {
	}

	/** Identificador del arma única, o "" si el objeto no lo es. */
	private static String arma(ItemStack objeto) {
		Identifier modelo = objeto.get(DataComponents.ITEM_MODEL);
		if (modelo == null || !modelo.getNamespace().equals(MictlanRpg.MOD_ID)) {
			return "";
		}
		return modelo.getPath();
	}

	/** Alcance 0: el poder se usa aunque no haya enemigos cerca. */
	private static Poder poder(String id) {
		return switch (id) {
			case "macuahuitl" -> new Poder("Tajo giratorio", 10, 4.5);
			case "tepoztopilli" -> new Poder("Empalar", 10, 10);
			case "arco_mixcoatl" -> new Poder("Lluvia de estrellas", 15, 24);
			case "atlatl" -> new Poder("Dardo perforante", 12, 32);
			case "chimalli" -> new Poder("Muralla del jaguar", 25, 0);
			case "lanza_tlaloc" -> new Poder("Tormenta de Tláloc", 18, 14);
			case "macuahuitl_jade" -> new Poder("Aliento de jade", 30, 0);
			case "hacha_huitzilopochtli" -> new Poder("Furia solar", 20, 6);
			case "garra_tlaltecuhtli" -> new Poder("Terremoto", 20, 8);
			case "filo_espejo" -> new Poder("Humo del espejo", 25, 8);
			case "macuahuitl_sol" -> new Poder("Quinto Sol", 40, 12);
			case "cuchillo_obsidiana" -> new Poder("Sombra del sacerdote", 30, 0);
			case "pelota_sagrada" -> new Poder("Juego sagrado", 15, 8);
			case "mazo_sol" -> new Poder("Salto solar", 20, 0);
			default -> null;
		};
	}

	private static List<LivingEntity> enemigos(ServerPlayer jugador, double radio) {
		return jugador.level()
				.getEntitiesOfClass(LivingEntity.class, jugador.getBoundingBox().inflate(radio),
						e -> e.isAlive() && e.getType().getCategory() == MobCategory.MONSTER)
				.stream()
				.sorted(Comparator.comparingDouble((LivingEntity e) -> e.distanceToSqr(jugador)))
				.toList();
	}

	/** Usa el poder del arma en la mano principal o, si no tiene, en la secundaria. */
	public static void activar(ServerPlayer jugador) {
		String id = arma(jugador.getMainHandItem());
		if (poder(id) == null) {
			id = arma(jugador.getOffhandItem());
		}
		Poder p = poder(id);
		if (p == null) {
			Comandos.decir(jugador, "Sostén un arma única para usar su poder.");
			return;
		}
		MinecraftServer s = jugador.level().getServer();
		String clave = jugador.getStringUUID() + id;
		long ahora = s.overworld().getGameTime();
		long libre = ESPERAS.getOrDefault(clave, 0L);
		if (ahora < libre && libre - ahora <= p.segundos() * 20L) {
			Comandos.decir(jugador, p.nombre() + ": espera " + ((libre - ahora) / 20 + 1) + " segundos.");
			return;
		}
		List<LivingEntity> cerca = p.alcance() > 0 ? enemigos(jugador, p.alcance()) : enemigos(jugador, 5);
		if (p.alcance() > 0 && cerca.isEmpty()) {
			Comandos.decir(jugador, "No hay enemigos cerca.");
			return;
		}
		ESPERAS.put(clave, ahora + p.segundos() * 20L);
		lanzar(s, jugador.getScoreboardName(), id, cerca);
		Comandos.decir(jugador, "✦ " + p.nombre() + " ✦");
	}

	/** La lista viene ordenada del enemigo más cercano al más lejano. */
	private static void lanzar(MinecraftServer s, String yo, String id, List<LivingEntity> cerca) {
		switch (id) {
			case "macuahuitl" -> {
				aqui(s, yo, "particle minecraft:sweep_attack ~ ~1 ~ 2 0.2 2 0 24", "entity.player.attack.sweep");
				for (LivingEntity e : cerca) {
					danar(s, e, 12, "player_attack", yo);
				}
			}
			case "tepoztopilli" -> {
				LivingEntity e = cerca.get(0);
				marca(s, e, "crit");
				efecto(s, e, "slowness", 3, 5);
				danar(s, e, 18, "player_attack", yo);
			}
			case "arco_mixcoatl" -> {
				aqui(s, yo, "particle minecraft:end_rod ~ ~4 ~ 4 1 4 0.05 80", "entity.arrow.shoot");
				for (LivingEntity e : cerca.stream().limit(6).toList()) {
					marca(s, e, "end_rod");
					efecto(s, e, "glowing", 6, 0);
					danar(s, e, 14, "magic", yo);
				}
			}
			case "atlatl" -> {
				LivingEntity e = cerca.get(0);
				aqui(s, yo, "particle minecraft:crit ~ ~1 ~ 0.5 0.5 0.5 0.4 30", "item.trident.throw");
				marca(s, e, "crit");
				efecto(s, e, "glowing", 8, 0);
				danar(s, e, 30, "magic", yo);
			}
			case "chimalli" -> {
				aqui(s, yo, "particle minecraft:totem_of_undying ~ ~1 ~ 1.5 0.5 1.5 0.1 60", "item.shield.block");
				propio(s, yo, "resistance", 6, 3);
				for (LivingEntity e : cerca) {
					efecto(s, e, "slowness", 5, 3);
					danar(s, e, 6, "player_attack", yo);
				}
			}
			case "lanza_tlaloc" -> {
				aqui(s, yo, "particle minecraft:splash ~ ~3 ~ 5 1 5 0 200", "entity.lightning_bolt.thunder");
				for (LivingEntity e : cerca.stream().limit(4).toList()) {
					marca(s, e, "electric_spark");
					efecto(s, e, "slowness", 4, 2);
					danar(s, e, 20, "lightning_bolt", yo);
				}
			}
			case "macuahuitl_jade" -> {
				aqui(s, yo, "particle minecraft:happy_villager ~ ~1 ~ 1 1 1 0 60", "block.beacon.activate");
				propio(s, yo, "regeneration", 8, 2);
				propio(s, yo, "absorption", 20, 3);
			}
			case "hacha_huitzilopochtli" -> {
				aqui(s, yo, "particle minecraft:flame ~ ~1 ~ 3 0.5 3 0.05 150", "item.firecharge.use");
				propio(s, yo, "strength", 8, 1);
				for (LivingEntity e : cerca) {
					quemar(s, e);
					danar(s, e, 16, "player_attack", yo);
				}
			}
			case "garra_tlaltecuhtli" -> {
				aqui(s, yo, "particle minecraft:explosion ~ ~ ~ 3 0.2 3 0 20", "entity.generic.explode");
				for (LivingEntity e : cerca) {
					efecto(s, e, "levitation", 1, 5);
					efecto(s, e, "slowness", 4, 3);
					danar(s, e, 18, "player_attack", yo);
				}
			}
			case "filo_espejo" -> {
				aqui(s, yo, "particle minecraft:large_smoke ~ ~1 ~ 3 1 3 0.02 200", "entity.wither.shoot");
				propio(s, yo, "invisibility", 6, 0);
				propio(s, yo, "speed", 6, 2);
				for (LivingEntity e : cerca) {
					efecto(s, e, "weakness", 8, 2);
					efecto(s, e, "slowness", 8, 2);
					danar(s, e, 20, "magic", yo);
				}
			}
			case "macuahuitl_sol" -> {
				aqui(s, yo, "particle minecraft:end_rod ~ ~1 ~ 0.5 0.5 0.5 0.5 300", "entity.ender_dragon.growl");
				propio(s, yo, "instant_health", 1, 2);
				propio(s, yo, "strength", 10, 1);
				for (LivingEntity e : cerca) {
					marca(s, e, "flame");
					quemar(s, e);
					danar(s, e, 40, "magic", yo);
				}
			}
			case "cuchillo_obsidiana" -> {
				aqui(s, yo, "particle minecraft:smoke ~ ~1 ~ 0.5 1 0.5 0.02 80", "entity.illusioner.mirror_move");
				propio(s, yo, "invisibility", 8, 0);
				propio(s, yo, "speed", 8, 2);
				propio(s, yo, "strength", 8, 2);
			}
			case "pelota_sagrada" -> {
				aqui(s, yo, "particle minecraft:item_slime ~ ~1 ~ 3 0.5 3 0 80", "entity.slime.jump");
				for (LivingEntity e : cerca) {
					efecto(s, e, "levitation", 2, 3);
					danar(s, e, 10, "player_attack", yo);
				}
			}
			case "mazo_sol" -> {
				aqui(s, yo, "particle minecraft:flame ~ ~ ~ 1 0.1 1 0.1 80", "entity.breeze.wind_burst");
				propio(s, yo, "jump_boost", 4, 9);
				propio(s, yo, "resistance", 7, 4);
			}
			default -> {
			}
		}
	}

	/** Efecto que acompaña a cada golpe cuerpo a cuerpo (como mucho una vez por segundo). */
	public static void golpe(ServerPlayer jugador, LivingEntity objetivo) {
		if (objetivo.getType().getCategory() != MobCategory.MONSTER) {
			return;
		}
		String id = arma(jugador.getMainHandItem());
		if (poder(id) == null) {
			return;
		}
		MinecraftServer s = jugador.level().getServer();
		String clave = jugador.getStringUUID() + "golpe";
		long ahora = s.overworld().getGameTime();
		long libre = ESPERAS.getOrDefault(clave, 0L);
		if (ahora < libre && libre - ahora <= 20) {
			return;
		}
		ESPERAS.put(clave, ahora + 20);
		String yo = jugador.getScoreboardName();
		switch (id) {
			case "macuahuitl" -> efecto(s, objetivo, "slowness", 3, 1);
			case "tepoztopilli" -> efecto(s, objetivo, "weakness", 4, 0);
			case "lanza_tlaloc" -> efecto(s, objetivo, "slowness", 4, 2);
			case "macuahuitl_jade" -> propio(s, yo, "regeneration", 3, 1);
			case "hacha_huitzilopochtli", "mazo_sol" -> quemar(s, objetivo);
			case "garra_tlaltecuhtli", "pelota_sagrada" -> efecto(s, objetivo, "levitation", 1, 2);
			case "filo_espejo" -> {
				efecto(s, objetivo, "weakness", 5, 1);
				efecto(s, objetivo, "glowing", 5, 0);
			}
			case "macuahuitl_sol" -> {
				quemar(s, objetivo);
				propio(s, yo, "regeneration", 3, 1);
			}
			case "cuchillo_obsidiana" -> efecto(s, objetivo, "wither", 4, 1);
			default -> {
			}
		}
	}

	private static void aqui(MinecraftServer s, String yo, String particulas, String sonido) {
		Obra.ejecutar(s, "execute at " + yo + " run " + particulas);
		Obra.ejecutar(s, "execute at " + yo + " run playsound minecraft:" + sonido + " player @a ~ ~ ~ 1 1");
	}

	private static void marca(MinecraftServer s, LivingEntity e, String particula) {
		Obra.ejecutar(s, "execute at " + e.getStringUUID() + " run particle minecraft:" + particula + " ~ ~1 ~ 0.3 1 0.3 0.1 40");
	}

	private static void danar(MinecraftServer s, LivingEntity e, int puntos, String tipo, String yo) {
		Obra.ejecutar(s, "damage " + e.getStringUUID() + " " + puntos + " minecraft:" + tipo + " by " + yo);
	}

	private static void efecto(MinecraftServer s, LivingEntity e, String efecto, int segundos, int fuerza) {
		Obra.ejecutar(s, "effect give " + e.getStringUUID() + " minecraft:" + efecto + " " + segundos + " " + fuerza);
	}

	private static void propio(MinecraftServer s, String yo, String efecto, int segundos, int fuerza) {
		Obra.ejecutar(s, "effect give " + yo + " minecraft:" + efecto + " " + segundos + " " + fuerza);
	}

	private static void quemar(MinecraftServer s, LivingEntity e) {
		Obra.ejecutar(s, "data merge entity " + e.getStringUUID() + " {Fire:100s}");
	}
}
