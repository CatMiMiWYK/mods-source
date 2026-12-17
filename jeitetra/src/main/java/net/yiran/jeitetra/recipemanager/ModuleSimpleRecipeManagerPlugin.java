package net.yiran.jeitetra.recipemanager;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import net.minecraft.world.item.ItemStack;
import net.yiran.jeitetra.util.ModuleData;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.ModuleRegistry;

public class ModuleSimpleRecipeManagerPlugin implements ISimpleRecipeManagerPlugin<ModuleData> {
   public static final ModuleSimpleRecipeManagerPlugin INSTANCE = new ModuleSimpleRecipeManagerPlugin();

   public boolean isHandledInput(ITypedIngredient<?> iTypedIngredient) {
      Optional<ItemStack> z = iTypedIngredient.getItemStack();
      return z.filter(itemStack -> itemStack.getItem() instanceof IModularItem).isPresent();
   }

   public boolean isHandledOutput(ITypedIngredient<?> iTypedIngredient) {
      return false;
   }

   public List<ModuleData> getRecipesForInput(ITypedIngredient<?> iTypedIngredient) {
      ItemStack item = iTypedIngredient.getItemStack().get();
      return ((IModularItem)item.getItem()).getAllModules(item).stream().map(module -> new ModuleData(module, module.getVariantData(item))).toList();
   }

   public List<ModuleData> getRecipesForOutput(ITypedIngredient<?> iTypedIngredient) {
      return List.of();
   }

   public List<ModuleData> getAllRecipes() {
      return ModuleRegistry.instance
         .getAllModules()
         .stream()
         .flatMap(module -> Arrays.stream(module.getVariantData()).map(variantData -> new ModuleData(module, variantData)))
         .toList();
   }
}
