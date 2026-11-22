package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese;

import com.gametechbc.traveloptics.api.particle.ConnectedLineAnimatedParticle;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class NightwardenSummonCheeseHandler {
   public static void tick(NightwardenBossEntity nightwarden, double radius, float damagePercent, float lifestealRatio) {
      Level level = nightwarden.level();
      if (level.isClientSide() && nightwarden.tickCount % 2 == 0) {
         AABB aoeVisual = nightwarden.getBoundingBox().inflate(radius + 4.0);
         List<LivingEntity> visuals = level.getEntitiesOfClass(LivingEntity.class, aoeVisual, entity -> entity instanceof IMagicSummon && entity.isAlive());
         visuals.stream()
            .sorted(Comparator.comparingDouble(nightwarden::distanceToSqr))
            .limit(3L)
            .forEach(target -> ConnectedLineAnimatedParticle.createParticleLineTo(level, nightwarden, target, 2, nightwarden.tickCount));
      }

      if (!level.isClientSide() && nightwarden.tickCount % 20 == 0) {
         AABB aoe = nightwarden.getBoundingBox().inflate(radius);
         List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, aoe, entity -> {
            if (entity instanceof IMagicSummon summon && summon.getSummoner() != null && summon.getSummoner() != nightwarden && entity.isAlive()) {
               return true;
            }

            return false;
         });
         float[] totalDamage = new float[]{0.0F};
         targets.stream().sorted(Comparator.comparingDouble(nightwarden::distanceToSqr)).limit(3L).forEach(target -> {
            float damage = target.getMaxHealth() * damagePercent;
            boolean didDamage = DamageSources.applyDamage(target, damage, nightwarden.damageSources().mobAttack(nightwarden));
            DamageSources.ignoreNextKnockback(target);
            if (didDamage) {
               totalDamage[0] += damage;
            }
         });
         if (totalDamage[0] > 0.0F) {
            nightwarden.heal(totalDamage[0] * lifestealRatio);
         }
      }
   }
}
