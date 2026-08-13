package com.amongfox.servertemperature.modifier;

import com.amongfox.servertemperature.Config;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.HashMap;
import java.util.Map;

public class HouseModifier implements TemperatureModifier {
    private static final Map<ServerPlayer, float[]> SMOOTHED = new HashMap<>();
    private static final Map<ServerPlayer, RoofScan> SCAN_CACHE = new HashMap<>();
    private static final int SCAN_TTL = 40;

    private record RoofScan(BlockPos pos, int tick, boolean underRoof, float power) {}

    @Override
    public String name() {
        return "Дом";
    }

    @Override
    public float apply(TempContext context, float current) {
        if (context.isNether() || context.isEnd()) {
            reset(context.player());
            return current;
        }
        if (!Config.HOUSE_ENABLED.getAsBoolean()) {
            SMOOTHED.remove(context.player());
            return current;
        }
        ServerLevel level = context.level();
        BlockPos pos = context.pos();
        ServerPlayer player = context.player();

        RoofScan cached = SCAN_CACHE.get(player);
        boolean underRoof;
        float power;
        if (cached != null && cached.pos.equals(pos) && player.tickCount - cached.tick < SCAN_TTL) {
            underRoof = cached.underRoof;
            power = cached.power;
        } else {
            underRoof = isUnderRoof(level, pos);
            power = underRoof ? heatPower(level, pos) : 0.0f;
            SCAN_CACHE.put(player, new RoofScan(pos, player.tickCount, underRoof, power));
        }

        if (!underRoof) {
            SMOOTHED.remove(player);
            return current;
        }

        float target = (float) Config.HOUSE_OPTIMAL_TEMP.getAsDouble();
        float rate = (float) Config.HOUSE_HEAT_RATE.getAsDouble();
        if (power > 0.0f) {
            rate *= 1.0f + power;
        }
        if (rate <= 0.0f) {
            return target;
        }

        float[] state = SMOOTHED.get(player);
        if (state == null) {
            SMOOTHED.put(player, new float[]{current, player.tickCount});
            return current;
        }
        float elapsed = Math.max(0.0f, player.tickCount - state[1]);
        state[1] = player.tickCount;
        float step = rate / 20.0f * elapsed;
        float delta = target - state[0];
        if (Math.abs(delta) <= step) {
            state[0] = target;
        } else {
            state[0] += Math.signum(delta) * step;
        }
        return state[0];
    }

    public static void reset(ServerPlayer player) {
        SMOOTHED.remove(player);
        SCAN_CACHE.remove(player);
    }

    public static void clearCaches() {
        SCAN_CACHE.clear();
    }

    private static boolean isUnderRoof(ServerLevel level, BlockPos pos) {
        int maxDist = Config.HOUSE_ROOF_DISTANCE.getAsInt();
        for (int y = 1; y <= maxDist; y++) {
            BlockPos roof = pos.above(y);
            if (!isSolidRoofBlock(level, roof)) {
                continue;
            }
            if (isSolidRoofBlock(level, roof.east())
                    && isSolidRoofBlock(level, roof.west())
                    && isSolidRoofBlock(level, roof.north())
                    && isSolidRoofBlock(level, roof.south())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isSolidRoofBlock(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof net.minecraft.world.level.block.LeavesBlock) {
            return false;
        }
        if (block instanceof net.minecraft.world.level.block.SlabBlock
                || block instanceof net.minecraft.world.level.block.StairBlock) {
            return true;
        }
        return state.isCollisionShapeFullBlock(level, pos);
    }

    private static float heatPower(ServerLevel level, BlockPos pos) {
        int size = Math.max(1, Config.HOUSE_SCAN_RADIUS.getAsInt());
        int height = Math.max(1, Config.HOUSE_SCAN_HEIGHT.getAsInt());
        int x0 = -(size / 2);
        int x1 = (size - 1) / 2;
        int y0 = -(height / 2);
        int y1 = (height - 1) / 2;
        float power = 0.0f;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(x0, y0, x0),
                pos.offset(x1, y1, x1))) {
            BlockState state = level.getBlockState(p);
            Block block = state.getBlock();
            if (block == Blocks.FURNACE || block == Blocks.SMOKER || block == Blocks.BLAST_FURNACE) {
                if (isLit(state)) {
                    power += (float) Config.HOUSE_HEAT_FURNACE.getAsDouble();
                }
            } else if (block == Blocks.CAMPFIRE) {
                if (isLit(state)) {
                    power += (float) Config.HOUSE_HEAT_CAMPFIRE.getAsDouble();
                }
            } else if (block == Blocks.SOUL_CAMPFIRE) {
                if (isLit(state)) {
                    power += (float) Config.HOUSE_HEAT_SOUL_CAMPFIRE.getAsDouble();
                }
            } else if (block == Blocks.LAVA) {
                power += (float) Config.HOUSE_HEAT_LAVA.getAsDouble();
            } else if (block == Blocks.MAGMA_BLOCK) {
                power += (float) Config.HOUSE_HEAT_MAGMA.getAsDouble();
            }
        }
        return power;
    }

    private static boolean isLit(BlockState state) {
        return state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT);
    }
}
