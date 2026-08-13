package com.amongfox.servertemperature.modifier;

import com.amongfox.servertemperature.Config;

public class DimensionModifier implements TemperatureModifier {
    @Override
    public String name() {
        return "Измерение";
    }

    @Override
    public float apply(TempContext context, float current) {
        if (context.isNether()) {
            return (float) Config.DIMENSION_NETHER.getAsDouble();
        }
        if (context.isEnd()) {
            return (float) Config.DIMENSION_END.getAsDouble();
        }
        return current;
    }
}
