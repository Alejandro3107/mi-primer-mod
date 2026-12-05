package com.mictlan.rpg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Avance en las misiones. En las secundarias, -1 significa "no aceptada". */
public record Historia(int etapa, boolean activa, int progreso, int caza, int aranas) {
	public static final int META_CAZA = 10;
	public static final int META_ARANAS = 5;

	public static final Codec<Historia> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.fieldOf("etapa").forGetter(Historia::etapa),
			Codec.BOOL.fieldOf("activa").forGetter(Historia::activa),
			Codec.INT.fieldOf("progreso").forGetter(Historia::progreso),
			Codec.INT.fieldOf("caza").forGetter(Historia::caza),
			Codec.INT.fieldOf("aranas").forGetter(Historia::aranas)
	).apply(i, Historia::new));

	public static Historia nueva() {
		return new Historia(0, false, 0, -1, -1);
	}

	public boolean terminada() {
		return etapa >= Mision.PRINCIPALES.length;
	}

	public Mision actual() {
		return Mision.PRINCIPALES[etapa];
	}

	public boolean lista() {
		return !terminada() && activa && progreso >= actual().meta();
	}

	public Historia aceptar() {
		return new Historia(etapa, true, 0, caza, aranas);
	}

	public Historia avanzar() {
		return new Historia(etapa + 1, false, 0, caza, aranas);
	}

	public Historia conCaza(int valor) {
		return new Historia(etapa, activa, progreso, valor, aranas);
	}

	public Historia conAranas(int valor) {
		return new Historia(etapa, activa, progreso, caza, valor);
	}

	/** Registra una victoria. "nombre" es el nombre de la víctima y "tipo" su identificador. */
	public Historia victoria(String nombre, String tipo) {
		int p = progreso;
		if (!terminada() && activa && p < actual().meta()
				&& (actual().jefe() == null || actual().jefe().nombre().equals(nombre))) {
			p++;
		}
		int c = caza >= 0 ? Math.min(META_CAZA, caza + 1) : caza;
		int a = aranas >= 0 && tipo.endsWith("spider") ? Math.min(META_ARANAS, aranas + 1) : aranas;
		return new Historia(etapa, activa, p, c, a);
	}
}
