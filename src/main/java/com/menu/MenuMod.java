package com.menu;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MenuMod implements ModInitializer {
    public static Datos datos;
    public static final AttachmentType<String> HECHAS = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath("menu", "hechas"),
            b -> b.persistent(Codec.STRING).copyOnDeath());

    @Override
    public void onInitialize() {
        datos = Datos.cargar();
        Comandos.registrar();
        PayloadTypeRegistry.serverboundPlay().register(Accion.TYPE, Accion.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(Estado.TYPE, Estado.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(Accion.TYPE, (accion, context) -> {
            ServerPlayer player = context.player();
            int dia = (int) LocalDate.now().toEpochDay();
            String guardado = player.getAttached(HECHAS);
            List<String> hechas = new ArrayList<>(Arrays.asList((guardado == null ? "" : guardado).split(",")));
            hechas.removeIf(c -> c.startsWith("D") && !c.startsWith("D" + dia + ":"));

            Datos hoy = MenuMod.datos;
            int n = accion.mision();
            if (n >= 0 && n < 6 && hoy.mision(n) != null && !hechas.contains(Datos.clave(hoy.mision(n), n, dia))) {
                if (entregar(player, hoy.mision(n))) hechas.add(Datos.clave(hoy.mision(n), n, dia));
            }
            String texto = String.join(",", hechas);
            player.setAttached(HECHAS, texto);
            ServerPlayNetworking.send(player, new Estado(dia, texto, hoy.aTexto()));
        });
    }

    private static boolean entregar(ServerPlayer player, Datos.Mision m) {
        var inv = player.getInventory();
        var objeto = BuiltInRegistries.ITEM.getOptional(Identifier.parse(m.item())).orElse(null);
        if (objeto == null) return false;
        int tiene = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            if (inv.getItem(i).is(objeto)) tiene += inv.getItem(i).getCount();
        }
        if (tiene < m.cantidad()) {
            player.sendOverlayMessage(Component.literal("Te faltan " + (m.cantidad() - tiene)));
            return false;
        }
        int falta = m.cantidad();
        for (int i = 0; i < inv.getContainerSize() && falta > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.is(objeto)) {
                int sacar = Math.min(falta, stack.getCount());
                stack.shrink(sacar);
                falta -= sacar;
            }
        }
        BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("moneda", "moneda"))
                .ifPresent(moneda -> Block.popResource(player.level(), player.blockPosition(),
                        new ItemStack(moneda, m.premio())));
        player.sendOverlayMessage(Component.literal("¡Misión completada!"));
        return true;
    }
}
