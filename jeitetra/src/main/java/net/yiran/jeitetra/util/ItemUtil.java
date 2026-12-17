package net.yiran.jeitetra.util;

import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.data.predicate.SimpleItemPredicate;
import se.mickelus.tetra.data.predicate.TetraItemPredicate;

public class ItemUtil {
   /**
    * tetra 7.0.0 的材料/替换/动作条件统一使用 TetraItemPredicate（1.21.1 的原版 ItemPredicate 已改为数据组件判定，
    * 无法再枚举物品）。这里针对唯一实现 SimpleItemPredicate 展开物品列表。
    */
   @Nullable
   public static List<ItemStack> getItemsFromItemPredicate(@Nullable TetraItemPredicate itemPredicate) {
      return itemPredicate instanceof SimpleItemPredicate simplePredicate ? TetraReflection.getItemsFromPredicate(simplePredicate) : null;
   }
}
