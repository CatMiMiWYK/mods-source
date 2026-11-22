package com.inolia_zaicek.more_mod_tetra.Event;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent.Result;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.List;
import java.util.Objects;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class MMTDamageCalculate {
   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(LivingIncomingDamageEvent event) {
      LivingEntity attacker;
      if (event.getSource().getEntity() instanceof LivingEntity entity) {
         attacker = entity;
      } else {
         if (!(event.getSource().getDirectEntity() instanceof LivingEntity entity)) {
            return;
         }

         attacker = entity;
      }

      LivingEntity attacked = event.getEntity();
      EffectLevelEvent effectLevel = new EffectLevelEvent(attacker, attacked, event);
      NeoForge.EVENT_BUS.post(effectLevel);
      Result result = effectLevel.getResult();
      if (Objects.requireNonNull(result) == Result.DENY) {
         event.setAmount(0.0F);
      } else {
         float fixedDamage = effectLevel.getFixedDamage();
         List<Float> independentMulti = effectLevel.getIndependentMulti();
         float normalMulti = effectLevel.getNormalMulti();
         float originalDamage = event.getAmount();
         float newDamage = (originalDamage + fixedDamage) * (normalMulti + 1.0F);

         for (Float multi : independentMulti) {
            newDamage *= multi;
         }

         float diamondGuard = (float)MMTEffectHelper.getInstance().getAllEffectLevel(attacked, EffectGuiStats.diamond_guard_Effect);
         if (diamondGuard > 0.0F) {
            if (diamondGuard > 80.0F) {
               diamondGuard = 80.0F;
            }

            float mhp = attacked.getMaxHealth();
            float damage = event.getAmount();
            float maxAmount = mhp * (1.0F - diamondGuard / 100.0F);
            if (damage > maxAmount) {
               event.setAmount(maxAmount);
            }
         } else {
            event.setAmount(Math.max(newDamage, 0.0F));
         }
      }
   }

   @SubscribeEvent
   public static void onLivingDamage(LivingDamageEvent.Pre event) {
      LivingEntity attacked = event.getEntity();
      float diamondGuard = (float)MMTEffectHelper.getInstance().getAllEffectLevel(attacked, EffectGuiStats.diamond_guard_Effect);
      if (diamondGuard > 0.0F) {
         if (diamondGuard > 80.0F) {
            diamondGuard = 80.0F;
         }

         float mhp = attacked.getMaxHealth();
         float damage = event.getNewDamage();
         float maxAmount = mhp * (1.0F - diamondGuard / 100.0F);
         if (damage > maxAmount) {
            event.setNewDamage(maxAmount);
         }
      }
   }
}
