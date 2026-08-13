package com.amongfox.servertemperature.modifier;

public interface TemperatureModifier {
    String name();

    float apply(TempContext context, float current);
}
