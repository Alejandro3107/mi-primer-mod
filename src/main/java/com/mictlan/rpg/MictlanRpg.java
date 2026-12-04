package com.mictlan.rpg;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;

public class MictlanRpg implements ModInitializer {
	public static final String MOD_ID = "mictlan_rpg";

	private static final AttachmentType<DatosRpg> DATOS = AttachmentRegistry.create(
			id("datos"),
			builder -> builder.persistent(DatosRpg.CODEC).copyOnDeath());

	public static Identifier id(String nombre) {
		return Identifier.fromNamespaceAndPath(MOD_ID, nombre);
	}

	public static DatosRpg datos(ServerPlayer jugador) {
		return jugador.getAttachedOrElse(DATOS, DatosRpg.nuevo());
	}

	public static void guardar(ServerPlayer jugador, DatosRpg datos) {
		jugador.setAttached(DATOS, datos);
	}

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registro, entorno) -> Comandos.registrar(dispatcher));

		ServerPlayerEvents.JOIN.register(jugador -> {
			Bonificaciones.aplicar(jugador);
			if (!datos(jugador).guerrero()) {
				Comandos.decir(jugador, "Mictlan RPG: escribe /mictlan elegir guerrero para comenzar.");
			}
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((anterior, jugador, vivo) -> {
			Bonificaciones.aplicar(jugador);
			if (!vivo) {
				jugador.setHealth(jugador.getMaxHealth());
			}
		});

		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((mundo, atacante, victima, fuenteDano) -> {
			if (!(atacante instanceof ServerPlayer jugador) || victima.getType().getCategory() != MobCategory.MONSTER) {
				return;
			}
			DatosRpg antes = datos(jugador);
			if (!antes.guerrero() || antes.nivel() >= DatosRpg.NIVEL_MAXIMO) {
				return;
			}
			int ganada = Math.max(1, (int) (victima.getMaxHealth() / 2));
			DatosRpg despues = antes.ganarXp(ganada);
			guardar(jugador, despues);
			Comandos.decir(jugador, "+" + ganada + " XP");
			if (despues.nivel() > antes.nivel()) {
				Comandos.decir(jugador, "¡Subiste al nivel " + despues.nivel() + "! Puntos disponibles: " + despues.puntos());
			}
		});
	}
}
