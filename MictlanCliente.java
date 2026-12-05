package com.mictlan.rpg;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.sdl.SDLScancode;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

/** Teclas del mod. Se pueden cambiar en Opciones > Controles. */
public class MictlanCliente implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KeyMapping.Category categoria = KeyMapping.Category.register(MictlanRpg.id("teclas"));
		// El orden coincide con los números que interpreta Acciones.tecla
		KeyMapping[] teclas = {
				crear("carrera", SDLScancode.SDL_SCANCODE_R, categoria),
				crear("rugido", SDLScancode.SDL_SCANCODE_V, categoria),
				crear("piel", SDLScancode.SDL_SCANCODE_Z, categoria),
				crear("menu", SDLScancode.SDL_SCANCODE_K, categoria),
				crear("poder", SDLScancode.SDL_SCANCODE_B, categoria)
		};
		ClientTickEvents.END_CLIENT_TICK.register(cliente -> {
			if (cliente.getConnection() == null) {
				return;
			}
			for (int i = 0; i < teclas.length; i++) {
				while (teclas[i].consumeClick()) {
					ClientPlayNetworking.send(new TeclaPayload(i));
				}
			}
		});
	}

	private static KeyMapping crear(String nombre, int codigo, KeyMapping.Category categoria) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.mictlan_rpg." + nombre,
				InputConstants.Type.KEYBOARD, codigo, categoria));
	}
}
