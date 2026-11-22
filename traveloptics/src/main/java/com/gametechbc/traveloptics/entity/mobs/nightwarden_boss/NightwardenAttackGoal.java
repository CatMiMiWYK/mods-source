package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss;

import com.gametechbc.traveloptics.api.entity.ai.WarlockAttackGoal;
import com.gametechbc.traveloptics.api.particle.AdvancedSphereParticleManager;
import com.gametechbc.traveloptics.api.particle.CircleParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.animated_particle.NightwardenCloneGroundSlam;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.animated_particle.NightwardenDragonSurgeAnimatedParticle;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc.NightwardenScytheSlamAnimatedParticle;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.misc.NightwardenTargetVelocityTracker;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_explode_clone.NightwardenExplodeCloneEntity;
import com.gametechbc.traveloptics.entity.projectiles.void_slash.VoidSlashProjectile;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarLunaParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsColors;
import com.gametechbc.traveloptics.util.TravelopticsImpactFramePresets;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.init.ModEffect;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.mobs.goals.melee.AttackAnimationData;
import io.redspace.ironsspellbooks.network.SyncAnimationPacket;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import com.gametechbc.traveloptics.network.compat.PacketDistributor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class NightwardenAttackGoal extends WarlockAttackGoal {
   final NightwardenBossEntity nightwarden;
   private int scytheUltimateCooldown = 0;
   private static final int ultimateDragonCooldownDuration = 2400;
   private int bigSlamCooldown = 0;
   private int bigSlamClonesCooldown = 0;
   private static final int bigSlamCooldownDuration = 500;
   private int scytheGroundSlamCloneCooldown = 0;
   private static final int scytheGroundSlamCloneCooldownDuration = 400;
   private int meleeAnimTimer = -1;
   private NightwardenAttackGoal.AttackType currentAttack;
   private NightwardenAttackGoal.AttackType nextAttack;
   private NightwardenAttackGoal.AttackType queueCombo;
   private float comboChance = 0.3F;

   public NightwardenAttackGoal(NightwardenBossEntity boss, double speedModifier, int minAttackInterval, int maxAttackInterval, float meleeRange) {
      super(boss, speedModifier, minAttackInterval, maxAttackInterval, meleeRange);
      this.nightwarden = boss;
      this.nextAttack = this.randomizeNextAttack();
      this.wantsToMelee = true;
   }

   private void tickAttackCooldowns() {
      if (this.bigSlamCooldown > 0) {
         this.bigSlamCooldown--;
      }

      if (this.bigSlamClonesCooldown > 0) {
         this.bigSlamClonesCooldown--;
      }

      if (this.scytheUltimateCooldown > 0) {
         this.scytheUltimateCooldown--;
      }

      if (this.scytheGroundSlamCloneCooldown > 0) {
         this.scytheGroundSlamCloneCooldown--;
      }
   }

   @Override
   protected void handleAttackLogic(double distanceSquared) {
      float meleeRange = this.meleeRange();
      this.tickAttackCooldowns();
      if (this.meleeAnimTimer >= 0 || this.wantsToMelee && !(distanceSquared > (double)(meleeRange * meleeRange)) && !this.spellCastingMob.isCasting()) {
         if (this.meleeAnimTimer > 0) {
            this.nightwarden.isMeleeing = true;
            if (this.currentAttack != NightwardenAttackGoal.AttackType.SCYTHE_THROW) {
               this.mob.getLookControl().setLookAt(this.target);
               this.forceFaceTarget();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.RIGHT_SWING || this.currentAttack == NightwardenAttackGoal.AttackType.LEFT_SWING) {
               this.handleBasicSwingProjectiles();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.TELEPORT_COMBO) {
               this.handleTeleportCombo();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.TEN_COMBO) {
               this.handleTenComboExtras();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.JUMP_COMBO) {
               this.handleJumpComboExtras();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.BIG_SLAM) {
               this.handleBigSlamExtras();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES) {
               this.handleBigSlamCloneExtras();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.SCYTHE_SPIN_FORWARD
               || this.currentAttack == NightwardenAttackGoal.AttackType.SCYTHE_SPIN_FORWARD_PHASE_THREE) {
               this.handleScytheSpinForward();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.SHEAR_OF_THE_STARS) {
               this.handleScytheUltimate();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.SCYTHE_CLONE_SLASHES) {
               this.handleCloneSlashes();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.SCYTHE_GROUND_SLAM_CLONE) {
               this.handleScytheGroundSlamClone();
            }

            if (this.currentAttack == NightwardenAttackGoal.AttackType.SCYTHE_SPINNING_CLONE) {
               this.handleSpinningClone();
            }

            this.meleeAnimTimer--;
            this.handleHitFrameSounds();
            this.handleSlashVisuals();
            if (this.currentAttack.data.isHitFrame(this.meleeAnimTimer)) {
               this.performMeleeAttack(distanceSquared);
               this.applyDashImpulse();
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

   private void handleBasicSwingProjectiles() {
      if (this.nightwarden.isPhase(NightwardenBossEntity.Phase.THIRD) && this.meleeAnimTimer == 17) {
         VoidSlashProjectile slash = new VoidSlashProjectile(this.nightwarden.level(), this.nightwarden);
         Vec3 origin = this.nightwarden.getEyePosition();
         slash.setPos(origin);
         slash.shoot(this.nightwarden.getLookAngle());
         slash.setDamage((float)this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE));
         this.nightwarden.level().addFreshEntity(slash);
      }
   }

   private void handleCloneSlashes() {
      if (this.meleeAnimTimer <= 55 && this.meleeAnimTimer >= 5) {
         this.mob.getNavigation().stop();
         this.mob.setDeltaMovement(Vec3.ZERO);
      }

      if (this.meleeAnimTimer == 18) {
         ScreenShake_Entity.ScreenShake(this.mob.level(), this.mob.position(), 15.0F, 0.06F, 8, 10);
         VoidSlashProjectile slash = new VoidSlashProjectile(this.nightwarden.level(), this.nightwarden);
         Vec3 origin = this.nightwarden.getEyePosition();
         slash.setPos(origin);
         slash.setCross(true);
         slash.shoot(this.nightwarden.getLookAngle());
         slash.setDamage((float)this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE));
         slash.setLifestealPercent(0.75F);
         this.nightwarden.level().addFreshEntity(slash);
      }

      if (this.meleeAnimTimer == 128) {
         NightwardenAttackHelper.spawnAdaptiveCloneSlash(this.nightwarden, false);
      }

      if (this.meleeAnimTimer == 112) {
         NightwardenAttackHelper.spawnAdaptiveCloneSlash(this.nightwarden, true);
      }

      if (this.meleeAnimTimer == 95) {
         NightwardenAttackHelper.spawnAdaptiveCloneSlash(this.nightwarden, false);
      }

      if (this.meleeAnimTimer == 79) {
         NightwardenAttackHelper.spawnAdaptiveCloneSlash(this.nightwarden, true);
      }

      if (this.meleeAnimTimer == 162 || this.meleeAnimTimer == 137 || this.meleeAnimTimer == 112 || this.meleeAnimTimer == 86 || this.meleeAnimTimer == 59) {
         NightwardenAttackHelper.playSound(this.nightwarden, 6, 1.5F);
      }
   }

   private void handleTeleportCombo() {
      if (this.meleeAnimTimer > 108) {
         this.mob.getNavigation().stop();
         this.mob.setDeltaMovement(Vec3.ZERO);
      }

      if (this.meleeAnimTimer == 112) {
         Vec3 behind = this.target.getLookAngle().normalize().scale(-1.2);
         Vec3 from = this.nightwarden.position();
         Vec3 to = this.target.position().add(behind).add(0.0, 0.5, 0.0);
         NightwardenExplodeCloneEntity clone = new NightwardenExplodeCloneEntity(this.nightwarden.level(), this.nightwarden, 0.0F);
         clone.setRadius(8.0F);
         clone.setDamage((float)this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE));
         clone.setHpBasedDamagePercent(0.1F);
         this.nightwarden.level().addFreshEntity(clone);
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), from);
         this.nightwarden.teleportTo(to.x, to.y, to.z);
         this.target.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false, true));
         if (this.target instanceof Player player && player.isBlocking()) {
            player.disableShield();
         }

         ScreenShake_Entity.ScreenShake(this.mob.level(), this.mob.position(), 15.0F, 0.04F, 6, 8);
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), to);
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
      } else if (this.meleeAnimTimer == 45) {
         Vec3 from = this.nightwarden.position();
         Vec3 toNightwarden = this.nightwarden.position().subtract(this.target.position()).normalize();
         Vec3 targetLook = this.target.getLookAngle().normalize();
         boolean isLookingAtBoss = targetLook.dot(toNightwarden) > 0.25;
         Vec3 teleportOffset = isLookingAtBoss ? targetLook.scale(-1.3) : targetLook.scale(3.0);
         Vec3 to = this.target.position().add(teleportOffset).add(0.0, 0.5, 0.0);
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), from);
         this.nightwarden.moveTo(to.x, to.y, to.z, this.nightwarden.getYRot(), this.nightwarden.getXRot());
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), to);
         ScreenShake_Entity.ScreenShake(this.mob.level(), this.mob.position(), 15.0F, 0.04F, 6, 8);
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
      }

      if (this.meleeAnimTimer <= 71 && this.meleeAnimTimer >= 51 || this.meleeAnimTimer <= 38 && this.meleeAnimTimer >= 16) {
         float HAND_HEIGHT = 2.0F;
         float SPIN_RADIUS = 2.5F;
         boolean isFirstSpin = this.meleeAnimTimer >= 51;
         float spinProgress = isFirstSpin ? (float)(71 - this.meleeAnimTimer) / 20.0F : (float)(38 - this.meleeAnimTimer) / 22.0F;
         float spinAngle = spinProgress * 2.0F * (float) Math.PI;
         int numParticles = 3;

         for (int i = 0; i < numParticles; i++) {
            float angle = spinAngle + (float)i / (float)numParticles * 2.0F * (float) Math.PI;
            float offsetX = SPIN_RADIUS * (float)Math.cos((double)angle);
            float offsetZ = SPIN_RADIUS * (float)Math.sin((double)angle);
            MagicManager.spawnParticles(
               this.nightwarden.level(),
               (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(),
               this.nightwarden.getX() + (double)offsetX,
               this.nightwarden.getY() + (double)HAND_HEIGHT,
               this.nightwarden.getZ() + (double)offsetZ,
               1,
               0.02,
               0.02,
               0.02,
               0.1,
               false
            );
         }
      }
   }

   private void handleScytheUltimate() {
      this.mob.getNavigation().stop();
      this.mob.setDeltaMovement(Vec3.ZERO);
      if (this.meleeAnimTimer == 180) {
         BlockPos home = this.nightwarden.getHomePos();
         Vec3 to = new Vec3((double)home.getX() + 0.5, (double)home.getY(), (double)home.getZ() + 0.5);
         NightwardenExplodeCloneEntity clone = new NightwardenExplodeCloneEntity(this.nightwarden.level(), this.nightwarden, 0.0F);
         clone.setRadius(6.0F);
         clone.setDamage((float)this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE));
         clone.setHpBasedDamagePercent(0.1F);
         this.nightwarden.level().addFreshEntity(clone);
         TravelopticsMessages.sendBossMessageToRange(
            this.nightwarden,
            Component.translatable("entity.traveloptics.message.nightwarden.ultimate_hint"),
            TravelopticsColors.rgbToARGB(6619356, 0.5F),
            100,
            32.0,
            false
         );
         ScreenShake_Entity.ScreenShake(this.mob.level(), this.mob.position(), 15.0F, 0.06F, 6, 8);
         NightwardenAttackHelper.playSound(this.nightwarden, 3, 2.5F);
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), this.nightwarden.position());
         this.nightwarden.teleportTo(to.x, to.y, to.z);
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), to);
      }

      if (this.meleeAnimTimer <= 143 && this.meleeAnimTimer > 66 && this.meleeAnimTimer % 2 == 0) {
         double progress = (double)(143 - this.meleeAnimTimer) / 77.0;
         NightwardenDragonSurgeAnimatedParticle.dragonSurgeChargingAnimation(this.nightwarden, progress, this.meleeAnimTimer);
      }

      if (this.meleeAnimTimer == 66) {
         TravelopticsMessages.sendImpactFrameToRange(
            this.nightwarden,
            64.0F,
            TravelopticsImpactFramePresets.sequenceShorter(TravelopticsImpactFramePresets.ENDER_SHADOWS, TravelopticsImpactFramePresets.ENDER_TONES)
         );
         MagicManager.spawnParticles(
            this.nightwarden.level(),
            new AnimatedStarLunaParticleOptions(12.5F, 7),
            this.nightwarden.getX(),
            this.nightwarden.getY() + 5.0,
            this.nightwarden.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
      }

      if (this.meleeAnimTimer == 63) {
         NightwardenAttackHelper.spawnDragonSpiritProjectile(this.nightwarden, 1.0);
         NightwardenAttackHelper.playSound(this.nightwarden, 8, 5.0F);
         TOScreenShakeEntity.createScreenShake(this.mob.level(), this.mob.position(), 64.0F, 0.15F, 10, 0, 5, false);
      }
   }

   private void handleTenComboExtras() {
      if (this.meleeAnimTimer == 35 || this.meleeAnimTimer == 17) {
         float radius = 2.0F;
         List<LivingEntity> nearby = this.mob
            .level()
            .getEntitiesOfClass(LivingEntity.class, this.mob.getBoundingBox().inflate((double)radius), e -> e != this.mob && e.isAlive() && this.mob.hasLineOfSight(e));

         for (LivingEntity entity : nearby) {
            if (entity instanceof Player) {
               Player player = (Player)entity;
               if (player.isBlocking()) {
                  player.disableShield();
               }
            }
         }

         for (LivingEntity entityx : nearby) {
            if (entityx != this.target) {
               double aoeBase = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
               float aoeDamage = (float)(aoeBase * (double)this.currentAttack.damageMultiplier) + entityx.getMaxHealth() * this.currentAttack.hpBasedDamage;
               entityx.hurt(this.mob.damageSources().mobAttack(this.mob), aoeDamage);
            }
         }

         Vec3 forward = this.nightwarden.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
         Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
         Vec3 left = right.scale(-1.0);
         Vec3 back = forward.scale(-1.0);

         for (Vec3 dir : List.of(forward, right, left, back)) {
            VoidSlashProjectile slash = new VoidSlashProjectile(this.nightwarden.level(), this.nightwarden);
            slash.setDamage((float)this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE));
            slash.setPos(this.nightwarden.getEyePosition().add(0.0, -0.4, 0.0));
            slash.shoot(dir);
            this.nightwarden.level().addFreshEntity(slash);
         }
      }
   }

   private void handleScytheSpinForward() {
      if (this.meleeAnimTimer >= 41) {
         this.nightwarden.setLockRotation(false);
         this.mob.getNavigation().stop();
         this.mob.setDeltaMovement(Vec3.ZERO);
      } else {
         if (this.meleeAnimTimer == 37) {
            Vec3 back = this.mob.getLookAngle().normalize().scale(-3.0);
            Vec3 from = this.mob.position();
            Vec3 to = from.add(back);
            ScreenShake_Entity.ScreenShake(this.mob.level(), this.mob.position(), 20.0F, 0.05F, 6, 8);
            NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), this.nightwarden.position());
            this.nightwarden.teleportTo(to.x, to.y, to.z);
            NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), to);
            NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
         }

         if (this.meleeAnimTimer <= 36 && this.meleeAnimTimer >= 7) {
            this.nightwarden.setLockRotation(true);
            Vec3 forward = this.mob.getLookAngle().normalize().scale(0.75);
            Vec3 newMotion = new Vec3(forward.x, this.mob.getDeltaMovement().y, forward.z);
            this.mob.setDeltaMovement(newMotion);
            this.mob.hasImpulse = true;
            if (this.mob.tickCount % 4 == 0) {
               this.nightwarden.setShouldSpawnRingParticle(true, 5);
            }
         } else {
            this.nightwarden.setLockRotation(false);
         }

         if (this.nightwarden.isPhase(NightwardenBossEntity.Phase.THIRD)
            && this.currentAttack == NightwardenAttackGoal.AttackType.SCYTHE_SPIN_FORWARD_PHASE_THREE
            && (this.meleeAnimTimer == 30 || this.meleeAnimTimer == 25 || this.meleeAnimTimer == 20 || this.meleeAnimTimer == 15 || this.meleeAnimTimer == 10)) {
            int index = (30 - this.meleeAnimTimer) / 5;
            float yawOffset = (float)index * 72.0F;
            int spawnTick = 70 - this.meleeAnimTimer;
            int delayToExplode = 90 - spawnTick;
            NightwardenAttackHelper.spawnExplodeSpinCloneTrail(this.nightwarden, yawOffset, delayToExplode);
            float radius = 3.0F;
            List<LivingEntity> nearby = this.mob
               .level()
               .getEntitiesOfClass(LivingEntity.class, this.mob.getBoundingBox().inflate((double)radius), e -> e != this.mob && e.isAlive() && this.mob.hasLineOfSight(e));

            for (LivingEntity entity : nearby) {
               if (entity instanceof Player) {
                  Player player = (Player)entity;
                  if (player.isBlocking()) {
                     player.disableShield();
                  }
               }
            }

            for (LivingEntity entityx : nearby) {
               if (entityx != this.target) {
                  double aoeBase = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
                  float aoeDamage = (float)(aoeBase * (double)this.currentAttack.damageMultiplier) + entityx.getMaxHealth() * this.currentAttack.hpBasedDamage;
                  entityx.hurt(this.mob.damageSources().mobAttack(this.mob), aoeDamage);
               }
            }
         }
      }
   }

   private void handleJumpComboExtras() {
      if (this.meleeAnimTimer == 62) {
         Vec3 look = this.mob.getLookAngle().normalize();
         Vec3 motion = new Vec3(look.x * 0.75, 0.4, look.z * 0.75);
         this.mob.setDeltaMovement(motion);
         this.mob.hasImpulse = true;
      }

      if (this.meleeAnimTimer <= 37 && this.meleeAnimTimer >= 6) {
         this.mob.getNavigation().stop();
         this.mob.setDeltaMovement(Vec3.ZERO);
      }

      if (this.meleeAnimTimer == 54) {
         ScreenShake_Entity.ScreenShake(this.mob.level(), this.mob.position(), 8.0F, 0.04F, 8, 10);
         NightwardenAttackHelper.playSound(this.nightwarden, 7, 1.0F);
         Vec3 forwardOffset = this.mob.getLookAngle().normalize().scale(2.0);
         float radius = 2.0F;
         Vec3 blastPos = this.mob.position().add(this.mob.getLookAngle().normalize().scale(3.0));
         MagicManager.spawnParticles(
            this.mob.level(),
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), radius),
            blastPos.x,
            this.mob.getY() + 0.165F,
            blastPos.z,
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         AdvancedSphereParticleManager.spawnParticles(
            this.mob.level(),
            blastPos.x,
            this.mob.getY() + 0.165F,
            blastPos.z,
            50,
            (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(),
            ParticleDirection.OUTWARD,
            4.0,
            false
         );

         for (LivingEntity entity : this.mob
            .level()
            .getEntitiesOfClass(
               LivingEntity.class,
               this.mob.getBoundingBox().move(forwardOffset).inflate((double)radius),
               e -> e != this.mob && e.isAlive() && this.mob.hasLineOfSight(e)
            )) {
            if (entity instanceof Player player && player.isBlocking()) {
               player.disableShield();
            }

            if (entity != this.target) {
               double baseDamage = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
               float damage = (float)(baseDamage * (double)this.currentAttack.damageMultiplier) + entity.getMaxHealth() * this.currentAttack.hpBasedDamage;
               entity.hurt(this.mob.damageSources().mobAttack(this.mob), damage);
            }
         }
      }
   }

   private void handleBigSlamExtras() {
      if (this.meleeAnimTimer <= 60 && this.meleeAnimTimer >= 15) {
         this.mob.getNavigation().stop();
         this.mob.setDeltaMovement(Vec3.ZERO);
      }

      if (this.meleeAnimTimer == 40 && this.target != null && this.target.isAlive()) {
         Vec3 look = this.target.getLookAngle().normalize();
         Vec3 flatLook = new Vec3(look.x, 0.0, look.z).normalize();
         Vec3 side = flatLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
         double offsetFromTarget = 8.0;
         Vec3 leftPos = this.target.position().add(side.scale(offsetFromTarget));
         Vec3 rightPos = this.target.position().add(side.scale(-offsetFromTarget));
         Vec3 behindPos = this.target.position().add(flatLook.scale(-offsetFromTarget));
         NightwardenAttackHelper.spawnEruptionAt(this.nightwarden, leftPos);
         NightwardenAttackHelper.spawnEruptionAt(this.nightwarden, rightPos);
         NightwardenAttackHelper.spawnEruptionAt(this.nightwarden, behindPos);
      }

      NightwardenScytheSlamAnimatedParticle.spawnScytheSwingParticlesReverse(this.nightwarden, this.meleeAnimTimer, 29, 22);
      if (this.meleeAnimTimer == 22) {
         Vec3 center = this.nightwarden.position().add(this.nightwarden.getLookAngle().normalize().scale(8.0));
         double y = center.y;
         double minY = this.nightwarden.getY();
         NightwardenAttackHelper.spawnSpikeRing(this.nightwarden, center, 2.5, 6, minY, y + 1.0, 0, this.nightwarden);
         NightwardenAttackHelper.spawnSpikeRing(this.nightwarden, center, 3.5, 11, minY, y + 1.0, 2, this.nightwarden);
         NightwardenAttackHelper.spawnSpikeRing(this.nightwarden, center, 4.5, 14, minY, y + 1.0, 4, this.nightwarden);
         NightwardenAttackHelper.spawnSpikeRing(this.nightwarden, center, 5.5, 19, minY, y + 1.0, 6, this.nightwarden);
         NightwardenAttackHelper.spawnSpikeRing(this.nightwarden, center, 6.5, 26, minY, y + 1.0, 8, this.nightwarden);
         NightwardenAttackHelper.playSound(this.nightwarden, 7, 1.5F);
         ScreenShake_Entity.ScreenShake(this.nightwarden.level(), center, 20.0F, 0.1F, 15, 20);
         TOGeneralUtils.spawnFlyingBlockBurst(this.nightwarden.level(), center, 18, 3.5, 0.5, 1.0, 40, 80, true, 2, 1);
         CircleParticleManager.spawnParticles(
            this.nightwarden.level(),
            new Vec3(center.x, this.nightwarden.getY() + 0.2, center.z),
            50,
            ParticleTypes.CAMPFIRE_COSY_SMOKE,
            ParticleDirection.OUTWARD,
            5.5,
            true
         );
      }
   }

   private void handleBigSlamCloneExtras() {
      if (this.meleeAnimTimer <= 60 && this.meleeAnimTimer >= 15) {
         this.mob.getNavigation().stop();
         this.mob.setDeltaMovement(Vec3.ZERO);
      }

      NightwardenScytheSlamAnimatedParticle.spawnScytheSwingParticlesReverse(this.nightwarden, this.meleeAnimTimer, 29, 22);
      if (this.meleeAnimTimer == 55) {
         NightwardenAttackHelper.playSound(this.nightwarden, 3, 2.5F);
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 2.5F);
         NightwardenAttackHelper.playSound(this.nightwarden, 11, 2.5F);
         NightwardenAttackHelper.spawnBigSlamClone(this.nightwarden, true);
         NightwardenAttackHelper.spawnBigSlamClone(this.nightwarden, false);
      }

      if (this.nightwarden.isPhase(NightwardenBossEntity.Phase.THIRD) && this.meleeAnimTimer == 40 && this.target != null && this.target.isAlive()) {
         Vec3 look = this.nightwarden.getLookAngle().normalize();
         Vec3 flatLook = new Vec3(look.x, 0.0, look.z).normalize();
         double forwardOffset = 22.0;
         Vec3 forwardPos = new Vec3(
            this.nightwarden.getX() + flatLook.x * forwardOffset,
            this.nightwarden.getY(),
            this.nightwarden.getZ() + flatLook.z * forwardOffset
         );
         NightwardenAttackHelper.spawnEruptionAt(this.nightwarden, forwardPos);
      }

      if (this.meleeAnimTimer == 22) {
         NightwardenAttackHelper.spawnDimensionalSpikeLine(this.nightwarden, 8.0F, 1.2F, 10);
         Vec3 forwardFlat = new Vec3(this.nightwarden.getLookAngle().x, 0.0, this.nightwarden.getLookAngle().z).normalize();
         Vec3 center = new Vec3(this.nightwarden.getX(), this.nightwarden.getY() + 0.2, this.nightwarden.getZ())
            .add(forwardFlat.scale(6.0));
         NightwardenAttackHelper.playSound(this.nightwarden, 8, 1.5F);
         ScreenShake_Entity.ScreenShake(this.mob.level(), this.mob.position(), 20.0F, 0.1F, 15, 20);
         TOGeneralUtils.spawnFlyingBlockBurst(this.nightwarden.level(), center, 18, 3.5, 0.5, 1.0, 40, 80, true, 2, 1);
         CircleParticleManager.spawnParticles(this.mob.level(), center, 50, ParticleTypes.CAMPFIRE_COSY_SMOKE, ParticleDirection.OUTWARD, 5.5, false);
      }
   }

   private void handleScytheGroundSlamClone() {
      NightwardenTargetVelocityTracker.trackTargetMovement(this.nightwarden);
      if (this.meleeAnimTimer <= 210 && this.meleeAnimTimer >= 25) {
         this.mob.getNavigation().stop();
         this.mob.setDeltaMovement(Vec3.ZERO);
         NightwardenAttackHelper.applyHovering(this.nightwarden, 5.0, 0.12, 0.15, false);
         NightwardenCloneGroundSlam.updateBossAuraParticles(this.nightwarden.level(), this.nightwarden, this.meleeAnimTimer);
      }

      if (this.meleeAnimTimer == 215) {
         NightwardenAttackHelper.playSound(this.nightwarden, 9, 1.5F);
         this.nightwarden.setShouldShowWings(true, 215);
      }

      if (this.meleeAnimTimer == 182) {
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(0.0, 0.0, 0.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.playSound(this.nightwarden, 10, 1.5F);
      }

      if (this.meleeAnimTimer == 162) {
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(0.0, 0.0, 0.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.spawnRandomEruptionAroundTarget(this.nightwarden.level(), this.nightwarden, this.target, 6.0, 9.0);
         NightwardenAttackHelper.playSound(this.nightwarden, 10, 1.5F);
      }

      if (this.meleeAnimTimer == 142) {
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(0.0, 0.0, 0.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.playSound(this.nightwarden, 10, 1.5F);
      }

      if (this.meleeAnimTimer == 123) {
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(0.0, 0.0, 0.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.spawnRandomEruptionAroundTarget(this.nightwarden.level(), this.nightwarden, this.target, 6.0, 9.0);
         NightwardenAttackHelper.playSound(this.nightwarden, 10, 1.5F);
      }

      if (this.meleeAnimTimer == 93) {
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(0.0, 0.0, 0.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(4.0, 0.0, 0.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(-4.0, 0.0, 0.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.playSound(this.nightwarden, 11, 1.5F);
      }

      if (this.meleeAnimTimer == 68) {
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(0.0, 0.0, 0.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(0.0, 0.0, 4.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.spawnPredictiveDropSlamClone(
            this.nightwarden.level(),
            this.nightwarden,
            this.target,
            new Vec3(0.0, 0.0, -4.0),
            NightwardenTargetVelocityTracker.getAverageTargetVelocity(this.nightwarden)
         );
         NightwardenAttackHelper.spawnRandomEruptionAroundTarget(this.nightwarden.level(), this.nightwarden, this.target, 6.0, 9.0);
         NightwardenAttackHelper.playSound(this.nightwarden, 11, 1.5F);
      }

      if (this.meleeAnimTimer == 25) {
         Vec3 behind = this.target.getLookAngle().normalize().scale(-1.5);
         Vec3 from = this.nightwarden.position();
         Vec3 to = this.target.position().add(behind).add(0.0, 0.5, 0.0);
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), from);
         this.nightwarden.teleportTo(to.x, to.y, to.z);
         if (this.target instanceof Player player && player.isBlocking()) {
            player.disableShield();
         }

         ScreenShake_Entity.ScreenShake(this.nightwarden.level(), this.nightwarden.position(), 6.0F, 0.025F, 6, 8);
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), to);
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
      }

      if (this.meleeAnimTimer == 10) {
         ScreenShake_Entity.ScreenShake(this.mob.level(), this.mob.position(), 12.0F, 0.04F, 8, 10);
         NightwardenAttackHelper.playSound(this.nightwarden, 7, 1.0F);
         Vec3 forwardOffset = this.mob.getLookAngle().normalize().scale(2.0);
         float radius = 2.0F;
         Vec3 blastPos = this.mob.position().add(this.mob.getLookAngle().normalize().scale(3.0));
         MagicManager.spawnParticles(
            this.mob.level(),
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), radius),
            blastPos.x,
            this.mob.getY() + 0.165F,
            blastPos.z,
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         AdvancedSphereParticleManager.spawnParticles(
            this.mob.level(),
            blastPos.x,
            this.mob.getY() + 0.165F,
            blastPos.z,
            50,
            TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE,
            ParticleDirection.OUTWARD,
            4.0,
            false
         );
         this.mob
            .level()
            .getEntitiesOfClass(
               LivingEntity.class,
               this.mob.getBoundingBox().move(forwardOffset).inflate((double)radius),
               e -> e != this.mob && e.isAlive() && this.mob.hasLineOfSight(e)
            )
            .forEach(extraTarget -> {
               double baseDamage = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
               float damage = (float)(baseDamage * (double)this.currentAttack.damageMultiplier) + extraTarget.getMaxHealth() * this.currentAttack.hpBasedDamage;
               extraTarget.hurt(this.mob.damageSources().mobAttack(this.mob), damage);
               if (extraTarget instanceof Player playerx && playerx.isBlocking()) {
                  playerx.disableShield();
               }
            });
      }

      if (this.meleeAnimTimer == 1) {
         NightwardenTargetVelocityTracker.clearHistory(this.nightwarden);
      }
   }

   private void handleSpinningClone() {
      if (this.meleeAnimTimer <= 175 && this.meleeAnimTimer >= 75) {
         this.mob.getNavigation().stop();
         this.mob.setDeltaMovement(Vec3.ZERO);
      }

      if (this.meleeAnimTimer == 179) {
         NightwardenAttackHelper.showSpinCloneWarningPath(this.nightwarden, false);
      }

      if (this.meleeAnimTimer == 170) {
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
         NightwardenAttackHelper.spawnSpinCloneToSide(this.nightwarden, false);
      }

      if (this.meleeAnimTimer == 155) {
         NightwardenAttackHelper.showSpinCloneWarningPath(this.nightwarden, true);
      }

      if (this.meleeAnimTimer == 145) {
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
         NightwardenAttackHelper.spawnSpinCloneToSide(this.nightwarden, true);
      }

      if (this.meleeAnimTimer == 115) {
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
         NightwardenAttackHelper.spawnDropSlamCloneOffsetWithParticles(this.nightwarden.level(), this.nightwarden, this.target, new Vec3(0.0, 0.0, 0.0));
      }

      if (this.meleeAnimTimer == 73 || this.meleeAnimTimer == 43) {
         Vec3 toNightwarden = this.nightwarden.position().subtract(this.target.position()).normalize();
         Vec3 targetLook = this.target.getLookAngle().normalize();
         boolean isLookingAtBoss = targetLook.dot(toNightwarden) > 0.25;
         Vec3 teleportOffset = isLookingAtBoss ? targetLook.scale(-1.5) : targetLook.scale(3.0);
         Vec3 from = this.nightwarden.position();
         Vec3 to = this.target.position().add(teleportOffset).add(0.0, 0.5, 0.0);
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), from);
         this.nightwarden.moveTo(to.x, to.y, to.z, this.nightwarden.getYRot(), this.nightwarden.getXRot());
         NightwardenAttackHelper.spawnTeleportParticles(this.nightwarden.level(), to);
         ScreenShake_Entity.ScreenShake(this.mob.level(), this.mob.position(), 8.0F, 0.03F, 6, 8);
         NightwardenAttackHelper.playSound(this.nightwarden, 4, 1.5F);
      }
   }

   private void handleHitFrameSounds() {
      int animTick = this.currentAttack.data.lengthInTicks - this.meleeAnimTimer;
      int preHitFrame = animTick + 6;
      if (this.currentAttack == NightwardenAttackGoal.AttackType.TEN_COMBO) {
         if (preHitFrame == 125 || preHitFrame == 141) {
            NightwardenAttackHelper.playSound(this.nightwarden, 2, 1.0F);
         } else if (preHitFrame == 9
            || preHitFrame == 24
            || preHitFrame == 38
            || preHitFrame == 53
            || preHitFrame == 67
            || preHitFrame == 82
            || preHitFrame == 96
            || preHitFrame == 111) {
            NightwardenAttackHelper.playSound(this.nightwarden, 1, 1.0F);
         }
      } else if (this.currentAttack == NightwardenAttackGoal.AttackType.TELEPORT_COMBO) {
         if (preHitFrame == 80 || preHitFrame == 110) {
            NightwardenAttackHelper.playSound(this.nightwarden, 2, 1.0F);
         } else if (preHitFrame == 90 || preHitFrame == 120) {
            NightwardenAttackHelper.playSound(this.nightwarden, 0, 1.0F);
         }
      } else if (this.currentAttack.data.isHitFrame(this.meleeAnimTimer - 6)) {
         NightwardenAttackHelper.playSound(this.nightwarden, 0, 1.0F);
      }
   }

   private void handleSlashVisuals() {
      int tick = this.meleeAnimTimer;
      if (this.currentAttack == NightwardenAttackGoal.AttackType.TEN_COMBO) {
         if (tick == 140 || tick == 109 || tick == 80 || tick == 51) {
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, 3.0F, 0.4F, 4.5F, true, false, false, false, 4, false);
         } else if (tick == 155 || tick == 125 || tick == 97 || tick == 66) {
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, 3.0F, 0.4F, 4.5F, false, false, false, false, 4, false);
         } else if (tick == 33) {
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, 3.0F, 0.4F, 4.5F, false, false, true, false, 8, false);
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, -3.0F, 0.4F, 4.5F, false, true, true, false, 8, false);
         } else if (tick == 17) {
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, 3.0F, 0.4F, 4.5F, true, false, true, false, 8, false);
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, -3.0F, 0.4F, 4.5F, true, true, true, false, 8, false);
         }
      }

      if ((this.currentAttack == NightwardenAttackGoal.AttackType.RIGHT_SWING || this.currentAttack == NightwardenAttackGoal.AttackType.LEFT_SWING)
         && tick == 15) {
         boolean mirrored = this.currentAttack == NightwardenAttackGoal.AttackType.LEFT_SWING;
         NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, 3.0F, 0.4F, 4.5F, mirrored, false, false, false, 4, false);
      }

      if (this.currentAttack == NightwardenAttackGoal.AttackType.TELEPORT_COMBO) {
         if (tick == 64) {
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, 3.0F, 0.4F, 4.5F, false, false, true, false, 8, false);
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, -3.0F, 0.4F, 4.5F, false, true, true, false, 8, false);
         } else if (tick == 34) {
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, 3.0F, 0.4F, 4.5F, true, false, true, false, 8, false);
            NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, -3.0F, 0.4F, 4.5F, true, true, true, false, 8, false);
         }
      }

      if (this.currentAttack == NightwardenAttackGoal.AttackType.JUMP_COMBO && tick == 81) {
         NightwardenAttackHelper.spawnSlashVisual(this.nightwarden, 3.0F, 0.35F, 4.5F, false, false, false, false, 4, false);
      }
   }

   private void applyDashImpulse() {
      if (this.currentAttack == NightwardenAttackGoal.AttackType.TEN_COMBO
         || this.currentAttack == NightwardenAttackGoal.AttackType.TELEPORT_COMBO
         || this.currentAttack == NightwardenAttackGoal.AttackType.SCYTHE_SPINNING_CLONE
         || this.currentAttack == NightwardenAttackGoal.AttackType.LEFT_SWING
         || this.currentAttack == NightwardenAttackGoal.AttackType.RIGHT_SWING) {
         Vec3 look = this.mob.getLookAngle().normalize();
         this.mob.setDeltaMovement(look.scale(0.65));
         this.mob.hasImpulse = true;
      }
   }

   private void performMeleeAttack(double distanceSquared) {
      if (this.target != null && !this.target.isDeadOrDying()) {
         int animTick = this.currentAttack.data.lengthInTicks - this.meleeAnimTimer;
         int hitFrameIndex = -1;
         if (this.currentAttack.data.attacks.containsKey(animTick)) {
            List<Integer> sortedTimestamps = new ArrayList<>(this.currentAttack.data.attacks.keySet());
            Collections.sort(sortedTimestamps);
            hitFrameIndex = sortedTimestamps.indexOf(animTick);
         }

         float range = this.currentAttack.getRangeForHitFrame(hitFrameIndex);
         double maxAttackRange = (double)(range * range);
         if (distanceSquared <= maxAttackRange) {
            double baseDamage = this.mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
            float finalDamage = (float)(baseDamage * (double)this.currentAttack.damageMultiplier);
            float extraHPDamage = this.target.getMaxHealth() * this.currentAttack.hpBasedDamage;
            float totalDamage = finalDamage + extraHPDamage;
            if (!TOGeneralUtils.isPlayerActuallyBlocking(this.target, this.mob)) {
               float lifestealAmount = totalDamage * this.nightwarden.getResurgenceScaledLifesteal(this.currentAttack.lifesteal);
               if (lifestealAmount > 0.0F) {
                  this.mob.heal(lifestealAmount);
               }
            }

            boolean hit = this.target.hurt(this.mob.damageSources().mobAttack(this.mob), totalDamage);
            this.target.invulnerableTime = 0;
            if (hit) {
               int difficulty = this.nightwarden.getDifficulty();
               if (difficulty == 1) {
                  this.target.addEffect(new MobEffectInstance(ModEffect.EFFECTABYSSAL_FEAR, 40, 1, false, false));
               } else if (difficulty == 2) {
                  this.target.addEffect(new MobEffectInstance(ModEffect.EFFECTABYSSAL_FEAR, 40, 1, false, false));
                  NightwardenAttackHelper.stripRandomBeneficialEffect(this.nightwarden, this.target);
               }

               if (hit && this.currentAttack.data.isSingleHit()) {
                  float comboRoll = this.mob.getRandom().nextFloat();
                  float effectiveChance = this.comboChance * (this.target.isBlocking() ? 2.0F : 1.0F);
                  if (comboRoll < effectiveChance) {
                     this.queueCombo = this.randomizeNextAttack();
                  }
               }
            }
         }
      }
   }

   private void forceFaceTarget() {
      double dx = this.target.getX() - this.mob.getX();
      double dz = this.target.getZ() - this.mob.getZ();
      float angle = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
      this.mob.setYBodyRot(angle);
      this.mob.setYHeadRot(angle);
      this.mob.setYRot(angle);
   }

   private NightwardenAttackGoal.AttackType randomizeNextAttack() {
      if (this.target != null && !this.target.isDeadOrDying()) {
         double distance = (double)this.mob.distanceTo(this.target);
         RandomSource rand = this.mob.getRandom();
         if (this.nightwarden.isPhase(NightwardenBossEntity.Phase.THIRD)) {
            if (this.scytheUltimateCooldown <= 0) {
               this.scytheUltimateCooldown = 2400;
               return NightwardenAttackGoal.AttackType.SHEAR_OF_THE_STARS;
            } else if (distance > 4.0 && distance <= 6.0 && rand.nextFloat() < 0.8F) {
               List<NightwardenAttackGoal.AttackType> group = List.of(
                  NightwardenAttackGoal.AttackType.SCYTHE_CLONE_SLASHES,
                  NightwardenAttackGoal.AttackType.JUMP_COMBO,
                  NightwardenAttackGoal.AttackType.TEN_COMBO
               );
               return group.get(rand.nextInt(group.size()));
            } else if (distance > 6.0 && distance <= 10.0 && rand.nextFloat() < 0.8F) {
               List<NightwardenAttackGoal.AttackType> group = new ArrayList<>(
                  List.of(NightwardenAttackGoal.AttackType.SCYTHE_SPINNING_CLONE, NightwardenAttackGoal.AttackType.SCYTHE_CLONE_SLASHES)
               );
               if (this.bigSlamClonesCooldown <= 0) {
                  group.add(NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES);
               }

               NightwardenAttackGoal.AttackType chosen = group.get(rand.nextInt(group.size()));
               if (chosen == NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES) {
                  this.bigSlamClonesCooldown = 500;
               }

               return chosen;
            } else if (distance > 10.0 && rand.nextFloat() < 0.8F) {
               List<NightwardenAttackGoal.AttackType> groupx = new ArrayList<>(
                  List.of(NightwardenAttackGoal.AttackType.TELEPORT_COMBO, NightwardenAttackGoal.AttackType.SCYTHE_SPIN_FORWARD_PHASE_THREE)
               );
               if (this.bigSlamClonesCooldown <= 0) {
                  groupx.add(NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES);
               }

               if (this.scytheGroundSlamCloneCooldown <= 0) {
                  groupx.add(NightwardenAttackGoal.AttackType.SCYTHE_GROUND_SLAM_CLONE);
               }

               NightwardenAttackGoal.AttackType chosen = groupx.get(rand.nextInt(groupx.size()));
               if (chosen == NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES) {
                  this.bigSlamClonesCooldown = 500;
               }

               if (chosen == NightwardenAttackGoal.AttackType.SCYTHE_GROUND_SLAM_CLONE) {
                  this.scytheGroundSlamCloneCooldown = 400;
               }

               return chosen;
            } else {
               List<NightwardenAttackGoal.AttackType> fallbackPhase3 = new ArrayList<>(
                  List.of(
                     NightwardenAttackGoal.AttackType.RIGHT_SWING,
                     NightwardenAttackGoal.AttackType.LEFT_SWING,
                     NightwardenAttackGoal.AttackType.TEN_COMBO,
                     NightwardenAttackGoal.AttackType.TELEPORT_COMBO,
                     NightwardenAttackGoal.AttackType.JUMP_COMBO,
                     NightwardenAttackGoal.AttackType.SCYTHE_SPIN_FORWARD_PHASE_THREE,
                     NightwardenAttackGoal.AttackType.SCYTHE_CLONE_SLASHES,
                     NightwardenAttackGoal.AttackType.SCYTHE_SPINNING_CLONE,
                     NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES
                  )
               );
               if (this.scytheGroundSlamCloneCooldown <= 0) {
                  fallbackPhase3.add(NightwardenAttackGoal.AttackType.SCYTHE_GROUND_SLAM_CLONE);
               }

               NightwardenAttackGoal.AttackType chosenx = fallbackPhase3.get(rand.nextInt(fallbackPhase3.size()));
               if (chosenx == NightwardenAttackGoal.AttackType.SCYTHE_GROUND_SLAM_CLONE) {
                  this.scytheGroundSlamCloneCooldown = 400;
               }

               return chosenx;
            }
         } else if (this.scytheUltimateCooldown <= 0) {
            this.scytheUltimateCooldown = 2400;
            return NightwardenAttackGoal.AttackType.SHEAR_OF_THE_STARS;
         } else if (distance > 4.0 && distance <= 6.0 && rand.nextFloat() < 0.8F) {
            List<NightwardenAttackGoal.AttackType> groupxx = List.of(
               NightwardenAttackGoal.AttackType.SCYTHE_THROW,
               NightwardenAttackGoal.AttackType.SCYTHE_CLONE_SLASHES,
               NightwardenAttackGoal.AttackType.JUMP_COMBO,
               NightwardenAttackGoal.AttackType.TEN_COMBO
            );
            return groupxx.get(rand.nextInt(groupxx.size()));
         } else if (distance > 6.0 && distance <= 10.0 && rand.nextFloat() < 0.8F) {
            List<NightwardenAttackGoal.AttackType> groupxx = new ArrayList<>(List.of(NightwardenAttackGoal.AttackType.SCYTHE_CLONE_SLASHES));
            if (this.bigSlamCooldown <= 0) {
               groupxx.add(NightwardenAttackGoal.AttackType.BIG_SLAM);
            }

            if (this.bigSlamClonesCooldown <= 0) {
               groupxx.add(NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES);
            }

            NightwardenAttackGoal.AttackType chosenx = groupxx.get(rand.nextInt(groupxx.size()));
            if (chosenx == NightwardenAttackGoal.AttackType.BIG_SLAM) {
               this.bigSlamCooldown = 500;
            }

            if (chosenx == NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES) {
               this.bigSlamClonesCooldown = 500;
            }

            return chosenx;
         } else if (distance > 10.0 && rand.nextFloat() < 0.8F) {
            List<NightwardenAttackGoal.AttackType> groupxxx = new ArrayList<>(
               List.of(NightwardenAttackGoal.AttackType.TELEPORT_COMBO, NightwardenAttackGoal.AttackType.SCYTHE_SPIN_FORWARD)
            );
            if (this.bigSlamClonesCooldown <= 0) {
               groupxxx.add(NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES);
            }

            NightwardenAttackGoal.AttackType chosenxx = groupxxx.get(rand.nextInt(groupxxx.size()));
            if (chosenxx == NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES) {
               this.bigSlamClonesCooldown = 500;
            }

            return chosenxx;
         } else {
            List<NightwardenAttackGoal.AttackType> fullyRandomAttacks = List.of(
               NightwardenAttackGoal.AttackType.RIGHT_SWING,
               NightwardenAttackGoal.AttackType.LEFT_SWING,
               NightwardenAttackGoal.AttackType.TEN_COMBO,
               NightwardenAttackGoal.AttackType.SCYTHE_THROW,
               NightwardenAttackGoal.AttackType.TELEPORT_COMBO,
               NightwardenAttackGoal.AttackType.JUMP_COMBO,
               NightwardenAttackGoal.AttackType.BIG_SLAM,
               NightwardenAttackGoal.AttackType.SCYTHE_SPIN_FORWARD,
               NightwardenAttackGoal.AttackType.SCYTHE_CLONE_SLASHES,
               NightwardenAttackGoal.AttackType.BIG_SLAM_CLONES
            );
            return fullyRandomAttacks.get(rand.nextInt(fullyRandomAttacks.size()));
         }
      } else {
         return NightwardenAttackGoal.AttackType.BIG_SLAM;
      }
   }

   @Override
   protected void doMeleeAction() {
      this.currentAttack = this.nextAttack;
      if (this.currentAttack != null) {
         this.mob.swing(InteractionHand.MAIN_HAND);
         this.meleeAnimTimer = this.currentAttack.data.lengthInTicks;
         PacketDistributor.sendToPlayersTrackingEntity(this.nightwarden, new SyncAnimationPacket(this.currentAttack.toString(), this.nightwarden));
      }
   }

   public void stopMeleeAction() {
      if (this.currentAttack != null) {
         this.meleeAnimTimer = 0;
         PacketDistributor.sendToPlayersTrackingEntity(this.nightwarden, new SyncAnimationPacket("", this.nightwarden));
      }
   }

   @Override
   protected void doMovement(double distanceSquared) {
      float meleeRange = this.meleeRange();
      if (this.target != null && !this.target.isDeadOrDying()) {
         this.mob.lookAt(this.target, 30.0F, 30.0F);
         double baseSpeed = (double)(this.nightwarden.isCasting() ? 0.75F : 1.0F) * this.speedModifier;
         if (this.meleeAnimTimer > 0 && this.currentAttack != null) {
            baseSpeed *= (double)this.currentAttack.movementSlowdown;
         }

         float strafeMultiplier = 1.0F;
         float meleeRangeSqr = meleeRange * meleeRange;
         float maxStrafeRange = meleeRange * 3.0F;
         if (distanceSquared < (double)(meleeRangeSqr * 4.0F) && this.seeTime >= 5) {
            this.mob.getNavigation().stop();
            if (++this.strafeTime > 40 && this.mob.getRandom().nextDouble() < 0.08) {
               this.strafingClockwise = !this.strafingClockwise;
               this.strafeTime = 0;
            }

            float strafeForward = (float)this.speedModifier;
            if (distanceSquared > (double)(maxStrafeRange * maxStrafeRange)) {
               strafeForward *= 2.0F;
            } else if (distanceSquared > (double)(meleeRangeSqr * 1.3F)) {
               strafeForward *= 1.3F;
            } else if (distanceSquared < 2.0) {
               strafeForward *= -1.0F;
            }

            int strafeDir = this.strafingClockwise ? 1 : -1;
            this.mob.getMoveControl().strafe(strafeForward * strafeMultiplier, (float)baseSpeed * (float)strafeDir * strafeMultiplier);
         } else {
            if (this.mob.tickCount % 5 == 0) {
               this.mob.setXxa(0.0F);
               this.mob.getNavigation().moveTo(this.target, baseSpeed);
            }

            BlockPos targetPos = this.mob.getNavigation().getTargetPos();
            if (targetPos != null
               && this.mob.onGround()
               && this.mob.getBlockY() + 1 < targetPos.getY()
               && this.mob.getNavigation().isDone()
               && this.mob.horizontalCollision) {
               this.mob.getJumpControl().jump();
            }
         }
      } else {
         this.mob.getNavigation().stop();
      }
   }

   public NightwardenAttackGoal setComboChance(float chance) {
      this.comboChance = chance;
      return this;
   }

   public boolean canContinueToUse() {
      return super.canContinueToUse() || this.meleeAnimTimer > 0;
   }

   @Override
   public void tick() {
      super.tick();
   }

   @Override
   public void stop() {
      super.stop();
      this.meleeAnimTimer = -1;
      this.queueCombo = null;
   }

   public static enum AttackType {
      RIGHT_SWING(26, "nightwarden_scythe_right_swing", 0.2F, 1.0F, 0.05F, 3.8F, 0.05F, null, 9),
      LEFT_SWING(26, "nightwarden_scythe_left_swing", 0.2F, 1.0F, 0.05F, 3.8F, 0.05F, null, 9),
      TEN_COMBO(160, "nightwarden_scythe_ten_combo", 0.01F, 1.0F, 0.02F, 4.0F, 0.1F, null, 9, 24, 38, 53, 67, 82, 96, 111, 125, 127, 141, 143),
      SCYTHE_THROW(50, "nightwarden_scythe_throw", 0.0F, 1.0F, 0.02F, 6.0F, 0.1F, null, 15, 20, 25, 30),
      TELEPORT_COMBO(145, "nightwarden_teleport_spin", 0.0F, 1.2F, 0.03F, 4.5F, 0.25F, null, 80, 85, 90, 110, 115, 120),
      JUMP_COMBO(90, "nightwarden_scythe_jump_combo", 0.01F, 1.2F, 0.02F, 5.0F, 0.15F, null, 9, 36, 66, 71, 77),
      BIG_SLAM(70, "nightwarden_scythe_big_slam", 0.0F, 2.35F, 0.03F, 7.0F, 0.2F, null, 48),
      BIG_SLAM_CLONES(70, "nightwarden_scythe_big_slam", 0.0F, 2.85F, 0.03F, 7.0F, 0.2F, null, 48),
      SHEAR_OF_THE_STARS(220, "nightwarden_scythe_ult", 0.0F, 5.0F, 0.5F, 6.5F, 2.0F, null, 157),
      SCYTHE_SPIN_FORWARD(70, "nightwarden_scythe_spin_forward", 0.01F, 1.35F, 0.03F, 3.2F, 0.25F, null, 40, 45, 50, 55, 60),
      SCYTHE_SPIN_FORWARD_PHASE_THREE(70, "nightwarden_scythe_spin_forward_phase_three", 0.01F, 1.5F, 0.03F, 3.2F, 0.25F, null, 40, 45, 50, 55, 60),
      SCYTHE_CLONE_SLASHES(165, "nightwarden_scythe_clone_slashes", 0.01F, 1.5F, 0.05F, 4.0F, 0.2F, null, 147),
      SCYTHE_GROUND_SLAM_CLONE(220, "nightwarden_scythe_ground_slam_clone", 0.0F, 1.4F, 0.04F, 4.2F, 0.25F, null, 210),
      SCYTHE_SPINNING_CLONE(180, "nightwarden_scythe_spinning_clone", 0.02F, 0.8F, 0.03F, 4.0F, 0.1F, null, 115, 120, 125, 150, 155, 160);

      public final AttackAnimationData data;
      public final float movementSlowdown;
      public final float damageMultiplier;
      public final float hpBasedDamage;
      public final float attackRange;
      public final float lifesteal;
      public final float[] perHitRange;

      private AttackType(
         int lengthInTicks,
         String animationId,
         float movementSlowdown,
         float damageMultiplier,
         float hpBasedDamage,
         float attackRange,
         float lifesteal,
         float[] perHitRange,
         int... attackTimestamps
      ) {
         this.data = new AttackAnimationData(lengthInTicks, animationId, attackTimestamps);
         this.movementSlowdown = movementSlowdown;
         this.damageMultiplier = damageMultiplier;
         this.hpBasedDamage = hpBasedDamage;
         this.attackRange = attackRange;
         this.lifesteal = lifesteal;
         this.perHitRange = perHitRange;
      }

      public float getRangeForHitFrame(int hitIndex) {
         return this.perHitRange != null && hitIndex >= 0 && hitIndex < this.perHitRange.length ? this.perHitRange[hitIndex] : this.attackRange;
      }
   }
}
