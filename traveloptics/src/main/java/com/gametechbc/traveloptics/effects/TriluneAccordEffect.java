package com.gametechbc.traveloptics.effects;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.spelllib.init.GSLAttributeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class TriluneAccordEffect extends MobEffect {
   public TriluneAccordEffect() {
      super(MobEffectCategory.BENEFICIAL, 16770650);
      this.addAttributeModifier(GSLAttributeRegistry.SPELL_CRIT_CHANCE, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_e2c40b8791344d5ab6f23081ac57d9e6"), 0.025, Operation.ADD_MULTIPLIED_BASE);
      this.addAttributeModifier(GSLAttributeRegistry.SPELL_CRIT_DAMAGE, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_e2c40b8791344d5ab6f23081ac57d9e6"), 0.05, Operation.ADD_MULTIPLIED_BASE);
   }
}
