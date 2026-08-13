package com.amongfox.servertemperature.neoforge;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;

public class PlayerDataImpl {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(net.neoforged.neoforge.registries.NeoForgeRegistries.ATTACHMENT_TYPES,
                    com.amongfox.servertemperature.ServerTemperature.MODID);

    public static final Supplier<AttachmentType<Float>> TEMPERATURE = ATTACHMENTS.register("temperature",
            () -> AttachmentType.builder(() -> com.amongfox.servertemperature.ServerTemperature.DEFAULT_TEMPERATURE)
                    .serialize(Codec.FLOAT.fieldOf("value")).build());

    public static final Supplier<AttachmentType<Boolean>> ENABLED = ATTACHMENTS.register("enabled",
            () -> AttachmentType.builder(() -> true).serialize(Codec.BOOL.fieldOf("value")).build());

    public static final Supplier<AttachmentType<Float>> MANUAL_TEMPERATURE = ATTACHMENTS.register("manual_temperature",
            () -> AttachmentType.builder(() -> Float.NaN).serialize(Codec.FLOAT.fieldOf("value")).build());

    private PlayerDataImpl() {
    }

    public static DeferredRegister<AttachmentType<?>> attachments() {
        return ATTACHMENTS;
    }

    public static float getTemperature(ServerPlayer player) {
        return player.getData(TEMPERATURE);
    }

    public static void setTemperature(ServerPlayer player, float temperature) {
        player.setData(TEMPERATURE, temperature);
    }

    public static boolean isEnabled(ServerPlayer player) {
        return player.getData(ENABLED);
    }

    public static void setEnabled(ServerPlayer player, boolean enabled) {
        player.setData(ENABLED, enabled);
    }

    public static float getManualTemperature(ServerPlayer player) {
        return player.getData(MANUAL_TEMPERATURE);
    }

    public static void setManualTemperature(ServerPlayer player, float manualTemperature) {
        player.setData(MANUAL_TEMPERATURE, manualTemperature);
    }
}
