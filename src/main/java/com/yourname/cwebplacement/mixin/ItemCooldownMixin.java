package com.yourname.cwebplacement.mixin;

import com.yourname.cwebplacement.ModConfig;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemCooldownManager.class)
public class ItemCooldownMixin {

    @Inject(
            method = "set",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cwebplacement$cancelSwitchCooldown(ItemStack stack, int duration, CallbackInfo ci) {
        if (ModConfig.get().noItemSwitchCooldownEnabled) {
            ci.cancel();
        }
    }
}