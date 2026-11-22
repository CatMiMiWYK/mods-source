package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.List;
import java.util.Random;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public class Orders {
   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(EffectLevelEvent event) {
      if (event.getAttacker() instanceof OwnableEntity ownableEntity
         && ownableEntity.getOwnerUUID() != null
         && ownableEntity instanceof LivingEntity livingEntity
         && ownableEntity.getOwner() != event.getAttacked()) {
         List<Mob> mobList = MMTUtil.mobList(13.0, livingEntity);
         List<Player> playerList = MMTUtil.PlayerList(13.0, livingEntity);
         float level1 = 0.0F;
         float level2 = 0.0F;

         for (Mob mobs : mobList) {
            level1 = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(mobs, EffectGuiStats.orders_Effect);
            level1 += (float)MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(mobs, EffectGuiStats.orders_Effect);
         }

         for (Player player : playerList) {
            level2 = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.orders_Effect);
            level2 += (float)MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.orders_Effect);
         }

         float finish = Math.max(level1, level2);
         if (finish > 0.0F) {
            event.addNormalMulti(finish / 100.0F);
         }
      }

      LivingEntity attacker = event.getAttacker();
      float effectLevel = (float)Math.max(
         MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(attacker, EffectGuiStats.pure_Effect),
         MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.pure_Effect)
      );
      float effectEfficiency = Math.max(
         MMTCuriosHelper.getInstance().getCuriosEffectMaxEfficiency(attacker, EffectGuiStats.pure_Effect),
         MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacker, EffectGuiStats.pure_Effect)
      );
      float time = (float)attacker.getPersistentData().getInt("more_mod_tetra:pure") / 40.0F;
      float number = 0.0F;
      if (effectLevel > 0.0F && effectEfficiency > 0.0F) {
         attacker.addEffect(new MobEffectInstance(MMTEffectsRegister.Pure, 200, 0));
         Random random = new Random();
         if (time > 0.0F) {
            number += time / 5.0F * effectLevel / 100.0F;
         }

         if (time > 2.0F && (float)random.nextInt(100) <= effectEfficiency) {
            number *= 1.5F;
         }

         if (number > 0.0F) {
            event.addNormalMulti(number);
         }
      }
   }
}
