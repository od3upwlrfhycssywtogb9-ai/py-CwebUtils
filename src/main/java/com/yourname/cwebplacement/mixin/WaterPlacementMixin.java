package com.yourname.cwebplacement.mixin;

import com.yourname.cwebplacement.CwebPlacement;
import com.yourname.cwebplacement.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class WaterPlacementMixin {

    private static boolean cwebplacement$waterHandling = false;

    @Inject(
            method = "interactItem",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cwebplacement$sneakWaterPlace(
            PlayerEntity player,
            Hand hand,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        if (!ModConfig.get().waterPlacementEnabled) return;
        if (cwebplacement$waterHandling) return;
        if (hand != Hand.MAIN_HAND) return;
        if (!player.isSneaking()) return;

        ItemStack held = player.getStackInHand(hand);
        if (held.getItem() == Items.WATER_BUCKET) return; // already on it, let vanilla handle

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null || mc.interactionManager == null) return;

        ClientPlayerEntity clientPlayer = (ClientPlayerEntity) player;

        // Find water bucket in hotbar
        int waterSlot = -1;
        for (int i = 0; i < 9; i++) {
            if (clientPlayer.getInventory().getStack(i).getItem() == Items.WATER_BUCKET) {
                waterSlot = i;
                break;
            }
        }

        if (waterSlot == -1) return;

        // Switch to water bucket slot and stay there
        clientPlayer.getInventory().setSelectedSlot(waterSlot);
        clientPlayer.networkHandler.sendPacket(new UpdateSelectedSlotC2SPacket(waterSlot));

        cwebplacement$waterHandling = true;
        try {
            ActionResult result = mc.interactionManager.interactItem(clientPlayer, Hand.MAIN_HAND);
            cir.setReturnValue(result);
        } catch (Throwable t) {
            CwebPlacement.LOGGER.error("[CwebPlacement] Water placement failed", t);
            cir.setReturnValue(ActionResult.PASS);
        } finally {
            cwebplacement$waterHandling = false;
        }
    }
}