package dev.leonetic.features.modules.render;

import dev.leonetic.features.modules.Module;
import dev.leonetic.mixin.client.OptionInstanceAccessor;

public class FullbrightModule extends Module {
    private double previousGamma;
    private boolean previousGammaCaptured;

    public FullbrightModule() {
        super("Fullbright", "Sets gamma to maximum for full brightness", Category.RENDER);
    }

    @Override
    public void onEnable() {
        captureGammaAndSetFullbright();
    }

    @Override
    public void onDisable() {
        if (mc.options == null || !previousGammaCaptured) return;
        setGamma(previousGamma);
        previousGammaCaptured = false;
    }

    @Override
    public void onTick() {
        captureGammaAndSetFullbright();
    }

    private void captureGammaAndSetFullbright() {
        if (mc.options == null) return;
        if (!previousGammaCaptured) {
            previousGamma = mc.options.gamma().get();
            previousGammaCaptured = true;
        }
        setGamma(16.0);
    }

    @SuppressWarnings("unchecked")
    private void setGamma(double value) {
        ((OptionInstanceAccessor<Double>) (Object) mc.options.gamma()).homovore$setValue(value);
    }
}
