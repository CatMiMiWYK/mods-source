package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Collection;
import java.util.Random;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class ExtraAquaticProducts {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.extraAquaticProductsEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.extra_aquatic_products.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.extra_aquatic_products.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void drop(LivingDropsEvent event) {
      if (event.getEntity() != null && event.getSource().getEntity() instanceof LivingEntity attacker) {
         Entity mob = event.getEntity();
         Collection<ItemEntity> drops = event.getDrops();
         if (mob instanceof Player) {
            return;
         }

         Level level = attacker.level();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.extraAquaticProductsEffect);
         if (effectLevel > 0) {
            Random random = new Random();

            for (int i = 0; i < effectLevel; i++) {
               if (random.nextInt(100) < 20) {
                  ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.KELP.getDefaultInstance());
                  drops.add(itementity);
               }

               if (random.nextInt(100) >= 20 && random.nextInt(100) < 40) {
                  ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.SALMON.getDefaultInstance());
                  drops.add(itementity);
               }

               if (random.nextInt(100) >= 40 && random.nextInt(100) < 60) {
                  ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.TROPICAL_FISH.getDefaultInstance());
                  drops.add(itementity);
               }

               if (random.nextInt(100) >= 60 && random.nextInt(100) < 80) {
                  ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.COD.getDefaultInstance());
                  drops.add(itementity);
               }

               if (random.nextInt(100) >= 80) {
                  ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.PUFFERFISH.getDefaultInstance());
                  drops.add(itementity);
               }
            }
         }
      }
   }
}
