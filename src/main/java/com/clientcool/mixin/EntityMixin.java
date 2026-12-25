package com.clientcool.mixin;

import com.clientcool.esp.Esp;
import com.clientcool.esp.EspConfig;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
	private void clientcool$color(CallbackInfoReturnable<Integer> cir) {
		Entity self = (Entity) (Object) this;
		// tylko po stronie klienta, serwer w singleplayer zostaje bez zmian
		if (self.getEntityWorld().isClient() && Esp.shouldOutline(self)) {
			cir.setReturnValue(EspConfig.get().color(Esp.categorize(self)));
		}
	}
}
