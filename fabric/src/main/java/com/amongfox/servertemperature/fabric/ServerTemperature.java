package com.amongfox.servertemperature.fabric;

import net.fabricmc.api.ModInitializer;

public class ServerTemperature implements ModInitializer {
    @Override
    public void onInitialize() {
        com.amongfox.servertemperature.TemperatureHandler.init();
    }
}
