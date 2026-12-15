package com.bridgeguard;

import net.fabricmc.api.ModInitializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BridgeguardMain implements ModInitializer { //TODO Sematic Versioning
	public static final String MOD_ID = "bridgeguard";
    public static final Logger LOGGER = LoggerFactory.getLogger("MOD_ID");

	@Override
    public void onInitialize() {
        KeyInputHandler.register();
        SneakKeyHandler.register();
    }
}