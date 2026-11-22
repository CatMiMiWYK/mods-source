package com.gametechbc.traveloptics.entity.mobs.confluct;

import com.gametechbc.traveloptics.api.entity.ai.WarlockAttackGoal;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.mobs.confluct.abomination_beam.AbominationBeamEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorLaserEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import com.gametechbc.traveloptics.particle.jump_indicator.JumpIndicatorParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.goals.melee.AttackAnimationData;
import io.redspace.ironsspellbooks.network.SyncAnimationPacket;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import com.gametechbc.traveloptics.network.compat.PacketDistributor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ConfluctAcidAttackGoal extends WarlockAttackGoal {
   final ConfluctAcidEntity confluctAcid;
   private static final float BODY_ROTATION_SPEED = 8.0F;
   private static final float HEAD_ROTATION_SPEED = 12.0F;
   private static final float MAX_HEAD_BODY_DIFFERENCE = 45.0F;
   private static final double CLOSE_RANGE_SQR = 4.0;
   private static final double STOP_RANGE_SQR = 2.25;
   private static final boolean DEBUG_HITBOXES = false;
   private int nextFlingTick = -1;
   private int meleeAnimTimer = -1;
   private ConfluctAcidAttackGoal.AttackType currentAttack;
   private ConfluctAcidAttackGoal.AttackType nextAttack;
   private ConfluctAcidAttackGoal.AttackType queueCombo;
   private ConfluctAcidAttackGoal.AttackType lastSpecialAttack = null;
   private float comboChance = 0.3F;

   public ConfluctAcidAttackGoal(ConfluctAcidEntity entity, double speedModifier, int minAttackInterval, int maxAttackInterval, float meleeRange) {
      super(entity, speedModifier, minAttackInterval, maxAttackInterval, meleeRange);
      this.confluctAcid = entity;
      this.nextAttack = this.randomizeNextAttack();
      this.wantsToMelee = true;
   }

   private int getAnimationTick() {
      return this.currentAttack != null && this.meleeAnimTimer >= 0 ? this.currentAttack.data.lengthInTicks - this.meleeAnimTimer : -1;
   }

   @Override
   protected void handleAttackLogic(double distanceSquared) {
      this.meleeAnimTimer--;
      float meleeRange = this.meleeRange();
      if (this.meleeAnimTimer >= 0 || this.wantsToMelee && !(distanceSquared > (double)(meleeRange * meleeRange)) && !this.spellCastingMob.isCasting()) {
         if (this.meleeAnimTimer > 0) {
            this.confluctAcid.isMeleeing = true;
            if (this.currentAttack == ConfluctAcidAttackGoal.AttackType.MELEE_ATTACK) {
               this.handleMeleeAttackLogic(this.getAnimationTick());
            }

            if (this.currentAttack == ConfluctAcidAttackGoal.AttackType.LASER_ATTACK) {
               this.handleLaserAttackLogic(this.getAnimationTick());
            }

            if (this.currentAttack == ConfluctAcidAttackGoal.AttackType.SPIN_ATTACK) {
               this.handleSpinAttackLogic(this.getAnimationTick());
            }

            if (this.currentAttack == ConfluctAcidAttackGoal.AttackType.REPOSITION) {
               this.handleRepositionLogic(this.getAnimationTick());
            }

            if (this.currentAttack.data.isHitFrame(this.meleeAnimTimer)) {
               this.performMeleeAttack(distanceSquared);
            }
         } else if (this.queueCombo != null && this.target != null && !this.target.isDeadOrDying()) {
            this.nextAttack = this.queueCombo;
            this.queueCombo = null;
            this.doMeleeAction();
         } else if (this.meleeAnimTimer == 0) {
            this.nextAttack = this.randomizeNextAttack();
            this.resetMeleeAttackInterval(distanceSquared);
            this.meleeAnimTimer = -1;
         } else if (distanceSquared < (double)(meleeRange * meleeRange) * 1.44) {
            if (--this.meleeAttackDelay == 0) {
               this.doMeleeAction();
            } else if (this.meleeAttackDelay < 0) {
               this.resetMeleeAttackInterval(distanceSquared);
            }
         }
      } else {
         super.handleAttackLogic(distanceSquared);
      }
   }

   private void handleMeleeAttackLogic(int animTick) {
      if (animTick >= 12 && animTick <= 16) {
         float progress = (float)(animTick - 12) / 4.0F;
         ConfluctAcidAttackHelper.spawnSwipeTrail(this.confluctAcid, progress, true);
      }

      if (animTick >= 28 && animTick <= 32) {
         float progress = (float)(animTick - 28) / 4.0F;
         ConfluctAcidAttackHelper.spawnSwipeTrail(this.confluctAcid, progress, false);
      }

      if (animTick == 12 || animTick == 26) {
         this.confluctAcid
            .level()
            .playSound(
               null,
               this.confluctAcid.blockPosition(),
               (SoundEvent)ACSoundRegistry.CANIAC_SWING.get(),
               this.confluctAcid.getSoundSource(),
               4.0F,
               1.2F + this.confluctAcid.getRandom().nextFloat() * 1.5F
            );
         this.confluctAcid.playSound((SoundEvent)TravelopticsSounds.CONFLUCT_SWIPE_MECHANICAL.get(), 2.0F, 1.0F);
      }

      if (animTick == 14 || animTick == 28) {
         Vec3 lookDir = this.confluctAcid.getLookAngle();
         Vec3 dashVec = new Vec3(lookDir.x, 0.0, lookDir.z).normalize().scale(0.55);
         this.confluctAcid.setDeltaMovement(dashVec.x, this.confluctAcid.getDeltaMovement().y, dashVec.z);
      }

      if (animTick == 40) {
         this.spawnTeleportParticles();
         this.confluctAcid.playSound((SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_SUCCESS.get(), 2.0F, 1.0F);
         TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 12.0F, 0.012F, 8, 0, 5, false);
         this.teleportToTarget();
      }

      if (animTick >= 40 && animTick <= 58) {
         this.confluctAcid.getNavigation().stop();
         this.confluctAcid.setDeltaMovement(0.0, this.confluctAcid.getDeltaMovement().y, 0.0);
         this.confluctAcid.setXxa(0.0F);
         this.confluctAcid.setZza(0.0F);
      }

      if (animTick == 43) {
         this.confluctAcid
            .level()
            .playSound(
               null,
               BlockPos.containing(this.confluctAcid.position()),
               (SoundEvent)TravelopticsSounds.BOSS_ATTACK_WARNING.get(),
               this.confluctAcid.getSoundSource(),
               2.0F,
               1.0F
            );
         AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity(
            TravelopticsEntities.ATTACK_INDICATOR_RADIUS.get(), this.confluctAcid.level()
         );
         indicator.setPos(this.confluctAcid.getX(), this.confluctAcid.getY(), this.confluctAcid.getZ());
         indicator.setRadius(6.5F);
         indicator.setDuration(15);
         indicator.setColor(this.confluctAcid.getElementColorHex());
         indicator.setReverse(false);
         indicator.setFading(true, true);
         this.confluctAcid.level().addFreshEntity(indicator);
         MagicManager.spawnParticles(
            this.confluctAcid.level(),
            new JumpIndicatorParticleOptions(2.5F, 10, 3, 5.0F),
            this.confluctAcid.getX(),
            this.confluctAcid.getY() + (double)(this.confluctAcid.getBbHeight() / 2.0F),
            this.confluctAcid.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
      }

      if (animTick == 50) {
         this.spawnTeleportParticles();
      }

      if (animTick == 56) {
         double radius = 6.5;
         Vec3 impactPos = this.confluctAcid.position();
         MagicManager.spawnParticles(
            this.confluctAcid.level(),
            new BlastwaveParticleOptions(this.confluctAcid.getElementColorVector3f(), (float)radius),
            impactPos.x,
            impactPos.y + 0.165F,
            impactPos.z,
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
      }

      if (animTick == 58) {
         double radius = 6.5;
         AABB checkBox = new AABB(
            this.confluctAcid.getX() - radius,
            this.confluctAcid.getY() - 1.0,
            this.confluctAcid.getZ() - radius,
            this.confluctAcid.getX() + radius,
            this.confluctAcid.getY() + radius,
            this.confluctAcid.getZ() + radius
         );

         for (LivingEntity entity : this.confluctAcid
            .level()
            .getEntitiesOfClass(LivingEntity.class, checkBox, entityx -> entityx != this.confluctAcid && entityx.isAlive())) {
            double heightDifference = entity.getY() - this.confluctAcid.getY();
            if (heightDifference < 0.45) {
               double baseAttack = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
               float attackDamage = (float)(baseAttack * (double)this.currentAttack.damageMultiplier);
               float hpBasedDamage = entity.getMaxHealth() * this.currentAttack.hpBasedDamage;
               float totalDamage = attackDamage + hpBasedDamage;
               if (!TOGeneralUtils.isPlayerActuallyBlocking(entity, this.mob)) {
                  float lifestealAmount = totalDamage * this.currentAttack.lifesteal;
                  if (lifestealAmount > 0.0F) {
                     this.mob.heal(lifestealAmount);
                  }
               }

               entity.hurt(this.mob.damageSources().mobAttack(this.mob), totalDamage);
               entity.invulnerableTime = 0;
            }
         }

         Vec3 impactPos = this.confluctAcid.position();
         this.confluctAcid
            .level()
            .playSound(
               null,
               BlockPos.containing(impactPos),
               SoundEvents.GENERIC_EXPLODE.value(),
               this.confluctAcid.getSoundSource(),
               2.0F,
               0.8F + this.confluctAcid.getRandom().nextFloat() * 0.3F
            );
         MagicManager.spawnParticles(
            this.confluctAcid.level(),
            new BlastwaveParticleOptions(this.confluctAcid.getElementColorVector3f(), (float)radius),
            impactPos.x,
            impactPos.y + 0.165F,
            impactPos.z,
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         ConfluctAcidAttackHelper.spawnSlamFlyingBlocks(this.confluctAcid, impactPos);
         ConfluctAcidAttackHelper.spawnSlamBlockParticles(this.confluctAcid, impactPos, (float)radius);
         ConfluctAcidAttackHelper.spawnSlamElementBubbles(this.confluctAcid, impactPos, (float)radius);
         ConfluctAcidAttackHelper.spawnSlamDustClouds(this.confluctAcid, impactPos, (float)radius);
         TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), impactPos, (float)(radius * 1.5), 0.025F, 7, 0, 3, false);
      }
   }

   private void handleLaserAttackLogic(int animTick) {
      if (animTick >= 1 && animTick <= 45) {
         ConfluctAcidAttackHelper.spawnLaserChargingParticles(this.confluctAcid);
      }

      if (animTick >= 50 && animTick <= 90) {
         ConfluctAcidAttackHelper.spawnLaserReleaseParticles(this.confluctAcid);
      }

      if (animTick == 1) {
         this.confluctAcid.playSound((SoundEvent)TravelopticsSounds.CONFLUCT_LASER_CHARGE.get(), 3.0F, 1.0F);
         AttackIndicatorLaserEntity laserIndicator = new AttackIndicatorLaserEntity(
            this.confluctAcid.level(),
            this.confluctAcid,
            28.0F,
            0.24F,
            this.confluctAcid.getElementColorHex(),
            0.75F,
            40,
            true,
            true,
            0.0F,
            0.0F,
            0.0F,
            true,
            0.85F
         );
         this.confluctAcid.level().addFreshEntity(laserIndicator);
      }

      if (animTick == 3) {
         TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 28.0F, 0.01F, 5, 0, 5, false);
      }

      if (animTick == 26 || animTick == 40) {
         TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 28.0F, 0.01F, 6, 0, 7, false);
         if (this.confluctAcid.level() instanceof ServerLevel serverLevel) {
            double x = this.confluctAcid.getX();
            double y = this.confluctAcid.getY() + (double)this.confluctAcid.getBbHeight() / 2.0;
            double z = this.confluctAcid.getZ();
            float yaw = (float)Math.toRadians((double)(-this.confluctAcid.yHeadRot));
            float yaw2 = (float)Math.toRadians((double)(-this.confluctAcid.yHeadRot + 180.0F));
            int[] rgb = TOGeneralUtils.hexToRGB255(this.confluctAcid.getElementColorHex());
            serverLevel.sendParticles(new RingParticleOptions(yaw, 0.0F, 13, rgb[0], rgb[1], rgb[2], 1.0F, 60.0F, false, 1), x, y, z, 0, 0.0, 0.0, 0.0, 1.0);
            serverLevel.sendParticles(new RingParticleOptions(yaw2, 0.0F, 13, rgb[0], rgb[1], rgb[2], 1.0F, 60.0F, false, 1), x, y, z, 0, 0.0, 0.0, 0.0, 1.0);
         }
      }

      if (animTick == 30) {
         Vec3 spawnPos = this.confluctAcid.getEyePosition();
         float yaw = (float)((double)(this.confluctAcid.yHeadRot + 90.0F) * Math.PI / 180.0);
         float pitch = (float)((double)(-this.confluctAcid.getXRot()) * Math.PI / 180.0);
         double baseDamage = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
         float damage = (float)(baseDamage * (double)this.currentAttack.damageMultiplier);
         float hpDamage = this.currentAttack.hpBasedDamage * 100.0F;
         AbominationBeamEntity laserBeamEntity = new AbominationBeamEntity(
            TravelopticsEntities.ABOMINATION_BEAM.get(),
            this.confluctAcid.level(),
            this.confluctAcid,
            spawnPos.x,
            spawnPos.y,
            spawnPos.z,
            yaw,
            pitch,
            40,
            90.0F,
            damage,
            hpDamage,
            this.confluctAcid.getElement().ordinal()
         );
         this.confluctAcid.level().addFreshEntity(laserBeamEntity);
      }

      if (animTick == 45) {
         this.confluctAcid.setTimedRotationLock(55);
      }

      if (animTick == 50) {
         this.confluctAcid.playSound((SoundEvent)TravelopticsSounds.CONFLUCT_LASER_SHOOT.get(), 3.0F, 1.0F);
      }
   }

   private void handleSpinAttackLogic(int animTick) {
      if (animTick == 15) {
         Vec3 dashDir = Vec3.directionFromRotation(0.0F, this.confluctAcid.yHeadRot);
         this.confluctAcid.setDeltaMovement(dashDir.scale(0.5));
         this.confluctAcid.hurtMarked = true;
         this.confluctAcid.playSound((SoundEvent)ACSoundRegistry.CANIAC_SWING.get(), 4.0F, 0.8F + this.confluctAcid.getRandom().nextFloat() * 1.2F);
      }

      if (animTick == 28) {
         TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 15.0F, 0.01F, 5, 0, 2, false);
         this.confluctAcid.playSound(SoundEvents.SLIME_SQUISH, 2.0F, 0.8F + this.confluctAcid.getRandom().nextFloat() * 1.2F);
      }

      if (animTick == 45) {
         this.nextFlingTick = 49 + this.confluctAcid.getRandom().nextInt(5);
      }

      if (animTick >= 45 && animTick <= 185 && animTick % 5 == 0) {
         ConfluctAcidAttackHelper.spawnSpinFlingBlocks(this.confluctAcid);
         this.nextFlingTick = animTick + 4 + this.confluctAcid.getRandom().nextInt(5);
         TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 15.0F, 0.008F, 2, 2, 3, true);
         ConfluctAcidAttackHelper.spawnSpinParticles(this.confluctAcid, animTick);
         this.confluctAcid
            .level()
            .playSound(
               null,
               this.confluctAcid.blockPosition(),
               (SoundEvent)SoundRegistry.ICE_SPIDER_SWING.get(),
               this.confluctAcid.getSoundSource(),
               2.0F,
               1.2F + this.confluctAcid.getRandom().nextFloat() * 1.5F
            );
      }

      if (animTick >= 45 && animTick <= 185 && animTick % 40 == 0) {
         this.confluctAcid
            .playSound((SoundEvent)TravelopticsSounds.CONFLUCT_SWIPE_MECHANICAL.get(), 2.0F, 0.8F + this.confluctAcid.getRandom().nextFloat() * 1.2F);
      }

      if (animTick >= 55 && animTick <= 175 && this.target != null && this.target.isAlive()) {
         Vec3 dir = this.target.position().subtract(this.confluctAcid.position()).normalize();
         this.confluctAcid.setDeltaMovement(dir.scale(0.2));
         this.confluctAcid.hurtMarked = true;
      }

      if (animTick == 186) {
         this.confluctAcid.playSound((SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_SUCCESS.get(), 2.0F, 1.0F);
      }
   }

   private void handleRepositionLogic(int animTick) {
      if (animTick == 5) {
         this.confluctAcid.playSound((SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_SUCCESS.get(), 2.0F, 1.0F);
         TOScreenShakeEntity.createScreenShake(this.confluctAcid.level(), this.confluctAcid.position(), 12.0F, 0.012F, 8, 0, 5, false);
         this.spawnTeleportParticles();
      }

      if (animTick >= 5 && animTick <= 16) {
         this.confluctAcid.getNavigation().stop();
         this.confluctAcid.setXxa(0.0F);
         this.confluctAcid.setZza(0.0F);
         Vec3 lookDir = Vec3.directionFromRotation(0.0F, this.confluctAcid.yHeadRot);
         Vec3 backDir = new Vec3(-lookDir.x, 0.0, -lookDir.z).normalize();
         float progress = (float)(animTick - 5) / 11.0F;
         double speed = 0.6 + (double)progress * 0.55;
         this.confluctAcid.setDeltaMovement(backDir.x * speed, this.confluctAcid.getDeltaMovement().y, backDir.z * speed);
         this.confluctAcid.hurtMarked = true;
      }

      if (animTick == 21) {
         this.confluctAcid.setDeltaMovement(0.0, this.confluctAcid.getDeltaMovement().y, 0.0);
         this.queueCombo = ConfluctAcidAttackGoal.AttackType.LASER_ATTACK;
         this.lastSpecialAttack = ConfluctAcidAttackGoal.AttackType.LASER_ATTACK;
         this.meleeAttackDelay = 0;
      }
   }

   private void teleportToTarget() {
      if (this.target != null) {
         Vec3 targetPos = this.target.position();
         Vec3 lookDir = this.confluctAcid.getLookAngle();
         Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
         Vec3 spawnPos = targetPos.subtract(forward.scale(2.0));
         this.confluctAcid.teleportTo(spawnPos.x, spawnPos.y, spawnPos.z);
      }
   }

   private void spawnTeleportParticles() {
      if (!this.confluctAcid.level().isClientSide) {
         Vec3 pos = this.confluctAcid.position();
         double width = (double)this.confluctAcid.getBbWidth();
         double height = (double)this.confluctAcid.getBbHeight();
         RandomSource rand = this.confluctAcid.getRandom();
         Vector3f elementColor = this.confluctAcid.getElementColorVector3f();

         SimpleParticleType bubbleParticle = switch (this.confluctAcid.getElement()) {
            case FIRE -> ParticleTypes.LAVA;
            case AQUA -> (SimpleParticleType)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get();
            case NATURE -> (SimpleParticleType)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get();
         };

         for (int i = 0; i < 40; i++) {
            int lifetime = 10 + rand.nextInt(10);
            double xOffset = (rand.nextDouble() - 0.5) * width * 2.5;
            double yOffset = rand.nextDouble() * height * 1.3;
            double zOffset = (rand.nextDouble() - 0.5) * width * 2.5;
            double dx = (rand.nextDouble() - 0.5) * 0.15;
            double dy = (rand.nextDouble() - 0.5) * 0.15;
            double dz = (rand.nextDouble() - 0.5) * 0.15;
            MagicManager.spawnParticles(
               this.confluctAcid.level(),
               new GlowingEnchantmentParticleOptions(elementColor, 0.08F, false, lifetime),
               pos.x + xOffset,
               pos.y + yOffset,
               pos.z + zOffset,
               1,
               dx,
               dy,
               dz,
               0.4,
               true
            );
         }

         for (int i = 0; i < 15; i++) {
            double xOffset = (rand.nextDouble() - 0.5) * width * 2.5;
            double yOffset = rand.nextDouble() * height * 1.3;
            double zOffset = (rand.nextDouble() - 0.5) * width * 2.5;
            double dx = (rand.nextDouble() - 0.5) * 0.2;
            double dy = rand.nextDouble() * 0.15;
            double dz = (rand.nextDouble() - 0.5) * 0.2;
            MagicManager.spawnParticles(
               this.confluctAcid.level(), bubbleParticle, pos.x + xOffset, pos.y + yOffset, pos.z + zOffset, 1, dx, dy, dz, 0.2, false
            );
         }
      }
   }

   private boolean isPointInOrientedBox(Vec3 point, ConfluctAcidAttackGoal.HitBoxConfig config) {
      Vec3 entityPos = this.confluctAcid.position();
      Vec3 lookDir = this.confluctAcid.getLookAngle();
      Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
      Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      Vec3 up = new Vec3(0.0, 1.0, 0.0);
      Vec3 boxCenter = entityPos.add(forward.scale(config.forwardOffset))
         .add(right.scale(config.sideOffset))
         .add(0.0, config.upOffset, 0.0);
      Vec3 localPoint = point.subtract(boxCenter);
      double distForward = localPoint.dot(forward);
      double distRight = localPoint.dot(right);
      double distUp = localPoint.dot(up);
      boolean inForward = Math.abs(distForward) <= config.forward / 2.0;
      boolean inRight = Math.abs(distRight) <= config.width / 2.0;
      boolean inUp = Math.abs(distUp) <= config.height / 2.0;
      return inForward && inRight && inUp;
   }

   private AABB calculateBroadPhaseAABB(ConfluctAcidAttackGoal.HitBoxConfig config) {
      if (config == null) {
         return null;
      } else {
         Vec3 entityPos = this.confluctAcid.position();
         Vec3 lookDir = this.confluctAcid.getLookAngle();
         Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
         Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
         Vec3 boxCenter = entityPos.add(forward.scale(config.forwardOffset))
            .add(right.scale(config.sideOffset))
            .add(0.0, config.upOffset, 0.0);
         double maxHorizontalExtent = Math.sqrt(config.forward * config.forward + config.width * config.width) / 2.0;
         return new AABB(
            boxCenter.x - maxHorizontalExtent,
            boxCenter.y - config.height / 2.0,
            boxCenter.z - maxHorizontalExtent,
            boxCenter.x + maxHorizontalExtent,
            boxCenter.y + config.height / 2.0,
            boxCenter.z + maxHorizontalExtent
         );
      }
   }

   private void visualizeOrientedHitBox(ConfluctAcidAttackGoal.HitBoxConfig config) {
      if (config != null && !this.confluctAcid.level().isClientSide) {
         Vec3 entityPos = this.confluctAcid.position();
         Vec3 lookDir = this.confluctAcid.getLookAngle();
         Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
         Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
         Vec3 up = new Vec3(0.0, 1.0, 0.0);
         Vec3 boxCenter = entityPos.add(forward.scale(config.forwardOffset))
            .add(right.scale(config.sideOffset))
            .add(0.0, config.upOffset, 0.0);
         double halfForward = config.forward / 2.0;
         double halfWidth = config.width / 2.0;
         double halfHeight = config.height / 2.0;
         Vec3[] corners = new Vec3[8];

         for (int i = 0; i < 8; i++) {
            double fSign = (i & 1) == 0 ? -1.0 : 1.0;
            double rSign = (i & 2) == 0 ? -1.0 : 1.0;
            double uSign = (i & 4) == 0 ? -1.0 : 1.0;
            corners[i] = boxCenter.add(forward.scale(fSign * halfForward))
               .add(right.scale(rSign * halfWidth))
               .add(up.scale(uSign * halfHeight));
         }

         int particlesPerEdge = 10;
         this.spawnBoxEdge(corners[0], corners[1], particlesPerEdge);
         this.spawnBoxEdge(corners[1], corners[3], particlesPerEdge);
         this.spawnBoxEdge(corners[3], corners[2], particlesPerEdge);
         this.spawnBoxEdge(corners[2], corners[0], particlesPerEdge);
         this.spawnBoxEdge(corners[4], corners[5], particlesPerEdge);
         this.spawnBoxEdge(corners[5], corners[7], particlesPerEdge);
         this.spawnBoxEdge(corners[7], corners[6], particlesPerEdge);
         this.spawnBoxEdge(corners[6], corners[4], particlesPerEdge);
         this.spawnBoxEdge(corners[0], corners[4], particlesPerEdge);
         this.spawnBoxEdge(corners[1], corners[5], particlesPerEdge);
         this.spawnBoxEdge(corners[2], corners[6], particlesPerEdge);
         this.spawnBoxEdge(corners[3], corners[7], particlesPerEdge);
      }
   }

   private void spawnBoxEdge(Vec3 start, Vec3 end, int count) {
      for (int i = 0; i <= count; i++) {
         double t = (double)i / (double)count;
         Vec3 point = start.add(end.subtract(start).scale(t));
         MagicManager.spawnParticles(
            this.confluctAcid.level(), ParticleTypes.FLAME, point.x, point.y, point.z, 1, 0.0, 0.0, 0.0, 0.0, true
         );
      }
   }

   private void performMeleeAttack(double distanceSquared) {
      if (this.target != null && !this.target.isDeadOrDying()) {
         ConfluctAcidAttackGoal.MultiHitBoxConfig multiConfig = this.currentAttack.hitBoxes;
         if (multiConfig != null && multiConfig.hasHitBoxes()) {
            int currentTimestamp = this.currentAttack.data.lengthInTicks - this.meleeAnimTimer;
            ConfluctAcidAttackGoal.HitBoxConfig hitBoxConfig = multiConfig.getHitBoxForTimestamp(currentTimestamp);
            if (hitBoxConfig == null) {
               this.performLegacyMeleeAttack(distanceSquared);
            } else {
               AABB broadPhaseAABB = this.calculateBroadPhaseAABB(hitBoxConfig);
               if (broadPhaseAABB != null) {
                  List<LivingEntity> potentialEntities = this.confluctAcid
                     .level()
                     .getEntitiesOfClass(LivingEntity.class, broadPhaseAABB, entityx -> entityx != this.confluctAcid && entityx.isAlive());
                  List<LivingEntity> entitiesInBox = new ArrayList<>();

                  for (LivingEntity entity : potentialEntities) {
                     Vec3 entityCenter = entity.position().add(0.0, (double)entity.getBbHeight() / 2.0, 0.0);
                     Vec3 entityFeet = entity.position();
                     Vec3 entityHead = entity.position().add(0.0, (double)entity.getBbHeight(), 0.0);
                     if (this.isPointInOrientedBox(entityCenter, hitBoxConfig)
                        || this.isPointInOrientedBox(entityFeet, hitBoxConfig)
                        || this.isPointInOrientedBox(entityHead, hitBoxConfig)) {
                        entitiesInBox.add(entity);
                     }
                  }

                  for (LivingEntity entityx : entitiesInBox) {
                     double baseAttack = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
                     float attackDamage = (float)(baseAttack * (double)this.currentAttack.damageMultiplier);
                     float hpBasedDamage = entityx.getMaxHealth() * this.currentAttack.hpBasedDamage;
                     float totalDamage = attackDamage + hpBasedDamage;
                     if (!TOGeneralUtils.isPlayerActuallyBlocking(entityx, this.mob)) {
                        float lifestealAmount = totalDamage * this.currentAttack.lifesteal;
                        if (lifestealAmount > 0.0F) {
                           this.mob.heal(lifestealAmount);
                        }
                     }

                     boolean hit = entityx.hurt(this.mob.damageSources().mobAttack(this.mob), totalDamage);
                     entityx.invulnerableTime = 0;
                     if (hit && entityx == this.target && this.currentAttack.data.isSingleHit()) {
                        float comboRoll = this.mob.getRandom().nextFloat();
                        float effectiveChance = this.comboChance * (entityx.isBlocking() ? 2.0F : 1.0F);
                        if (comboRoll < effectiveChance) {
                           this.queueCombo = this.randomizeNextAttack();
                        }
                     }
                  }
               }
            }
         } else {
            this.performLegacyMeleeAttack(distanceSquared);
         }
      }
   }

   private void performLegacyMeleeAttack(double distanceSquared) {
      float range = this.currentAttack.attackRange;
      double maxAttackRange = (double)(range * range);
      if (distanceSquared <= maxAttackRange) {
         double baseAttack = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
         float attackDamage = (float)(baseAttack * (double)this.currentAttack.damageMultiplier);
         float hpBasedDamage = this.target.getMaxHealth() * this.currentAttack.hpBasedDamage;
         float totalDamage = attackDamage + hpBasedDamage;
         if (!TOGeneralUtils.isPlayerActuallyBlocking(this.target, this.mob)) {
            float lifestealAmount = totalDamage * this.currentAttack.lifesteal;
            if (lifestealAmount > 0.0F) {
               this.mob.heal(lifestealAmount);
            }
         }

         boolean hit = this.target.hurt(this.mob.damageSources().mobAttack(this.mob), totalDamage);
         this.target.invulnerableTime = 0;
         if (hit && this.currentAttack.data.isSingleHit()) {
            float comboRoll = this.mob.getRandom().nextFloat();
            float effectiveChance = this.comboChance * (this.target.isBlocking() ? 2.0F : 1.0F);
            if (comboRoll < effectiveChance) {
               this.queueCombo = this.randomizeNextAttack();
            }
         }
      }
   }

   private ConfluctAcidAttackGoal.AttackType randomizeNextAttack() {
      List<int[]> pool = new ArrayList<>();
      double dist = this.target != null ? (double)this.confluctAcid.distanceTo(this.target) : 0.0;
      if (dist > 6.0) {
         this.add(pool, ConfluctAcidAttackGoal.AttackType.MELEE_ATTACK, 20);
         if (this.lastSpecialAttack != ConfluctAcidAttackGoal.AttackType.SPIN_ATTACK) {
            this.add(pool, ConfluctAcidAttackGoal.AttackType.SPIN_ATTACK, 30);
         }

         if (this.lastSpecialAttack != ConfluctAcidAttackGoal.AttackType.LASER_ATTACK) {
            this.add(pool, ConfluctAcidAttackGoal.AttackType.LASER_ATTACK, 50);
         }
      } else {
         this.add(pool, ConfluctAcidAttackGoal.AttackType.MELEE_ATTACK, 50);
         this.add(pool, ConfluctAcidAttackGoal.AttackType.REPOSITION, 30);
         if (this.lastSpecialAttack != ConfluctAcidAttackGoal.AttackType.SPIN_ATTACK) {
            this.add(pool, ConfluctAcidAttackGoal.AttackType.SPIN_ATTACK, 20);
         }

         if (this.lastSpecialAttack != ConfluctAcidAttackGoal.AttackType.LASER_ATTACK) {
            this.add(pool, ConfluctAcidAttackGoal.AttackType.LASER_ATTACK, 15);
         }
      }

      ConfluctAcidAttackGoal.AttackType result = this.rollWeighted(this.confluctAcid.getRandom(), pool);
      if (result != ConfluctAcidAttackGoal.AttackType.MELEE_ATTACK && result != ConfluctAcidAttackGoal.AttackType.REPOSITION) {
         this.lastSpecialAttack = result;
      }

      return result;
   }

   private void add(List<int[]> pool, ConfluctAcidAttackGoal.AttackType attack, int weight) {
      pool.add(new int[]{attack.ordinal(), weight});
   }

   private ConfluctAcidAttackGoal.AttackType rollWeighted(RandomSource rand, List<int[]> pool) {
      int total = 0;

      for (int[] entry : pool) {
         total += entry[1];
      }

      int roll = rand.nextInt(total);
      int cursor = 0;

      for (int[] entry : pool) {
         cursor += entry[1];
         if (roll < cursor) {
            return ConfluctAcidAttackGoal.AttackType.values()[entry[0]];
         }
      }

      return ConfluctAcidAttackGoal.AttackType.MELEE_ATTACK;
   }

   @Override
   protected void doMeleeAction() {
      this.currentAttack = this.nextAttack;
      if (this.currentAttack != null) {
         this.mob.swing(InteractionHand.MAIN_HAND);
         this.meleeAnimTimer = this.currentAttack.data.lengthInTicks;
         PacketDistributor.sendToPlayersTrackingEntity(this.confluctAcid, new SyncAnimationPacket(this.currentAttack.toString(), this.confluctAcid));
      }
   }

   public void stopMeleeAction() {
      if (this.currentAttack != null) {
         this.meleeAnimTimer = 0;
         PacketDistributor.sendToPlayersTrackingEntity(this.confluctAcid, new SyncAnimationPacket("", this.confluctAcid));
      }
   }

   @Override
   protected void doMovement(double distanceSquared) {
      if (this.target != null && !this.target.isDeadOrDying()) {
         double baseSpeed = (this.spellCastingMob.isCasting() ? 0.75 : 1.0) * this.speedModifier;
         if (this.meleeAnimTimer > 0 && this.currentAttack != null) {
            baseSpeed *= (double)this.currentAttack.movementMultiplier;
         }

         float meleeRange = this.meleeRange();
         float meleeRangeSqr = meleeRange * meleeRange;
         if (this.seeTime >= 5) {
            this.mob.getNavigation().stop();
            this.mob.setXxa(0.0F);
            if (distanceSquared <= 2.25) {
               return;
            }

            float forward;
            if (distanceSquared > (double)(meleeRangeSqr * 9.0F)) {
               forward = (float)baseSpeed * 2.0F;
            } else if (distanceSquared > (double)meleeRangeSqr) {
               forward = (float)baseSpeed * 1.3F;
            } else {
               forward = (float)baseSpeed * 0.4F;
            }

            this.mob.getMoveControl().strafe(forward, 0.0F);
         } else {
            if (this.mob.tickCount % 5 == 0) {
               this.mob.setXxa(0.0F);
               this.mob.getNavigation().moveTo(this.target, baseSpeed);
            }

            if (this.mob.onGround() && this.mob.horizontalCollision && this.mob.getNavigation().isDone()) {
               this.mob.getJumpControl().jump();
            }
         }
      } else {
         this.mob.getNavigation().stop();
      }
   }

   public ConfluctAcidAttackGoal setComboChance(float chance) {
      this.comboChance = chance;
      return this;
   }

   public boolean canContinueToUse() {
      return super.canContinueToUse() || this.meleeAnimTimer > 0;
   }

   @Override
   public void tick() {
      super.tick();
      this.forceFaceTarget();
   }

   @Override
   public void stop() {
      super.stop();
      this.meleeAnimTimer = -1;
      this.queueCombo = null;
   }

   private void forceFaceTarget() {
      if (this.target != null) {
         if (!this.confluctAcid.isRotationLocked()) {
            double dx = this.target.getX() - this.mob.getX();
            double dz = this.target.getZ() - this.mob.getZ();
            float targetAngle = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
            targetAngle = Mth.wrapDegrees(targetAngle);
            float currentBodyRot = Mth.wrapDegrees(this.mob.yBodyRot);
            float currentHeadRot = Mth.wrapDegrees(this.mob.yHeadRot);
            float headDelta = Mth.wrapDegrees(targetAngle - currentHeadRot);
            float headRotationStep = Mth.clamp(headDelta, -12.0F, 12.0F);
            float newHeadRot = currentHeadRot + headRotationStep;
            float newBodyRot = getNewBodyRot(newHeadRot, currentBodyRot, targetAngle);
            this.mob.setYBodyRot(newBodyRot);
            this.mob.setYHeadRot(newHeadRot);
            this.mob.setYRot(newBodyRot);
         }
      }
   }

   private static float getNewBodyRot(float newHeadRot, float currentBodyRot, float targetAngle) {
      float headBodyDifference = Mth.wrapDegrees(newHeadRot - currentBodyRot);
      float bodyDelta = Mth.wrapDegrees(targetAngle - currentBodyRot);
      float bodyRotationStep;
      if (Math.abs(headBodyDifference) > 45.0F) {
         bodyRotationStep = Mth.clamp(bodyDelta, -8.0F, 8.0F);
      } else {
         bodyRotationStep = Mth.clamp(bodyDelta, -2.4F, 2.4F);
      }

      return currentBodyRot + bodyRotationStep;
   }

   public static enum AttackType {
      MELEE_ATTACK(
         65,
         "melee_attack",
         1.0F,
         0.25F,
         0.1F,
         4.0F,
         0.15F,
         new ConfluctAcidAttackGoal.MultiHitBoxConfig(null)
            .addHitBox(16, new ConfluctAcidAttackGoal.HitBoxConfig(2.75, 3.0, 5.5, 1.5, 0.0, 1.5))
            .addHitBox(30, new ConfluctAcidAttackGoal.HitBoxConfig(2.75, 3.0, 5.5, 1.5, 0.0, 1.5)),
         16,
         30
      ),
      LASER_ATTACK(115, "laser_thingy", 0.0F, 0.25F, 0.05F, 2.0F, 0.15F, null, 50, 90),
      SPIN_ATTACK(
         215,
         "bayblade",
         1.0F,
         0.2F,
         0.15F,
         5.0F,
         0.25F,
         new ConfluctAcidAttackGoal.MultiHitBoxConfig(null)
            .addHitBox(45, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(50, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(55, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(60, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(65, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(70, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(75, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(80, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(85, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(90, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(95, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(100, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(105, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(110, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(115, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(120, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(125, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(130, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(135, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(140, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(145, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(150, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(155, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(160, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(165, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(170, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(175, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(180, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0))
            .addHitBox(185, new ConfluctAcidAttackGoal.HitBoxConfig(5.0, 4.0, 5.0, 0.0, 0.0, 2.0)),
         45,
         50,
         55,
         60,
         65,
         70,
         75,
         80,
         85,
         90,
         95,
         100,
         105,
         110,
         115,
         120,
         125,
         130,
         135,
         140,
         145,
         150,
         155,
         160,
         165,
         170,
         175,
         180,
         185
      ),
      REPOSITION(25, "basic_reposition", 0.0F, 0.0F, 0.0F, 4.0F, 0.0F, null);

      public final AttackAnimationData data;
      public final float movementMultiplier;
      public final float damageMultiplier;
      public final float hpBasedDamage;
      public final float attackRange;
      public final float lifesteal;
      public final ConfluctAcidAttackGoal.MultiHitBoxConfig hitBoxes;

      private AttackType(
         int lengthInTicks,
         String animationId,
         float movementMultiplier,
         float damageMultiplier,
         float hpBasedDamage,
         float attackRange,
         float lifesteal,
         ConfluctAcidAttackGoal.MultiHitBoxConfig hitBoxes,
         int... attackTimestamps
      ) {
         this.data = new AttackAnimationData(lengthInTicks, animationId, attackTimestamps);
         this.movementMultiplier = movementMultiplier;
         this.damageMultiplier = damageMultiplier;
         this.hpBasedDamage = hpBasedDamage;
         this.attackRange = attackRange;
         this.lifesteal = lifesteal;
         this.hitBoxes = hitBoxes;
      }
   }

   public static class HitBoxConfig {
      public final double width;
      public final double height;
      public final double forward;
      public final double forwardOffset;
      public final double sideOffset;
      public final double upOffset;

      public HitBoxConfig(double width, double height, double forward, double forwardOffset, double sideOffset, double upOffset) {
         this.width = width;
         this.height = height;
         this.forward = forward;
         this.forwardOffset = forwardOffset;
         this.sideOffset = sideOffset;
         this.upOffset = upOffset;
      }
   }

   public static class MultiHitBoxConfig {
      private final Map<Integer, ConfluctAcidAttackGoal.HitBoxConfig> hitBoxMap = new HashMap<>();
      private final ConfluctAcidAttackGoal.HitBoxConfig defaultBox;

      public MultiHitBoxConfig(ConfluctAcidAttackGoal.HitBoxConfig defaultBox) {
         this.defaultBox = defaultBox;
      }

      public ConfluctAcidAttackGoal.MultiHitBoxConfig addHitBox(int timestamp, ConfluctAcidAttackGoal.HitBoxConfig box) {
         this.hitBoxMap.put(timestamp, box);
         return this;
      }

      public ConfluctAcidAttackGoal.HitBoxConfig getHitBoxForTimestamp(int timestamp) {
         return this.hitBoxMap.getOrDefault(timestamp, this.defaultBox);
      }

      public boolean hasHitBoxes() {
         return this.defaultBox != null || !this.hitBoxMap.isEmpty();
      }
   }
}
