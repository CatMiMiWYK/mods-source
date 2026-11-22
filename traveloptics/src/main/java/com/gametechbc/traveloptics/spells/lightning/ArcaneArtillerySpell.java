package com.gametechbc.traveloptics.spells.lightning;

import com.gametechbc.traveloptics.api.particle.JetFlamesParticleManager;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedWitherHomingMissileEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity;
import com.github.L_Ender.cataclysm.init.ModEntities;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

@AutoSpellConfig
public class ArcaneArtillerySpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "arcane_artillery");
   private static final Vec3[] SPAWN_OFFSETS = new Vec3[]{new Vec3(0.0, 0.8, 0.0), new Vec3(-0.6, -0.4, 0.0), new Vec3(0.6, -0.4, 0.0)};
   private static final double SIDE_OFFSET = 0.72;
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.UNCOMMON)
      .setSchoolResource(SchoolRegistry.LIGHTNING_RESOURCE)
      .setMaxLevel(10)
      .setCooldownSeconds(12.0)
      .build();
   private int currentLaserIndex = 0;

   public ArcaneArtillerySpell() {
      this.manaCostPerLevel = 2;
      this.baseSpellPower = 8;
      this.spellPowerPerLevel = 1;
      this.castTime = 100;
      this.baseManaCost = 10;
   }

   public CastType getCastType() {
      return CastType.CONTINUOUS;
   }

   public DefaultConfig getDefaultConfig() {
      return this.defaultConfig;
   }

   public ResourceLocation getSpellResource() {
      return this.spellId;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.empty();
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.empty();
   }

   public AnimationHolder getCastStartAnimation() {
      return TravelopticsSpellAnimations.AQUA_MISSILES_LOOP;
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      this.currentLaserIndex = 0;
      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity caster, @Nullable MagicData playerMagicData) {
      ParticleOptions[] particleTypes = new ParticleOptions[]{ParticleTypes.ELECTRIC_SPARK, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.ELECTRIC_SPARK};
      int[] spawnPercentages = new int[]{40, 20, 40};
      JetFlamesParticleManager.createJetFlamesBelowDefaulted(caster.level(), caster, particleTypes, spawnPercentages, 8, false);
      TOGeneralUtils.applyHovering(caster, 5.0, 0.2, 0.3, true);
      if (playerMagicData != null) {
         int castDuration = this.getCastTime(spellLevel);
         int ticksUsed = castDuration - playerMagicData.getCastDurationRemaining();
         if (ticksUsed % 3 == 0) {
            float damage = this.getDamage(spellLevel, caster);
            this.spawnLaserBeam(level, caster, damage, 1.5F);
            this.currentLaserIndex = (this.currentLaserIndex + 1) % 3;
         }

         if (ticksUsed % 15 == 0 && ticksUsed > 0) {
            Entity target = this.getRaycastTarget(level, caster, 48.0);
            this.spawnWitherMissiles(level, caster, spellLevel, target);
         }

         if (ticksUsed % 6 == 0) {
            TOScreenShakeEntity.createScreenShake(level, caster.position(), 8.0F, 0.008F, 4, 0, 2, false);
         }
      }
   }

   private void spawnLaserBeam(Level level, LivingEntity caster, float damage, float speed) {
      Vec3 offset = SPAWN_OFFSETS[this.currentLaserIndex];
      Vec3 lookVec = caster.getViewVector(1.0F).normalize();
      Vec3 baseSpawnPos = new Vec3(caster.getX(), caster.getY() + (double)(caster.getEyeHeight() * 0.8F), caster.getZ());
      Vec3 rightVector = lookVec.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
      Vec3 upVector = rightVector.cross(lookVec).normalize();
      Vec3 spawnPos = baseSpawnPos.add(rightVector.scale(offset.x)).add(upVector.scale(offset.y)).add(lookVec.scale(1.5));
      double convergenceDistance = 20.0;
      Vec3 convergencePoint = caster.getEyePosition(1.0F).add(lookVec.scale(convergenceDistance));
      Vec3 adjustedDirection = convergencePoint.subtract(spawnPos).normalize();
      float yRot = (float)(Mth.atan2(adjustedDirection.z, adjustedDirection.x) * (180.0 / Math.PI)) + 90.0F;
      float xRot = (float)(
         -(
            Mth.atan2(
                  adjustedDirection.y,
                  Math.sqrt(adjustedDirection.x * adjustedDirection.x + adjustedDirection.z * adjustedDirection.z)
               )
               * (180.0 / Math.PI)
         )
      );
      Laser_Beam_Entity laserBeam = new Laser_Beam_Entity(
         (EntityType)ModEntities.LASER_BEAM.get(),
         caster,
         spawnPos.x,
         spawnPos.y,
         spawnPos.z,
         adjustedDirection.scale((double)speed),
         damage,
         level
      );
      laserBeam.setYRot(yRot);
      laserBeam.setXRot(xRot);
      level.addFreshEntity(laserBeam);
      level.playSound(null, caster.blockPosition(), (SoundEvent)TravelopticsSounds.LASER_SHOOT.get(), SoundSource.NEUTRAL, 0.6F, 1.0F);
   }

   private void spawnWitherMissiles(Level level, LivingEntity caster, int spellLevel, @Nullable Entity target) {
      if (target != null) {
         float damage = this.getDamage(spellLevel, caster);
         Vec3[] sidePositions = this.calculateSideSpawnPositions(caster);
         this.spawnSingleWitherMissile(level, caster, sidePositions[0], damage, target);
         this.spawnSingleWitherMissile(level, caster, sidePositions[1], damage, target);
         TOScreenShakeEntity.createScreenShake(level, caster.position(), 8.0F, 0.008F, 8, 0, 5, false);
         level.playSound(null, caster.blockPosition(), (SoundEvent)ModSounds.ROCKET_LAUNCH.get(), SoundSource.NEUTRAL, 0.8F, 1.0F);
      }
   }

   private Vec3[] calculateSideSpawnPositions(LivingEntity caster) {
      double offsetDirection = 0.72;
      double offsetXLeft = -offsetDirection * (double)Mth.cos(caster.getYRot() * (float) (Math.PI / 180.0));
      double offsetZLeft = -offsetDirection * (double)Mth.sin(caster.getYRot() * (float) (Math.PI / 180.0));
      double offsetXRight = offsetDirection * (double)Mth.cos(caster.getYRot() * (float) (Math.PI / 180.0));
      double offsetZRight = offsetDirection * (double)Mth.sin(caster.getYRot() * (float) (Math.PI / 180.0));
      Vec3 leftPos = new Vec3(caster.getX() + offsetXLeft, caster.getEyeY() - 0.4F, caster.getZ() + offsetZLeft);
      Vec3 rightPos = new Vec3(caster.getX() + offsetXRight, caster.getEyeY() - 0.4F, caster.getZ() + offsetZRight);
      return new Vec3[]{leftPos, rightPos};
   }

   private void spawnSingleWitherMissile(Level level, LivingEntity caster, Vec3 spawnPos, float damage, Entity target) {
      Vec3 velocity = target.position().subtract(caster.position()).normalize().scale(0.5);
      ExtendedWitherHomingMissileEntity missile = new ExtendedWitherHomingMissileEntity(caster, velocity, level, 0.0F, (LivingEntity)target);
      missile.setExtendedHomingMissilesDamage(damage);
      missile.setShouldDealMagicDamage(true);
      missile.moveTo(spawnPos.x, spawnPos.y, spawnPos.z);
      level.addFreshEntity(missile);
   }

   private Entity getRaycastTarget(Level level, LivingEntity caster, double range) {
      Vec3 eyePos = caster.getEyePosition(1.0F);
      Vec3 lookVec = caster.getViewVector(1.0F);
      Vec3 endPos = eyePos.add(lookVec.scale(range));
      HitResult blockHit = level.clip(new ClipContext(eyePos, endPos, Block.COLLIDER, Fluid.NONE, caster));
      double actualRange = blockHit.getType() != Type.MISS ? eyePos.distanceTo(blockHit.getLocation()) : range;
      Vec3 limitedEndPos = eyePos.add(lookVec.scale(actualRange));
      AABB searchBox = new AABB(eyePos, limitedEndPos).inflate(0.5);
      List<Entity> potentialTargets = level.getEntities(caster, searchBox, entityx -> entityx instanceof LivingEntity && !entityx.isSpectator() && entityx.isAlive());
      Entity closestEntity = null;
      double closestDistance = Double.MAX_VALUE;

      for (Entity entity : potentialTargets) {
         Vec3 toEntity = entity.getBoundingBox().getCenter().subtract(eyePos);
         double distance = toEntity.length();
         if (!(distance > actualRange)) {
            Vec3 toEntityNorm = toEntity.normalize();
            double alignment = lookVec.dot(toEntityNorm);
            if (alignment >= 0.995) {
               HitResult entityCheck = level.clip(new ClipContext(eyePos, entity.getBoundingBox().getCenter(), Block.COLLIDER, Fluid.NONE, caster));
               if ((entityCheck.getType() == Type.MISS || eyePos.distanceTo(entityCheck.getLocation()) >= distance - 0.1) && distance < closestDistance) {
                  closestDistance = distance;
                  closestEntity = entity;
               }
            }
         }
      }

      return closestEntity;
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      return this.getSpellPower(spellLevel, caster);
   }

   public AnimationHolder getCastFinishAnimation() {
      return AnimationHolder.none();
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(Component.translatable("ui.irons_spellbooks.damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 1)}));
   }
}
