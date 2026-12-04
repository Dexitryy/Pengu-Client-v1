package com.example.penguclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Stores the weapon names the user typed and checks item stacks against them. */
public final class PenguConfig {
    public static final int MAX_ENTRIES = 8;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("penguclient.json");
    private static List<String> names = new ArrayList<>();

    private PenguConfig() {}

    public static List<String> names() {
        return names;
    }

    public static boolean add(String raw) {
        String n = raw == null ? "" : raw.trim();
        if (n.isEmpty() || names.size() >= MAX_ENTRIES) return false;
        for (String existing : names) {
            if (existing.equalsIgnoreCase(n)) return false;
        }
        names.add(n);
        save();
        return true;
    }

    public static void remove(String n) {
        names.remove(n);
        save();
    }

    /** Matches the item's display name (incl. anvil-renamed) or its registry id, e.g. "mace" or "netherite_sword". */
    public static boolean matches(ItemStack stack) {
        if (stack.isEmpty() || names.isEmpty()) return false;
        String display = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().toLowerCase(Locale.ROOT);
        for (String n : names) {
            String q = n.toLowerCase(Locale.ROOT);
            if (display.contains(q) || id.contains(q.replace(' ', '_'))) return true;
        }
        return false;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                List<String> loaded = GSON.fromJson(Files.readString(FILE), new TypeToken<List<String>>() {}.getType());
                if (loaded != null) names = new ArrayList<>(loaded);
            }
        } catch (Exception e) {
            System.err.println("[PenguClient] Failed to load config: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(names));
        } catch (Exception e) {
            System.err.println("[PenguClient] Failed to save config: " + e);
        }
    }
}
