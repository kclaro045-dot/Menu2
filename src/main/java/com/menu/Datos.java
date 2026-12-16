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

    /** Máximo 3 diarias (0-2) y 3 secundarias (3-5). Devuelve null si el lugar está vacío. */
    public Mision mision(int n) {
        List<Mision> lista = n < 3 ? diarias : secundarias;
        return n % 3 < lista.size() ? lista.get(n % 3) : null;
    }

    /** Si se cambia una misión, se puede volver a completar. */
    public static String clave(Mision m, int n, int dia) {
        return (n < 3 ? "D" + dia + ":" : "S") + m.hashCode();
    }

    public String aTexto() { return GSON.toJson(this); }

    public static Datos deTexto(String texto) { return GSON.fromJson(texto, Datos.class); }
}
