package com.menu;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Contenido del menú. Se guarda en config/menu.json */
public class Datos {
    public record Mision(String texto, String item, int cantidad, int premio) {}
    public record Receta(String nombre, String resultado, List<String> casillas) {}

    public List<Mision> diarias = new ArrayList<>();
    public List<Mision> secundarias = new ArrayList<>();
    public List<Receta> recetas = new ArrayList<>();

    private static final Gson GSON = new Gson();

    private static Path archivo() {
        return FabricLoader.getInstance().getConfigDir().resolve("menu.json");
    }

    public static Datos porDefecto() {
        Datos d = new Datos();
        d.diarias.add(new Mision("Juntá 32 troncos de roble", "minecraft:oak_log", 32, 3));
        d.diarias.add(new Mision("Juntá 64 de piedra labrada", "minecraft:cobblestone", 64, 3));
        d.diarias.add(new Mision("Entregá 8 panes", "minecraft:bread", 8, 4));
        d.diarias.add(new Mision("Entregá 16 carbones", "minecraft:coal", 16, 3));
        d.diarias.add(new Mision("Cosechá 24 de trigo", "minecraft:wheat", 24, 4));
        d.diarias.add(new Mision("Fundí 8 lingotes de hierro", "minecraft:iron_ingot", 8, 5));
        d.secundarias.add(new Mision("Conseguí 3 diamantes", "minecraft:diamond", 3, 15));
        d.secundarias.add(new Mision("Entregá 10 lingotes de oro", "minecraft:gold_ingot", 10, 10));
        d.secundarias.add(new Mision("Conseguí 4 perlas de ender", "minecraft:ender_pearl", 4, 20));
        String h = "minecraft:iron_ingot";
        d.recetas.add(new Receta("Candado", "candado:candado",
                List.of("", h, "", h, "", h, h, h, h)));
        return d;
    }

    public static Datos cargar() {
        try {
            if (Files.exists(archivo())) return GSON.fromJson(Files.readString(archivo()), Datos.class);
        } catch (IOException | RuntimeException e) {
            System.err.println("No se pudo leer menu.json: " + e);
        }
        return porDefecto();
    }

    public void guardar() {
        try {
            Files.writeString(archivo(), GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("No se pudo guardar menu.json: " + e);
        }
    }

    /** Lo que ve el jugador hoy: 3 diarias (0-2) y 3 secundarias (3-5). */
    public Datos deHoy(int dia) {
        Datos hoy = new Datos();
        for (int n = 0; n < 3; n++) hoy.diarias.add(diarias.get(Math.floorMod(dia + n, diarias.size())));
        hoy.secundarias = secundarias;
        hoy.recetas = recetas;
        return hoy;
    }

    public Mision mision(int n) {
        return n < 3 ? diarias.get(n) : secundarias.get(n - 3);
    }

    /** Si se cambia una misión, se puede volver a completar. */
    public static String clave(Mision m, int n, int dia) {
        return (n < 3 ? "D" + dia + ":" : "S") + m.hashCode();
    }

    public String aTexto() { return GSON.toJson(this); }

    public static Datos deTexto(String texto) { return GSON.fromJson(texto, Datos.class); }
}
