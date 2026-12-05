package com.mictlan.rpg;

import java.util.Locale;
import java.util.function.Consumer;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Los botones del menú ejecutan estos comandos. */
public final class Comandos {
	private Comandos() {
	}

	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> subir = Commands.literal("subir");
		for (Atributo atributo : Atributo.values()) {
			subir.then(accion(atributo.name().toLowerCase(Locale.ROOT), j -> subir(j, atributo)));
		}
		LiteralArgumentBuilder<CommandSourceStack> mision = Commands.literal("mision");
		for (String a : new String[] {"aceptar", "entregar"}) {
			mision.then(accion(a, j -> Acciones.mision(j, a)));
		}

		LiteralArgumentBuilder<CommandSourceStack> forjar = Commands.literal("forjar");
		for (int i = 0; i < Armeria.CATALOGO.length; i++) {
			int indice = i;
			forjar.then(accion(Integer.toString(i + 1), j -> Acciones.forjar(j, indice)));
		}

		dispatcher.register(Commands.literal("mictlan")
				.executes(c -> {
					Menu.principal(c.getSource().getPlayerOrException());
					return 1;
				})
				.then(accion("menu", Menu::principal))
				.then(Commands.literal("elegir").then(accion("guerrero", Comandos::elegir)))
				.then(accion("fundar", Acciones::fundar))
				.then(accion("viajar", Acciones::viajar))
				.then(subir)
				.then(forjar)
				.then(accion("rastrear", Acciones::rastrear))
				.then(accion("rumor", Acciones::rumor))
				.then(accion("poder", Poderes::activar))
				.then(accion("reinvocar", Mazmorra::reinvocar))
				.then(mision)
				.then(Commands.literal("encargo")
						.then(accion("caza", j -> Acciones.encargo(j, "caza")))
						.then(accion("aranas", j -> Acciones.encargo(j, "aranas"))))
				.then(Commands.literal("habilidad")
						.then(accion("carrera", j -> Acciones.habilidad(j, "carrera")))
						.then(accion("rugido", j -> Acciones.habilidad(j, "rugido")))
						.then(accion("piel", j -> Acciones.habilidad(j, "piel")))));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> accion(String nombre, Consumer<ServerPlayer> que) {
		return Commands.literal(nombre).executes(c -> {
			que.accept(c.getSource().getPlayerOrException());
			return 1;
		});
	}

	private static void elegir(ServerPlayer jugador) {
		DatosRpg d = MictlanRpg.datos(jugador);
		if (!d.guerrero()) {
			MictlanRpg.guardar(jugador, d.comoGuerrero());
			Bonificaciones.aplicar(jugador);
			jugador.setHealth(jugador.getMaxHealth());
			decir(jugador, "Despiertas como Guerrero Jaguar.");
			Acciones.fundar(jugador);
			Acciones.viajar(jugador);
		}
	}

	private static void subir(ServerPlayer jugador, Atributo atributo) {
		DatosRpg d = MictlanRpg.datos(jugador);
		if (!d.guerrero() || d.puntos() <= 0) {
			decir(jugador, "No tienes puntos disponibles.");
		} else if (d.valor(atributo) >= DatosRpg.ATRIBUTO_MAXIMO) {
			decir(jugador, "Ese atributo ya está al máximo.");
		} else {
			MictlanRpg.guardar(jugador, d.mejorar(atributo));
			Bonificaciones.aplicar(jugador);
		}
		Menu.principal(jugador);
	}

	static void decir(ServerPlayer jugador, String texto) {
		jugador.sendSystemMessage(Component.literal(texto));
	}
}
