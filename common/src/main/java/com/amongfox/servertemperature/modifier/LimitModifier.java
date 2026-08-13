package com.amongfox.servertemperature.modifier;

import net.minecraft.util.Mth;

public class LimitModifier implements TemperatureModifier {
    public static final float MIN = -100.0f;
    public static final float MAX = 100.0f;

    @Override
    public String name() {
        return "Ограничение";
    }

    @Override
    public float apply(TempContext context, float current) {
        return Mth.clamp(current, MIN, MAX);
    }
}
