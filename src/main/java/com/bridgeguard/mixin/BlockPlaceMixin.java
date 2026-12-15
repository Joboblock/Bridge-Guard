package com.bridgeguard.mixin;

import com.bridgeguard.SneakKeyHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientPlayerInteractionManager.class)
public class BlockPlaceMixin {

    // Inject into the 'interactBlock' method after block placement is handled
    @Inject(method = "interactBlock", at = @At("RETURN"))
    private void onInteractBlock(CallbackInfoReturnable<ActionResult> cir) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) {
            return;
        }
        
        // Only proceed if the player's pitch is higher than 45 degrees
        if (client.player.getPitch() <= 45.0F) {
            return;
        }

        boolean placedBlock = false;
        if (cir.getReturnValue() == ActionResult.SUCCESS && client.crosshairTarget.getType() == HitResult.Type.BLOCK) {
            BlockPos placementPos = ((BlockHitResult) client.crosshairTarget).getBlockPos();
            // Confirm that a new block exists at that position
            if (!client.world.getBlockState(placementPos).isAir()) {
                placedBlock = true;
            }
        }
        SneakKeyHandler.interactBlockSuccess(placedBlock);
        System.out.println("Block placed: " + placedBlock);
    }
}
