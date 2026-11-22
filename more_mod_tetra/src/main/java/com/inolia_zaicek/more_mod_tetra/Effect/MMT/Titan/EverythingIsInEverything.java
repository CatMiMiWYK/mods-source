package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.Holder;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.Map;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class EverythingIsInEverything {
   private static final String damage_buffering_Number_NBT = "more_mod_tetra:damage_buffering_number";

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.everythingIsInEverythingEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.everything_is_in_everything.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.everything_is_in_everything.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void evenas1t(LivingExperienceDropEvent event) {
      Player player = event.getAttackingPlayer();
      if (player != null && event.getEntity() != null) {
         float number = 1.0F;
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.everythingIsInEverythingEffect);
         if (effectLevel > 0) {
            number += (float)effectLevel / 100.0F;
         }

         event.setDroppedExperience((int)((float)event.getDroppedExperience() * (1.0F + number / 100.0F) + 1.0F));
      }
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.getAttacker() instanceof Player player) {
         int experienceLevel = player.experienceLevel;
         int effectLevel1 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.experience_edge_Effect);
         int effectEfficiency1 = (int)MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(player, EffectGuiStats.experience_edge_Effect);
         if (effectLevel1 > 0 && experienceLevel > 0) {
            if (experienceLevel < effectEfficiency1) {
               event.addNormalMulti((float)(effectLevel1 / 100) * ((float)experienceLevel / (float)effectEfficiency1));
            } else {
               event.addNormalMulti((float)effectLevel1 / 100.0F);
            }
         }

         int effectLevel2 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.enchanting_edge_Effect);
         int effectEfficiency2 = (int)MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(player, EffectGuiStats.enchanting_edge_Effect);
         int enchantmentsAmount = MMTUtil.getTotalEnchantmentsAmount(player);
         if (effectLevel2 > 0 && enchantmentsAmount > 0) {
            if (enchantmentsAmount < effectEfficiency2) {
               event.addNormalMulti((float)(effectLevel2 / 200) * ((float)experienceLevel / (float)effectEfficiency2));
            } else {
               event.addNormalMulti((float)effectLevel2 / 200.0F);
            }
         }
      }

      if (event.hurtEvent.getAmount() > 0.0F && !event.hurtEvent.getSource().is(MMTTickZero.TRUEDAMAGE)) {
         LivingEntity attacked = event.getAttacked();
         int effectLevel1x = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacked, EffectGuiStats.damage_buffering_Effect);
         int effectLevel2 = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(attacked, EffectGuiStats.damage_buffering_Effect);
         float effectEfficiency1x = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacked, EffectGuiStats.damage_buffering_Effect);
         float effectEfficiency2 = MMTCuriosHelper.getInstance().getCuriosEffectMaxEfficiency(attacked, EffectGuiStats.damage_buffering_Effect);
         int effectLevel = Math.max(effectLevel1x, effectLevel2);
         float effectEfficiency = Math.max(effectEfficiency1x, effectEfficiency2);
         if (effectLevel > 0 && effectEfficiency > 0.0F) {
            float number = (float)effectLevel / 100.0F;
            int time = (int)(effectEfficiency + 1.0F) * 20 + 1;
            event.addNormalMulti(-((float)effectLevel) / 100.0F);
            int bufferingDamage = (int)(event.hurtEvent.getAmount() * number * 100.0F);
            CompoundTag compoundTag = attacked.getPersistentData();
            int bufferingDamageNumber = compoundTag.getInt("more_mod_tetra:damage_buffering_number");
            compoundTag.putInt("more_mod_tetra:damage_buffering_number", bufferingDamageNumber + bufferingDamage);
            Map<Holder<MobEffect>, MobEffectInstance> map = attacked.getActiveEffectsMap();
            map.put(MMTEffectsRegister.DamageBuffering, new MobEffectInstance(MMTEffectsRegister.DamageBuffering, time, 0));
         }
      }
   }

   @SubscribeEvent
   public static void tick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof LivingEntity)) {
         return;
      }
      LivingEntity livingEntity = (LivingEntity)event.getEntity();
      if (livingEntity.hasEffect(MMTEffectsRegister.DamageBuffering) && livingEntity.level().getGameTime() % 20L == 0L) {
         CompoundTag compoundTag = livingEntity.getPersistentData();
         int bufferingDamageNumber = compoundTag.getInt("more_mod_tetra:damage_buffering_number");
         float damage = (float)bufferingDamageNumber
            / (float)(20 * Objects.requireNonNull(livingEntity.getEffect(MMTEffectsRegister.DamageBuffering)).getDuration() * 100);
         DamageSource DamageType = MMTTickZero.source(livingEntity.level(), MMTTickZero.TRUEDAMAGE);
         livingEntity.hurt(DamageType, damage);
         if ((float)bufferingDamageNumber - damage * 100.0F > 0.0F) {
            compoundTag.putInt("more_mod_tetra:damage_buffering_number", (int)((float)bufferingDamageNumber - damage * 100.0F));
         } else {
            compoundTag.putInt("more_mod_tetra:damage_buffering_number", 0);
         }
      }
   }
}
