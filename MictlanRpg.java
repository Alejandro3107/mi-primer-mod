package com.mictlan.rpg;

import java.util.List;
import java.util.stream.IntStream;

import com.mojang.serialization.Codec;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;

public class MictlanRpg implements ModInitializer {
	public static final String MOD_ID = "mictlan_rpg";

	private static final AttachmentType<DatosRpg> DATOS = AttachmentRegistry.create(
			id("datos"),
			builder -> builder.persistent(DatosRpg.CODEC).copyOnDeath());

	private static final AttachmentType<Historia> HISTORIA = AttachmentRegistry.create(
			id("historia_v4"),
			builder -> builder.persistent(Historia.CODEC).copyOnDeath());

	private static final AttachmentType<BlockPos> CIUDAD = AttachmentRegistry.create(
			id("ciudad_v4"),
			builder -> builder.persistent(BlockPos.CODEC));

	/** Número de mazmorra en la que está el jugador (0 = fuera). Se borra al morir. */
	private static final AttachmentType<Integer> DENTRO = AttachmentRegistry.create(
			id("dentro"),
			builder -> builder.persistent(Codec.INT));

	private static final AttachmentType<Integer> LOGROS = AttachmentRegistry.create(
			id("logros"),
			builder -> builder.persistent(Codec.INT).copyOnDeath());

	private static final List<AttachmentType<BlockPos>> PORTALES = IntStream.rangeClosed(1, Geo.SANTUARIO)
			.mapToObj(n -> AttachmentRegistry.<BlockPos>create(id("portal_v4_" + n),
					builder -> builder.persistent(BlockPos.CODEC)))
			.toList();

	public static int dentro(ServerPlayer jugador) {
		return jugador.getAttachedOrElse(DENTRO, 0);
	}

	public static void guardarDentro(ServerPlayer jugador, int mazmorra) {
		jugador.setAttached(DENTRO, mazmorra);
	}

	public static boolean tieneLogro(ServerPlayer jugador, int numero) {
		return (jugador.getAttachedOrElse(LOGROS, 0) & (1 << numero)) != 0;
	}

	public static void marcarLogro(ServerPlayer jugador, int numero) {
		jugador.setAttached(LOGROS, jugador.getAttachedOrElse(LOGROS, 0) | (1 << numero));
	}

	public static BlockPos portal(MinecraftServer servidor, int numero) {
		return servidor.overworld().getAttachedOrElse(PORTALES.get(numero - 1), null);
	}

	public static void guardarPortal(MinecraftServer servidor, int numero, BlockPos pos) {
		servidor.overworld().setAttached(PORTALES.get(numero - 1), pos);
	}

	private static final AttachmentType<Boolean> ALDEANOS = AttachmentRegistry.create(
			id("aldeanos_v4"),
			builder -> builder.persistent(Codec.BOOL));

	public static boolean hayAldeanos(MinecraftServer servidor) {
		return servidor.overworld().getAttachedOrElse(ALDEANOS, false);
	}

	public static void marcarAldeanos(MinecraftServer servidor) {
		servidor.overworld().setAttached(ALDEANOS, true);
	}

	public static Identifier id(String nombre) {
		return Identifier.fromNamespaceAndPath(MOD_ID, nombre);
	}

	public static DatosRpg datos(ServerPlayer jugador) {
		return jugador.getAttachedOrElse(DATOS, DatosRpg.nuevo());
	}

	public static void guardar(ServerPlayer jugador, DatosRpg datos) {
		jugador.setAttached(DATOS, datos);
	}

	public static Historia historia(ServerPlayer jugador) {
		return jugador.getAttachedOrElse(HISTORIA, Historia.nueva());
	}

	public static void guardarHistoria(ServerPlayer jugador, Historia historia) {
		jugador.setAttached(HISTORIA, historia);
	}

	/** Centro de Chichén Itzá, o null si aún no se ha fundado. */
	public static BlockPos ciudad(MinecraftServer servidor) {
		return servidor.overworld().getAttachedOrElse(CIUDAD, null);
	}

	public static void guardarCiudad(MinecraftServer servidor, BlockPos centro) {
		servidor.overworld().setAttached(CIUDAD, centro);
	}

	public static void darXp(ServerPlayer jugador, int cantidad) {
		DatosRpg antes = datos(jugador);
		if (!antes.guerrero() || antes.nivel() >= DatosRpg.NIVEL_MAXIMO) {
			return;
		}
		DatosRpg despues = antes.ganarXp(cantidad);
		guardar(jugador, despues);
		Comandos.decir(jugador, "+" + cantidad + " XP");
		if (despues.nivel() > antes.nivel()) {
			Comandos.decir(jugador, "¡Subiste al nivel " + despues.nivel() + "! Pulsa G para usar tus puntos.");
		}
	}

	@Override
	public void onInitialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registro, entorno) -> Comandos.registrar(dispatcher));

		PayloadTypeRegistry.serverboundPlay().register(TeclaPayload.TYPE, TeclaPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(TeclaPayload.TYPE, (aviso, contexto) -> contexto.player().level()
				.getServer().execute(() -> Acciones.tecla(contexto.player(), aviso.accion())));

		ServerTickEvents.END_SERVER_TICK.register(Mazmorra::tick);

		ServerPlayerEvents.JOIN.register(jugador -> {
			Bonificaciones.aplicar(jugador);
			Comandos.decir(jugador, "Mictlán RPG: pulsa G para abrir el menú.");
		});

		ServerPlayerEvents.AFTER_RESPAWN.register((anterior, jugador, vivo) -> {
			Bonificaciones.aplicar(jugador);
			if (!vivo) {
				jugador.setHealth(jugador.getMaxHealth());
			}
		});

		UseEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (!(player instanceof ServerPlayer jugador) || entity.getCustomName() == null
					|| !entity.getType().getDescriptionId().endsWith("villager")) {
				return InteractionResult.PASS;
			}
			String nombre = entity.getCustomName().getString();
			if (!nombre.equals("Itzel") && !nombre.equals("Balam") && !nombre.equals("Nicté")
					&& !nombre.equals("Tonatiuh")) {
				return InteractionResult.PASS;
			}
			if (hand == InteractionHand.MAIN_HAND) {
				Menu.npc(jugador, nombre);
			}
			return InteractionResult.SUCCESS;
		});

		AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
			if (player instanceof ServerPlayer jugador && entity instanceof LivingEntity objetivo) {
				Poderes.golpe(jugador, objetivo);
			}
			return InteractionResult.PASS;
		});

		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((mundo, atacante, victima, fuenteDano) -> {
			if (!(atacante instanceof ServerPlayer jugador) || victima.getType().getCategory() != MobCategory.MONSTER
					|| !datos(jugador).guerrero()) {
				return;
			}
			String nombre = victima.getCustomName() == null ? "" : victima.getCustomName().getString();
			Historia antes = historia(jugador);
			Historia despues = antes.victoria(nombre, victima.getType().getDescriptionId());
			guardarHistoria(jugador, despues);
			if (despues.lista() && !antes.lista()) {
				Comandos.decir(jugador, "¡Objetivo cumplido! Regresa con Itzel.");
			}
			Mazmorra.alDerrotar(jugador, nombre);
			darXp(jugador, Math.max(1, (int) (victima.getMaxHealth() / 2)));
		});
	}
}
