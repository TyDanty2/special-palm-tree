package com.clientcool;

import com.clientcool.command.Commands;
import com.clientcool.esp.AutoSwing;
import com.clientcool.esp.EspConfig;
import com.clientcool.gui.ClickGuiScreen;
import com.clientcool.hud.ModuleList;
import com.clientcool.hud.TargetHud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

import org.lwjgl.glfw.GLFW;

public class ClientcoolClient implements ClientModInitializer {
	private static KeyBinding openGuiKey;

	@Override
	public void onInitializeClient() {
		EspConfig.load();

		openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.clientcool.clickgui",
				InputUtil.Type.KEYSYM,
				GLFW.GLFW_KEY_RIGHT_SHIFT,
				KeyBinding.Category.create(Clientcool.id("main"))));

		ClientSendMessageEvents.ALLOW_CHAT.register(Commands::handle);
		HudElementRegistry.addLast(Clientcool.id("hud"), (context, tickCounter) -> {
			var client = MinecraftClient.getInstance();
			if (client.player == null || client.options.hudHidden
					|| client.getDebugHud().shouldShowDebugHud()) {
				return;
			}
			ModuleList.render(context);
			TargetHud.render(context);
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			AutoSwing.tick(client);
			if (Commands.consumeGuiRequest()) {
				client.setScreen(new ClickGuiScreen(openGuiKey));
			}
			while (openGuiKey.wasPressed()) {
				if (client.currentScreen == null) {
					client.setScreen(new ClickGuiScreen(openGuiKey));
				}
			}
		});
	}
}
