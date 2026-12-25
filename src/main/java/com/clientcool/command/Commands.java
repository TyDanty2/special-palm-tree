package com.clientcool.command;

import java.util.Locale;

import com.clientcool.esp.EspConfig;
import com.clientcool.gui.Ui;

import net.minecraft.client.MinecraftClient;

/** Chat commands starting with "."; they are never sent to the server. */
public final class Commands {
	private static boolean openGuiRequested;

	private Commands() {
	}

	/** Returns false when the message was a command and must not be sent. */
	public static boolean handle(String message) {
		if (!message.matches("\\.[a-zA-Z].*")) return true;

		String[] args = message.substring(1).trim().toLowerCase(Locale.ROOT).split("\\s+");
		EspConfig config = EspConfig.get();
		switch (args[0]) {
			case "help" -> {
				say(".toggle <autoswing|esp|jump|weapons|list|targethud>");
				say(".config <save|load|reset> [name]");
				say(".charge <90-100>   .range <16-512>   .gui");
			}
			case "toggle", "t" -> toggle(args.length > 1 ? args[1] : "");
			case "config" -> config(args);
			case "gui" -> openGuiRequested = true;
			case "charge" -> {
				Integer value = number(args, 90, 100);
				if (value != null) {
					config.autoSwingMinChargePercent = value;
					EspConfig.save();
					say("Attack charge: " + value + "%");
				}
			}
			case "range" -> {
				Integer value = number(args, EspConfig.MIN_RANGE, EspConfig.MAX_RANGE);
				if (value != null) {
					config.range = value;
					EspConfig.save();
					say("ESP range: " + value);
				}
			}
			default -> say("Unknown command. Try .help");
		}
		return false;
	}

	/** The chat screen closes after sending, so the menu opens on the next tick. */
	public static boolean consumeGuiRequest() {
		boolean requested = openGuiRequested;
		openGuiRequested = false;
		return requested;
	}

	private static void toggle(String module) {
		EspConfig config = EspConfig.get();
		boolean on;
		switch (module) {
			case "autoswing" -> on = config.autoSwingEnabled = !config.autoSwingEnabled;
			case "esp" -> on = config.enabled = !config.enabled;
			case "jump" -> on = config.autoSwingSmartJumpTiming = !config.autoSwingSmartJumpTiming;
			case "weapons" -> on = config.autoSwingToolsAndWeaponsOnly = !config.autoSwingToolsAndWeaponsOnly;
			case "list" -> on = config.moduleListEnabled = !config.moduleListEnabled;
			case "targethud" -> on = config.targetHudEnabled = !config.targetHudEnabled;
			default -> {
				say("Modules: autoswing, esp, jump, weapons, list, targethud");
				return;
			}
		}
		EspConfig.save();
		say(module + (on ? " enabled" : " disabled"));
	}

	private static void config(String[] args) {
		String action = args.length > 1 ? args[1] : "";
		String name = args.length > 2 ? args[2] : null;
		if (name != null && !name.matches("[a-z0-9_-]{1,32}")) {
			say("Config names can use letters, numbers, _ and -");
			return;
		}
		String label = name == null ? "default" : name;
		switch (action) {
			case "save" -> say(EspConfig.save(name) ? "Saved config " + label : "Could not save " + label);
			case "load" -> say(EspConfig.load(name) ? "Loaded config " + label : "Could not load " + label);
			case "reset" -> {
				EspConfig.reset();
				say("Settings reset to defaults");
			}
			default -> say(".config <save|load|reset> [name]");
		}
	}

	private static Integer number(String[] args, int min, int max) {
		try {
			int value = Integer.parseInt(args[1]);
			if (value >= min && value <= max) return value;
		} catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
			// falls through to the usage message
		}
		say("Usage: ." + args[0] + " <" + min + "-" + max + ">");
		return null;
	}

	private static void say(String message) {
		var player = MinecraftClient.getInstance().player;
		if (player != null) player.sendMessage(Ui.text("[clientcool] " + message), false);
	}
}
