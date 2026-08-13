package com.amongfox.servertemperature.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(com.amongfox.servertemperature.ServerTemperature.MODID)
public class ServerTemperature {
    public ServerTemperature(IEventBus modEventBus, ModContainer modContainer) {
        PlayerDataImpl.attachments().register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, ConfigImpl.SPEC);
        com.amongfox.servertemperature.TemperatureHandler.init();
    }
}
