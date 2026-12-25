package com.clientcool.esp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

import com.clientcool.Clientcool;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

/** Ustawienia ESP, zapisywane w config/clientcool.json. */
public class EspConfig {
	public static final int[] PALETTE = {
			0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x5555FF, 0xAA55FF, 0xFF55FF, 0xFFFFFF
	};
	public static final int MIN_RANGE = 16;
	public static final int MAX_RANGE = 512;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static EspConfig instance = new EspConfig();

	public boolean enabled = false;
	public int range = 128;
	public boolean autoSwingEnabled = false;
	public int autoSwingMinChargePercent = 90;
	public boolean autoSwingSmartJumpTiming = true;
	public boolean autoSwingToolsAndWeaponsOnly = true;
	public boolean moduleListEnabled = true;
	public boolean targetHudEnabled = true;
	private Map<EspCategory, Boolean> categories = new EnumMap<>(EspCategory.class);
	private Map<EspCategory, Integer> colors = new EnumMap<>(EspCategory.class);

	public static EspConfig get() {
		return instance;
	}

	public boolean isOn(EspCategory category) {
		return categories.getOrDefault(category,
				category != EspCategory.OTHER && category != EspCategory.ARMOR_STAND);
	}

	public void toggle(EspCategory category) {
		categories.put(category, !isOn(category));
	}

	public int color(EspCategory category) {
		return colors.getOrDefault(category, category.defaultColor);
	}

	public void nextColor(EspCategory category) {
		int current = color(category);
		int next = 0;
		for (int i = 0; i < PALETTE.length; i++) {
			if (PALETTE[i] == current) {
				next = (i + 1) % PALETTE.length;
			}
		}
		colors.put(category, PALETTE[next]);
	}

	private static Path file(String name) {
		Path dir = FabricLoader.getInstance().getConfigDir();
		return name == null ? dir.resolve("clientcool.json") : dir.resolve("clientcool").resolve(name + ".json");
	}

	public static void load() {
		load(null);
	}

	/** name == null is the default config. */
	public static boolean load(String name) {
		if (!Files.exists(file(name))) {
			return false;
		}
		try {
			EspConfig loaded = GSON.fromJson(Files.readString(file(name)), EspConfig.class);
			if (loaded == null) return false;
			if (loaded.categories == null) loaded.categories = new EnumMap<>(EspCategory.class);
			if (loaded.colors == null) loaded.colors = new EnumMap<>(EspCategory.class);
			loaded.range = Math.max(MIN_RANGE, Math.min(MAX_RANGE, loaded.range));
			loaded.autoSwingMinChargePercent = Math.max(90, Math.min(100, loaded.autoSwingMinChargePercent));
			instance = loaded;
			return true;
		} catch (IOException | RuntimeException e) {
			Clientcool.LOGGER.warn("Could not load config", e);
			return false;
		}
	}

	public static void save() {
		save(null);
	}

	public static boolean save(String name) {
		try {
			Files.createDirectories(file(name).getParent());
			Files.writeString(file(name), GSON.toJson(instance));
			return true;
		} catch (IOException e) {
			Clientcool.LOGGER.warn("Could not save config", e);
			return false;
		}
	}

	public static void reset() {
		instance = new EspConfig();
		save();
	}
}
