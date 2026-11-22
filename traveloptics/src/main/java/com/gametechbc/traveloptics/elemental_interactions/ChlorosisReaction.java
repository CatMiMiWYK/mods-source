package com.gametechbc.traveloptics.elemental_interactions;

import com.gametechbc.spelllib.init.GSLAttributeRegistry;
import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.entity.projectiles.phantom_bloom.PhantomFlytrapEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.particle.reaction_text.ReactionTextParticleOptions;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class ChlorosisReaction {
   private static final String CHLOROSIS_COOLDOWN_KEY = "elemental_interaction_chlorosis";
   private static final int FLYTRAP_LIFETIME_TICKS = 320;
   private static final int CHLOROSIS_COOLDOWN_TICKS = 40;
   private static final int MAX_ACTIVE_FLYTRAPS = 3;

   public static void triggerChlorosis(Level world, LivingEntity caster, LivingEntity victim) {
      if (!(world instanceof ServerLevel serverLevel) || !(caster instanceof ServerPlayer casterPlayer)) {
         return;
      }

      if (!TOCapabilityHelper.isOnCooldown(casterPlayer, "elemental_interaction_chlorosis")) {
         if (countActiveFlytraps(serverLevel, caster) < 3) {
            Vec3 spawnPos = findSafeSpawn(serverLevel, casterPlayer);
            PhantomFlytrapEntity flytrap = new PhantomFlytrapEntity(world, caster);
            flytrap.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            flytrap.setYRot(
               (float)(Mth.atan2(victim.getZ() - spawnPos.z, victim.getX() - spawnPos.x) * 180.0F / (float)Math.PI) - 90.0F
            );
            flytrap.setDamage(calculateFlyDamage(caster, victim));
            flytrap.setAgeTicks(320);
            flytrap.setTarget(victim);
            world.addFreshEntity(flytrap);
            serverLevel.sendParticles(
               new ReactionTextParticleOptions(
                  "elemental_interaction.traveloptics.chlorosis", 9240328, 12976128, Mth.nextFloat(serverLevel.random, 1.0F, 1.4F), 35, 4.5F, 7
               ),
               victim.getX(),
               victim.getY() + (double)victim.getBbHeight() + 0.55,
               victim.getZ(),
               0,
               0.0,
               1.0,
               0.0,
               0.035
            );
            consumeWetEffectAmplifier(victim);
            TOCapabilityHelper.setCooldown(casterPlayer, "elemental_interaction_chlorosis", 40);
         }
      }
   }

   private static int countActiveFlytraps(ServerLevel level, LivingEntity caster) {
      return level.getEntitiesOfClass(PhantomFlytrapEntity.class, caster.getBoundingBox().inflate(32.0), flytrap -> !flytrap.isRemoved() && flytrap.getOwner() == caster)
         .size();
   }

   private static float calculateFlyDamage(LivingEntity caster, LivingEntity victim) {
      float baseDamage = 2.79F;
      MobEffectInstance wetEffect = victim.getEffect(TravelopticsEffects.WET);
      int wetAmplifier = wetEffect != null ? wetEffect.getAmplifier() : 0;
      float wetBonusDamage = (float)wetAmplifier * 0.85F;
      double natureSpellPower = caster.getAttributeValue(AttributeRegistry.NATURE_SPELL_POWER);
      float hydrochargeEquivalent = (baseDamage + wetBonusDamage) * (float)natureSpellPower;
      double elementalPermeability = caster.getAttributeValue(GSLAttributeRegistry.ELEMENTAL_PERMEABILITY);
      hydrochargeEquivalent *= (float)elementalPermeability;
      return hydrochargeEquivalent * 0.9389F;
   }

   private static Vec3 findSafeSpawn(ServerLevel level, LivingEntity anchor) {
      Vec3 origin = anchor.position().add(0.0, (double)anchor.getBbHeight() * 0.5, 0.0);
      float yaw = anchor.getYRot() * (float) (Math.PI / 180.0);
      Vec3 side = new Vec3((double)Mth.cos(yaw), 0.0, (double)Mth.sin(yaw)).scale(level.random.nextBoolean() ? 2.0 : -2.0);
      Vec3 wanted = origin.add(side);
      BlockHitResult clip = level.clip(new ClipContext(origin, wanted, Block.COLLIDER, Fluid.NONE, anchor));
      Vec3 reachable = clip.getType() == Type.MISS ? wanted : clip.getLocation().subtract(side.normalize().scale(0.4));
      BlockPos scan = BlockPos.containing(reachable.x, anchor.getY() + 1.0, reachable.z);

      for (int floor = 0; floor < 5 && level.getBlockState(scan.below()).getCollisionShape(level, scan.below()).isEmpty(); floor++) {
         scan = scan.below();
      }

      return new Vec3(reachable.x, (double)scan.getY(), reachable.z);
   }

   private static void consumeWetEffectAmplifier(LivingEntity entity) {
      MobEffectInstance wetEffect = entity.getEffect(TravelopticsEffects.WET);
      if (wetEffect != null) {
         int currentAmplifier = wetEffect.getAmplifier();
         int currentDuration = wetEffect.getDuration();
         if (currentAmplifier <= 0) {
            entity.removeEffect(TravelopticsEffects.WET);
         } else {
            entity.removeEffect(TravelopticsEffects.WET);
            MobEffectInstance downgradedWet = new MobEffectInstance(
               TravelopticsEffects.WET, currentDuration, currentAmplifier - 1, false, false, true
            );
            entity.addEffect(downgradedWet);
         }
      }
   }

   public static boolean hasChlorosisEnabled(LivingEntity caster) {
      return TOCurioUtils.getWearingCurio(caster, (Item)TravelopticsItems.CHLOROSIS_BRACELET.get());
   }
}
