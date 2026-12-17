package net.yiran.jeitetra.itemsubtype;

import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.blocks.scroll.ScrollData;

public class ScrollSubtypeInterpreter implements IIngredientSubtypeInterpreter<ItemStack> {
   public static final ScrollSubtypeInterpreter INSTANCE = new ScrollSubtypeInterpreter();
   public static final List<ItemStack> STACKS = new ArrayList<>();

   public String apply(ItemStack itemStack, UidContext uidContext) {
      if (itemStack.getComponentsPatch().isEmpty()) {
         return "";
      } else {
         STACKS.add(itemStack);
         return ScrollData.read(itemStack).key;
      }
   }
}
