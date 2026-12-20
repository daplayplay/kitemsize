package dev.kitemsize;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/** Stores the per-item scale of dropped items. Saved to config/kitemsize.json. */
public final class ItemSizeConfig {
	public static final float MIN = 1.0f;
	public static final float MAX = 5.0f;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** "minecraft:diamond" -> 3.0 (only items whose scale is not 1.0). */
	private static final Map<String, Float> BY_ID = new TreeMap<>();
	/** Fast lookup used every frame by the renderer. */
	private static final Map<Item, Float> CACHE = new HashMap<>();

	private ItemSizeConfig() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("kitemsize.json");
	}

	private static String idOf(Item item) {
		return BuiltInRegistries.ITEM.getKey(item).toString();
	}

	public static float clamp(float v) {
		float r = Math.round(v * 10.0f) / 10.0f;
		return Math.max(MIN, Math.min(MAX, r));
	}

	public static float getScale(Item item) {
		Float v = CACHE.get(item);
		return v == null ? 1.0f : v;
	}

	public static void setScale(Item item, float scale) {
		float s = clamp(scale);
		String id = idOf(item);
		if (s == 1.0f) {
			BY_ID.remove(id);
			CACHE.remove(item);
		} else {
			BY_ID.put(id, s);
			CACHE.put(item, s);
		}
	}

	public static void resetAll() {
		BY_ID.clear();
		CACHE.clear();
	}

	public static void load() {
		BY_ID.clear();
		CACHE.clear();
		Path p = file();

		if (Files.exists(p)) {
			try (Reader reader = Files.newBufferedReader(p)) {
				JsonObject root = GSON.fromJson(reader, JsonObject.class);

				if (root != null) {
					for (Map.Entry<String, JsonElement> e : root.entrySet()) {
						try {
							float v = clamp(e.getValue().getAsFloat());

							if (v != 1.0f) {
								BY_ID.put(e.getKey(), v);
							}
						} catch (RuntimeException ignored) {
							// skip broken entries
						}
					}
				}
			} catch (IOException | RuntimeException ex) {
				System.err.println("[kitemsize] Failed to read config: " + ex);
			}
		}

		for (Item item : BuiltInRegistries.ITEM) {
			Float v = BY_ID.get(idOf(item));

			if (v != null) {
				CACHE.put(item, v);
			}
		}
	}

	public static void save() {
		try {
			Path p = file();
			Files.createDirectories(p.getParent());

			try (Writer writer = Files.newBufferedWriter(p)) {
				GSON.toJson(BY_ID, writer);
			}
		} catch (IOException ex) {
			System.err.println("[kitemsize] Failed to save config: " + ex);
		}
	}
}
