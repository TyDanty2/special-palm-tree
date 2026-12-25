package com.clientcool.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.clientcool.esp.EspConfig;
import com.clientcool.gui.Ui;

import net.minecraft.client.gui.DrawContext;

/** Enabled modules, right-aligned in the top corner, longest first. */
public final class ModuleList {
	private static final int ROW = 12;

	private record Entry(String name, String suffix) {
		int width() {
			return Ui.width(name + suffix);
		}
	}

	private ModuleList() {
	}

	public static void render(DrawContext context) {
		EspConfig config = EspConfig.get();
		if (!config.moduleListEnabled) return;

		List<Entry> entries = new ArrayList<>();
		if (config.autoSwingEnabled) entries.add(new Entry("Auto Swing", " " + config.autoSwingMinChargePercent + "%"));
		if (config.enabled) entries.add(new Entry("ESP", " " + config.range + "m"));
		if (config.autoSwingSmartJumpTiming) entries.add(new Entry("Smart Jump", ""));
		if (config.autoSwingToolsAndWeaponsOnly) entries.add(new Entry("Weapons Only", ""));
		if (config.targetHudEnabled) entries.add(new Entry("Target HUD", ""));
		entries.sort(Comparator.comparingInt(Entry::width).reversed());

		int y = 2;
		for (Entry entry : entries) {
			int x = context.getScaledWindowWidth() - entry.width() - 8;
			context.fill(x, y, context.getScaledWindowWidth() - 2, y + ROW, Ui.PANEL);
			context.fill(context.getScaledWindowWidth() - 2, y, context.getScaledWindowWidth(), y + ROW, Ui.GOLD);
			Ui.draw(context, entry.name(), x + 3, y + 2, Ui.GOLD);
			Ui.draw(context, entry.suffix(), x + 3 + Ui.width(entry.name()), y + 2, Ui.WHITE);
			y += ROW;
		}
	}
}
