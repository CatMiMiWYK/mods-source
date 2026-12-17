package com.inolia_zaicek.more_mod_tetra.Effect.IronSpell;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraItemRegister;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager;
import io.redspace.ironsspellbooks.api.magic.SpellSelectionManager.SelectionOption;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class IronSpellCastingEvent {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.ironSpellCastingEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.iron_spell_casting.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.iron_spell_casting.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void use(RightClickItem event) {
      if (ModList.get().isLoaded("irons_spellbooks")) {
         LivingEntity entity = event.getEntity();
         InteractionHand hand = event.getHand();
         if (entity instanceof Player player) {
            ItemStack mainHandItem = player.getMainHandItem();
            ItemStack offhandItem = player.getOffhandItem();
            ItemStack activeItem = null;
            String castingSlot = null;
            boolean canCast = false;
            if (mainHandItem.getItem() instanceof IModularItem mainModularItem) {
               float mainEffectLevel = (float)mainModularItem.getEffectLevel(mainHandItem, EffectGuiStats.ironSpellCastingEffect);
               if (mainEffectLevel > 0.0F && hand == InteractionHand.MAIN_HAND) {
                  activeItem = mainHandItem;
                  castingSlot = SpellSelectionManager.MAINHAND;
                  canCast = true;
               }
            }

            if (!canCast && offhandItem.getItem() instanceof IModularItem offhandModularItem) {
               float offhandEffectLevel = (float)offhandModularItem.getEffectLevel(offhandItem, EffectGuiStats.ironSpellCastingEffect);
               if (offhandEffectLevel > 0.0F && hand == InteractionHand.OFF_HAND) {
                  activeItem = offhandItem;
                  castingSlot = SpellSelectionManager.OFFHAND;
                  canCast = true;
               }
            }

            boolean isMainHandIronSpellCasting = mainHandItem.is(MoreModTetraItemRegister.iron_spell_casting);
            boolean isOffhandIronSpellCasting = offhandItem.is(MoreModTetraItemRegister.iron_spell_casting);
            if (!canCast) {
               if (isMainHandIronSpellCasting && hand == InteractionHand.MAIN_HAND) {
                  activeItem = mainHandItem;
                  castingSlot = SpellSelectionManager.MAINHAND;
                  canCast = true;
               } else if (isOffhandIronSpellCasting && hand == InteractionHand.OFF_HAND) {
                  activeItem = offhandItem;
                  castingSlot = SpellSelectionManager.OFFHAND;
                  canCast = true;
               }
            } else {
               if (hand == InteractionHand.MAIN_HAND && !mainHandItem.is(activeItem.getItem())) {
                  return;
               }

               if (hand == InteractionHand.OFF_HAND && !offhandItem.is(activeItem.getItem())) {
                  return;
               }
            }

            if (canCast && activeItem != null) {
               SpellSelectionManager spellSelectionManager = new SpellSelectionManager(player);
               SelectionOption selectionOption = spellSelectionManager.getSelection();
               if (selectionOption != null && !selectionOption.spellData.equals(SpellData.EMPTY)) {
                  SpellData spellData = selectionOption.spellData;
                  if (!player.level().isClientSide()) {
                     if (spellData.getSpell()
                        .attemptInitiateCast(activeItem, spellData.getLevel(), player.level(), player, selectionOption.getCastSource(), true, castingSlot)) {
                        if (activeItem.getItem() instanceof IModularItem modularItem) {
                           modularItem.tickProgression(player, activeItem, 10);
                        }

                        event.setCanceled(true);
                     } else {
                        event.setCanceled(true);
                     }
                  } else if (ClientMagicData.isCasting()) {
                     event.setCanceled(true);
                  } else if (ClientMagicData.getPlayerMana() >= spellData.getSpell().getManaCost(spellData.getLevel())
                     && !ClientMagicData.getCooldowns().isOnCooldown(spellData.getSpell())
                     && ClientMagicData.getSyncedSpellData(player).isSpellLearned(spellData.getSpell())) {
                     event.setCanceled(true);
                  }
               }
            }
         }
      }
   }
}
