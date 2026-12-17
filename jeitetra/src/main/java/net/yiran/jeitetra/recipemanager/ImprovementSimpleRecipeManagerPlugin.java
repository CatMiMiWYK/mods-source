package net.yiran.jeitetra.recipemanager;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.data.ImprovementData;

public class ImprovementSimpleRecipeManagerPlugin implements ISimpleRecipeManagerPlugin<ImprovementData> {
   public static final ImprovementSimpleRecipeManagerPlugin INSTANCE = new ImprovementSimpleRecipeManagerPlugin();

   public boolean isHandledInput(ITypedIngredient<?> iTypedIngredient) {
      Optional<ItemStack> z = iTypedIngredient.getItemStack();
      return z.filter(itemStack -> itemStack.getItem() instanceof IModularItem).isPresent();
   }

   public boolean isHandledOutput(ITypedIngredient<?> iTypedIngredient) {
      return false;
   }

   public List<ImprovementData> getRecipesForInput(ITypedIngredient<?> iTypedIngredient) {
      ItemStack item = iTypedIngredient.getItemStack().get();
      return Arrays.stream(((IModularItem)item.getItem()).getImprovements(item)).toList();
   }

   public List<ImprovementData> getRecipesForOutput(ITypedIngredient<?> iTypedIngredient) {
      return List.of();
   }

   public List<ImprovementData> getAllRecipes() {
      return DataManager.instance.improvementData.getData().values().stream().flatMap(Arrays::stream).toList();
   }
}
