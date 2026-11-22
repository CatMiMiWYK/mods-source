package com.gametechbc.traveloptics.effects.frozen_sight;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "traveloptics")
public class FrozenSightHandler {
   @SubscribeEvent
   public static void onPlayerRightClickItem(RightClickItem event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide) {
         MobEffectInstance frozenSightEffect = player.getEffect(TravelopticsEffects.FROZEN_SIGHT);
         if (frozenSightEffect != null) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal("Wait till it ends!").withStyle(ChatFormatting.RED), true);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.PLAYERS, 0.5F, 1.0F);
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerCast(SpellPreCastEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide) {
         MobEffectInstance frozenSightEffect = player.getEffect(TravelopticsEffects.FROZEN_SIGHT);
         if (frozenSightEffect != null) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal("Wait till it ends!").withStyle(ChatFormatting.RED), true);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.PLAYERS, 0.5F, 1.0F);
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      MobEffectInstance effectInstance = player.getEffect(TravelopticsEffects.FROZEN_SIGHT);
      if (effectInstance != null) {
         player.setOnGround(true);
         player.setJumping(false);
      }
   }
}
