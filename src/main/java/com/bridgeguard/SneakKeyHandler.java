package com.bridgeguard;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public class SneakKeyHandler {

    private static long lastBlockPlacementTime = 0; // Track the last block placement time
    private static long sneakStartTime = 0;
    private static boolean enforcingSneak = false;

    public static void register() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            if (client != null) {
                handleSneakMechanics(client);
            }
        });
    }

    // Method to be called by the Mixin when a block is placed
    public static void interactBlockSuccess(boolean success) {
        lastBlockPlacementTime = System.currentTimeMillis(); // Update the last block placement time
        if (success) {
            // Only stop enforcing sneak if the block placement attempt was successful
            enforcingSneak = false;
        }
    }

    // Method to handle BridgeGuard toggling
    public static void toggleBridgeGuard() {
        lastBlockPlacementTime = System.currentTimeMillis(); // Reset the last block placement time
    }

    private static void handleSneakMechanics(MinecraftClient client) {
        GameOptions options = client.options;
        KeyBinding sneakKey = options.sneakKey;

        // If any screen is open or if sneak mode is toggle, do nothing
        if (client.currentScreen != null || options.getSneakToggled().getValue()) {
            sneakKey.setPressed(false);
            return;
        }

        // Get the sneak key status
        InputUtil.Key boundKey = InputUtil.fromTranslationKey(sneakKey.getBoundKeyTranslationKey());
        long handle = client.getWindow().getHandle();
        int keyCode = boundKey.getCode();
        boolean isSneakKeyPressed = InputUtil.isKeyPressed(handle, keyCode);

        // Only enforce sneaking if BridgeGuard is active and player exists
        if (KeyInputHandler.BridgeGuardActive && client.player != null) {
            boolean isSneaking = client.player.isSneaking();
            long currentTime = System.currentTimeMillis();

            // Start enforcing sneak if sneak key is pressed and it's been less than 3 seconds since last block placement
            if (isSneakKeyPressed && !isSneaking && !enforcingSneak &&
                (currentTime - lastBlockPlacementTime <= 1000)) {
                sneakStartTime = currentTime; // Record the time sneaking started
                enforcingSneak = true; // Start enforcing the sneak for 1 second
            }

            // Enforce sneak for 1 second
            if (enforcingSneak) {
                if (currentTime - sneakStartTime < 1000) {
                    sneakKey.setPressed(true);
                } else {
                    enforcingSneak = false;
                }
            } else {
                sneakKey.setPressed(isSneakKeyPressed);
            }
        } else if (client.player != null) {
            sneakKey.setPressed(isSneakKeyPressed);
        }
    }
}
