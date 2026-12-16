package com.menu;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;

public class PantallaMenu extends Screen {
    private Estado estado;
    private boolean crafteos;
    private int pagina;

    public PantallaMenu(Estado estado) {
        super(Component.literal("Menú"));
        this.estado = estado;
    }

    public void actualizar(Estado nuevo) {
        estado = nuevo;
        rebuildWidgets();
    }

    @Override
    protected void init() {
        int x = width / 2 - 150, y = height / 2 - 100;
        boton("Misiones", x, y, 148, () -> { crafteos = false; rebuildWidgets(); });
        boton("Crafteos", x + 152, y, 148, () -> { crafteos = true; rebuildWidgets(); });
        if (crafteos) {
            boton("<", x, y + 160, 40, () -> pasar(-1));
            boton(">", x + 260, y + 160, 40, () -> pasar(1));
            return;
        }
        for (int n = 0; n < 6; n++) {
            if (datos().mision(n) == null) continue;
            int numero = n;
            boolean hecha = Arrays.asList(estado.hechas().split(",")).contains(Datos.clave(datos().mision(n), n, estado.dia()));
            Button b = boton(hecha ? "Hecha" : "Entregar", x + 232, fila(n), 68,
                    () -> ClientPlayNetworking.send(new Accion(numero)));
            b.active = !hecha;
        }
    }

    private Button boton(String texto, int x, int y, int ancho, Runnable accion) {
        return addRenderableWidget(Button.builder(Component.literal(texto), b -> accion.run())
                .bounds(x, y, ancho, 20).build());
    }

    private int fila(int n) {
        return height / 2 - 62 + n * 24 + (n >= 3 ? 14 : 0);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = width / 2 - 150, y = height / 2 - 100;
        g.fill(x - 8, y - 8, x + 308, y + 200, 0xE0101018);
        super.extractRenderState(g);
        if (crafteos) {
            dibujarReceta(g);
            return;
        }
        g.centeredText(font, Component.literal("Diarias"), width / 2, fila(0) - 11, 0xFFFFD050);
        g.centeredText(font, Component.literal("Secundarias"), width / 2, fila(3) - 11, 0xFF60D0FF);
        for (int n = 0; n < 6; n++) {
            Datos.Mision m = datos().mision(n);
            if (m == null) continue;
            icono(g, m.item(), x, fila(n) + 2);
            g.centeredText(font, Component.literal(m.texto() + "  (+" + m.premio() + ")"),
                    x + 126, fila(n) + 6, 0xFFFFFFFF);
        }
    }

    private Datos datos() {
        return Datos.deTexto(estado.datos());
    }

    private void dibujarReceta(GuiGraphicsExtractor g) {
        var recetas = datos().recetas;
        if (recetas.isEmpty()) return;
        pagina = Math.floorMod(pagina, recetas.size());
        Datos.Receta r = recetas.get(pagina);
        int x = width / 2 - 60, y = height / 2 - 40;
        g.centeredText(font, Component.literal(r.nombre() + "  " + (pagina + 1) + "/" + recetas.size()),
                width / 2, y - 20, 0xFFFFD050);
        for (int i = 0; i < 9; i++) {
            int cx = x + i % 3 * 20, cy = y + i / 3 * 20;
            g.fill(cx, cy, cx + 18, cy + 18, 0xFF555566);
            if (!r.casillas().get(i).isEmpty()) icono(g, r.casillas().get(i), cx + 1, cy + 1);
        }
        g.centeredText(font, Component.literal("->"), x + 76, y + 25, 0xFFFFFFFF);
        icono(g, r.resultado(), x + 96, y + 21);
    }

    private void icono(GuiGraphicsExtractor g, String id, int x, int y) {
        BuiltInRegistries.ITEM.getOptional(Identifier.parse(id))
                .ifPresent(item -> g.item(new ItemStack(item), x, y));
    }

    private void pasar(int paso) {
        pagina += paso;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
