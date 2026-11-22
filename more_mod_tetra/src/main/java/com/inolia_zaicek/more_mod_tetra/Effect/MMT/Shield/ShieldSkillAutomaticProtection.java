package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Shield;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class ShieldSkillAutomaticProtection {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.shieldSkillAutomaticProtectionEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.shield_skill_automatic_protection.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.shield_skill_automatic_protection.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof Player player) {
         LivingEntity mob = event.getEntity();
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         int effectLevel = 0;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.shieldSkillAutomaticProtectionEffect);
            if (mainEffectLevel > 0.0F && !player.getCooldowns().isOnCooldown((Item)item)) {
               effectLevel += (int)mainEffectLevel;
               if (event.getAmount() > player.getMaxHealth() * (float)effectLevel / 100.0F) {
                  event.setAmount(0.0F);
                  player.getCooldowns().addCooldown((Item)item, 300);
               }
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.shieldSkillAutomaticProtectionEffect);
            if (offEffectLevel > 0.0F && !player.getCooldowns().isOnCooldown((Item)itemx)) {
               effectLevel += (int)offEffectLevel;
               if (event.getAmount() > player.getMaxHealth() * (float)effectLevel / 100.0F) {
                  event.setAmount(0.0F);
                  player.getCooldowns().addCooldown((Item)itemx, 300);
               }
            }
         }
      }
   }
}
