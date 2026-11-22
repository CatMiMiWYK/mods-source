package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.anti_cheese;

import net.minecraft.core.Holder;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.gametechbc.traveloptics.entity.projectiles.supernova.supermassive_black_hole.SupermassiveBlackHoleEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ZaevorathAntiCheeseHandler {
   private static final int CHECK_INTERVAL_TICKS = 40;
   private static final Vec3 TAG_SCAN_RADIUS = new Vec3(15.0, 7.5, 7.5);
   private static final double BAD_EFFECTS_RADIUS = 32.0;
   private static final Map<EntityType<?>, Vec3> CHECK_ENTITIES = Map.of(
      (EntityType<?>)EntityRegistry.ROOT.get(),
      new Vec3(5.0, 2.5, 2.5),
      (EntityType<?>)EntityRegistry.BLACK_HOLE.get(),
      new Vec3(25.0, 12.5, 12.5),
      (EntityType<?>)TravelopticsEntities.SUPERMASSIVE_BLACK_HOLE.get(),
      new Vec3(25.0, 12.5, 12.5),
      (EntityType<?>)TravelopticsEntities.AQUA_VORTEX_ENTITY.get(),
      new Vec3(20.0, 10.0, 10.0),
      (EntityType<?>)ACEntityRegistry.RADGILL.get(),
      new Vec3(28.0, 28.0, 28.0)
   );

   public static void tick(ZaevorathBossEntity boss) {
      if (!boss.level().isClientSide && boss.tickCount % 40 == 0) {
         tickAntiCC(boss);
         tickBadEffectsAura(boss);
         tickResistanceCap(boss);
      }
   }

   private static void tickAntiCC(ZaevorathBossEntity boss) {
      Level level = boss.level();
      BlockPos pos = boss.blockPosition();

      for (Entry<EntityType<?>, Vec3> entry : CHECK_ENTITIES.entrySet()) {
         EntityType<?> type = entry.getKey();
         Vec3 radius = entry.getValue();
         AABB box = createScanBox(pos, radius);

         for (Entity e : level.getEntitiesOfClass(Entity.class, box, ex -> ex.getType() == type)) {
            if (type == TravelopticsEntities.SUPERMASSIVE_BLACK_HOLE.get()) {
               if (e instanceof SupermassiveBlackHoleEntity) {
                  SupermassiveBlackHoleEntity bh = (SupermassiveBlackHoleEntity)e;
                  if (bh.getOwner() != boss) {
                     e.discard();
                  }
               }
            } else {
               e.discard();
            }
         }
      }

      AABB tagBox = createScanBox(pos, TAG_SCAN_RADIUS);

      for (Entity ex : level.getEntitiesOfClass(Entity.class, tagBox, exx -> shouldDiscardTaggedEntity(exx, boss))) {
         ex.discard();
      }
   }

   private static void tickBadEffectsAura(ZaevorathBossEntity boss) {
      AABB box = boss.getBoundingBox().inflate(32.0);

      for (LivingEntity entity : boss.level().getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
         if (!(entity instanceof Player player) || !player.isCreative() && !player.isSpectator()) {
            List<Holder<MobEffect>> toRemove = new ArrayList<>();

            for (MobEffectInstance instance : entity.getActiveEffects()) {
               if (isBadEffect(instance.getEffect())) {
                  toRemove.add(instance.getEffect());
               }
            }

            for (Holder<MobEffect> effect : toRemove) {
               entity.removeEffect(effect);
            }
         }
      }
   }

   private static void tickResistanceCap(ZaevorathBossEntity boss) {
      AABB box = boss.getBoundingBox().inflate(32.0);

      for (LivingEntity entity : boss.level()
         .getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && (!(e instanceof Player player) || !player.isCreative() && !player.isSpectator()))) {
         MobEffectInstance resistance = entity.getEffect(MobEffects.DAMAGE_RESISTANCE);
         if (resistance != null && resistance.getAmplifier() > 1) {
            entity.removeEffect(MobEffects.DAMAGE_RESISTANCE);
            entity.addEffect(
               new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, resistance.getDuration(), 1, resistance.isAmbient(), resistance.isVisible(), resistance.showIcon())
            );
         }
      }
   }

   private static AABB createScanBox(BlockPos pos, Vec3 radius) {
      return new AABB(
         (double)pos.getX() - radius.x,
         (double)pos.getY() - radius.z,
         (double)pos.getZ() - radius.x,
         (double)pos.getX() + radius.x,
         (double)pos.getY() + radius.y,
         (double)pos.getZ() + radius.x
      );
   }

   private static boolean isBadEffect(Holder<MobEffect> effect) {
      return !effect.is(MobEffectRegistry.ABYSSAL_SHROUD) && !effect.is(ACEffectRegistry.IRRADIATED)
         ? TravelopticsTags.ZAEVORATH_BAD_EFFECTS_REMOVAL_LOOKUP.contains(effect)
         : true;
   }

   private static boolean shouldDiscardTaggedEntity(Entity entity, ZaevorathBossEntity boss) {
      if (!entity.getType().is(TravelopticsTags.BOSS_GLOBAL_ANTI_CC)) {
         return false;
      } else if (entity.getType() != TravelopticsEntities.SUPERMASSIVE_BLACK_HOLE.get()) {
         return true;
      } else {
         if (entity instanceof SupermassiveBlackHoleEntity bh && bh.getOwner() != boss) {
            return true;
         }

         return false;
      }
   }
}
