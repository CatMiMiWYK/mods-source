package com.gametechbc.traveloptics.effects.casting;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = "traveloptics")
public class CastingHandler {
   @SubscribeEvent
   public static void onPlayerCast(SpellPreCastEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide) {
         MobEffectInstance blackoutEffect = player.getEffect(TravelopticsEffects.CASTING);
         if (blackoutEffect != null) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("effect.traveloptics.casting.warning").withStyle(ChatFormatting.RED), true);
         }
      }
   }

   @SubscribeEvent
   public static void onEntityCast(EntityTickEvent.Post event) {
      if (event.getEntity() instanceof AbstractSpellCastingMob caster && !caster.level().isClientSide && caster.hasEffect(TravelopticsEffects.CASTING)) {
         caster.cancelCast();
      }
   }

   @SubscribeEvent
   public static void onPlayerRightClickItem(RightClickItem event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide) {
         MobEffectInstance blackoutEffect = player.getEffect(TravelopticsEffects.CASTING);
         if (blackoutEffect != null) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("effect.traveloptics.casting.warning").withStyle(ChatFormatting.RED), true);
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerRightClickBlock(RightClickBlock event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide) {
         MobEffectInstance blackoutEffect = player.getEffect(TravelopticsEffects.CASTING);
         if (blackoutEffect != null) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("effect.traveloptics.casting.warning").withStyle(ChatFormatting.RED), true);
         }
      }
   }
}
