package com.mictlan.rpg;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Convierte los atributos del RPG en mejoras reales dentro del juego. */
public final class Bonificaciones {
	private Bonificaciones() {
	}

	public static void aplicar(ServerPlayer jugador) {
		DatosRpg d = MictlanRpg.datos(jugador);
		if (!d.guerrero()) {
			return;
		}
		// Guerrero: +1 de ataque y +2 corazones de base
		poner(jugador, Attributes.ATTACK_DAMAGE, "fuerza", 1.0 + d.fuerza() * 0.5,
				AttributeModifier.Operation.ADD_VALUE);
		poner(jugador, Attributes.MAX_HEALTH, "vitalidad", 4.0 + d.vitalidad() * 2.0,
				AttributeModifier.Operation.ADD_VALUE);
		poner(jugador, Attributes.MOVEMENT_SPEED, "agilidad", d.agilidad() * 0.01,
				AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
	}

	private static void poner(ServerPlayer jugador, Holder<Attribute> atributo, String nombre, double cantidad,
			AttributeModifier.Operation operacion) {
		AttributeInstance instancia = jugador.getAttribute(atributo);
		if (instancia == null) {
			return;
		}
		Identifier id = MictlanRpg.id(nombre);
		instancia.removeModifier(id);
		instancia.addPermanentModifier(new AttributeModifier(id, cantidad, operacion));
	}
}
