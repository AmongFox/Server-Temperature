package com.amongfox.servertemperature;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.server.level.ServerPlayer;

public class PlayerData {
    private PlayerData() {
    }

    @ExpectPlatform
    public static float getTemperature(ServerPlayer player) {
        throw new AssertionError("Platform implementation expected");
    }

    @ExpectPlatform
    public static void setTemperature(ServerPlayer player, float temperature) {
        throw new AssertionError("Platform implementation expected");
    }

    @ExpectPlatform
    public static boolean isEnabled(ServerPlayer player) {
        throw new AssertionError("Platform implementation expected");
    }

    @ExpectPlatform
    public static void setEnabled(ServerPlayer player, boolean enabled) {
        throw new AssertionError("Platform implementation expected");
    }

    @ExpectPlatform
    public static float getManualTemperature(ServerPlayer player) {
        throw new AssertionError("Platform implementation expected");
    }

    @ExpectPlatform
    public static void setManualTemperature(ServerPlayer player, float manualTemperature) {
        throw new AssertionError("Platform implementation expected");
    }
}
