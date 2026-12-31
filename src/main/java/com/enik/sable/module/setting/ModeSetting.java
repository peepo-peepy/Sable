package com.enik.sable.module.setting;
import java.util.List;
public final class ModeSetting extends Setting<String> {
    private final List<String> options;
    public ModeSetting(String name,String value,String[] options){
        super(name,value);this.options=List.of(options);
        if(!this.options.contains(value))throw new IllegalArgumentException("Invalid default mode");
    }
    public List<String> getOptions(){return options;}
}
