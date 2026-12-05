package com.mictlan.rpg;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;

/** Ayudas para construir con comandos, con coordenadas relativas a un centro. */
public record Obra(MinecraftServer servidor, BlockPos c) {
	public static void ejecutar(MinecraftServer servidor, String comando) {
		servidor.getCommands().performPrefixedCommand(
				servidor.createCommandSourceStack().withSuppressedOutput(), comando);
	}

	public String punto(int x, int y, int z) {
		return (c.getX() + x) + " " + (c.getY() + y) + " " + (c.getZ() + z);
	}

	public void rellenar(int x1, int y1, int z1, int x2, int y2, int z2, String bloque) {
		ejecutar(servidor, "fill " + punto(x1, y1, z1) + " " + punto(x2, y2, z2) + " minecraft:" + bloque);
	}

	public void poner(int x, int y, int z, String bloque) {
		ejecutar(servidor, "setblock " + punto(x, y, z) + " minecraft:" + bloque);
	}
}
