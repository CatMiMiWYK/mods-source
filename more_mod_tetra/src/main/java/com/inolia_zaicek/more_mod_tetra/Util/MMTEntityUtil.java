package com.inolia_zaicek.more_mod_tetra.Util;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class MMTEntityUtil {
   public static final String THRALL_KEY = "mmt:thrall";
   private static final Predicate<Entity> FALLBACK_TARGET_PREDICATE = entity -> true;

   public static void enthrall(LivingEntity caster, LivingEntity thrall) {
      thrall.getPersistentData().putUUID("mmt:thrall", caster.getUUID());
      if (thrall instanceof Mob mob) {
         mob.setPersistenceRequired();
      }
   }

   public static void moveTowardsTargetWithSpeed(Entity entity, double speed) {
      if (entity != null && !entity.level().isClientSide) {
         if (!entity.getPersistentData().getBoolean("inolia:has_tracked")) {
            Predicate<Entity> targetPredicate = null;
            if (entity instanceof Projectile projectile && projectile instanceof MMTTargetMode) {
               targetPredicate = ((MMTTargetMode)projectile).mmt$getMode();
            }

            if (targetPredicate == null) {
               targetPredicate = target -> true;
            }

            Predicate<Entity> finalTargetPredicate = targetPredicate;
            List<LivingEntity> entities = entity.level()
               .getEntitiesOfClass(
                  LivingEntity.class, entity.getBoundingBox().inflate(32.0), target -> finalTargetPredicate.test(target) && target != null && target.isAlive()
               );
            if (!entities.isEmpty()) {
               LivingEntity nearest = entities.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(entity))).orElse(null);
               if (nearest != null) {
                  Vec3 direction = nearest.position().add(0.0, (double)nearest.getBbHeight() / 2.0, 0.0).subtract(entity.position()).normalize();
                  Vec3 newVelocity = direction.scale(speed);
                  entity.setDeltaMovement(newVelocity);
                  entity.getPersistentData().putBoolean("inolia:has_tracked", true);
               }
            }
         }
      }
   }

   public static boolean isEnthralled(LivingEntity entity) {
      return entity.getPersistentData().contains("mmt:thrall");
   }

   public static boolean isEnthralledBy(LivingEntity entity, LivingEntity owner) {
      return entity != null && owner != null && isEnthralled(entity) && entity.getPersistentData().getUUID("mmt:thrall").equals(owner.getUUID());
   }

   public static boolean sameMaster(@NotNull LivingEntity entity, @NotNull LivingEntity source) {
      return isEnthralled(entity) && isEnthralled(source)
         ? entity.getPersistentData().getUUID("mmt:thrall").equals(source.getPersistentData().getUUID("mmt:thrall"))
         : false;
   }

   public static void moveTowardsTarget(Entity entity) {
      if (entity != null) {
         if (entity.getPersistentData().getBoolean("inolia:has_tracked")) {
            return;
         }

         Entity owner;
         Predicate<Entity> targetPredicate;
         if (entity instanceof Projectile projectile) {
            owner = projectile.getOwner();
            Predicate var10000;
            if (projectile instanceof MMTTargetMode mode) {
               var10000 = mode.mmt$getMode();
            } else {
               var10000 = null;
            }

            targetPredicate = var10000 != null ? var10000 : FALLBACK_TARGET_PREDICATE;
         } else {
            owner = null;
            targetPredicate = FALLBACK_TARGET_PREDICATE;
         }

         List<LivingEntity> entities = entity.level()
            .getEntitiesOfClass(
               LivingEntity.class,
               entity.getBoundingBox().inflate(12.0),
               target -> targetPredicate.test(target)
                     && target != owner
                     && target.isAlive()
                     && (owner == null || !target.isAlliedTo(owner))
                     && (!entity.level().isClientSide() || target != Minecraft.getInstance().player)
            );
         if (!entities.isEmpty()) {
            LivingEntity nearest = entities.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(entity))).get();
            Vec3 diff = nearest.position().add(0.0, (double)(nearest.getBbHeight() / 2.0F), 0.0).subtract(entity.position());
            Vec3 newmotion = entity.getDeltaMovement().add(diff.normalize()).scale(0.75);
            entity.setDeltaMovement(newmotion);
            entity.getPersistentData().putBoolean("inolia:has_tracked", true);
         }
      }
   }
}
