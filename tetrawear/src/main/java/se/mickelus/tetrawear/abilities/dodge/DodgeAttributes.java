package se.mickelus.tetrawear.abilities.dodge;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.registries.DeferredHolder;
import se.mickelus.tetrawear.TetraWearRegistries;

public class DodgeAttributes {
    public static DeferredHolder<Attribute, Attribute> dodgeStrength;
    public static DeferredHolder<Attribute, Attribute> dodgeEnergyCost;

    public static void init() {
        dodgeStrength = TetraWearRegistries.attributes.register("dodge_strength", () -> new RangedAttribute("tetrawear.attribute.dodge_strength.name", 1.0, 0.0, 256.0).setSyncable(true));
        dodgeEnergyCost = TetraWearRegistries.attributes.register("dodge_energy_cost", () -> new RangedAttribute("tetrawear.attribute.dodge_energy_cost.name", 1.0, 0.0, 256.0).setSyncable(true));
    }
}
