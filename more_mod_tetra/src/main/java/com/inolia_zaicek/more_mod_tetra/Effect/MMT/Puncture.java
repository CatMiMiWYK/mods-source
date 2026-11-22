package com.inolia_zaicek.more_mod_tetra.Effect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class Puncture {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.punctureEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.puncture.name",
         0.0,
         200.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.puncture.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player && event.getAttacked() != null) {
         LivingEntity mob = event.getAttacked();
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         int effectLevel = 0;
         float armorPenetrationLevel = 0.0F;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.punctureEffect);
            float armorPenetrationMainEffectLevel = (float)item.getEffectLevel(mainHandItem, ItemEffect.get("armorPenetration"));
            if (mainEffectLevel > 0.0F) {
               effectLevel += (int)mainEffectLevel;
               armorPenetrationLevel += armorPenetrationMainEffectLevel;
            }
         }

         int armor = (int)event.getAttacked().getAttributeValue(Attributes.ARMOR);
         if (effectLevel > 0 && (armor <= 0 || armorPenetrationLevel >= 100.0F || (int)((float)armor * (1.0F - armorPenetrationLevel / 100.0F)) <= 0)) {
            float number = (float)effectLevel / 100.0F;
            event.addNormalMulti(0.0F + number);
         }
      }
   }
}
