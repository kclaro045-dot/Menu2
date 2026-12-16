package com.menu;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;

public class MenuCliente implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping tecla = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.menu.abrir", InputConstants.Type.KEYBOARD, InputConstants.KEY_G, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (tecla.consumeClick()) {
                if (client.player != null) ClientPlayNetworking.send(new Accion(-1));
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(Estado.TYPE, (estado, context) -> {
            var gui = context.client().gui;
            if (gui.screen() instanceof PantallaMenu menu) menu.actualizar(estado);
            else gui.setScreen(new PantallaMenu(estado));
        });
    }
}
