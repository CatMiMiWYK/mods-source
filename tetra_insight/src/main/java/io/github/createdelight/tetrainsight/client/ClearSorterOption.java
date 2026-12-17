package io.github.createdelight.tetrainsight.client;

import java.util.Comparator;
import java.util.function.Function;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.gui.stats.sorting.IStatSorter;
import se.mickelus.tetra.gui.stats.sorting.StatSorters;
import se.mickelus.tetra.module.Priority;

public final class ClearSorterOption implements IStatSorter {
   public static final ClearSorterOption INSTANCE = new ClearSorterOption();

   private ClearSorterOption() {
   }

   public String getName() {
      return I18n.get("tetra_insight.holo.sort.clear", new Object[0]);
   }

   public <T> Comparator<T> compare(Player player, Function<? super T, ItemStack> stackGetter) {
      return StatSorters.none.compare(player, stackGetter);
   }

   public String getValue(Player player, ItemStack stack) {
      return StatSorters.none.getValue(player, stack);
   }

   public boolean shouldShow(Player player, ItemStack stack) {
      return true;
   }

   public Priority getPriority() {
      return StatSorters.none.getPriority();
   }
}
