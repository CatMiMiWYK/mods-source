package se.mickelus.tetrawear.systems.stealth;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.registries.DeferredHolder;
import se.mickelus.tetrawear.TetraWearRegistries;

public class StealthAttribute {
    public static DeferredHolder<Attribute, Attribute> attribute;

    public static void init() {
        attribute = TetraWearRegistries.attributes.register("stealth", () -> new RangedAttribute("tetrawear.attribute.stealth.name", 0.0, 0.0, 4.0).setSyncable(true));
    }
}
