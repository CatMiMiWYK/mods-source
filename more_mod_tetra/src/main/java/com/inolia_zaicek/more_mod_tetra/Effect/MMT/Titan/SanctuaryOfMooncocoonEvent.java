package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.items.modular.IModularItem;

@EventBusSubscriber(
   modid = "more_mod_tetra",
   bus = Bus.GAME
)
public class SanctuaryOfMooncocoonEvent {
   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void LivingDeathVampire(LivingDeathEvent event) {
      if (event.getEntity() != null) {
         LivingEntity player = event.getEntity();
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         int effectLevel = 0;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.sanctuaryOfMooncocoonEffect);
            if (mainEffectLevel > 0.0F) {
               effectLevel = (int)((float)effectLevel + mainEffectLevel);
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.sanctuaryOfMooncocoonEffect);
            if (offEffectLevel > 0.0F) {
               effectLevel += (int)offEffectLevel;
            }
         }

         if (effectLevel > 0 && !player.hasEffect(MMTEffectsRegister.SanctuaryOfMooncocoon)) {
            player.setHealth(player.getMaxHealth() * (float)effectLevel / 100.0F);
            player.addEffect(new MobEffectInstance(MMTEffectsRegister.SanctuaryOfMooncocoon, 200, 0, true, true));
            player.addEffect(new MobEffectInstance(MMTEffectsRegister.SanctuaryOfMooncocoonCooldown, 6000, 0, true, true));
            player.deathTime = -2;
            player.isAlive();
            player.invulnerableTime = 10;
            event.setCanceled(true);
         }
      }
   }
}
