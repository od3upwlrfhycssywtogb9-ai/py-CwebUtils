package com.yourname.cwebplacement.mixin;

import com.yourname.cwebplacement.ModConfig;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {

    @Redirect(
            method = "getBlockBreakingSpeed",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/PlayerEntity;isOnGround()Z"
            )
    )
    private boolean cwebplacement$suppressAirMiningPenalty(PlayerEntity player) {
        if (ModConfig.get().noAirMiningPenaltyEnabled) {
            return true; // tricks the /= 5.0f branch into never firing
        }
        return player.isOnGround();
    }
}