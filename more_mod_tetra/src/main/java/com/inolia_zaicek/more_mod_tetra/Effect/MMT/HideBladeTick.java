package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class HideBladeTick {
   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity player = (LivingEntity)event.getEntity();
      int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.hideBladeEffect);
      if (effectLevel > 0 && player.level().getGameTime() % 20L == 0L) {
         if (player.hasEffect(MMTEffectsRegister.HideBlade)) {
            int buffLevel = player.getEffect(MMTEffectsRegister.HideBlade).getAmplifier();
            if (buffLevel < 5) {
               player.addEffect(new MobEffectInstance(MMTEffectsRegister.HideBlade, 200, buffLevel + 1, true, true, true));
            } else {
               player.addEffect(new MobEffectInstance(MMTEffectsRegister.HideBlade, 200, 5, true, true, true));
               player.addEffect(new MobEffectInstance(MMTEffectsRegister.HideBladeMax, 1200, 0, true, true, true));
            }
         } else {
            player.addEffect(new MobEffectInstance(MMTEffectsRegister.HideBlade, 200, 0, true, true, true));
         }
      }
   }
}
