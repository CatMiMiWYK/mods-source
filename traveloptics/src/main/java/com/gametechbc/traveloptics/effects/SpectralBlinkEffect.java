package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.network.SpectralBlinkActivationPacket;
import com.gametechbc.traveloptics.network.SpectralBlinkTeleportPacket;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class SpectralBlinkEffect extends MobEffect {
   private static final double TARGETING_FORGIVENESS = 1.2;
   private static final int MAX_DURATION = 60;

   public SpectralBlinkEffect() {
      super(MobEffectCategory.BENEFICIAL, 16777215);
   }

   public boolean applyEffectTick(LivingEntity entity, int amplifier) {
      Level world = entity.level();
      MobEffectInstance effectInstance = entity.getEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
      if (effectInstance != null) {
         int duration = effectInstance.getDuration();
         int level = amplifier + 1;
         double range = 1.0 + (double)level;
         if (duration == 60) {
            world.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_CHARGE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         }

         if (duration > 60) {
            entity.removeEffect(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this));
            entity.addEffect(new MobEffectInstance(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.wrapAsHolder(this), 60, amplifier, false, true));
         } else {
            if (duration % 2 == 0 && entity instanceof Player player) {
               this.notifyCurrentTarget(player, range, world);
            }

            if (duration % 5 == 0) {
               for (Entity nearbyEntity : world.getEntities(entity, entity.getBoundingBox().inflate(range))) {
                  if (nearbyEntity instanceof LivingEntity) {
                     LivingEntity livingEntity = (LivingEntity)nearbyEntity;
                     if (nearbyEntity != entity) {
                        livingEntity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 10, 0, false, false));
                     }
                  }
               }
            }

            if (duration == 1) {
               this.handleBlinkLogic(entity, amplifier, range, world);
            }
         }
      }
      return true;
   }

   private void handleBlinkLogic(LivingEntity entity, int amplifier, double range, Level world) {
      boolean hasSpectralShift = TOCurioUtils.getWearingCurio(entity, (Item)TravelopticsItems.AMULET_OF_SPECTRAL_SHIFT.get());
      boolean teleportTargetToPlayer = entity.isCrouching() && hasSpectralShift;
      this.executeTeleport(entity, range, world, teleportTargetToPlayer);
   }

   private void executeTeleport(LivingEntity entity, double range, Level world, boolean teleportTargetToPlayer) {
      EntityHitResult hitResult = this.findTargetEntity(entity, range, world);
      if (hitResult != null && hitResult.getType() == Type.ENTITY) {
         Entity targetEntity = hitResult.getEntity();
         if (this.isBlacklisted(targetEntity, teleportTargetToPlayer)) {
            this.handleBlacklistNotification(entity, targetEntity, teleportTargetToPlayer);
            return;
         }

         if (teleportTargetToPlayer) {
            Vec3 playerPos = entity.position();
            targetEntity.teleportTo(playerPos.x, playerPos.y, playerPos.z);
            this.notifyTeleport(entity, targetEntity, true);
         } else {
            Vec3 targetPos = targetEntity.position();
            entity.teleportTo(targetPos.x, targetPos.y, targetPos.z);
            this.notifyTeleport(entity, targetEntity, false);
         }

         this.playSuccessEffects(world, entity);
      } else {
         this.playFailedBlinkPostEffects(world, entity);
      }
   }

   private EntityHitResult findTargetEntity(LivingEntity entity, double range, Level world) {
      Vec3 startVec = entity.getEyePosition(1.0F);
      Vec3 viewVec = entity.getLookAngle();
      Vec3 endVec = startVec.add(viewVec.scale(range));
      AABB boundingBox = entity.getBoundingBox().expandTowards(viewVec.scale(range)).inflate(1.0);
      return this.getForgivingEntityHitResult(world, entity, startVec, endVec, boundingBox);
   }

   private boolean isBlacklisted(Entity target, boolean isSpectralShift) {
      return isSpectralShift
         ? target.getType().is(TravelopticsTags.SPECTRAL_SHIFT_BLACKLIST)
         : target.getType().is(TravelopticsTags.SPECTRAL_BLINK_BLACKLIST);
   }

   private void handleBlacklistNotification(LivingEntity entity, Entity target, boolean isSpectralShift) {
      if (entity instanceof Player player) {
         String messageKey = isSpectralShift
            ? "effect.traveloptics.spectral_blink.cannot_teleport_entity"
            : "effect.traveloptics.spectral_blink.cannot_teleport_to";
         player.displayClientMessage(Component.translatable(messageKey, new Object[]{target.getName()}).withStyle(ChatFormatting.RED), true);
      }
   }

   private void notifyTeleport(LivingEntity entity, Entity target, boolean teleportedToPlayer) {
      if (entity instanceof Player player) {
         if (teleportedToPlayer) {
            player.displayClientMessage(Component.translatable("effect.traveloptics.spectral_blink.entity_teleported", new Object[]{target.getName()}), true);
         } else {
            player.displayClientMessage(Component.translatable("effect.traveloptics.spectral_blink.success", new Object[]{target.getName()}), true);
         }
      }
   }

   private void notifyCurrentTarget(Player player, double range, Level world) {
      EntityHitResult hitResult = this.findTargetEntity(player, range, world);
      if (hitResult != null && hitResult.getType() == Type.ENTITY) {
         Entity targetEntity = hitResult.getEntity();
         boolean hasSpectralShift = TOCurioUtils.getWearingCurio(player, (Item)TravelopticsItems.AMULET_OF_SPECTRAL_SHIFT.get());
         boolean isCrouching = player.isCrouching();
         boolean isBlacklisted = this.isBlacklisted(targetEntity, isCrouching && hasSpectralShift);
         if (isBlacklisted) {
            player.displayClientMessage(
               Component.translatable("effect.traveloptics.spectral_blink.target_blacklisted", new Object[]{targetEntity.getName()}).withStyle(ChatFormatting.RED),
               true
            );
         } else if (isCrouching && hasSpectralShift) {
            player.displayClientMessage(
               Component.translatable("effect.traveloptics.spectral_blink.targeting_pull", new Object[]{targetEntity.getName()}).withStyle(ChatFormatting.AQUA),
               true
            );
         } else {
            player.displayClientMessage(
               Component.translatable("effect.traveloptics.spectral_blink.targeting", new Object[]{targetEntity.getName()}).withStyle(ChatFormatting.GREEN), true
            );
         }
      }
   }

   private void playSuccessEffects(Level world, LivingEntity entity) {
      world.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_SUCCESS.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      if (entity instanceof ServerPlayer serverPlayer) {
         TravelopticsMessages.sendToPlayer(new SpectralBlinkTeleportPacket(), serverPlayer);
      }
   }

   private void playFailedBlinkPostEffects(Level world, Entity entity) {
      world.playSound(null, entity.blockPosition(), (SoundEvent)TravelopticsSounds.SPECTRAL_BLINK_FAILED.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
      if (entity instanceof Player player) {
         player.displayClientMessage(Component.translatable("effect.traveloptics.spectral_blink.missed").withStyle(ChatFormatting.RED), true);
      }

      if (entity instanceof ServerPlayer serverPlayer) {
         TravelopticsMessages.sendToPlayer(new SpectralBlinkActivationPacket(), serverPlayer);
      }
   }

   public boolean isDurationEffectTick(int duration, int amplifier) {
      return true;
   }

   private EntityHitResult getForgivingEntityHitResult(Level world, LivingEntity entity, Vec3 startVec, Vec3 endVec, AABB boundingBox) {
      EntityHitResult bestResult = null;
      double closestDistance = Double.MAX_VALUE;

      for (Entity targetEntity : world.getEntities(entity, boundingBox, e -> !e.isSpectator() && e.isPickable())) {
         AABB entityBoundingBox = targetEntity.getBoundingBox().inflate((double)targetEntity.getPickRadius() + 1.2);
         if (entityBoundingBox.clip(startVec, endVec).isPresent()) {
            double distance = startVec.distanceTo(targetEntity.getBoundingBox().getCenter());
            if (distance < closestDistance) {
               closestDistance = distance;
               bestResult = new EntityHitResult(targetEntity);
            }
         }
      }

      return bestResult;
   }
}
