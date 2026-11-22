package com.gametechbc.traveloptics.effects;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.spelllib.init.GSLAttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class PhantomRageEffect extends MobEffect {
   public PhantomRageEffect() {
      super(MobEffectCategory.BENEFICIAL, 10423267);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_6dcd3cc084af4106be16895b26115b45"), 0.15, Operation.ADD_MULTIPLIED_BASE);
      this.addAttributeModifier(GSLAttributeRegistry.MAGIC_PROJECTILE_DAMAGE, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_82c2322d6ad74f58825d623687db2447"), 0.15, Operation.ADD_MULTIPLIED_BASE);
      this.addAttributeModifier(AttributeRegistry.SPELL_POWER, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_c617f5ecc7b547559af4120fbc26ca91"), 0.15, Operation.ADD_MULTIPLIED_BASE);
   }

   public boolean applyEffectTick(LivingEntity LivingEntityIn, int amplifier) {
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
