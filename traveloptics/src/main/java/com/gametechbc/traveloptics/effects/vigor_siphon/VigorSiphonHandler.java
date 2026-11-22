package com.gametechbc.traveloptics.effects.vigor_siphon;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "traveloptics")
public class VigorSiphonHandler {
   private static final int COOLDOWN_TICKS = 50;

   @SubscribeEvent
   public static void onDamage(LivingIncomingDamageEvent event) {
      Entity direct = event.getSource().getDirectEntity();
      LivingEntity sourceEntity = event.getSource().getEntity() instanceof LivingEntity le ? le : (direct instanceof LivingEntity dl ? dl : null);
      long gameTime = event.getEntity().level().getGameTime();
      if (sourceEntity instanceof IMagicSummon summon
         && summon.getSummoner() instanceof LivingEntity owner
         && owner.isAlive()
         && owner.hasEffect(TravelopticsEffects.VIGOR_SIPHON)) {
         double connectionRangeSq = VigorSiphonEffect.getConnectionRange() * VigorSiphonEffect.getConnectionRange();
         if (sourceEntity.distanceToSqr(owner) <= connectionRangeSq) {
            long lastHeal = owner.getPersistentData().getLong("vigor_siphon_summon_to_owner");
            if (gameTime - lastHeal >= 50L) {
               int amplifier = owner.getEffect(TravelopticsEffects.VIGOR_SIPHON).getAmplifier();
               float healAmount = owner.getMaxHealth() * ((float)(amplifier + 1) / 100.0F);
               owner.getPersistentData().putLong("vigor_siphon_summon_to_owner", gameTime);
               owner.heal(healAmount);
            }
         }
      }

      if (sourceEntity != null && sourceEntity.hasEffect(TravelopticsEffects.VIGOR_SIPHON)) {
         Level level = sourceEntity.level();
         if (level.isClientSide()) {
            return;
         }

         double radius = VigorSiphonEffect.getConnectionRange();
         AABB box = sourceEntity.getBoundingBox().inflate(radius);
         List<LivingEntity> summons = level.getEntitiesOfClass(LivingEntity.class, box, entity -> {
            if (!(entity instanceof IMagicSummon magicSummon)) {
               return false;
            } else {
               Entity summonerEntity = magicSummon.getSummoner();
               return summonerEntity != null && summonerEntity.getUUID().equals(sourceEntity.getUUID()) && entity.isAlive();
            }
         });
         summons.stream().min(Comparator.comparingDouble(sourceEntity::distanceToSqr)).ifPresent(nearest -> {
            long lastHealx = nearest.getPersistentData().getLong("vigor_siphon_owner_to_summon");
            if (gameTime - lastHealx >= 50L) {
               int amplifierx = sourceEntity.getEffect(TravelopticsEffects.VIGOR_SIPHON).getAmplifier();
               float healAmountx = nearest.getMaxHealth() * ((float)(amplifierx + 1) / 100.0F);
               nearest.getPersistentData().putLong("vigor_siphon_owner_to_summon", gameTime);
               nearest.heal(healAmountx);
            }
         });
      }
   }

   @SubscribeEvent
   public static void onLivingDeath(LivingDeathEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity.hasEffect(TravelopticsEffects.VIGOR_SIPHON)) {
         Level level = entity.level();
         if (!level.isClientSide()) {
            double radius = VigorSiphonEffect.getConnectionRange();
            AABB searchBox = entity.getBoundingBox().inflate(radius);
            List<LivingEntity> summons = level.getEntitiesOfClass(LivingEntity.class, searchBox, e -> {
               if (!(e instanceof IMagicSummon magicSummon)) {
                  return false;
               } else {
                  Entity summonerEntity = magicSummon.getSummoner();
                  return summonerEntity != null && summonerEntity.getUUID().equals(entity.getUUID()) && e.isAlive();
               }
            });
            LivingEntity sacrifice = summons.stream().min(Comparator.comparingDouble(entity::distanceToSqr)).orElse(null);
            if (sacrifice != null) {
               event.setCanceled(true);
               entity.setHealth(8.0F);
               sacrifice.hurt(sacrifice.damageSources().magic(), Float.MAX_VALUE);
               createDeathSwapParticleEffect(level, entity, sacrifice);
               entity.removeEffect(TravelopticsEffects.VIGOR_SIPHON);
            }
         }
      }
   }

   private static void createDeathSwapParticleEffect(Level level, LivingEntity owner, LivingEntity sacrifice) {
      Vec3 ownerPos = owner.position().add(0.0, (double)owner.getBbHeight() * 0.5, 0.0);
      Vec3 sacrificePos = sacrifice.position().add(0.0, (double)sacrifice.getBbHeight() * 0.5, 0.0);
      MagicManager.spawnParticles(
         level, ParticleHelper.BLOOD, sacrificePos.x, sacrificePos.y, sacrificePos.z, 60, 2.0, 1.5, 2.0, 0.4, false
      );
      MagicManager.spawnParticles(
         level, ParticleHelper.BLOOD, sacrificePos.x, sacrificePos.y + 0.8, sacrificePos.z, 40, 0.3, 0.1, 0.3, 0.4, false
      );
      MagicManager.spawnParticles(
         level, ParticleHelper.BLOOD, sacrificePos.x, sacrificePos.y - 0.5, sacrificePos.z, 35, 1.8, 0.1, 1.8, 0.4, false
      );
      MagicManager.spawnParticles(
         level,
         TravelopticsParticleHelper.WARNING_PATH_RED_GLOWING_ENCHANT,
         sacrificePos.x,
         sacrificePos.y,
         sacrificePos.z,
         45,
         1.5,
         1.5,
         1.5,
         0.4,
         false
      );
      MagicManager.spawnParticles(
         level,
         TravelopticsParticleHelper.WARNING_PATH_RED_GLOWING_ENCHANT,
         ownerPos.x,
         ownerPos.y,
         ownerPos.z,
         50,
         1.2,
         1.2,
         1.2,
         0.4,
         false
      );
      MagicManager.spawnParticles(level, ParticleHelper.BLOOD, ownerPos.x, ownerPos.y, ownerPos.z, 25, 0.8, 0.8, 0.8, 0.4, false);
      MagicManager.spawnParticles(
         level,
         TravelopticsParticleHelper.WARNING_PATH_RED_GLOWING_ENCHANT,
         ownerPos.x,
         ownerPos.y - 0.5,
         ownerPos.z,
         30,
         0.8,
         0.2,
         0.8,
         0.4,
         false
      );
   }
}
