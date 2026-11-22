package com.gametechbc.traveloptics.effects.spell_powers;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class AquaSpellPowerEffect extends MobEffect {
   public AquaSpellPowerEffect() {
      super(MobEffectCategory.BENEFICIAL, 7787510);
      this.addAttributeModifier(TravelopticsAttributes.AQUA_SPELL_POWER, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_5a7d9f042b184e63a8c57f10d2946e3b"), 0.05, Operation.ADD_MULTIPLIED_BASE);
   }
}
