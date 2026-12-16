package com.menu;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class Comandos {
    public static void registrar() {
        CommandRegistrationCallback.EVENT.register((dispatcher, acceso, entorno) -> dispatcher.register(
                Commands.literal("menu")
                        .requires(Commands.hasPermission(new PermissionCheck.Require(
                                new Permission.HasCommandLevel(PermissionLevel.byId(2)))))
                        .then(Commands.literal("crear")
                                .then(crear("diaria", true))
                                .then(crear("secundaria", false)))
                        .then(Commands.literal("borrar")
                                .then(borrar("diaria", true))
                                .then(borrar("secundaria", false)))
                        .then(Commands.literal("receta")
                                .then(Commands.literal("agregar")
                                        .then(Commands.argument("nombre", StringArgument.greedyString())
                                                .executes(Comandos::agregarReceta)))
                                .then(Commands.literal("borrar")
                                        .then(Commands.argument("numero", IntegerArgument.integer(1, 1000))
                                                .executes(c -> {
                                                    int n = IntegerArgument.getInteger(c, "numero");
                                                    if (n > MenuMod.datos.recetas.size()) return avisar(c, "No existe esa receta.");
                                                    MenuMod.datos.recetas.remove(n - 1);
                                                    return guardar(c, "Receta borrada.");
                                                }))))
                        .then(Commands.literal("reiniciar").executes(c -> {
                            MenuMod.datos = Datos.porDefecto();
                            return guardar(c, "Menú restaurado.");
                        }))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> crear(String nombre, boolean diaria) {
        return Commands.literal(nombre).then(
                Commands.argument("cantidad", IntegerArgument.integer(1, 2000)).then(
                Commands.argument("premio", IntegerArgument.integer(0, 64)).then(
                Commands.argument("texto", StringArgument.greedyString()).executes(c -> {
                    ItemStack mano = c.getSource().getPlayerOrException().getMainHandItem();
                    if (mano.isEmpty()) return avisar(c, "Tené en la mano el objeto de la misión.");
                    var lista = diaria ? MenuMod.datos.diarias : MenuMod.datos.secundarias;
                    if (lista.size() >= 3) return avisar(c, "Ya hay 3. Borrá una primero.");
                    lista.add(new Datos.Mision(
                            StringArgument.getString(c, "texto"), id(mano),
                            IntegerArgument.getInteger(c, "cantidad"),
                            IntegerArgument.getInteger(c, "premio")));
                    return guardar(c, "Misión creada.");
                }))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> borrar(String nombre, boolean diaria) {
        return Commands.literal(nombre).then(
                Commands.argument("numero", IntegerArgument.integer(1, 3)).executes(c -> {
                    var lista = diaria ? MenuMod.datos.diarias : MenuMod.datos.secundarias;
                    int n = IntegerArgument.getInteger(c, "numero");
                    if (n > lista.size()) return avisar(c, "No existe esa misión.");
                    lista.remove(n - 1);
                    return guardar(c, "Misión borrada.");
                }));
    }

    /** Resultado: mano izquierda. Ingredientes: las 9 casillas de la barra rápida. */
    private static int agregarReceta(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer jugador = c.getSource().getPlayerOrException();
        ItemStack resultado = jugador.getOffhandItem();
        if (resultado.isEmpty()) return avisar(c, "Poné el resultado en la mano izquierda.");
        List<String> casillas = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            ItemStack s = jugador.getInventory().getItem(i);
            casillas.add(s.isEmpty() ? "" : id(s));
        }
        MenuMod.datos.recetas.add(new Datos.Receta(
                StringArgument.getString(c, "nombre"), id(resultado), casillas));
        return guardar(c, "Receta agregada.");
    }

    private static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    private static int avisar(CommandContext<CommandSourceStack> c, String texto) {
        c.getSource().sendFailure(Component.literal(texto));
        return 0;
    }

    private static int guardar(CommandContext<CommandSourceStack> c, String texto) {
        MenuMod.datos.guardar();
        c.getSource().sendSuccess(() -> Component.literal(texto + " Volvé a abrir el menú."), true);
        return 1;
    }
}
