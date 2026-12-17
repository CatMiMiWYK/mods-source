/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.RangedAttribute
 *  net.minecraftforge.registries.RegistryObject
 */
package se.mickelus.tetrawear.systems.temperature;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.RegistryObject;
import se.mickelus.tetrawear.TetraWearRegistries;

public class TemperatureAttributes {
    public static RegistryObject<Attribute> heatResistance;
    public static RegistryObject<Attribute> coldResistance;

    public static void init() {
        heatResistance = TetraWearRegistries.attributes.register("heat_res", () -> new RangedAttribute("tetrawear.attribute.heat_res.name", 1.0, 0.0, 5.0).setSyncable(true));
        coldResistance = TetraWearRegistries.attributes.register("cold_res", () -> new RangedAttribute("tetrawear.attribute.cold_res.name", 1.0, 0.0, 5.0).setSyncable(true));
    }
}

