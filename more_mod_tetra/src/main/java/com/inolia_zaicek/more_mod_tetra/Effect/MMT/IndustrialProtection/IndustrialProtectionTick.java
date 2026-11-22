package com.inolia_zaicek.more_mod_tetra.Effect.MMT.IndustrialProtection;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.items.modular.IModularItem;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class IndustrialProtectionTick {
   @SubscribeEvent
   public static void tick(PlayerTickEvent.Post event) {
      Player player = event.getEntity();
      ItemStack mainHandItem = player.getMainHandItem();
      ItemStack offhandItem = player.getOffhandItem();
      int effectLevel = 0;
      if (mainHandItem.getItem() instanceof IModularItem item) {
         float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.industrialProtectionEffect);
         if (mainEffectLevel > 0.0F) {
            effectLevel = (int)((float)effectLevel + mainEffectLevel);
         }
      }

      if (offhandItem.getItem() instanceof IModularItem itemx) {
         float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.industrialProtectionEffect);
         if (offEffectLevel > 0.0F) {
            effectLevel += (int)offEffectLevel;
         }
      }

      if (effectLevel > 0 && player.level().getGameTime() % 10L == 0L && !player.hasEffect(MMTEffectsRegister.UnIndustrialProtection)) {
         player.addEffect(new MobEffectInstance(MMTEffectsRegister.IndustrialProtection, 100, effectLevel - 1));
      }
   }
}
