package com.mictlan.rpg;

/** Armas que forja Tonatiuh según tu nivel. */
public record Armeria(String nombre, int nivel, String objeto) {
	public static final Armeria[] CATALOGO = {
			new Armeria("Tepoztopilli", 3, Armas.TEPOZTOPILLI),
			new Armeria("Átlatl de guerra", 6, Armas.ATLATL),
			new Armeria("Escudo Chimalli", 10, Armas.CHIMALLI),
			new Armeria("Macuahuitl de Jade", 15, Armas.MACUAHUITL_JADE),
			new Armeria("Pechera del Jaguar", 20, "diamond_chestplate[custom_name=\"Pechera del Jaguar\",enchantments={\"minecraft:protection\":4}]")
	};
}
