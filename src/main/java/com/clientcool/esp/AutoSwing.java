package com.clientcool.esp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.EntityHitResult;

import com.clientcool.mixin.MinecraftClientAccessor;

public final class AutoSwing {
    private AutoSwing() {
    }

    public static void tick(MinecraftClient client) {
        EspConfig config = EspConfig.get();
        ClientPlayerEntity player = client.player;
        if (!config.autoSwingEnabled || player == null || client.world == null
                || client.interactionManager == null || client.currentScreen != null
                || player.isUsingItem()
                || !(client.crosshairTarget instanceof EntityHitResult hit)) {
            return;
        }

        Entity target = hit.getEntity();
        if (!(target instanceof PlayerEntity victim) || !victim.isAlive()
                || victim.isSpectator()) {
            return;
        }

        if (config.autoSwingToolsAndWeaponsOnly
                && !player.getMainHandStack().isIn(ItemTags.SWORDS)
                && !player.getMainHandStack().isIn(ItemTags.AXES)) {
            return;
        }
        if (player.getAttackCooldownProgress(0.0F) * 100.0F < config.autoSwingMinChargePercent) {
            return;
        }
        if (config.autoSwingSmartJumpTiming && !player.isOnGround() && player.getVelocity().y >= 0.0) {
            return;
        }

        ((MinecraftClientAccessor) client).clientcool$doAttack();
    }
}