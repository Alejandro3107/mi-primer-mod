package com.mictlan.rpg;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Progreso de un jugador. Es inmutable: cada cambio crea una copia nueva. */
public record DatosRpg(boolean guerrero, int nivel, int xp, int puntos, int fuerza, int vitalidad, int agilidad) {
	public static final int NIVEL_MAXIMO = 50;
	public static final int ATRIBUTO_MAXIMO = 30;
	public static final int PUNTOS_POR_NIVEL = 3;

	public static final Codec<DatosRpg> CODEC = RecordCodecBuilder.create(instancia -> instancia.group(
			Codec.BOOL.fieldOf("guerrero").forGetter(DatosRpg::guerrero),
			Codec.INT.fieldOf("nivel").forGetter(DatosRpg::nivel),
			Codec.INT.fieldOf("xp").forGetter(DatosRpg::xp),
			Codec.INT.fieldOf("puntos").forGetter(DatosRpg::puntos),
			Codec.INT.fieldOf("fuerza").forGetter(DatosRpg::fuerza),
			Codec.INT.fieldOf("vitalidad").forGetter(DatosRpg::vitalidad),
			Codec.INT.fieldOf("agilidad").forGetter(DatosRpg::agilidad)
	).apply(instancia, DatosRpg::new));

	public static DatosRpg nuevo() {
		return new DatosRpg(false, 1, 0, 0, 0, 0, 0);
	}

	public DatosRpg comoGuerrero() {
		return new DatosRpg(true, nivel, xp, puntos, fuerza, vitalidad, agilidad);
	}

	public static int xpNecesaria(int nivel) {
		return 20 + (nivel - 1) * 15;
	}

	public DatosRpg ganarXp(int cantidad) {
		int n = nivel;
		int x = xp + cantidad;
		int p = puntos;
		while (n < NIVEL_MAXIMO && x >= xpNecesaria(n)) {
			x -= xpNecesaria(n);
			n++;
			p += PUNTOS_POR_NIVEL;
		}
		if (n >= NIVEL_MAXIMO) {
			x = 0;
		}
		return new DatosRpg(guerrero, n, x, p, fuerza, vitalidad, agilidad);
	}

	public DatosRpg mejorar(Atributo atributo) {
		return new DatosRpg(guerrero, nivel, xp, puntos - 1,
				fuerza + (atributo == Atributo.FUERZA ? 1 : 0),
				vitalidad + (atributo == Atributo.VITALIDAD ? 1 : 0),
				agilidad + (atributo == Atributo.AGILIDAD ? 1 : 0));
	}

	public int valor(Atributo atributo) {
		return switch (atributo) {
			case FUERZA -> fuerza;
			case VITALIDAD -> vitalidad;
			case AGILIDAD -> agilidad;
		};
	}
}
