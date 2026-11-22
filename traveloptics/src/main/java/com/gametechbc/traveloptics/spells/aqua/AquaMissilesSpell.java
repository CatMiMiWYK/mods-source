package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.particle.JetFlamesParticleManager;
import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedWaterBoltEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.alexmodguy.alexscaves.server.entity.item.WaterBoltEntity;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.ArrayList;
import java.util.Comparator;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

@AutoSpellConfig
public class AquaMissilesSpell extends AbstractSpell {
   private boolean lastOffsetLeft = true;
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "aqua_missiles");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(25.0)
      .build();

   public AquaMissilesSpell() {
      this.baseManaCost = 5;
      this.manaCostPerLevel = 3;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 120;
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

   public void onCast(Level world, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      super.onCast(world, spellLevel, caster, castSource, playerMagicData);
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity caster, @Nullable MagicData playerMagicData) {
      ParticleOptions[] particleTypes = new ParticleOptions[]{
         ParticleTypes.CLOUD, TravelopticsParticleHelper.WATER, TravelopticsParticleHelper.WATER_BUBBLE
      };
      int[] spawnPercentages = new int[]{10, 45, 45};
      JetFlamesParticleManager.createJetFlamesBelowDefaulted(caster.level(), caster, particleTypes, spawnPercentages, 8, false);
      TOGeneralUtils.applyHovering(caster, 5.0, 0.2, 0.3, true);
      if (playerMagicData != null && (playerMagicData.getCastDurationRemaining() + 1) % 3 == 0) {
         ScreenShake_Entity.ScreenShake(level, caster.position(), 8.0F, 0.012F, 2, 3);
         boolean hasRing = TOCurioUtils.getWearingCurio(caster, (Item)TravelopticsItems.GUIDED_CURRENTS_RING.get());
         double dist = hasRing ? this.getSeekingDistance(spellLevel) * 1.25 : this.getSeekingDistance(spellLevel);
         Entity targetEntity = hasRing ? this.getRaycastTarget(level, caster, dist) : getRandomlyLookingAtEntityFor(level, caster, dist);
         ExtendedWaterBoltEntity bolt = new ExtendedWaterBoltEntity(
            TravelopticsEntities.EXTENDED_WATER_BOLT.get(), level
         );
         double offsetDirection = this.lastOffsetLeft ? -0.72 : 0.72;
         this.lastOffsetLeft = !this.lastOffsetLeft;
         double offsetX = offsetDirection * (double)Mth.cos(caster.getYRot() * (float) (Math.PI / 180.0));
         double offsetZ = offsetDirection * (double)Mth.sin(caster.getYRot() * (float) (Math.PI / 180.0));
         bolt.setPos(caster.getX() + offsetX, caster.getEyeY() - 0.4F, caster.getZ() + offsetZ);
         bolt.setOwner(caster);
         bolt.shootFromRotation(caster, caster.getXRot(), caster.getYRot(), -20.0F, 2.0F, 12.0F);
         bolt.seekAmount = 0.6F;
         if (targetEntity != null) {
            bolt.setArcingTowards(targetEntity.getUUID());
         }

         bolt.setAoeRadius(this.getAoeRadius());
         bolt.setAoeDamageAmount(this.getDamage(spellLevel, caster));
         level.addFreshEntity(bolt);
      }

      if (playerMagicData != null && (playerMagicData.getCastDurationRemaining() + 1) % 6 == 0) {
         level.playSound(
            null,
            caster.getX(),
            caster.getY(),
            caster.getZ(),
            (SoundEvent)TravelopticsSounds.AQUA_MISSILES_CAST.get(),
            SoundSource.NEUTRAL,
            1.5F,
            1.0F
         );
      }
   }

   public static Entity getRandomlyLookingAtEntityFor(Level level, LivingEntity caster, double dist) {
      List<Entity> validEntities = new ArrayList<>();
      Vec3 lookVec = caster.getLookAngle();
      AABB searchArea = new AABB(caster.position(), caster.position()).inflate(dist);

      for (Entity entity : level.getEntitiesOfClass(LivingEntity.class, searchArea)) {
         if (!entity.equals(caster)
            && !caster.isAlliedTo(entity)
            && !entity.isAlliedTo(caster)
            && entity instanceof Mob
            && caster.hasLineOfSight(entity)
            && (double)entity.distanceTo(caster) <= dist) {
            Vec3 toEntity = entity.position().subtract(caster.position()).normalize();
            double dotProduct = lookVec.dot(toEntity);
            if (dotProduct > 0.0) {
               validEntities.add(entity);
            }
         }
      }

      validEntities.sort(Comparator.comparingDouble(e -> e.distanceToSqr(caster)));
      if (!validEntities.isEmpty()) {
         int limit = Math.min(5, validEntities.size());
         List<Entity> closestFive = validEntities.subList(0, limit);
         return closestFive.get(level.random.nextInt(closestFive.size()));
      } else {
         return null;
      }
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

   public float getDamage(int spellLevel, LivingEntity caster) {
      return 4.0F + this.getSpellPower(spellLevel, caster) * 1.5F;
   }

   public double getSeekingDistance(int spellLevel) {
      return (double)(15 + spellLevel * 5);
   }

   public float getAoeRadius() {
      return 3.0F;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         1,
         true,
         Component.translatable("ui.traveloptics.multi_hit_aoe_damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.seeking_distance", new Object[]{Utils.stringTruncation(this.getSeekingDistance(spellLevel), 2)}),
         Component.translatable("ui.traveloptics.aoe_radius", new Object[]{Utils.stringTruncation((double)this.getAoeRadius(), 2)})
      );
   }
}
