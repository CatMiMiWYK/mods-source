package com.inolia_zaicek.more_mod_tetra.ArmorEffect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;

public class ArmorSturdyAndTenacity {
   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void hurt(LivingIncomingDamageEvent event) {
      LivingEntity attacked = event.getEntity();
      float percentage = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(attacked, EffectGuiStats.armor_tenacity_Effect);
      float fixedValue = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(attacked, EffectGuiStats.armor_sturdy_Effect);
      if (percentage > 0.0F || fixedValue > 0.0F) {
         event.setAmount((event.getAmount() - fixedValue) * (1.0F - percentage / 100.0F));
      }

      float effectLevel = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(attacked, EffectGuiStats.etheriumGuardEffect);
      if (effectLevel > 0.0F && attacked.getHealth() <= attacked.getMaxHealth() / 2.0F) {
         event.setAmount(event.getAmount() * (1.0F - effectLevel / 100.0F));
      }

      float allEffectLevel = (float)MMTEffectHelper.getInstance().getAllEffectLevel(attacked, EffectGuiStats.flawless_protection_Effect);
      if (allEffectLevel > 0.0F) {
         event.setAmount(event.getAmount() * (1.0F - allEffectLevel / 100.0F));
      }

      if (event.getSource().getEntity() instanceof LivingEntity mob) {
         float undead = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(attacked, EffectGuiStats.undead_protection_Effect);
         float arthropods = (float)MMTEffectHelper.getInstance().getAllArmorSumEffectLevel(attacked, EffectGuiStats.arthropods_protection_Effect);
         if (undead > 0.0F && mob.getType().is(EntityTypeTags.UNDEAD)) {
            event.setAmount(event.getAmount() * (1.0F - undead / 100.0F));
         }

         if (arthropods > 0.0F && mob.getType().is(EntityTypeTags.ARTHROPOD)) {
            event.setAmount(event.getAmount() * (1.0F - arthropods / 100.0F));
         }
      }

      if (event.getSource().getEntity() instanceof Warden) {
         float wardenKillerEffect = MMTEffectHelper.getInstance().getAllEffectEfficiency(attacked, EffectGuiStats.warden_killer_Effect);
         if (effectLevel > 0.0F) {
            event.setAmount(event.getAmount() * (1.0F - wardenKillerEffect / 100.0F));
         }
      }

      int etheriumGuardEffectLevel = MMTEffectHelper.getInstance().getMainOffHandSumEffectLevel(attacked, EffectGuiStats.etheriumGuardEffect);
      float hp = attacked.getHealth();
      float mhp = attacked.getMaxHealth();
      float finish = hp / mhp;
      if (etheriumGuardEffectLevel > 0 && finish <= 0.5F) {
         float number = Math.min(0.75F, (float)etheriumGuardEffectLevel / 100.0F);
         event.setAmount(event.getAmount() * (1.0F - number));
      }

      if (attacked instanceof Player player && !(event.getSource().getEntity() instanceof Player)) {
         int reverseMirrorEffectLevel = MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(player, EffectGuiStats.reverseMirrorEffect);
         if (reverseMirrorEffectLevel > 1 && event.getSource().is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            event.setAmount(event.getAmount() * (1.0F - (float)reverseMirrorEffectLevel * 0.1F));
         }
      }

      float curiosFeatherFallingEffectLevel = (float)MMTCuriosHelper.getInstance().getCuriosEffectMaxLevel(attacked, EffectGuiStats.curiosFeatherFallingEffect);
      if (curiosFeatherFallingEffectLevel > 0.0F && event.getSource().is(DamageTypeTags.IS_FALL)) {
         event.setAmount(event.getAmount() * (1.0F - curiosFeatherFallingEffectLevel / 100.0F));
      }
   }
}
