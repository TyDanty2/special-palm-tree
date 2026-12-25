package com.clientcool.gui;

import com.clientcool.Clientcool;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;

/** Shared colors, font and drawing helpers. */
public final class Ui {
	public static final int PANEL = 0xD0141A26;
	public static final int HOVER = 0xE0222B3D;
	public static final int GOLD = 0xFFE0B84C;
	public static final int WHITE = 0xFFF2F2F2;
	public static final int MUTED = 0xFF8C8F99;
	public static final int GREEN = 0xFF4CD97B;

	private static final Style FONT = Style.EMPTY.withFont(new StyleSpriteSource.Font(Clientcool.id("ui")));

	private Ui() {
	}

	public static Text text(String value) {
		return Text.literal(value).setStyle(FONT);
	}

	public static int width(String value) {
		return MinecraftClient.getInstance().textRenderer.getWidth(text(value));
	}

	public static void draw(DrawContext context, String value, int x, int y, int color) {
		context.drawText(MinecraftClient.getInstance().textRenderer, text(value), x, y, color, false);
	}

	public static void rounded(DrawContext context, int x, int y, int w, int h, int color) {
		context.fill(x + 2, y, x + w - 2, y + 1, color);
		context.fill(x + 1, y + 1, x + w - 1, y + 2, color);
		context.fill(x, y + 2, x + w, y + h - 2, color);
		context.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
		context.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
	}
}
