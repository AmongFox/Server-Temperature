package com.amongfox.servertemperature.modifier;

import java.util.HashMap;
import java.util.Map;
import java.util.function.DoubleSupplier;

import com.amongfox.servertemperature.Config;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

public class BlockModifier implements TemperatureModifier {
    private static final Map<Block, DoubleSupplier> HOT_BLOCKS = Map.ofEntries(
            Map.entry(Blocks.CAMPFIRE, Config.HOT_CAMPFIRE),
            Map.entry(Blocks.SOUL_CAMPFIRE, Config.HOT_SOUL_CAMPFIRE),
            Map.entry(Blocks.FIRE, Config.HOT_FIRE),
            Map.entry(Blocks.SOUL_FIRE, Config.HOT_SOUL_FIRE),
            Map.entry(Blocks.LAVA, Config.HOT_LAVA),
            Map.entry(Blocks.MAGMA_BLOCK, Config.HOT_MAGMA),
            Map.entry(Blocks.TORCH, Config.HOT_TORCH),
            Map.entry(Blocks.WALL_TORCH, Config.HOT_TORCH),
            Map.entry(Blocks.SOUL_TORCH, Config.HOT_SOUL_TORCH),
            Map.entry(Blocks.SOUL_WALL_TORCH, Config.HOT_SOUL_TORCH),
            Map.entry(Blocks.LANTERN, Config.HOT_LANTERN),
            Map.entry(Blocks.SOUL_LANTERN, Config.HOT_SOUL_LANTERN),
            Map.entry(Blocks.GLOWSTONE, Config.HOT_GLOWSTONE),
            Map.entry(Blocks.JACK_O_LANTERN, Config.HOT_JACK_O_LANTERN));

    private static final Map<Block, DoubleSupplier> COLD_BLOCKS = Map.ofEntries(
            Map.entry(Blocks.ICE, Config.COLD_ICE),
            Map.entry(Blocks.PACKED_ICE, Config.COLD_PACKED_ICE),
            Map.entry(Blocks.BLUE_ICE, Config.COLD_BLUE_ICE));

    private static final Map<ServerPlayer, BlockScan> SCAN_CACHE = new HashMap<>();
    private static final int SCAN_TTL = 40;

    private record BlockScan(BlockPos pos, int tick, float heat, float cold) {}

    @Override
    public String name() {
        return "Блоки";
    }

    @Override
    public float apply(TempContext context, float current) {
        if (!Config.MOD_BLOCKS_ENABLED.getAsBoolean()) {
            return current;
        }
        int radius = Math.max(0, Config.BLOCK_SCAN_RADIUS.getAsInt());
        if (radius == 0) {
            return current;
        }
        ServerPlayer player = context.player();
        BlockPos center = context.pos();
        BlockScan cached = SCAN_CACHE.get(player);
        float maxHeat;
        float minCold;
        if (cached != null && cached.pos.equals(center) && player.tickCount - cached.tick < SCAN_TTL) {
            maxHeat = cached.heat;
            minCold = cached.cold;
        } else {
            Level level = context.level();
            float heat = 0.0f;
            float cold = 0.0f;
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius),
                    center.offset(radius, radius, radius))) {
                BlockState state = level.getBlockState(pos);
                if (state.getBlock() instanceof CampfireBlock && !state.getValue(CampfireBlock.LIT)) {
                    continue;
                }
                DoubleSupplier hot = HOT_BLOCKS.get(state.getBlock());
                if (hot != null) {
                    heat = Math.max(heat, (float) hot.getAsDouble());
                }
                DoubleSupplier coldConfig = COLD_BLOCKS.get(state.getBlock());
                if (coldConfig != null) {
                    cold = Math.min(cold, (float) coldConfig.getAsDouble());
                }
            }
            maxHeat = heat;
            minCold = cold;
            SCAN_CACHE.put(player, new BlockScan(center, player.tickCount, maxHeat, minCold));
        }
        return current + maxHeat + minCold;
    }

    public static void reset(ServerPlayer player) {
        SCAN_CACHE.remove(player);
    }

    public static void clearCaches() {
        SCAN_CACHE.clear();
    }
}
