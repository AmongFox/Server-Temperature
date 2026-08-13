package com.amongfox.servertemperature.modifier;

import com.amongfox.servertemperature.Config;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome;

public class WeatherModifier implements TemperatureModifier {
    @Override
    public String name() {
        return "Погода";
    }

    @Override
    public float apply(TempContext context, float current) {
        if (context.isNether() || context.isEnd() || !Config.MOD_WEATHER_ENABLED.getAsBoolean()) {
            return current;
        }
        BlockPos pos = context.pos();
        Biome biome = context.level().getBiome(pos).value();
        boolean precipitation = context.level().isRaining()
                && context.level().canSeeSky(pos)
                && biome.getPrecipitationAt(pos, pos.getY()) != Biome.Precipitation.NONE;
        if (precipitation && context.level().isThundering()) {
            return current + (float) Config.WEATHER_THUNDER.getAsDouble();
        }
        if (precipitation) {
            if (biome.getPrecipitationAt(pos, pos.getY()) == Biome.Precipitation.SNOW) {
                return current + (float) Config.WEATHER_SNOW.getAsDouble();
            }
            return current + (float) Config.WEATHER_RAIN.getAsDouble();
        }
        return current;
    }
}
