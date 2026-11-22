package com.gametechbc.traveloptics.effects.blackout;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import io.redspace.ironsspellbooks.api.events.ChangeManaEvent;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "traveloptics")
public class BlackoutHandler {
   @SubscribeEvent
   public static void onPlayerCast(SpellPreCastEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide) {
         MobEffectInstance blackoutEffect = player.getEffect(TravelopticsEffects.BLACKOUT);
         if (blackoutEffect != null) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal("Blackout Active: Spells are suppressed!").withStyle(ChatFormatting.RED), true);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.PLAYERS, 0.5F, 1.0F);
         }
      }
   }

   @SubscribeEvent
   public static void onEntityCast(EntityTickEvent.Post event) {
      if (event.getEntity() instanceof AbstractSpellCastingMob caster && !caster.level().isClientSide && caster.hasEffect(TravelopticsEffects.BLACKOUT)) {
         caster.cancelCast();
      }
   }

   @SubscribeEvent
   public static void onPlayerRightClickItem(RightClickItem event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide) {
         MobEffectInstance blackoutEffect = player.getEffect(TravelopticsEffects.BLACKOUT);
         if (blackoutEffect != null) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal("Blackout Active: Cannot use items!").withStyle(ChatFormatting.RED), true);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_STAND_HIT, SoundSource.PLAYERS, 0.5F, 1.0F);
         }
      }
   }

   @SubscribeEvent
   public static void onManaRegen(ChangeManaEvent event) {
      if (event.getEntity().hasEffect(TravelopticsEffects.BLACKOUT)) {
         event.setCanceled(true);
      }
   }
}
