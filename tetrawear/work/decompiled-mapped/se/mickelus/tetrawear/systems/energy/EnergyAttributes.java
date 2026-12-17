/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.RangedAttribute
 *  net.minecraftforge.registries.RegistryObject
 */
package se.mickelus.tetrawear.systems.energy;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.RegistryObject;
import se.mickelus.tetrawear.TetraWearRegistries;

public class EnergyAttributes {
    public static RegistryObject<Attribute> energyItemUseCostAttribute;
    public static RegistryObject<Attribute> energyAttackDamageAttribute;
    public static RegistryObject<Attribute> energyAttackCostAttribute;
    public static RegistryObject<Attribute> energyHarvestSpeedAttribute;
    public static RegistryObject<Attribute> energyHarvestCostAttribute;
    public static RegistryObject<Attribute> energyArmorAttribute;
    public static RegistryObject<Attribute> energyToughnessAttribute;
    public static RegistryObject<Attribute> energyDefenceCostAttribute;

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

