package com.enik.sable.module.setting;
public final class NumberSetting extends Setting<Double> {
    private final double min,max;
    public NumberSetting(String name,double min,double max,double value){
        super(name,value);
        if(min>max||value<min||value>max)throw new IllegalArgumentException("Invalid number setting bounds");
        this.min=min;this.max=max;
    }
    public double getMin(){return min;}
    public double getMax(){return max;}
}
