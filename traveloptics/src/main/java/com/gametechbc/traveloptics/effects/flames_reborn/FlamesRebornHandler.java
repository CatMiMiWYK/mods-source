package com.gametechbc.traveloptics.effects.flames_reborn;

import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.particle.SphereParticleManager;
import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics"
)
public class FlamesRebornHandler {
   @SubscribeEvent
   public static void onEntityDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && player.hasEffect(TravelopticsEffects.FLAMES_REBORN)) {
         FlamesRebornHandler.RecordedPosition anchor = TOCapabilityHelper.getFlamesRebornAnchor(player);
         boolean canRevive = anchor != null && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY);
         if (canRevive) {
            event.setCanceled(true);
            player.setHealth(anchor.health());
         }

         if (!canRevive) {
            TOCapabilityHelper.clearFlamesRebornAnchor(player);
         }

         player.removeEffect(TravelopticsEffects.FLAMES_REBORN);
      }
   }

   @SubscribeEvent
   public static void onEffectAdded(Added event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getEffectInstance().getEffect() == TravelopticsEffects.FLAMES_REBORN.get()) {
         TOCapabilityHelper.recordFlamesRebornAnchor(player);
      }
   }

   @SubscribeEvent
   public static void onEffectRemoved(Remove event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getEffect() == TravelopticsEffects.FLAMES_REBORN.get()) {
         handleEffectEnd(player);
      }
   }

   @SubscribeEvent
   public static void onEffectExpired(Expired event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getEffectInstance().getEffect() == TravelopticsEffects.FLAMES_REBORN.get()) {
         handleEffectEnd(player);
      }
   }

   private static void handleEffectEnd(ServerPlayer player) {
      FlamesRebornHandler.RecordedPosition anchor = TOCapabilityHelper.getFlamesRebornAnchor(player);
      TOCapabilityHelper.clearFlamesRebornAnchor(player);
      if (anchor != null && !player.isDeadOrDying() && !player.isRemoved()) {
         SphereParticleManager.spawnParticles(player.level(), player, 35, ParticleHelper.FIRE, ParticleDirection.INWARD, 3.0);
         ServerLevel targetLevel = player.server.getLevel(anchor.dimension());
         if (targetLevel != null) {
            player.teleportTo(
               targetLevel, anchor.position().x, anchor.position().y, anchor.position().z, player.getYRot(), player.getXRot()
            );
         }

         player.setHealth(anchor.health());
         player.clearFire();
         player.hurtTime = 0;
         SphereParticleManager.spawnParticles(player.level(), player, 50, ParticleHelper.FIRE, ParticleDirection.OUTWARD, 3.0);
         player.level().playSound(null, player, (SoundEvent)TravelopticsSounds.FLAMES_REBORN_REVIVE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
         CameraShakeManager.addCameraShake(new CameraShakeData(player.level(), 15, player.position(), 15.0F));
         String[] messages = new String[]{
            "quote.traveloptics.flames_reborn_revive_1",
            "quote.traveloptics.flames_reborn_revive_2",
            "quote.traveloptics.flames_reborn_revive_3",
            "quote.traveloptics.flames_reborn_revive_4",
            "quote.traveloptics.flames_reborn_revive_5",
            "quote.traveloptics.flames_reborn_revive_6"
         };
         String selectedMessage = messages[player.getRandom().nextInt(messages.length)];
         player.displayClientMessage(Component.translatable(selectedMessage).withStyle(style -> style.withColor(16766783)), true);
      }
   }

   public static record RecordedPosition(Vec3 position, ResourceKey<Level> dimension, float health) {
   }
}
