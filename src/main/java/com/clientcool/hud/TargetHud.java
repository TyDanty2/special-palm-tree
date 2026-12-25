package com.clientcool.hud;

import com.clientcool.esp.EspConfig;
import com.clientcool.gui.Ui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.util.hit.EntityHitResult;

/** Head, name and health of the player under the crosshair. */
public final class TargetHud {
	private static final long LINGER_MS = 1000;

	private static AbstractClientPlayerEntity target;
	private static long lastSeen;

	private TargetHud() {
	}

	public static void render(DrawContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (!EspConfig.get().targetHudEnabled || client.world == null) {
			target = null;
			return;
		}

		long now = System.currentTimeMillis();
		if (client.crosshairTarget instanceof EntityHitResult hit
				&& hit.getEntity() instanceof AbstractClientPlayerEntity player && !player.isSpectator()) {
			target = player;
			lastSeen = now;
		}
		if (target == null || target.isRemoved() || target.getEntityWorld() != client.world
				|| now - lastSeen > LINGER_MS) {
			target = null;
			return;
		}

		String name = target.getName().getString();
		String health = Math.round(target.getHealth()) + " / " + Math.round(target.getMaxHealth());
		int barWidth = 70;
		int width = Math.max(Ui.width(name), barWidth + 6 + Ui.width(health)) + 44;
		int x = (context.getScaledWindowWidth() - width) / 2;
		int y = context.getScaledWindowHeight() / 2 + 18;

		Ui.rounded(context, x, y, width, 36, Ui.PANEL);
		PlayerSkinDrawer.draw(context, target.getSkin(), x + 4, y + 4, 28);
		Ui.draw(context, name, x + 38, y + 6, Ui.WHITE);

		float part = Math.max(0.0F, Math.min(1.0F, target.getHealth() / target.getMaxHealth()));
		context.fill(x + 38, y + 23, x + 38 + barWidth, y + 27, 0xFF2C3344);
		context.fill(x + 38, y + 23, x + 38 + Math.round(barWidth * part), y + 27, Ui.GREEN);
		Ui.draw(context, health, x + 44 + barWidth, y + 20, Ui.WHITE);
	}
}
