package net.yiran.jeitetra.recipemanager;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import net.minecraft.world.item.ItemStack;
import net.yiran.jeitetra.TetraPlugin;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.items.modular.IModularItem;

public class ItemEffectSimpleRecipeManagerPlugin implements ISimpleRecipeManagerPlugin<ItemEffect> {
   public static final ItemEffectSimpleRecipeManagerPlugin INSTANCE = new ItemEffectSimpleRecipeManagerPlugin();

   public boolean isHandledInput(ITypedIngredient<?> iTypedIngredient) {
      Optional<ItemStack> z = iTypedIngredient.getItemStack();
      return z.filter(itemStack -> itemStack.getItem() instanceof IModularItem).isPresent();
   }

   public boolean isHandledOutput(ITypedIngredient<?> iTypedIngredient) {
      return false;
   }

   public List<ItemEffect> getRecipesForInput(ITypedIngredient<?> iTypedIngredient) {
      ItemStack item = iTypedIngredient.getItemStack().get();
      return new ArrayList<>(((IModularItem)item.getItem()).getEffects(item));
   }

   public List<ItemEffect> getRecipesForOutput(ITypedIngredient<?> iTypedIngredient) {
      return List.of();
   }

   public List<ItemEffect> getAllRecipes() {
      return TetraPlugin.getAllEffects();
   }
}
