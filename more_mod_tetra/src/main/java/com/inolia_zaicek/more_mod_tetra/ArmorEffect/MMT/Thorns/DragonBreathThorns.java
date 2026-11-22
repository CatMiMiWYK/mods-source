package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT.Thorns;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;

public class DragonBreathThorns {
   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity mob) {
         LivingEntity livingEntity = event.getAttacked();
         float effectLevel = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.dragon_breath_thorns_Effect);
         if (effectLevel > 0.0F) {
            DamageSource DamageType = MMTTickZero.hasSource(livingEntity.level(), DamageTypes.DRAGON_BREATH, livingEntity);
            float atk = (float)livingEntity.getAttributeValue(Attributes.ATTACK_DAMAGE);
            mob.invulnerableTime = 0;
            if (livingEntity instanceof Player player) {
               mob.setLastHurtByPlayer(player);
            }

            mob.hurt(DamageType, atk * effectLevel / 100.0F);
         }
      }
   }
}
