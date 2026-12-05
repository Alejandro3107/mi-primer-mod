package com.mictlan.rpg;

public record Mision(String titulo, String texto, int meta, Jefe jefe, int xp) {
	public static final Mision[] PRINCIPALES = {
			new Mision("El llamado de Chichén Itzá",
					"Guerrero, las sombras rodean la ciudad. Sal de la plaza y derrota 5 monstruos.", 5, null, 60),
			new Mision("La bestia del agua",
					"El Ahuízotl acecha al final del camino del este. Derrótalo.", 1,
					new Jefe(1, "Ahuízotl", "husk", 80, 5, 1.4, "", 56, 0), 120),
			new Mision("El señor de los murciélagos",
					"Camazotz, llegado de las leyendas mayas, aguarda en el camino del oeste.", 1,
					new Jefe(2, "Camazotz", "wither_skeleton", 140, 6, 1.4, "stone_sword", -56, 0), 200),
			new Mision("El llanto en la noche",
					"Cihuacóatl embruja el camino del sur. Rompe su hechizo.", 1,
					new Jefe(3, "Cihuacóatl", "witch", 180, 4, 1.5, "", 0, 56), 300),
			new Mision("El señor del Mictlán",
					"Mictlantecuhtli ha llegado a la plaza. Es la batalla final.", 1,
					new Jefe(4, "Mictlantecuhtli", "wither_skeleton", 350, 9, 2.0, "iron_sword", 0, 4), 600)
	};
}
