package com.amongfox.servertemperature.modifier;

import java.util.ArrayList;
import java.util.List;

public class TemperaturePipeline {
    public record Step(TemperatureModifier modifier, float contribution) {
    }

    private final List<TemperatureModifier> modifiers = new ArrayList<>();

    public TemperaturePipeline add(TemperatureModifier modifier) {
        modifiers.add(modifier);
        return this;
    }

    public List<Step> compute(TempContext context) {
        List<Step> steps = new ArrayList<>();
        float value = 0.0f;
        for (TemperatureModifier modifier : modifiers) {
            float before = value;
            value = modifier.apply(context, value);
            steps.add(new Step(modifier, value - before));
        }
        return steps;
    }

    public float computeFinal(TempContext context) {
        float value = 0.0f;
        for (TemperatureModifier modifier : modifiers) {
            value = modifier.apply(context, value);
        }
        return value;
    }
}
