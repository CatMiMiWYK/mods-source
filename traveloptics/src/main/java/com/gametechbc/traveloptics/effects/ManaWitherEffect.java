package com.gametechbc.traveloptics.effects;

import net.minecraft.resources.ResourceLocation;

import com.gametechbc.traveloptics.init.TravelopticsParticles;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class ManaWitherEffect extends MobEffect {
   public ManaWitherEffect() {
      super(MobEffectCategory.HARMFUL, 4886754);
      this.addAttributeModifier(AttributeRegistry.MAX_MANA, ResourceLocation.fromNamespaceAndPath("traveloptics", "modifier_e8f23a456b1c4d899f2e3c4d5e6f7a8b"), -0.1, Operation.ADD_MULTIPLIED_TOTAL);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide() && entity.level() instanceof ServerLevel serverLevel) {
         double offsetX = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
         double offsetY = entity.getRandom().nextDouble() * (double)entity.getBbHeight();
         double offsetZ = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
         serverLevel.sendParticles(
            (SimpleParticleType)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(),
            entity.getX() + offsetX,
            entity.getY() + offsetY,
            entity.getZ() + offsetZ,
            1,
            0.0,
            0.1,
            0.0,
            0.02
         );
      }
      return true;
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return duration % 3 == 0;
   }
}
