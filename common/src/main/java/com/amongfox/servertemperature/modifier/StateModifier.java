package com.amongfox.servertemperature.modifier;

import java.util.Map;
import java.util.function.DoubleSupplier;

import com.amongfox.servertemperature.Config;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class StateModifier implements TemperatureModifier {
    private static final Map<Block, DoubleSupplier> INSIDE_BLOCKS = Map.ofEntries(
            Map.entry(Blocks.WATER, Config.INSIDE_WATER),
            Map.entry(Blocks.POWDER_SNOW, Config.INSIDE_POWDER_SNOW));

    private static final Map<Block, DoubleSupplier> ON_TOP_BLOCKS = Map.ofEntries(
            Map.entry(Blocks.MAGMA_BLOCK, Config.TOP_MAGMA));

    @Override
    public String name() {
        return "Состояние";
    }

    @Override
    public float apply(TempContext context, float current) {
        if (!Config.MOD_STATE_ENABLED.getAsBoolean()) {
            return current;
        }
        Level level = context.level();
        BlockPos pos = context.pos();

        BlockState insideState = level.getBlockState(pos);
        Block insideBlock = insideState.getBlock();
        String id = BuiltInRegistries.BLOCK.getKey(insideBlock).toString();
        if (Config.MAX_INSIDE_BLOCKS.get().contains(id)) {
            return LimitModifier.MAX;
        }
        DoubleSupplier inside = INSIDE_BLOCKS.get(insideBlock);
        if (inside != null) {
            return current + (float) inside.getAsDouble();
        }

        float onTop = onTopValue(level.getBlockState(pos.below()));
        if (onTop != 0.0f) {
            return current + onTop;
        }
        onTop = onTopValue(insideState);
        return onTop == 0.0f ? current : current + onTop;
    }

    private static float onTopValue(BlockState state) {
        DoubleSupplier value = ON_TOP_BLOCKS.get(state.getBlock());
        return value == null ? 0.0f : (float) value.getAsDouble();
    }
}
