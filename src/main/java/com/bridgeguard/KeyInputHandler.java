package com.bridgeguard;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Formatting;

public class KeyInputHandler {
    public static final String KEY_CATEGORY_BRIDGEGUARD = "key.category.bridgeguard";
    public static final String KEY_TOGGLE_BRIDGEGUARD = "key.toggle_bridge_guard";

    public static KeyBinding toggleBridgeGuardKey;

    public static boolean BridgeGuardActive = false;

    @SuppressWarnings("resource")
    public static void registerKeyInputs() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (toggleBridgeGuardKey.wasPressed()) {
                BridgeGuardActive = !BridgeGuardActive;
                String message = BridgeGuardActive ? "Bridge Guard activated!" : "Bridge Guard deactivated!";
                Formatting color = BridgeGuardActive ? Formatting.GREEN : Formatting.RED;
                Text formattedMessage = Text.of(color + message);
                MinecraftClient.getInstance().inGameHud.setOverlayMessage(formattedMessage, false);

                // Call the method to handle BridgeGuard toggling
                SneakKeyHandler.toggleBridgeGuard();
            }
        });
    }

    public static void register() {
        toggleBridgeGuardKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(KEY_TOGGLE_BRIDGEGUARD, InputUtil.Type.KEYSYM, InputUtil.UNKNOWN_KEY.getCode(), KEY_CATEGORY_BRIDGEGUARD));
        registerKeyInputs();
    }
}
