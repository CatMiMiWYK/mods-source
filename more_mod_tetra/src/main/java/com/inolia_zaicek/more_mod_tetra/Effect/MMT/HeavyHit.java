package com.inolia_zaicek.more_mod_tetra.Effect.MMT;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import net.minecraft.world.entity.EquipmentSlot;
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

public class HeavyHit {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.heavyHitEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.heavy_hit.name",
         0.0,
         100.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.heavy_hit.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         ItemStack mainHandItem = player.getMainHandItem();
         int effectLevel = 0;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.heavyHitEffect);
            float armorPenetrationMainEffectLevel = (float)item.getEffectLevel(mainHandItem, ItemEffect.get("armorPenetration"));
            if (mainEffectLevel > 0.0F) {
               effectLevel += (int)mainEffectLevel;
            }
         }

         float armor = (float)event.getAttacked().getAttributeValue(Attributes.ARMOR);
         if (effectLevel > 0 && event.getAttacked() != null) {
            int emptyArmorSlots = 0;

            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
               ItemStack armorStack = mob.getItemBySlot(slot);
               if (!armorStack.isEmpty()) {
                  emptyArmorSlots++;
               }
            }

            if (armor >= 10.0F) {
               emptyArmorSlots += (int)(armor / 10.0F);
            }

            float damageMultiplier = (float)effectLevel / 100.0F;
            if (emptyArmorSlots > 0) {
               float totalDamageIncrease = (float)emptyArmorSlots * damageMultiplier;
               event.addNormalMulti(0.0F + totalDamageIncrease);
            }
         }
      }
   }
}
