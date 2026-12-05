package com.mictlan.rpg;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.server.level.ServerPlayer;

/** Ventanas con botones, usando los diálogos del propio juego. */
public final class Menu {
	private Menu() {
	}

	private static String texto(String t) {
		return "\"" + t.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\"";
	}

	private static String boton(String etiqueta, String comando) {
		return "{label:" + texto(etiqueta) + ",width:150,action:{type:\"minecraft:run_command\",command:"
				+ texto(comando) + "}}";
	}

	private static void abrir(ServerPlayer jugador, String titulo, String cuerpo, List<String> botones) {
		if (botones.isEmpty()) {
			botones.add(boton("Ver mi menú", "mictlan menu"));
		}
		String dialogo = "{type:\"minecraft:multi_action\",title:" + texto(titulo)
				+ ",pause:false,body:[{type:\"minecraft:plain_message\",width:300,contents:" + texto(cuerpo)
				+ "}],actions:[" + String.join(",", botones) + "],columns:2,exit_action:{label:\"Cerrar\"}}";
		Obra.ejecutar(jugador.level().getServer(),
				"dialog show " + jugador.getScoreboardName() + " " + dialogo);
	}

	public static void principal(ServerPlayer jugador) {
		DatosRpg d = MictlanRpg.datos(jugador);
		List<String> b = new ArrayList<>();
		if (!d.guerrero()) {
			b.add(boton("Ser Guerrero Jaguar", "mictlan elegir guerrero"));
			abrir(jugador, "Mictlán RPG", "Elige tu clase para comenzar.\nViajarás a la jungla más cercana y ahí se levantará Chichén Itzá.\n"
					+ "Usa un mundo nuevo. El juego se detendrá un momento mientras construye.", b);
			return;
		}
		Historia h = MictlanRpg.historia(jugador);
		StringBuilder t = new StringBuilder();
		t.append("Nivel ").append(d.nivel()).append("   XP ").append(d.xp()).append("/")
				.append(DatosRpg.xpNecesaria(d.nivel())).append("\nPuntos disponibles: ").append(d.puntos())
				.append("\nFuerza ").append(d.fuerza()).append("  Vitalidad ").append(d.vitalidad())
				.append("  Agilidad ").append(d.agilidad()).append("\n\n");
		if (h.terminada()) {
			t.append("¡Completaste la historia principal!");
		} else if (h.activa()) {
			t.append("Misión: ").append(h.actual().titulo()).append(" (").append(h.progreso()).append("/")
					.append(h.actual().meta()).append(")");
		} else {
			t.append("Habla con Itzel (clic derecho) para recibir una misión.");
		}
		if (h.caza() >= 0) {
			t.append("\nCacería: ").append(h.caza()).append("/").append(Historia.META_CAZA);
		}
		if (h.aranas() >= 0) {
			t.append("\nArañas: ").append(h.aranas()).append("/").append(Historia.META_ARANAS);
		}
		t.append("\nTeclas: R carrera, V rugido, Z piel, B arma, K menú");
		t.append("\nSecretos: ").append(Secretos.encontrados(jugador)).append("/").append(Secretos.TOTAL);
		b.add(boton("Poder del arma (B)", "mictlan poder"));
		b.add(boton("+1 Fuerza", "mictlan subir fuerza"));
		b.add(boton("+1 Vitalidad", "mictlan subir vitalidad"));
		b.add(boton("+1 Agilidad", "mictlan subir agilidad"));
		b.add(boton("Carrera del jaguar (nv 2)", "mictlan habilidad carrera"));
		b.add(boton("Rugido de guerra (nv 5)", "mictlan habilidad rugido"));
		b.add(boton("Piel de obsidiana (nv 10)", "mictlan habilidad piel"));
		if (MictlanRpg.dentro(jugador) > 0) {
			if (h.activa() && !h.lista()) {
				b.add(boton("Reinvocar jefe", "mictlan reinvocar"));
			}
		} else if (MictlanRpg.ciudad(jugador.level().getServer()) == null) {
			b.add(boton("Fundar Chichén Itzá", "mictlan fundar"));
		} else {
			b.add(boton("Viajar a Chichén Itzá", "mictlan viajar"));
			if (!h.terminada() && h.activa() && !h.lista() && h.actual().jefe() != null) {
				b.add(boton("Rastrear portal", "mictlan rastrear"));
			}
		}
		abrir(jugador, "Guerrero Jaguar", t.toString(), b);
	}

	public static void npc(ServerPlayer jugador, String nombre) {
		DatosRpg d = MictlanRpg.datos(jugador);
		if (!d.guerrero()) {
			principal(jugador);
			return;
		}
		Historia h = MictlanRpg.historia(jugador);
		List<String> b = new ArrayList<>();
		String t;
		if (nombre.equals("Itzel")) {
			if (h.terminada()) {
				t = "El Mictlán ha sido sellado. Chichén Itzá te recordará.";
			} else if (h.lista()) {
				t = "¡Lo lograste! Toma tu recompensa.";
				b.add(boton("Entregar misión", "mictlan mision entregar"));
			} else if (h.activa()) {
				t = h.actual().texto() + "\n\nProgreso: " + h.progreso() + "/" + h.actual().meta();
				if (h.actual().jefe() != null) {
					b.add(boton("Rastrear portal", "mictlan rastrear"));
				}
			} else {
				t = h.actual().titulo() + "\n\n" + h.actual().texto() + "\nRecompensa: " + h.actual().xp() + " XP";
				b.add(boton("Aceptar misión", "mictlan mision aceptar"));
			}
		} else if (nombre.equals("Balam")) {
			t = "Cazador: derrota " + Historia.META_CAZA + " monstruos. Recompensa: 80 XP y carne cocinada.";
			b.add(secundaria("caza", h.caza(), Historia.META_CAZA));
			b.add(boton("Escuchar un rumor", "mictlan rumor"));
		} else if (nombre.equals("Tonatiuh")) {
			t = "Herrero: forjo armas para guerreros que han demostrado su valor.";
			for (int i = 0; i < Armeria.CATALOGO.length; i++) {
				Armeria a = Armeria.CATALOGO[i];
				if (!MictlanRpg.tieneLogro(jugador, 10 + i)) {
					b.add(boton(a.nombre() + " (nv " + a.nivel() + ")", "mictlan forjar " + (i + 1)));
				}
			}
		} else {
			t = "Curandera: derrota " + Historia.META_ARANAS + " arañas. Recompensa: 70 XP y una manzana dorada.";
			b.add(secundaria("aranas", h.aranas(), Historia.META_ARANAS));
		}
		abrir(jugador, nombre, t, b);
	}

	private static String secundaria(String id, int progreso, int meta) {
		if (progreso < 0) {
			return boton("Aceptar encargo", "mictlan encargo " + id);
		}
		return boton(progreso >= meta ? "Cobrar recompensa" : "Progreso " + progreso + "/" + meta,
				"mictlan encargo " + id);
	}
}
