package se.mickelus.tetrawear.systems.temperature;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.registries.DeferredHolder;
import se.mickelus.tetrawear.TetraWearRegistries;

public class TemperatureAttributes {
    public static DeferredHolder<Attribute, Attribute> heatResistance;
    public static DeferredHolder<Attribute, Attribute> coldResistance;

    public static void init() {
        heatResistance = TetraWearRegistries.attributes.register("heat_res", () -> new RangedAttribute("tetrawear.attribute.heat_res.name", 1.0, 0.0, 5.0).setSyncable(true));
        coldResistance = TetraWearRegistries.attributes.register("cold_res", () -> new RangedAttribute("tetrawear.attribute.cold_res.name", 1.0, 0.0, 5.0).setSyncable(true));
    }
}
