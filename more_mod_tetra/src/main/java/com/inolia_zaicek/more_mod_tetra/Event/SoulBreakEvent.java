package com.inolia_zaicek.more_mod_tetra.Event;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Added;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "more_mod_tetra",
   bus = Bus.GAME
)
public class SoulBreakEvent {
   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void buffOut(Expired event) {
      MobEffectInstance expiredInstance = event.getEffectInstance();
      if (expiredInstance != null) {
         Holder<MobEffect> expiredEffect = expiredInstance.getEffect();
         LivingEntity livingEntity = (LivingEntity)event.getEntity();
         if (expiredEffect.value() == MMTEffectsRegister.SoulBreak.get()) {
            CompoundTag persistentData = livingEntity.getPersistentData();
            persistentData.putBoolean("NoAI", false);
            if (livingEntity instanceof Mob mob) {
               mob.setNoAi(false);
            }
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void buffOut(Remove event) {
      MobEffectInstance expiredInstance = event.getEffectInstance();
      if (expiredInstance != null) {
         Holder<MobEffect> expiredEffect = expiredInstance.getEffect();
         LivingEntity livingEntity = (LivingEntity)event.getEntity();
         if (expiredEffect.value() == MMTEffectsRegister.SoulBreak.get()) {
            CompoundTag persistentData = livingEntity.getPersistentData();
            persistentData.putBoolean("NoAI", false);
            if (livingEntity instanceof Mob mob) {
               mob.setNoAi(false);
            }
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void buffGet(Added event) {
      MobEffectInstance expiredInstance = event.getEffectInstance();
      Holder<MobEffect> expiredEffect = expiredInstance.getEffect();
      LivingEntity livingEntity = (LivingEntity)event.getEntity();
      if (expiredEffect.value() == MMTEffectsRegister.SoulBreak.get()) {
         CompoundTag persistentData = livingEntity.getPersistentData();
         persistentData.putBoolean("NoAI", true);
         if (livingEntity instanceof Mob mob) {
            mob.setNoAi(true);
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity livingEntity = (LivingEntity)event.getEntity();
      if (livingEntity.hasEffect(MMTEffectsRegister.SoulBreak)) {
         CompoundTag persistentData = livingEntity.getPersistentData();
         persistentData.putBoolean("NoAI", true);
         if (livingEntity instanceof Mob mob) {
            mob.setNoAi(true);
         }
      }
   }
}
