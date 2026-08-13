package com.amongfox.servertemperature.fabric;

import com.amongfox.servertemperature.ServerTemperature;
import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public class PlayerDataImpl {
    private static final AttachmentType<Float> TEMPERATURE = AttachmentRegistry.create(
            ResourceLocation.fromNamespaceAndPath(ServerTemperature.MODID, "temperature"),
            builder -> builder.initializer(() -> ServerTemperature.DEFAULT_TEMPERATURE).persistent(Codec.FLOAT));

    private static final AttachmentType<Boolean> ENABLED = AttachmentRegistry.create(
            ResourceLocation.fromNamespaceAndPath(ServerTemperature.MODID, "enabled"),
            builder -> builder.initializer(() -> true).persistent(Codec.BOOL));

    private static final AttachmentType<Float> MANUAL_TEMPERATURE = AttachmentRegistry.create(
            ResourceLocation.fromNamespaceAndPath(ServerTemperature.MODID, "manual_temperature"),
            builder -> builder.initializer(() -> Float.NaN).persistent(Codec.FLOAT));

    private PlayerDataImpl() {
    }

    public static float getTemperature(ServerPlayer player) {
        return player.getAttachedOrElse(TEMPERATURE, ServerTemperature.DEFAULT_TEMPERATURE);
    }

    public static void setTemperature(ServerPlayer player, float temperature) {
        player.setAttached(TEMPERATURE, temperature);
    }

    public static boolean isEnabled(ServerPlayer player) {
        return player.getAttachedOrElse(ENABLED, true);
    }

    public static void setEnabled(ServerPlayer player, boolean enabled) {
        player.setAttached(ENABLED, enabled);
    }

    public static float getManualTemperature(ServerPlayer player) {
        return player.getAttachedOrElse(MANUAL_TEMPERATURE, Float.NaN);
    }

    public static void setManualTemperature(ServerPlayer player, float manualTemperature) {
        player.setAttached(MANUAL_TEMPERATURE, manualTemperature);
    }
}
