package com.yourname.cwebplacement.mixin;

import com.yourname.cwebplacement.CwebPlacement;
import com.yourname.cwebplacement.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {

    private static boolean cwebplacement$handling = false;

    private static final Set<Block> ALLOWED_BLOCKS = Set.of(
            Blocks.COBWEB,
            Blocks.OAK_BUTTON,
            Blocks.SPRUCE_BUTTON,
            Blocks.BIRCH_BUTTON,
            Blocks.JUNGLE_BUTTON,
            Blocks.ACACIA_BUTTON,
            Blocks.DARK_OAK_BUTTON,
            Blocks.MANGROVE_BUTTON,
            Blocks.CHERRY_BUTTON,
            Blocks.BAMBOO_BUTTON,
            Blocks.CRIMSON_BUTTON,
            Blocks.WARPED_BUTTON,
            Blocks.STONE_BUTTON,
            Blocks.POLISHED_BLACKSTONE_BUTTON,
            Blocks.LEVER
    );

    @Inject(
            method = "interactEntityAtLocation",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cwebplacement$raycastThroughEntity(
            PlayerEntity player,
            Entity entity,
            EntityHitResult entityHitResult,
            Hand hand,
            CallbackInfoReturnable<ActionResult> cir
    ) {
        // Respect the config toggle
        if (!ModConfig.get().cobwebPlacementEnabled) return;
        if (cwebplacement$handling) return;

        ItemStack held = player.getStackInHand(hand);
        Item item = held.getItem();

        if (!(item instanceof BlockItem blockItem)) return;
        if (!ALLOWED_BLOCKS.contains(blockItem.getBlock())) return;

        MinecraftClient mc = MinecraftClient.getInstance();

        if (mc.world == null || mc.interactionManager == null || mc.player == null) return;
        if (!(player instanceof ClientPlayerEntity)) return;

        ClientPlayerEntity clientPlayer = mc.player;
        World world = mc.world;

        Vec3d eyePos  = player.getEyePos();
        Vec3d lookDir = player.getRotationVec(1.0f).normalize();
        double reach  = 4.5D;
        Vec3d endPos  = eyePos.add(lookDir.multiply(reach));

        Vec3d exitPoint = getAABBExitPoint(
                entity.getBoundingBox().expand(0.05),
                eyePos,
                lookDir,
                reach
        );

        Vec3d rayStart = exitPoint != null
                ? exitPoint.add(lookDir.multiply(0.02))
                : entityHitResult.getPos().add(lookDir.multiply(0.02));

        BlockHitResult blockHit = world.raycast(
                new RaycastContext(
                        rayStart,
                        endPos,
                        RaycastContext.ShapeType.OUTLINE,
                        RaycastContext.FluidHandling.NONE,
                        clientPlayer
                )
        );

        if (blockHit.getType() == HitResult.Type.MISS) return;

        BlockPos  hitPos   = blockHit.getBlockPos();
        BlockState hitState = world.getBlockState(hitPos);

        if (hitState.isAir()) return;
        if (hitState.getCollisionShape(world, hitPos).isEmpty()) return;

        cwebplacement$handling = true;
        try {
            ActionResult result = mc.interactionManager.interactBlock(clientPlayer, hand, blockHit);

            CwebPlacement.LOGGER.info(
                    "[CwebPlacement] interactBlock result={} block={} entity={} pos={}",
                    result, blockItem.getBlock(), entity.getType(), hitPos
            );

            cir.setReturnValue(result);
        } catch (Throwable t) {
            CwebPlacement.LOGGER.error("[CwebPlacement] Placement failed", t);
            cir.setReturnValue(ActionResult.PASS);
        } finally {
            cwebplacement$handling = false;
        }
    }

    private static Vec3d getAABBExitPoint(Box box, Vec3d origin, Vec3d dir, double maxT) {
        double[] mins = { box.minX, box.minY, box.minZ };
        double[] maxs = { box.maxX, box.maxY, box.maxZ };
        double[] os   = { origin.x, origin.y, origin.z };
        double[] ds   = { dir.x,    dir.y,    dir.z    };

        double tMax = -1;

        for (int axis = 0; axis < 3; axis++) {
            if (Math.abs(ds[axis]) < 1e-8) continue;

            double face = ds[axis] > 0 ? maxs[axis] : mins[axis];
            double t    = (face - os[axis]) / ds[axis];

            if (t < 0 || t > maxT) continue;

            Vec3d    pt = origin.add(dir.multiply(t));
            double[] p  = { pt.x, pt.y, pt.z };

            boolean inside = true;
            for (int other = 0; other < 3; other++) {
                if (other == axis) continue;
                if (p[other] < mins[other] - 1e-4 || p[other] > maxs[other] + 1e-4) {
                    inside = false;
                    break;
                }
            }

            if (inside && t > tMax) tMax = t;
        }

        return tMax >= 0 ? origin.add(dir.multiply(tMax)) : null;
    }
}