package com.gametechbc.traveloptics.effects.spell_powers;

import net.minecraft.resources.ResourceLocation;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class FireSpellPowerEffect extends MobEffect {
   public FireSpellPowerEffect() {
      super(MobEffectCategory.BENEFICIAL, 16746269);
      this.addAttributeModifier(AttributeRegistry.FIRE_SPELL_POWER, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_9b4e2d136c854a72bf301d92e6c8a744"), 0.05, Operation.ADD_MULTIPLIED_BASE);
   }
}
