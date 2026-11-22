package com.gametechbc.traveloptics.effects;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class CorrodedEffect extends MobEffect {
   public CorrodedEffect() {
      super(MobEffectCategory.HARMFUL, 0);
      this.addAttributeModifier(AttributeRegistry.FIRE_MAGIC_RESIST, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_68078724865442D5A2459D14A1F54685"), -0.05, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.ARMOR, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_68078724865342D5A2459D14A1F54685"), -0.025, Operation.ADD_MULTIPLIED_TOTAL);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide() && entity.level() instanceof ServerLevel serverLevel) {
         int particleCount = 1;

         for (int i = 0; i < particleCount; i++) {
            double offsetX = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            double offsetY = entity.getRandom().nextDouble() * (double)entity.getBbHeight();
            double offsetZ = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            double velocityX = (entity.getRandom().nextDouble() - 0.5) * 0.2;
            double velocityY = (entity.getRandom().nextDouble() - 0.5) * 0.2;
            double velocityZ = (entity.getRandom().nextDouble() - 0.5) * 0.2;
            serverLevel.sendParticles(
               TravelopticsParticleHelper.ACID_DROP,
               entity.getX() + offsetX,
               entity.getY() + offsetY,
               entity.getZ() + offsetZ,
               1,
               velocityX,
               velocityY,
               velocityZ,
               0.0
            );
         }
      }
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }
}
