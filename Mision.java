package com.mictlan.rpg;

public record Mision(String titulo, String texto, int meta, Jefe jefe, int xp) {
	public static final Mision[] PRINCIPALES = {
			new Mision("El llamado de Chichén Itzá",
					"Guerrero, las sombras rodean la ciudad. Sal de las murallas y derrota 5 monstruos.", 5, null, 80),
			jefe("La bestia del agua", "El Ahuízotl se oculta en una mazmorra. Encuentra su portal.", 150,
					new Jefe(1, "Ahuízotl", "husk", 100, 6, 2, 1.4, "", "husk", 300)),
			jefe("El señor de los murciélagos", "Camazotz, de las leyendas mayas, anida bajo tierra lejana.", 250,
					new Jefe(2, "Camazotz", "wither_skeleton", 180, 8, 4, 1.5, "stone_sword", "cave_spider", 500)),
			jefe("El llanto en la noche", "Cihuacóatl teje hechizos tras su portal. Rómpelos.", 350,
					new Jefe(3, "Cihuacóatl", "witch", 280, 9, 6, 1.6, "", "husk", 700)),
			jefe("El monstruo de la tierra", "Tlaltecuhtli ha despertado y la tierra tiembla.", 500,
					new Jefe(4, "Tlaltecuhtli", "ravager", 400, 13, 8, 1.3, "", "skeleton", 900)),
			jefe("El espejo humeante", "Tezcatlipoca te observa desde su laberinto de sombras.", 700,
					new Jefe(5, "Tezcatlipoca", "vindicator", 560, 14, 10, 1.9, "diamond_axe", "stray", 1100)),
			jefe("El señor del Mictlán", "Mictlantecuhtli espera en la mazmorra más lejana. Es la batalla final.", 1000,
					new Jefe(6, "Mictlantecuhtli", "wither_skeleton", 850, 17, 12, 2.3, "netherite_sword",
							"wither_skeleton", 1400))
	};

	private static Mision jefe(String titulo, String texto, int xp, Jefe jefe) {
		return new Mision(titulo, texto, 1, jefe, xp);
	}
}
