package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Edge;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class FireCombo {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.fireComboEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.fire_combo.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.fire_combo.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(LivingIncomingDamageEvent event) {
      if (MMTDamageSourceHelper.isMeleeAttack(event.getSource()) && event.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getEntity();
         if (player.getPersistentData().getInt("more_mod_tetra:attack_combo") == 0) {
            player.getPersistentData().putInt("more_mod_tetra:attack_combo", 4);
            float damage = event.getAmount();
            float fireComboEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.fireComboEffect);
            if (fireComboEffectLevel > 0.0F) {
               float number = fireComboEffectLevel / 100.0F;
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.LAVA, player), damage * number);
            }

            float freezeComboEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.freezeComboEffect);
            if (freezeComboEffectLevel > 0.0F) {
               float number = freezeComboEffectLevel / 100.0F;
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.FREEZE, player), damage * number);
            }

            float lightningComboEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.lightningComboEffect);
            if (lightningComboEffectLevel > 0.0F) {
               float number = lightningComboEffectLevel / 100.0F;
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.LIGHTNING_BOLT, player), damage * number);
            }

            float magicComboEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.magicComboEffect);
            if (magicComboEffectLevel > 0.0F) {
               float number = magicComboEffectLevel / 100.0F;
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.MAGIC, player), damage * number);
            }

            float witherComboEffectLevel = (float)MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.witherComboEffect);
            if (witherComboEffectLevel > 0.0F) {
               float number = witherComboEffectLevel / 100.0F;
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.WITHER, player), damage * number);
            }

            float dragonBreathComboEffectLevel = (float)MMTEffectHelper.getInstance()
               .getMainOffHandMaxEffectLevel(player, EffectGuiStats.dragonBreathComboEffect);
            if (dragonBreathComboEffectLevel > 0.0F) {
               float number = dragonBreathComboEffectLevel / 100.0F;
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.DRAGON_BREATH, player), damage * number);
            }

            float fireDragonSteelMaterialEffectLevel = (float)MMTEffectHelper.getInstance()
               .getMainOffHandMaxEffectLevel(player, EffectGuiStats.fireDragonsteelMaterialEffect);
            float iceDragonSteelMaterialEffectLevel = (float)MMTEffectHelper.getInstance()
               .getMainOffHandMaxEffectLevel(player, EffectGuiStats.iceDragonsteelMaterialEffect);
            float lightningDragonSteelMaterialEffectLevel = (float)MMTEffectHelper.getInstance()
               .getMainOffHandMaxEffectLevel(player, EffectGuiStats.lightningDragonsteelMaterialEffect);
            if (fireDragonSteelMaterialEffectLevel > 0.0F) {
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.LAVA, player), damage * fireDragonSteelMaterialEffectLevel / 100.0F);
            }

            if (iceDragonSteelMaterialEffectLevel > 0.0F) {
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.FREEZE, player), damage * iceDragonSteelMaterialEffectLevel / 100.0F);
            }

            if (lightningDragonSteelMaterialEffectLevel > 0.0F) {
               mob.invulnerableTime = 0;
               mob.hurt(MMTTickZero.hasSource(player.level(), DamageTypes.LIGHTNING_BOLT, player), damage * lightningDragonSteelMaterialEffectLevel / 100.0F);
            }
         }
      }
   }
}
