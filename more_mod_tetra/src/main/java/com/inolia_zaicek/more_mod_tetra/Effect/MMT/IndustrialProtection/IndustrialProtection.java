package com.inolia_zaicek.more_mod_tetra.Effect.MMT.IndustrialProtection;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class IndustrialProtection {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.industrialProtectionEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.industrial_protection.name",
         0.0,
         20.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.industrial_protection.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.getAttacked() != null
         && event.hurtEvent.getSource().getEntity() == null
         && !event.hurtEvent.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         LivingEntity player = event.getAttacked();
         float effectLevel = (float)MMTEffectHelper.getInstance().getAllEffectLevel(player, EffectGuiStats.industrialProtectionEffect);
         if (effectLevel > 0.0F && player.hasEffect(MMTEffectsRegister.IndustrialProtection)) {
            int buffLevel = player.getEffect(MMTEffectsRegister.IndustrialProtection).getAmplifier();
            event.addFixedDamage((float)(-buffLevel));
         }
      }

      if (event.getAttacked() instanceof Player player
         && event.hurtEvent.getSource().getEntity() != null
         && player.hasEffect(MMTEffectsRegister.IndustrialProtection)) {
         player.removeEffect(MMTEffectsRegister.IndustrialProtection);
         player.addEffect(new MobEffectInstance(MMTEffectsRegister.UnIndustrialProtection, 200, 0));
      }
   }
}
