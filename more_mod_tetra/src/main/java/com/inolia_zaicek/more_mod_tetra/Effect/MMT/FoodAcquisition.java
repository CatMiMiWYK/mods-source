package com.inolia_zaicek.more_mod_tetra.Effect.MMT;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Collection;
import java.util.Set;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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

public class FoodAcquisition {
   protected static final Set<EntityType<?>> COW_MOB = Set.of(EntityType.COW);
   protected static final Set<EntityType<?>> PIG_MOB = Set.of(EntityType.PIG);
   protected static final Set<EntityType<?>> SHEEP_MOB = Set.of(EntityType.SHEEP);
   protected static final Set<EntityType<?>> RABBIT_MOB = Set.of(EntityType.RABBIT);
   protected static final Set<EntityType<?>> MOOSHROOM_MOB = Set.of(EntityType.MOOSHROOM);
   protected static final Set<EntityType<?>> CHICKEN_MOB = Set.of(EntityType.CHICKEN);
   protected static final Set<EntityType<?>> SALMON_MOB = Set.of(EntityType.SALMON);
   protected static final Set<EntityType<?>> TROPICAL_FISH_MOB = Set.of(EntityType.TROPICAL_FISH);
   protected static final Set<EntityType<?>> COD_MOB = Set.of(EntityType.COD);
   protected static final Set<EntityType<?>> PUFFERFISH_MOB = Set.of(EntityType.PUFFERFISH);

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.foodAcquisitionEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.food_acquisition.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.food_acquisition.tooltip", statGetter)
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

         if (attacker != null) {
            Level level = attacker.level();
            EntityType<?> entityType = mob.getType();
            int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(attacker, EffectGuiStats.foodAcquisitionEffect);
            if (effectLevel > 0) {
               for (int i = 0; i < effectLevel; i++) {
                  if (COW_MOB.contains(entityType) || MOOSHROOM_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.BEEF.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (PIG_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.PORKCHOP.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (SHEEP_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.MUTTON.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (RABBIT_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.RABBIT.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (RABBIT_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.RABBIT_FOOT.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (RABBIT_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.RABBIT_HIDE.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (CHICKEN_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.CHICKEN.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (CHICKEN_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.EGG.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (CHICKEN_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.FEATHER.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (SALMON_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.SALMON.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (TROPICAL_FISH_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.TROPICAL_FISH.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (COD_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.COD.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (PUFFERFISH_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.PUFFERFISH.getDefaultInstance());
                     drops.add(itementity);
                  }

                  if (COW_MOB.contains(entityType) || MOOSHROOM_MOB.contains(entityType)) {
                     ItemEntity itementity = new ItemEntity(level, mob.getX(), mob.getY(), mob.getZ(), Items.LEATHER.getDefaultInstance());
                     drops.add(itementity);
                  }
               }
            }
         }
      }
   }
}
