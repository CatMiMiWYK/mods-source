/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.RangedAttribute
 *  net.minecraftforge.registries.RegistryObject
 */
package se.mickelus.tetrawear.systems.stealth;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.RegistryObject;
import se.mickelus.tetrawear.TetraWearRegistries;

public class StealthAttribute {
    public static RegistryObject<Attribute> attribute;

    public static void init() {
        attribute = TetraWearRegistries.attributes.register("stealth", () -> new RangedAttribute("tetrawear.attribute.stealth.name", 0.0, 0.0, 4.0).setSyncable(true));
    }
}

