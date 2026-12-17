package com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.AF;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class SoundStaffSocket {
   private static final ResourceKey<DamageType> SOUND_MAGIC = ResourceKey.create(Registries.DAMAGE_TYPE,
      ResourceLocation.fromNamespaceAndPath("familiarslib", "sound_magic"));

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.soundStaffSocketEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(0, 0, 59, "more_mod_tetra.effect.sound_staff_socket.name", 0.0, 10.0, false, false, false,
         statGetter, LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.sound_staff_socket.tooltip", statGetter));
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof LivingEntity attacker) {
         if (event.getSource().is(SOUND_MAGIC)) {
            ItemStack mainStack = attacker.getMainHandItem();
            ItemStack offStack = attacker.getMainHandItem();
            if (mainStack.getItem() instanceof IModularItem item) {
               float level = (float)item.getEffectLevel(mainStack, EffectGuiStats.soundStaffSocketEffect);
               if (level > 0.0F) {
                  event.setAmount(event.getAmount() * 1.1F);
               }
            } else if (offStack.getItem() instanceof IModularItem itemx) {
               float level = (float)itemx.getEffectLevel(offStack, EffectGuiStats.soundStaffSocketEffect);
               if (level > 0.0F) {
                  event.setAmount(event.getAmount() * 1.1F);
               }
            }
         }
      } else if (event.getSource().getDirectEntity() instanceof LivingEntity attackerx && event.getSource().is(SOUND_MAGIC)) {
         ItemStack mainStack = attackerx.getMainHandItem();
         ItemStack offStack = attackerx.getMainHandItem();
         if (mainStack.getItem() instanceof IModularItem itemxx) {
            float level = (float)itemxx.getEffectLevel(mainStack, EffectGuiStats.soundStaffSocketEffect);
            if (level > 0.0F) {
               event.setAmount(event.getAmount() * 1.1F);
            }
         } else if (offStack.getItem() instanceof IModularItem itemxxx) {
            float level = (float)itemxxx.getEffectLevel(offStack, EffectGuiStats.soundStaffSocketEffect);
            if (level > 0.0F) {
               event.setAmount(event.getAmount() * 1.1F);
            }
         }
      }
   }
}
