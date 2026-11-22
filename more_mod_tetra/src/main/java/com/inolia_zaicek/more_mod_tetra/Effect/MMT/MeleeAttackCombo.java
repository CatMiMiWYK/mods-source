package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatFormat;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatFormat;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectEfficiency;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterMultiValue;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class MeleeAttackCombo {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter1 = new StatGetterEffectLevel(EffectGuiStats.melee_attack_combo_Effect, 1.0);
      StatGetterEffectEfficiency statGetter2 = new StatGetterEffectEfficiency(EffectGuiStats.melee_attack_combo_Effect, 1.0);
      IStatGetter[] statGetters = new IStatGetter[]{statGetter1, statGetter2};
      IStatFormat[] statFormats = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar1 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.melee_attack_combo.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter1,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.melee_attack_combo.tooltip", statGetters, statFormats)
      );
      WorkbenchStatsGui.addBar(statBar1);
      HoloStatsGui.addBar(statBar1);
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void hurt(LivingIncomingDamageEvent event) {
      if (MMTDamageSourceHelper.isMeleeAttack(event.getSource()) && event.getSource().getEntity() instanceof LivingEntity livingEntity) {
         LivingEntity mob = event.getEntity();
         int effectLevel1 = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.melee_attack_combo_Effect);
         int effectLevel2 = (int)MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(livingEntity, EffectGuiStats.melee_attack_combo_Effect);
         if (effectLevel1 > 0) {
            float number = (float)effectLevel1 / 100.0F;
            float damage = event.getAmount();
            DamageSource DamageType = MMTTickZero.hasSource(livingEntity.level(), MMTTickZero.TICKAMAGE, livingEntity);
            if (effectLevel2 >= 1) {
               for (Mob mobs : MMTUtil.mobList((double)effectLevel2, mob)) {
                  if (mobs != null) {
                     if (mobs instanceof OwnableEntity) {
                        OwnableEntity ownableEntity = (OwnableEntity)mobs;
                        if (ownableEntity.getOwner() instanceof Player) {
                           continue;
                        }
                     }

                     mobs.invulnerableTime = 0;
                     if (livingEntity instanceof Player player) {
                        mobs.setLastHurtByPlayer(player);
                     }

                     mob.hurt(DamageType, damage * number);
                     if (livingEntity instanceof Player player) {
                        mobs.setLastHurtByPlayer(player);
                     }
                  }
               }
            } else {
               mob.invulnerableTime = 0;
               if (livingEntity instanceof Player player1) {
                  mob.setLastHurtByPlayer(player1);
               }

               mob.hurt(DamageType, damage * number);
            }
         }
      }
   }
}
