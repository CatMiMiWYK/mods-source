package com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.FE;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class FantasyArcaneGuardEffect {
   private static final ResourceLocation FANTASY_RESIST = ResourceLocation.fromNamespaceAndPath("fantasy_ending", "fantasy_resist");

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.bloodArcaneGuardEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(0, 0, 59, "more_mod_tetra.effect.blood_arcane_guard.name", 0.0, 100.0, false, false, false,
         statGetter, LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.blood_arcane_guard.tooltip", statGetter));
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      LivingEntity target = event.getAttacked();
      float effectLevel = (float)MMTEffectHelper.getInstance().getAllEffectLevel(target, EffectGuiStats.bloodArcaneGuardEffect);
      if (effectLevel > 0.0F) {
         Holder<Attribute> fantasy = BuiltInRegistries.ATTRIBUTE.getHolder(FANTASY_RESIST).orElse(null);
         float magic = fantasy == null ? 0.0F : (float)target.getAttributeValue(fantasy);
         float resist = (float)target.getAttributeValue(AttributeRegistry.SPELL_RESIST);
         event.addIndependentMulti(1.0F - (magic + resist - 2.0F) * (effectLevel / 100.0F));
      }
   }
}
