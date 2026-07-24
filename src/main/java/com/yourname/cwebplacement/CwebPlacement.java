package com.yourname.cwebplacement;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CwebPlacement implements ClientModInitializer {

    public static final String MOD_ID = "cwebplacement";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        KeyBindings.register();

        // Open the config screen when the keybind is pressed
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (KeyBindings.openGui.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ConfigScreen(null));
                }
            }
        });

        LOGGER.info("[CwebPlacement] Loaded — press K to open the config screen.");
    }
}