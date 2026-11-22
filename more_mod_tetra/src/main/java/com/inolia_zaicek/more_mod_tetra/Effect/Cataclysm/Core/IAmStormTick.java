package com.inolia_zaicek.more_mod_tetra.Effect.Cataclysm.Core;
import net.minecraft.core.Holder;

import com.github.L_Ender.cataclysm.init.ModEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.Map;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class IAmStormTick {
   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity livingEntity = (LivingEntity) event.getEntity();
      if (ModList.get().isLoaded("cataclysm")) {
         float effectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.iAmStormEffect);
         if (effectLevel > 0.0F && livingEntity.level().getGameTime() % 20L == 0L) {
            for (Mob mobs : MMTUtil.mobList(7.0, livingEntity)) {
               if (mobs != null) {
                  if (mobs instanceof OwnableEntity) {
                     OwnableEntity ownableEntity = (OwnableEntity)mobs;
                     if (ownableEntity.getOwner() instanceof Player) {
                        continue;
                     }
                  }

                  Map<Holder<MobEffect>, MobEffectInstance> map = mobs.getActiveEffectsMap();
                  if (mobs.hasEffect(ModEffect.EFFECTWETNESS)) {
                     int buffLevel = mobs.getEffect(ModEffect.EFFECTWETNESS).getAmplifier();
                     map.put(
                        ModEffect.EFFECTWETNESS,
                        new MobEffectInstance(ModEffect.EFFECTWETNESS, 200, Math.min(9, buffLevel + 1))
                     );
                  } else {
                     map.put(ModEffect.EFFECTWETNESS, new MobEffectInstance(ModEffect.EFFECTWETNESS, 200, 0));
                  }
               }
            }
         }
      }
   }
}
