package com.mictlan.rpg;

/** Cálculos de ubicación: dónde está cada portal y cómo describirlo. */
public final class Geo {
	public static final int SANTUARIO = 7;

	private Geo() {
	}

	/** Devuelve {x, z}. El rumbo depende de dónde se fundó la ciudad. */
	public static int[] destino(int ciudadX, int ciudadZ, int numero) {
		int distancia = numero == SANTUARIO ? 800 : Mision.PRINCIPALES[numero].jefe().distancia();
		double angulo = Math.toRadians(Math.floorMod(ciudadX * 31 + ciudadZ * 17 + numero * 137, 360));
		return new int[] {
				ciudadX + (int) Math.round(Math.cos(angulo) * distancia),
				ciudadZ + (int) Math.round(Math.sin(angulo) * distancia)};
	}

	public static double distancia(int x1, int z1, int x2, int z2) {
		return Math.hypot(x2 - x1, z2 - z1);
	}

	/** En el juego el norte es -Z y el este es +X. */
	public static String rumbo(int desdeX, int desdeZ, int hastaX, int hastaZ) {
		String[] nombres = {"este", "sureste", "sur", "suroeste", "oeste", "noroeste", "norte", "noreste"};
		double grados = Math.toDegrees(Math.atan2(hastaZ - desdeZ, hastaX - desdeX));
		return nombres[Math.floorMod((int) Math.round(grados / 45.0), 8)];
	}

	public static String pista(int x, int z, int[] destino) {
		long d = Math.round(distancia(x, z, destino[0], destino[1]) / 10.0) * 10;
		return "a unos " + d + " bloques hacia el " + rumbo(x, z, destino[0], destino[1]);
	}
}
