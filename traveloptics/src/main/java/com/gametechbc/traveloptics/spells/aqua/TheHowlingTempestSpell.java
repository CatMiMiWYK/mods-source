package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedWaterSpearEntity;
import com.gametechbc.traveloptics.entity.visual.TOFollowingScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.StormParticleOptions;
import com.github.L_Ender.cataclysm.init.ModParticle;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class TheHowlingTempestSpell extends AbstractUniqueSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "the_howling_tempest");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.EPIC)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(60.0)
      .build();

   public TheHowlingTempestSpell() {
      this.manaCostPerLevel = 3;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 200;
      this.baseManaCost = 5;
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
      return Optional.of(SoundEvents.LIGHTNING_BOLT_THUNDER);
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.empty();
   }

   public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   public void onServerCastTick(Level world, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (playerMagicData != null) {
         Vec3 stormCenter = new Vec3(entity.getX(), entity.getY(), entity.getZ());
         float radius = this.getStormRadius(spellLevel);
         int castTime = this.castTime - playerMagicData.getCastDurationRemaining();
         double stormHeight = 8.0;
         if (castTime >= 15 && castTime < 40) {
            this.spawnChargingLightning(world, stormCenter, stormHeight * 2.0, radius, castTime);
         }

         if (castTime >= 40 && castTime <= 70) {
            this.spawnStormBuildupEffects(world, entity, stormCenter, stormHeight, radius, castTime);
         }

         if (castTime >= 70) {
            this.spawnStormBarrage(world, entity, stormCenter, stormHeight, radius, spellLevel, castTime);
         }

         if (castTime >= 40) {
            this.applyStormKnockback(world, entity, stormCenter, radius);
         }

         this.applyScreenShake(world, entity, castTime);
      }

      super.onServerCastTick(world, spellLevel, entity, playerMagicData);
   }

   private void spawnChargingLightning(Level world, Vec3 center, double height, float radius, int castTime) {
      if (castTime % 6 == 0) {
         for (int i = 0; i < 4; i++) {
            double angle = (Math.PI / 2) * (double)i + (double)castTime * 0.15;
            double lightningRadius = (double)radius * 8.5;
            double posX = lightningRadius * Math.cos(angle);
            double posY = lightningRadius * 0.8 * Math.sin(angle) + 8.0;
            double posZ = lightningRadius * Math.sin(angle);
            MagicManager.spawnParticles(
               world,
               new CircleLightningParticleOptions(0.1F, 99, 194, 224),
               center.x + posX,
               center.y + height + posY,
               center.z + posZ,
               0,
               center.x,
               center.y + height,
               center.z,
               1.0,
               true
            );
         }
      }
   }

   private void spawnStormBuildupEffects(Level world, LivingEntity caster, Vec3 center, double height, float radius, int castTime) {
      float r = 0.56078434F;
      float g = 0.94509804F;
      float b = 0.84313726F;
      MagicManager.spawnParticles(
         world,
         new StormParticleOptions(0.3882353F, 0.7607843F, 0.8784314F, 2.5F + caster.getRandom().nextFloat() * 0.5F, 0.8F, caster.getId()),
         center.x,
         center.y,
         center.z,
         2,
         0.0,
         0.0,
         0.0,
         0.0,
         true
      );
      MagicManager.spawnParticles(
         world,
         new StormParticleOptions(r, g, b, 2.2F + caster.getRandom().nextFloat() * 0.3F, 0.8F, caster.getId()),
         center.x,
         center.y,
         center.z,
         2,
         0.0,
         0.0,
         0.0,
         0.0,
         true
      );
      if (castTime % 2 == 0) {
         this.spawnRainClouds(world, caster, center, height, radius, 20, 15);
      }

      if (castTime % 5 == 0) {
         this.spawnCircleLightning(world, caster, center, height, radius);
      }
   }

   private void spawnStormBarrage(Level world, LivingEntity caster, Vec3 center, double height, float radius, int spellLevel, int castTime) {
      if (castTime % 5 == 0) {
         world.playSound(
            null,
            caster.getX(),
            caster.getY(),
            caster.getZ(),
            (SoundEvent)TravelopticsSounds.AQUA_CAST_2.get(),
            SoundSource.NEUTRAL,
            2.0F,
            0.8F + caster.getRandom().nextFloat() * 0.4F
         );
      }

      if (castTime % 4 == 0) {
         HitResult hitResult = Utils.raycastForEntity(world, caster, this.getRange(), true, 0.15F);
         LivingEntity target = null;
         if (hitResult.getType() == Type.ENTITY && ((EntityHitResult)hitResult).getEntity() instanceof LivingEntity livingTarget) {
            target = livingTarget;
         }

         int spearCount = this.getSpearCount();

         for (int i = 0; i < spearCount; i++) {
            float angle = caster.getRandom().nextFloat() * (float) Math.PI * 2.0F;
            float distance = Mth.sqrt(caster.getRandom().nextFloat()) * radius;
            double spearX = center.x + Math.cos((double)angle) * (double)distance;
            double spearZ = center.z + Math.sin((double)angle) * (double)distance;
            double spearY = center.y + height;
            this.spawnStormSpear(world, caster, spearX, spearY, spearZ, spellLevel, target, hitResult.getLocation());
         }
      }

      if (castTime % 2 == 0) {
         this.spawnRainClouds(world, caster, center, height, radius, 25, 20);
      }
   }

   private void spawnStormSpear(Level world, LivingEntity caster, double x, double y, double z, int spellLevel, @Nullable LivingEntity target, Vec3 hitLocation) {
      Vec3 spearPos = new Vec3(x, y, z);
      Vec3 targetPos;
      if (target != null) {
         Vec3 targetVelocity = target.getDeltaMovement();
         double travelTime = spearPos.distanceTo(target.position()) / 1.5;
         Vec3 predictedPos = target.position().add(targetVelocity.scale(travelTime));
         targetPos = predictedPos.add(
            (double)(caster.getRandom().nextFloat() - 0.5F) * 0.8,
            (double)(caster.getRandom().nextFloat() - 0.5F) * 0.5,
            (double)(caster.getRandom().nextFloat() - 0.5F) * 0.8
         );
      } else {
         targetPos = hitLocation.add(
            (double)(caster.getRandom().nextFloat() - 0.5F) * 1.2,
            (double)(caster.getRandom().nextFloat() - 0.5F) * 0.8,
            (double)(caster.getRandom().nextFloat() - 0.5F) * 1.2
         );
      }

      double deltaX = targetPos.x - x;
      double deltaY = targetPos.y - y;
      double deltaZ = targetPos.z - z;
      Vec3 direction = new Vec3(deltaX, deltaY, deltaZ).normalize();
      float yRot = (float)(Mth.atan2(direction.z, direction.x) * 180.0 / Math.PI) + 90.0F;
      float xRot = (float)(
         -Mth.atan2(direction.y, Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * 180.0 / Math.PI
      );
      ExtendedWaterSpearEntity water = new ExtendedWaterSpearEntity(caster, direction, world, this.getDamage(spellLevel, caster));
      water.accelerationPower = 0.12 + (double)spellLevel * 0.008;
      water.setYRot(yRot);
      water.setXRot(xRot);
      water.setPosRaw(x, y, z);
      water.setTotalBounces(2 + spellLevel);
      world.addFreshEntity(water);
   }

   private void spawnRainClouds(Level world, LivingEntity caster, Vec3 center, double height, float radius, int amount, int randomAmount) {
      for (int j = 0; j < amount + caster.getRandom().nextInt(randomAmount); j++) {
         float angle = caster.getRandom().nextFloat() * (float) Math.PI * 2.0F;
         float distance = caster.getRandom().nextFloat() * radius * 0.9F;
         double cloudX = center.x + Math.cos((double)angle) * (double)distance;
         double cloudY = center.y + height;
         double cloudZ = center.z + Math.sin((double)angle) * (double)distance;
         MagicManager.spawnParticles(
            world,
            (ParticleOptions)ModParticle.RAIN_CLOUD.get(),
            cloudX,
            cloudY,
            cloudZ,
            1,
            caster.getRandom().nextGaussian() * 0.02,
            caster.getRandom().nextGaussian() * 0.005,
            caster.getRandom().nextGaussian() * 0.02,
            0.0,
            false
         );
      }
   }

   private void spawnCircleLightning(Level world, LivingEntity caster, Vec3 center, double height, float radius) {
      for (int i = 0; i < 3 + caster.getRandom().nextInt(1); i++) {
         double theta = caster.getRandom().nextDouble() * 2.0 * Math.PI;
         double phi = caster.getRandom().nextDouble() * Math.PI;
         double lightningRadius = (double)radius * 0.7;
         double posX = lightningRadius * Math.sin(phi) * Math.cos(theta);
         double posY = lightningRadius * Math.cos(phi);
         double posZ = lightningRadius * Math.sin(phi) * Math.sin(theta);
         MagicManager.spawnParticles(
            world,
            new CircleLightningParticleOptions(0.1F, 143, 241, 215),
            center.x + posX,
            center.y + height + posY,
            center.z + posZ,
            0,
            center.x,
            center.y + height,
            center.z,
            1.0,
            true
         );
      }
   }

   private void applyStormKnockback(Level world, LivingEntity caster, Vec3 center, float radius) {
      for (Entity target : world.getEntitiesOfClass(
         Entity.class, caster.getBoundingBox().inflate((double)radius), entity -> entity != caster && entity.distanceTo(caster) <= radius
      )) {
         double deltaX = target.getX() - center.x;
         double deltaZ = target.getZ() - center.z;
         double distance = Math.max(deltaX * deltaX + deltaZ * deltaZ, 0.001);
         double force = target.isShiftKeyDown() ? 0.3 : 0.6;
         target.push(deltaX / distance * force, 0.0, deltaZ / distance * force);
      }
   }

   private void applyScreenShake(Level world, LivingEntity caster, int castTime) {
      if (castTime == 25) {
         TOFollowingScreenShakeEntity.createFollowingScreenShake(world, caster, 15.0F, 0.005F, 5, 10, 0, true);
      } else if (castTime == 40) {
         TOFollowingScreenShakeEntity.createFollowingScreenShake(world, caster, 18.0F, 0.01F, 16, 0, 0, true);
      } else if (castTime == 55) {
         TOFollowingScreenShakeEntity.createFollowingScreenShake(world, caster, 22.0F, 0.015F, 16, 0, 0, true);
      } else if (castTime == 70) {
         TOFollowingScreenShakeEntity.createFollowingScreenShake(world, caster, 28.0F, 0.02F, 19, 1, 10, true);
      }
   }

   private float getStormRadius(int spellLevel) {
      return 9.0F + (float)spellLevel * 1.0F;
   }

   public float getDamage(int spellLevel, LivingEntity caster) {
      return 5.0F + this.getSpellPower(spellLevel, caster) * 5.0F;
   }

   private float getRange() {
      return 32.0F;
   }

   private int getSpearCount() {
      return 3;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         1,
         true,
         Component.translatable("ui.traveloptics.range", new Object[]{Utils.stringTruncation((double)this.getRange(), 2)}),
         Component.translatable("ui.traveloptics.multi_hit_direct_damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)})
      );
   }

   public AnimationHolder getCastStartAnimation() {
      return SpellAnimations.ANIMATION_CONTINUOUS_OVERHEAD;
   }
}
