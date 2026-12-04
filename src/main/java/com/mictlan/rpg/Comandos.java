package com.mictlan.rpg;

import java.util.Locale;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class Comandos {
	private Comandos() {
	}

	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> subir = Commands.literal("subir");
		for (Atributo atributo : Atributo.values()) {
			subir.then(Commands.literal(atributo.name().toLowerCase(Locale.ROOT))
					.executes(c -> subir(c.getSource(), atributo)));
		}

		dispatcher.register(Commands.literal("mictlan")
				.then(Commands.literal("elegir")
						.then(Commands.literal("guerrero").executes(c -> elegir(c.getSource()))))
				.then(Commands.literal("estado").executes(c -> estado(c.getSource())))
				.then(subir));
	}

	private static int elegir(CommandSourceStack fuente) throws CommandSyntaxException {
		ServerPlayer jugador = fuente.getPlayerOrException();
		DatosRpg d = MictlanRpg.datos(jugador);
		if (d.guerrero()) {
			decir(jugador, "Ya eres un guerrero.");
			return 0;
		}
		MictlanRpg.guardar(jugador, d.comoGuerrero());
		Bonificaciones.aplicar(jugador);
		jugador.setHealth(jugador.getMaxHealth());
		decir(jugador, "Despiertas como Guerrero Jaguar.");
		decir(jugador, "El Mictlán se ha abierto y sus criaturas caminan en la noche. Derrótalas para hacerte fuerte.");
		return 1;
	}

	private static int estado(CommandSourceStack fuente) throws CommandSyntaxException {
		ServerPlayer jugador = fuente.getPlayerOrException();
		DatosRpg d = MictlanRpg.datos(jugador);
		if (!d.guerrero()) {
			decir(jugador, "Aún no tienes clase. Usa /mictlan elegir guerrero");
			return 0;
		}
		decir(jugador, "=== Guerrero Jaguar ===");
		decir(jugador, "Nivel " + d.nivel() + (d.nivel() >= DatosRpg.NIVEL_MAXIMO ? " (máximo)"
				: " | XP " + d.xp() + "/" + DatosRpg.xpNecesaria(d.nivel())));
		decir(jugador, "Fuerza " + d.fuerza() + " | Vitalidad " + d.vitalidad() + " | Agilidad " + d.agilidad());
		decir(jugador, "Puntos disponibles: " + d.puntos());
		return 1;
	}

	private static int subir(CommandSourceStack fuente, Atributo atributo) throws CommandSyntaxException {
		ServerPlayer jugador = fuente.getPlayerOrException();
		DatosRpg d = MictlanRpg.datos(jugador);
		if (!d.guerrero() || d.puntos() <= 0) {
			decir(jugador, "No tienes puntos disponibles.");
			return 0;
		}
		if (d.valor(atributo) >= DatosRpg.ATRIBUTO_MAXIMO) {
			decir(jugador, "Ese atributo ya está al máximo.");
			return 0;
		}
		DatosRpg nuevo = d.mejorar(atributo);
		MictlanRpg.guardar(jugador, nuevo);
		Bonificaciones.aplicar(jugador);
		decir(jugador, atributo.name().toLowerCase(Locale.ROOT) + " ahora es " + nuevo.valor(atributo)
				+ ". Puntos restantes: " + nuevo.puntos());
		return 1;
	}

	static void decir(ServerPlayer jugador, String texto) {
		jugador.sendSystemMessage(Component.literal(texto));
	}
}
