package com.amongfox.servertemperature.modifier;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

public record TempContext(ServerPlayer player, ServerLevel level, BlockPos pos) {
    public boolean isNether() {
        return level.dimension() == Level.NETHER;
    }

    public boolean isEnd() {
        return level.dimension() == Level.END;
    }
}
