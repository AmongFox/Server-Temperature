package com.amongfox.servertemperature.modifier;

import com.amongfox.servertemperature.Config;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;

import java.util.HashMap;
import java.util.Map;

public class NoiseModifier implements TemperatureModifier {
    private static final Map<ServerPlayer, float[]> SMOOTHED = new HashMap<>();
    private static final Map<ServerPlayer, Target> TARGET_CACHE = new HashMap<>();

    private record Target(BlockPos pos, float value) {}

    @Override
    public String name() {
        return "Климат";
    }

    @Override
    public float apply(TempContext context, float current) {
        if (context.isNether() || context.isEnd()) {
            return current;
        }
        if (Config.STATIC_TEMP_ENABLED.getAsBoolean()) {
            return smooth(context.player(), (float) Config.STATIC_TEMP_VALUE.getAsDouble());
        }
        if (!Config.MOD_NOISE_ENABLED.getAsBoolean()) {
            return current;
        }
        ServerPlayer player = context.player();
        BlockPos pos = context.pos();
        Target cached = TARGET_CACHE.get(player);
        float target;
        if (cached != null && cached.pos.equals(pos)) {
            target = cached.value;
        } else {
            target = computeTarget(context);
            TARGET_CACHE.put(player, new Target(pos, target));
        }
        return smooth(player, target);
    }

    public static void reset(ServerPlayer player) {
        SMOOTHED.remove(player);
        TARGET_CACHE.remove(player);
    }

    public static void clearCaches() {
        TARGET_CACHE.clear();
    }

    private static float computeTarget(TempContext context) {
        BlockPos pos = context.pos();
        float noiseDegrees;
        if (context.level().getChunkSource().getGenerator() instanceof NoiseBasedChunkGenerator) {
            DensityFunction temperature = context.level().getChunkSource().randomState().router().temperature();
            float raw = (float) temperature.compute(new DensityFunction.SinglePointContext(pos.getX(), pos.getY(), pos.getZ()));
            float min = (float) Config.NOISE_TEMP_MIN.getAsDouble();
            float max = (float) Config.NOISE_TEMP_MAX.getAsDouble();
            raw = Mth.clamp(raw, min, max);
            noiseDegrees = raw * (float) Config.NOISE_SCALE.getAsDouble() + (float) Config.NOISE_OFFSET.getAsDouble();
        } else {
            noiseDegrees = 0.0f;
        }

        float biomeUnits = vanillaTemperature(context.level().getBiome(pos).value(), pos);
        float biomeDegrees = biomeUnits * (float) Config.CLIMATE_SCALE.getAsDouble() + (float) Config.CLIMATE_OFFSET.getAsDouble();
        return noiseDegrees == 0.0f
                ? biomeDegrees
                : Mth.lerp((float) Config.CLIMATE_BIOME_WEIGHT.getAsDouble(), noiseDegrees, biomeDegrees);
    }

    private static float smooth(ServerPlayer player, float target) {
        float rate = (float) Config.CLIMATE_SMOOTH_RATE.getAsDouble();
        if (rate <= 0.0f) {
            SMOOTHED.remove(player);
            return target;
        }
        float[] state = SMOOTHED.get(player);
        if (state == null) {
            SMOOTHED.put(player, new float[]{target, player.tickCount});
            return target;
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

    private static float vanillaTemperature(Biome biome, BlockPos pos) {
        float base = biome.getBaseTemperature();
        int start = Config.ALTITUDE_START.getAsInt();
        if (pos.getY() > start) {
            base -= (pos.getY() - start) * (float) Config.ALTITUDE_COOLING.getAsDouble();
        }
        return base;
    }
}
