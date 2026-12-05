package com.mictlan.rpg;

/** Armas que forja Tonatiuh según tu nivel. */
public record Armeria(String nombre, int nivel, String objeto) {
	public static final Armeria[] CATALOGO = {
			new Armeria("Tepoztopilli", 3, "iron_spear[item_model=\"mictlan_rpg:tepoztopilli\",custom_name=\"Tepoztopilli\",enchantments={\"minecraft:sharpness\":2}]"),
			new Armeria("Átlatl de guerra", 6, "crossbow[item_model=\"mictlan_rpg:atlatl\",custom_name=\"Átlatl de guerra\",enchantments={\"minecraft:quick_charge\":3,\"minecraft:multishot\":1}]"),
			new Armeria("Escudo Chimalli", 10, "shield[item_model=\"mictlan_rpg:chimalli\",custom_name=\"Chimalli\",enchantments={\"minecraft:unbreaking\":3}]"),
			new Armeria("Macuahuitl de Jade", 15, "diamond_sword[item_model=\"mictlan_rpg:macuahuitl_jade\",custom_name=\"Macuahuitl de Jade\",enchantments={\"minecraft:sharpness\":4,\"minecraft:looting\":3}]"),
			new Armeria("Pechera del Jaguar", 20, "diamond_chestplate[custom_name=\"Pechera del Jaguar\",enchantments={\"minecraft:protection\":4}]")
	};
}
