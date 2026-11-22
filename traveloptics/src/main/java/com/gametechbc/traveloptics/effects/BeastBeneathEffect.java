package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.entity.projectiles.zaevorath_head_phantom.ZaevorathHeadPhantomEntity;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.Vec3;

public class BeastBeneathEffect extends MobEffect {
   private static final int SPAWN_INTERVAL = 70;
   public static final double RADIUS = 28.0;
   private int ticksSinceLastSpawn = 0;
   private boolean hasSpawnedInitially = false;

   public BeastBeneathEffect() {
      super(MobEffectCategory.BENEFICIAL, 2263842);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level().isClientSide && entity.level() instanceof ServerLevel serverLevel) {
         if (!this.hasSpawnedInitially) {
            this.spawnHead(serverLevel, entity, amplifier);
            this.hasSpawnedInitially = true;
            this.ticksSinceLastSpawn = 0;
         } else {
            this.ticksSinceLastSpawn++;
            if (this.ticksSinceLastSpawn >= 70) {
               this.spawnHead(serverLevel, entity, amplifier);
               this.ticksSinceLastSpawn = 0;
            }
         }
      }

      super.applyEffectTick(entity, amplifier);
      return true;
   }

   private void spawnHead(ServerLevel serverLevel, LivingEntity caster, int amplifier) {
      LivingEntity target = this.pickRandomTarget(serverLevel, caster);
      if (target != null) {
         float damage = getDamageFromAmplifier(amplifier, caster);
         Vec3 targetPos = target.position();
         ZaevorathHeadPhantomEntity head = new ZaevorathHeadPhantomEntity(
            serverLevel, targetPos.x, targetPos.y, targetPos.z, target.getYRot(), caster, damage, 0.0F, 5.0F
         );
         serverLevel.addFreshEntity(head);
      }
   }

   @Nullable
   private LivingEntity pickRandomTarget(ServerLevel serverLevel, LivingEntity caster) {
      RandomSource random = caster.getRandom();
      double radiusSqr = 784.0;
      List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(
         LivingEntity.class,
         caster.getBoundingBox().inflate(28.0, 12.0, 28.0),
         livingEntity -> livingEntity != caster
               && this.horizontalDistanceSqr(livingEntity, caster) < radiusSqr
               && livingEntity.isPickable()
               && !livingEntity.isSpectator()
               && !this.isTeammate(caster, livingEntity)
               && !this.isTamedCreature(caster, livingEntity)
               && Utils.hasLineOfSight(caster.level(), caster, livingEntity, false)
      );
      return nearby.isEmpty() ? null : nearby.get(random.nextInt(nearby.size()));
   }

   private double horizontalDistanceSqr(LivingEntity a, LivingEntity b) {
      double dx = a.getX() - b.getX();
      double dz = a.getZ() - b.getZ();
      return dx * dx + dz * dz;
   }

   private boolean isTeammate(LivingEntity caster, LivingEntity target) {
      return caster.isAlliedTo(target);
   }

   private boolean isTamedCreature(LivingEntity caster, LivingEntity target) {
      return !(target instanceof TamableAnimal tamed) ? false : tamed.isTame() && tamed.getOwner() == caster;
   }

   public static float getDamageFromAmplifier(int amplifier, @Nullable LivingEntity caster) {
      float power = caster == null ? 1.0F : ((AbstractSpell)TravelopticsSpells.BEAST_BENEATH_SPELL.get()).getEntityPowerMultiplier(caster);
      return (float)(amplifier - 7) * power + 7.0F;
   }
}
