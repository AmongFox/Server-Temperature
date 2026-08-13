package com.amongfox.servertemperature.modifier;

import com.amongfox.servertemperature.Config;

import net.minecraft.util.Mth;

public class TimeOfDayModifier implements TemperatureModifier {
    private static final int DAY = 1000;
    private static final int NOON = 6000;
    private static final int NIGHT = 13000;
    private static final int MIDNIGHT = 18000;
    private static final int CYCLE = 24000;

    @Override
    public String name() {
        return "Время суток";
    }

    @Override
    public float apply(TempContext context, float current) {
        if (context.isNether() || context.isEnd() || !Config.MOD_TIME_ENABLED.getAsBoolean()) {
            return current;
        }
        long time = context.level().getOverworldClockTime() % CYCLE;
        float day = (float) Config.TIME_DAY.getAsDouble();
        float noon = (float) Config.TIME_NOON.getAsDouble();
        float night = (float) Config.TIME_NIGHT.getAsDouble();
        float midnight = (float) Config.TIME_MIDNIGHT.getAsDouble();
        return current + interpolate(time, day, noon, night, midnight);
    }

    private static float interpolate(long time, float day, float noon, float night, float midnight) {
        if (time < DAY) {
            float delta = (time + CYCLE - MIDNIGHT) / (float) (DAY + CYCLE - MIDNIGHT);
            return Mth.lerp(delta, midnight, day);
        }
        if (time < NOON) {
            return Mth.lerp((time - DAY) / (float) (NOON - DAY), day, noon);
        }
        if (time < NIGHT) {
            return Mth.lerp((time - NOON) / (float) (NIGHT - NOON), noon, night);
        }
        if (time < MIDNIGHT) {
            return Mth.lerp((time - NIGHT) / (float) (MIDNIGHT - NIGHT), night, midnight);
        }
        return Mth.lerp((time - MIDNIGHT) / (float) (DAY + CYCLE - MIDNIGHT), midnight, day);
    }
}
