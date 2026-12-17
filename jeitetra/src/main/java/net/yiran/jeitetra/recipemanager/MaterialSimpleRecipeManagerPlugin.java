package net.yiran.jeitetra.recipemanager;

import java.util.List;
import java.util.Optional;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import net.minecraft.world.item.ItemStack;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.module.data.MaterialData;

public class MaterialSimpleRecipeManagerPlugin implements ISimpleRecipeManagerPlugin<MaterialData> {
   public static final MaterialSimpleRecipeManagerPlugin INSTANCE = new MaterialSimpleRecipeManagerPlugin();

   public boolean isHandledInput(ITypedIngredient<?> iTypedIngredient) {
      Optional<ItemStack> z = iTypedIngredient.getItemStack();
      return z.filter(itemStack -> itemStack.getItem() instanceof IModularItem).isPresent();
   }

   public boolean isHandledOutput(ITypedIngredient<?> iTypedIngredient) {
      return false;
   }

   public List<MaterialData> getRecipesForInput(ITypedIngredient<?> iTypedIngredient) {
      ItemStack item = iTypedIngredient.getItemStack().get();
      List<String> keys = ((IModularItem)item.getItem()).getAllModules(item).stream().map(module -> module.getVariantData(item).key).toList();
      return this.getAllRecipes().stream().filter(materialData -> keys.stream().anyMatch(s -> s.endsWith("/" + materialData.key))).toList();
   }

   public List<MaterialData> getRecipesForOutput(ITypedIngredient<?> iTypedIngredient) {
      return List.of();
   }

   public List<MaterialData> getAllRecipes() {
      return DataManager.instance.materialData.getData().values().stream().toList();
   }
}
