package com.inolia_zaicek.more_mod_tetra.ArmorEffect.Cataclysm;
import net.minecraft.core.Holder;

import com.github.L_Ender.cataclysm.init.ModEffect;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.Map;
import java.util.Random;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent.Result;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class CursiumSuit {
   @SubscribeEvent
   public static void effectLevel(EffectLevelEvent event) {
      LivingEntity livingEntity = event.getAttacker();
      int legsArmorEffectLevel = MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.cursium_legs_Effect);
      int legsArmorEffectLevel1 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.cursium_legs_Effect);
      int feetArmorEffectLevel = MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.cursium_feet_Effect);
      if (legsArmorEffectLevel + legsArmorEffectLevel1 > 0) {
         Random random = new Random();
         float chance = (float)(legsArmorEffectLevel + legsArmorEffectLevel1);
         if (event.hurtEvent.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            chance *= 2.0F;
         }

         if ((float)random.nextInt(100) <= chance) {
            event.setResult(Result.DENY);
         }
      }

      if (feetArmorEffectLevel > 0 && event.hurtEvent.getSource().is(DamageTypeTags.IS_FALL)) {
         if (feetArmorEffectLevel >= 100) {
            event.setResult(Result.DENY);
         } else {
            event.addNormalMulti(-((float)feetArmorEffectLevel) / 100.0F);
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void LivingDeathVampire(LivingDeathEvent event) {
      if (event.getEntity() != null) {
         LivingEntity livingEntity = (LivingEntity) event.getEntity();
         int chestArmorEffectLevel = MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.cursium_chest_Effect);
         if (chestArmorEffectLevel > 0 && !event.getEntity().hasEffect(ModEffect.EFFECTGHOST_SICKNESS)) {
            livingEntity.setHealth(5.0F);
            livingEntity.addEffect(new MobEffectInstance(ModEffect.EFFECTGHOST_SICKNESS, 3600, 0, true, true));
            livingEntity.addEffect(new MobEffectInstance(ModEffect.EFFECTGHOST_FORM, chestArmorEffectLevel * 20, 0, true, true));
            livingEntity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, chestArmorEffectLevel * 20, 0, true, true));
            livingEntity.deathTime = -2;
            livingEntity.isAlive();
            livingEntity.invulnerableTime = 10;
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity livingEntity = (LivingEntity) event.getEntity();
      int headArmorEffectLevel = MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(livingEntity, EffectGuiStats.cursium_head_Effect);
      if (headArmorEffectLevel > 0 && livingEntity.level().getGameTime() % 10L == 0L) {
         for (Mob mobs : MMTUtil.mobList((double)(headArmorEffectLevel * 2 - 1), livingEntity)) {
            if (mobs != null) {
               if (mobs instanceof OwnableEntity) {
                  OwnableEntity ownableEntity = (OwnableEntity)mobs;
                  if (ownableEntity.getOwner() instanceof Player) {
                     continue;
                  }
               }

               Map<Holder<MobEffect>, MobEffectInstance> maps = mobs.getActiveEffectsMap();
               mobs.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 1, true, true, true));
               maps.put(MobEffects.GLOWING, new MobEffectInstance(MobEffects.GLOWING, 160, 1));
            }
         }
      }
   }
}
