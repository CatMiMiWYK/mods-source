package se.mickelus.tetrawear.systems.energy;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.neoforge.registries.DeferredHolder;
import se.mickelus.tetrawear.TetraWearRegistries;

public class EnergyAttributes {
    public static DeferredHolder<Attribute, Attribute> energyItemUseCostAttribute;
    public static DeferredHolder<Attribute, Attribute> energyAttackDamageAttribute;
    public static DeferredHolder<Attribute, Attribute> energyAttackCostAttribute;
    public static DeferredHolder<Attribute, Attribute> energyHarvestSpeedAttribute;
    public static DeferredHolder<Attribute, Attribute> energyHarvestCostAttribute;
    public static DeferredHolder<Attribute, Attribute> energyArmorAttribute;
    public static DeferredHolder<Attribute, Attribute> energyToughnessAttribute;
    public static DeferredHolder<Attribute, Attribute> energyDefenceCostAttribute;

    public static void init() {
        energyItemUseCostAttribute = TetraWearRegistries.attributes.register("energy_item_use_cost", () -> new RangedAttribute("tetrawear.attribute.energy_item_use_cost.name", 1.0, 0.0, 10.0).setSyncable(true));
        energyAttackDamageAttribute = TetraWearRegistries.attributes.register("energy_attack_damage", () -> new RangedAttribute("tetrawear.attribute.energy_attack_damage.name", 1.0, 0.0, 32.0).setSyncable(true));
        energyAttackCostAttribute = TetraWearRegistries.attributes.register("energy_attack_cost", () -> new RangedAttribute("tetrawear.attribute.energy_attack_cost.name", 0.0, 0.0, 64.0).setSyncable(true));
        energyHarvestSpeedAttribute = TetraWearRegistries.attributes.register("energy_harvest_speed", () -> new RangedAttribute("tetrawear.attribute.energy_harvest_speed.name", 1.0, 0.0, 16.0).setSyncable(true));
        energyHarvestCostAttribute = TetraWearRegistries.attributes.register("energy_harvest_cost", () -> new RangedAttribute("tetrawear.attribute.energy_harvest_cost.name", 0.0, 0.0, 64.0).setSyncable(true));
        energyArmorAttribute = TetraWearRegistries.attributes.register("energy_armor", () -> new RangedAttribute("tetrawear.attribute.energy_armor.name", 0.0, 0.0, 30.0).setSyncable(true));
        energyToughnessAttribute = TetraWearRegistries.attributes.register("energy_toughness", () -> new RangedAttribute("tetrawear.attribute.energy_toughness.name", 0.0, 0.0, 20.0).setSyncable(true));
        energyDefenceCostAttribute = TetraWearRegistries.attributes.register("energy_defence_cost", () -> new RangedAttribute("tetrawear.attribute.energy_defence_cost.name", 1.0, 0.0, 10.0).setSyncable(true));
    }
}
