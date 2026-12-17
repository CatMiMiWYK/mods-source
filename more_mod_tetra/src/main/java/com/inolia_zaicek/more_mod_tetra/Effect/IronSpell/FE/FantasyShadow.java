package com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.FE;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public class FantasyShadow {
   private static final ResourceLocation BAN_HEALING = ResourceLocation.fromNamespaceAndPath("fantasy_ending", "ban_healing");

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.fantasy_shadowEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(0, 0, 59, "more_mod_tetra.effect.fantasy_shadow.name", 0.0, 5.0, false, false, false,
         statGetter, LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.fantasy_shadow.tooltip", statGetter));
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      if (ModList.get().isLoaded("fantasy_ending")) {
         if (event.getSource().getEntity() instanceof LivingEntity livingEntity) {
            applyShadow(livingEntity, (LivingEntity)event.getEntity());
            return;
         }

         if (event.getSource().getDirectEntity() instanceof LivingEntity livingEntity) {
            applyShadow(livingEntity, (LivingEntity)event.getEntity());
         }
      }
   }

   private static void applyShadow(LivingEntity livingEntity, LivingEntity mob) {
      int effectLevel = 0;
      ItemStack mainHandItem = livingEntity.getMainHandItem();
      ItemStack offhandItem = livingEntity.getOffhandItem();
      if (mainHandItem.getItem() instanceof IModularItem item) {
         float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.fantasy_shadowEffect);
         if (mainEffectLevel > 0.0F) {
            effectLevel += (int)mainEffectLevel;
         }
      }

      if (offhandItem.getItem() instanceof IModularItem itemx) {
         float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.fantasy_shadowEffect);
         if (offEffectLevel > 0.0F) {
            effectLevel += (int)offEffectLevel;
         }
      }

      if (effectLevel > 0) {
         mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20 * effectLevel, 1));
         Holder<MobEffect> banHealing = BuiltInRegistries.MOB_EFFECT.getHolder(BAN_HEALING).orElse(null);
         if (banHealing != null) {
            mob.addEffect(new MobEffectInstance(banHealing, 20 * effectLevel, 7));
         }
      }
   }
}
