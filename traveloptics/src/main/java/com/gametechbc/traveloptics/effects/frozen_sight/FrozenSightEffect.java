package com.gametechbc.traveloptics.effects.frozen_sight;

import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.neoforge.common.NeoForgeMod;

public class FrozenSightEffect extends MobEffect {
   public FrozenSightEffect() {
      super(MobEffectCategory.HARMFUL, 5926017);
      this.addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_69078724865342D5A2459D14A1F54685"), -1.0, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.GRAVITY, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_69098724865342D5A2459D14A1F54685"), 2.0, Operation.ADD_MULTIPLIED_TOTAL);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
