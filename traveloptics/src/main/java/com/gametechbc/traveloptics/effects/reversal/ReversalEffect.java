package com.gametechbc.traveloptics.effects.reversal;

import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.entity.projectiles.reversal.ReversalEntity;
import com.gametechbc.traveloptics.entity.visual.TOFollowingScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.network.ParryEffectPacket;
import com.gametechbc.traveloptics.network.ReversalOverlayPacket;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ReversalEffect extends MobEffect {
   public ReversalEffect() {
      super(MobEffectCategory.BENEFICIAL, 16711680);
   }

   public void removeAttributeModifiers(LivingEntity entity) {
      super.removeAttributeModifiers(entity.getAttributes());
   }

   public void triggerProjectileReflection(LivingEntity entity, Projectile originalProjectile, int amplifier) {
      if (!entity.level().isClientSide) {
         Level level = entity.level();
         Vec3 lookDirection = entity.getLookAngle();
         originalProjectile.setOwner(entity);
         double originalSpeed = originalProjectile.getDeltaMovement().length();
         Vec3 newVelocity = lookDirection.scale(originalSpeed * 1.5);
         originalProjectile.setDeltaMovement(newVelocity);
         originalProjectile.hurtMarked = true;
         int currentStacks = 0;
         boolean hasNightstalkerBand = false;
         boolean reachedMaxStacks = false;
         if (entity instanceof ServerPlayer serverPlayer) {
            hasNightstalkerBand = TOCurioUtils.getWearingCurio(entity, (Item)TravelopticsItems.NIGHTSTALKERS_BAND.get());
            if (hasNightstalkerBand) {
               int stacksBefore = TOCapabilityHelper.getReversalComboStacks(serverPlayer);
               currentStacks = TOCapabilityHelper.addReversalComboStack(serverPlayer);
               reachedMaxStacks = stacksBefore < ReversalComboManager.getMaxStacks() && currentStacks >= ReversalComboManager.getMaxStacks();
            }

            this.resetReversalCooldown(serverPlayer);
         }

         ReversalEntity reversal = new ReversalEntity(level, false);
         reversal.moveTo(entity.getX(), entity.getY() + (double)(entity.getBbHeight() * 0.5F), entity.getZ());
         reversal.setYRot(entity.getYRot());
         reversal.setXRot(entity.getXRot());
         level.addFreshEntity(reversal);
         this.playSound(entity, (SoundEvent)TravelopticsSounds.REVERSAL_TRIGGER.get());
         this.playSound(entity, (SoundEvent)SoundRegistry.FIRE_DAGGER_PARRY.get());
         if (entity instanceof ServerPlayer serverPlayer) {
            float comboMultiplier = hasNightstalkerBand ? ReversalComboManager.getComboMultiplier(currentStacks) : 1.0F;
            TravelopticsMessages.sendToPlayer(new ReversalOverlayPacket(true, 0.0F, comboMultiplier, currentStacks, hasNightstalkerBand), serverPlayer);
            TravelopticsMessages.sendToPlayer(new ParryEffectPacket(currentStacks, reachedMaxStacks), serverPlayer);
            this.triggerParryShake(serverPlayer, reachedMaxStacks);
         }
      }
   }

   public void triggerDamageReflection(LivingEntity entity, float damage, int amplifier) {
      if (!entity.level().isClientSide) {
         float damageMultiplier = 1.0F + (float)amplifier * 0.1F;
         float comboMultiplier = 1.0F;
         boolean hasNightstalkerBand = false;
         if (entity instanceof ServerPlayer serverPlayer) {
            hasNightstalkerBand = TOCurioUtils.getWearingCurio(entity, (Item)TravelopticsItems.NIGHTSTALKERS_BAND.get());
            if (hasNightstalkerBand) {
               comboMultiplier = TOCapabilityHelper.getReversalComboMultiplier(serverPlayer);
            }

            this.resetReversalCooldown(serverPlayer);
         }

         float totalMultiplier = damageMultiplier * comboMultiplier;
         float adjustedDamage = damage * totalMultiplier;
         Level level = entity.level();
         float radius = 5.0F;
         float distance = 4.5F;
         Vec3 forward = entity.getForward();
         Vec3 hitLocation = entity.position().add(0.0, (double)(entity.getBbHeight() * 0.3F), 0.0).add(forward.scale((double)distance));
         List<Entity> entities = level.getEntities(entity, AABB.ofSize(hitLocation, (double)(radius * 2.0F), (double)radius, (double)(radius * 2.0F)));
         int hitCount = 0;

         for (Entity targetEntity : entities) {
            if (targetEntity instanceof LivingEntity) {
               LivingEntity livingTarget = (LivingEntity)targetEntity;
               if (targetEntity.isAlive() && targetEntity.isPickable()) {
                  Vec3 offsetVector = livingTarget.getBoundingBox().getCenter().subtract(entity.getEyePosition());
                  if (offsetVector.dot(forward) >= 0.0
                     && entity.distanceToSqr(livingTarget) < (double)(radius * radius)
                     && Utils.hasLineOfSight(level, entity.getEyePosition(), livingTarget.getBoundingBox().getCenter(), true)) {
                     DamageSource damageSource = new DamageSource(DamageSources.getHolderFromResource(livingTarget, TravelopticsDamageTypes.REVERSAL), entity);
                     livingTarget.hurt(damageSource, adjustedDamage);
                     hitCount++;
                  }
               }
            }
         }

         int currentStacks = 0;
         boolean reachedMaxStacks = false;
         if (entity instanceof ServerPlayer serverPlayer && hasNightstalkerBand) {
            if (hitCount > 0) {
               int stacksBefore = TOCapabilityHelper.getReversalComboStacks(serverPlayer);
               currentStacks = TOCapabilityHelper.addReversalComboStack(serverPlayer);
               reachedMaxStacks = stacksBefore < ReversalComboManager.getMaxStacks() && currentStacks >= ReversalComboManager.getMaxStacks();
            } else {
               int lostStacks = TOCapabilityHelper.getReversalComboStacks(serverPlayer);
               if (lostStacks > 0) {
                  TOCapabilityHelper.clearReversalComboStacks(serverPlayer);
                  TravelopticsMessages.sendToPlayer(new ReversalOverlayPacket(lostStacks), serverPlayer);
               }
            }
         }

         ReversalEntity reversal = new ReversalEntity(level, false);
         reversal.moveTo(entity.getX(), entity.getY() + (double)(entity.getBbHeight() * 0.5F), entity.getZ());
         reversal.setYRot(entity.getYRot());
         reversal.setXRot(entity.getXRot());
         level.addFreshEntity(reversal);
         this.playSound(entity, (SoundEvent)TravelopticsSounds.REVERSAL_TRIGGER.get());
         this.playSound(entity, (SoundEvent)SoundRegistry.FIRE_DAGGER_PARRY.get());
         if (entity instanceof ServerPlayer serverPlayerx) {
            TravelopticsMessages.sendToPlayer(
               new ReversalOverlayPacket(false, adjustedDamage, totalMultiplier, currentStacks, hasNightstalkerBand), serverPlayerx
            );
            TravelopticsMessages.sendToPlayer(new ParryEffectPacket(currentStacks, reachedMaxStacks), serverPlayerx);
            this.triggerParryShake(serverPlayerx, reachedMaxStacks);
         }
      }
   }

   private void resetReversalCooldown(ServerPlayer player) {
      MagicData magicData = MagicData.getPlayerMagicData(player);
      AbstractSpell reversalSpell = (AbstractSpell)TravelopticsSpells.REVERSAL_SPELL.get();
      magicData.getPlayerCooldowns().removeCooldown(reversalSpell.getSpellId());
      magicData.getPlayerCooldowns().syncToPlayer(player);
   }

   private void playSound(Entity entity, SoundEvent sound) {
      entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), sound, SoundSource.NEUTRAL, 1.0F, 1.0F);
   }

   private void triggerParryShake(ServerPlayer player, boolean reachedMaxStacks) {
      float magnitude = reachedMaxStacks ? 0.1F : 0.08F;
      int duration = reachedMaxStacks ? 5 : 3;
      int fadeOut = reachedMaxStacks ? 3 : 2;
      TOFollowingScreenShakeEntity.createFollowingScreenShake(player.level(), player, 3.0F, magnitude, duration, 0, fadeOut, false);
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return false;
   }
}
