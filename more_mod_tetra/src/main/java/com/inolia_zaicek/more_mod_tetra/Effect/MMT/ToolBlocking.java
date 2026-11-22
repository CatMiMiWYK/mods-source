package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.minecraft.world.entity.LivingEntity;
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

public class ToolBlocking {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.toolBlockingEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.tool_blocking.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.tool_blocking.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getEntity() != null) {
         LivingEntity player = event.getEntity();
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         float damage = event.getAmount();
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.toolBlockingEffect);
            if (mainEffectLevel > 0.0F) {
               int currentDurability = mainHandItem.getMaxDamage() - mainHandItem.getDamageValue();
               float number = mainEffectLevel / 100.0F;
               float finalDamage = damage * number;
               if (currentDurability >= 10 && (float)currentDurability > finalDamage) {
                  event.setAmount(damage * (1.0F - mainEffectLevel / 100.0F));
                  int currentDamage = mainHandItem.getDamageValue();
                  int newDamage = (int)((float)currentDamage + finalDamage);
                  mainHandItem.setDamageValue(Math.max(0, newDamage));
               }
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.toolBlockingEffect);
            if (offEffectLevel > 0.0F) {
               int currentDurability = offhandItem.getMaxDamage() - offhandItem.getDamageValue();
               float number = offEffectLevel / 100.0F;
               float finalDamage = damage * number;
               if (currentDurability >= 10 && (float)currentDurability > finalDamage) {
                  event.setAmount(damage * (1.0F - offEffectLevel / 100.0F));
                  int currentDamage = offhandItem.getDamageValue();
                  int newDamage = (int)((float)currentDamage + finalDamage);
                  offhandItem.setDamageValue(Math.max(0, newDamage));
               }
            }
         }
      }
   }
}
