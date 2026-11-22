package com.gametechbc.traveloptics.effects.spell_powers;

import net.minecraft.resources.ResourceLocation;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class NatureSpellPowerEffect extends MobEffect {
   public NatureSpellPowerEffect() {
      super(MobEffectCategory.BENEFICIAL, 7591680);
      this.addAttributeModifier(AttributeRegistry.NATURE_SPELL_POWER, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_3c1f7a205d644f8b9e218a7c40b3d511"), 0.05, Operation.ADD_MULTIPLIED_BASE);
   }
}
