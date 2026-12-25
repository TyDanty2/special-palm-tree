package com.clientcool.esp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;

public final class Esp {
	private Esp() {
	}



	public static EspCategory categorize(Entity entity) {
		EntityType<?> type = entity.getType();
		if (type == EntityType.VILLAGER || type == EntityType.WANDERING_TRADER || type == EntityType.MANNEQUIN) {
			return EspCategory.NPC;
		}
		if (entity instanceof PlayerEntity) {
			return isFakePlayer(entity) ? EspCategory.NPC : EspCategory.PLAYER;
		}
		if (type == EntityType.ARMOR_STAND) {
			return EspCategory.ARMOR_STAND;
		}
		if (entity instanceof Monster) {
			return EspCategory.HOSTILE;
		}
		if (entity instanceof MobEntity) {
			return EspCategory.PASSIVE;
		}
		return EspCategory.OTHER;
	}

	/** NPC udajacy gracza (np. z pluginu Citizens): UUID v2 albo brak na liscie graczy. */
	private static boolean isFakePlayer(Entity entity) {
		var network = MinecraftClient.getInstance().getNetworkHandler();
		return entity.getUuid().version() == 2
				|| (network != null && network.getPlayerListEntry(entity.getUuid()) == null);
	}

	public static boolean shouldOutline(Entity entity) {
		EspConfig config = EspConfig.get();
		if (!config.enabled) {
			return false;
		}
		ClientPlayerEntity player = MinecraftClient.getInstance().player;
		if (player == null || entity == player
				|| entity.squaredDistanceTo(player) > (double) config.range * config.range) {
			return false;
		}
		return config.isOn(categorize(entity));
	}
}
