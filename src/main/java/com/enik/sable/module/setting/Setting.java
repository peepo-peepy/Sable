package com.enik.sable.module.setting;
import com.enik.sable.module.Module;
public abstract class Setting<T> {
    private final String name;
    private T value;
    private Module owner;
    protected Setting(String name,T value){this.name=name;this.value=value;}
    public String getName(){return name;}
    public T getValue(){return value;}
    public void setValue(T value){this.value=value;}
    public Module getOwner(){return owner;}
    public void setOwner(Module owner){this.owner=owner;}
}
