package com.inolia_zaicek.more_mod_tetra.Effect.MMT.IndustrialProtection;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;
import top.theillusivec4.curios.api.CuriosApi;

public class IndustrialProtectionCurious {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.industrialProtectionEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.industrial_protection.name",
         0.0,
         6.0,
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
      if (event.getAttacked() instanceof Player player
         && event.hurtEvent.getSource().getEntity() == null
         && !event.hurtEvent.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         CuriosApi.getCuriosInventory(player).ifPresent(inv -> inv.findCurios(itemStack -> itemStack.getItem() instanceof IModularItem).forEach(slotResult -> {
               slotResult.stack();
               ItemStack itemStack = slotResult.stack();
               IModularItem item = (IModularItem)itemStack.getItem();
               int level = item.getEffectLevel(itemStack, EffectGuiStats.industrialProtectionEffect);
               if (level > 0 && player.hasEffect(MMTEffectsRegister.IndustrialProtection)) {
                  int buffLevel = player.getEffect(MMTEffectsRegister.IndustrialProtection).getAmplifier();
                  event.addFixedDamage((float)(-buffLevel));
               }
            }));
      }

      if (event.getAttacked() instanceof Player player
         && event.hurtEvent.getSource().getEntity() != null
         && player.hasEffect(MMTEffectsRegister.IndustrialProtection)) {
         player.removeEffect(MMTEffectsRegister.IndustrialProtection);
         player.addEffect(new MobEffectInstance(MMTEffectsRegister.UnIndustrialProtection, 200, 0));
      }
   }
}
