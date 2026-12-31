// NumberSetting.java
package com.enik.sable.module.setting;

public final class NumberSetting extends Setting<Double> {
    private final double min, max, step;

    public NumberSetting(String name, double min, double max, double step, double def) {
        super(name, def);
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public double min() { return min; }
    public double max() { return max; }
    public double step() { return step; }

    @Override
    public void set(Double v) {
        super.set(Math.max(min, Math.min(max, v)));
    }

    @Override
    public String display() {
        double v = get();
        return v == Math.rint(v) ? String.valueOf((int) v) : String.format("%.2f", v);
    }
}
