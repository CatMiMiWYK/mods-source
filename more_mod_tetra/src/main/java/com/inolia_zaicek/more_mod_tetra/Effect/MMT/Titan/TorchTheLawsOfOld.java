package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import net.minecraft.world.entity.LivingEntity;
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

public class TorchTheLawsOfOld {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.torchTheLawsOfOldEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.torch_the_laws_of_old.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.torch_the_laws_of_old.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.torchTheLawsOfOldEffect);
         float mobHp = mob.getHealth();
         float playerHhp = player.getHealth();
         if (effectLevel > 0 && mobHp != playerHhp) {
            if (mobHp > playerHhp) {
               float dhp = Math.min(80.0F, mobHp - playerHhp);
               float finish = 0.0F + (float)effectLevel / 100.0F * (dhp / 80.0F);
               event.addNormalMulti(finish);
            } else if (playerHhp > mobHp) {
               float dhp = Math.min(80.0F, playerHhp - mobHp);
               float finish = 0.0F + (float)effectLevel / 100.0F * (dhp / 80.0F);
               event.addNormalMulti(finish);
            }
         }
      } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity playerx) {
         LivingEntity mob = event.getAttacked();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(playerx, EffectGuiStats.torchTheLawsOfOldEffect);
         float mobHp = mob.getHealth();
         float playerHhp = playerx.getHealth();
         if (effectLevel > 0 && mobHp != playerHhp) {
            if (mobHp > playerHhp) {
               float dhp = Math.min(80.0F, mobHp - playerHhp);
               float finish = 0.0F + (float)effectLevel / 100.0F * (dhp / 80.0F);
               event.addNormalMulti(finish);
            } else if (playerHhp > mobHp) {
               float dhp = Math.min(80.0F, playerHhp - mobHp);
               float finish = 0.0F + (float)effectLevel / 100.0F * (dhp / 80.0F);
               event.addNormalMulti(finish);
            }
         }
      } else if (event.hurtEvent.getSource().getDirectEntity() instanceof LivingEntity mob) {
         LivingEntity playerxx = event.getAttacked();
         ItemStack mainHandItem = playerxx.getMainHandItem();
         ItemStack offhandItem = playerxx.getOffhandItem();
         float effectLevel = 0.0F;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.torchTheLawsOfOldEffect);
            if (mainEffectLevel > 0.0F) {
               effectLevel += mainEffectLevel;
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.torchTheLawsOfOldEffect);
            if (offEffectLevel > 0.0F) {
               effectLevel += offEffectLevel;
            }
         }

         float mobHp = mob.getHealth();
         float playerHhp = playerxx.getHealth();
         if (effectLevel > 0.0F && mobHp != playerHhp) {
            if (mobHp > playerHhp) {
               float dhp = Math.min(80.0F, mobHp - playerHhp);
               float finish = 0.0F - effectLevel / 100.0F * (dhp / 80.0F);
               event.addNormalMulti(finish);
            } else if (playerHhp > mobHp) {
               float dhp = Math.min(80.0F, playerHhp - mobHp);
               float finish = 0.0F - effectLevel / 100.0F * (dhp / 80.0F);
               event.addNormalMulti(finish);
            }
         }
      } else if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity mob) {
         LivingEntity playerxxx = event.getAttacked();
         ItemStack mainHandItemx = playerxxx.getMainHandItem();
         ItemStack offhandItemx = playerxxx.getOffhandItem();
         float effectLevelx = 0.0F;
         if (mainHandItemx.getItem() instanceof IModularItem itemxx) {
            float mainEffectLevel = (float)itemxx.getEffectLevel(mainHandItemx, EffectGuiStats.torchTheLawsOfOldEffect);
            if (mainEffectLevel > 0.0F) {
               effectLevelx += mainEffectLevel;
            }
         }

         if (offhandItemx.getItem() instanceof IModularItem itemxxx) {
            float offEffectLevel = (float)itemxxx.getEffectLevel(offhandItemx, EffectGuiStats.torchTheLawsOfOldEffect);
            if (offEffectLevel > 0.0F) {
               effectLevelx += offEffectLevel;
            }
         }

         float mobHp = mob.getHealth();
         float playerHhp = playerxxx.getHealth();
         if (effectLevelx > 0.0F && mobHp != playerHhp) {
            if (mobHp > playerHhp) {
               float dhp = Math.min(80.0F, mobHp - playerHhp);
               float finish = 0.0F - effectLevelx / 100.0F * (dhp / 80.0F);
               event.addNormalMulti(finish);
            } else if (playerHhp > mobHp) {
               float dhp = Math.min(80.0F, playerHhp - mobHp);
               float finish = 0.0F - effectLevelx / 100.0F * (dhp / 80.0F);
               event.addNormalMulti(finish);
            }
         }
      }
   }
}
