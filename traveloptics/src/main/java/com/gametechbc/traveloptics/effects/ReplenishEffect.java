package com.gametechbc.traveloptics.effects;

import net.minecraft.resources.ResourceLocation;

import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class ReplenishEffect extends MobEffect {
   public ReplenishEffect() {
      super(MobEffectCategory.BENEFICIAL, 9636843);
      this.addAttributeModifier(AttributeRegistry.MANA_REGEN, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_68078724865342D5A2459D14A1F54685"), 0.1, Operation.ADD_MULTIPLIED_BASE);
   }

   public boolean applyEffectTick(LivingEntity LivingEntityIn, int amplifier) {
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
