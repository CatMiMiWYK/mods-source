/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.RangedAttribute
 *  net.minecraftforge.registries.RegistryObject
 */
package se.mickelus.tetrawear.abilities.dodge;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.RegistryObject;
import se.mickelus.tetrawear.TetraWearRegistries;

public class DodgeAttributes {
    public static RegistryObject<Attribute> dodgeStrength;
    public static RegistryObject<Attribute> dodgeEnergyCost;

    public static void init() {
        dodgeStrength = TetraWearRegistries.attributes.register("dodge_strength", () -> new RangedAttribute("tetrawear.attribute.dodge_strength.name", 1.0, 0.0, 256.0).setSyncable(true));
        dodgeEnergyCost = TetraWearRegistries.attributes.register("dodge_energy_cost", () -> new RangedAttribute("tetrawear.attribute.dodge_energy_cost.name", 1.0, 0.0, 256.0).setSyncable(true));
    }
}

