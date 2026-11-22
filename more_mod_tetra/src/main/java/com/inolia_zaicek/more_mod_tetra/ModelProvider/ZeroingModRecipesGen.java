package com.inolia_zaicek.more_mod_tetra.ModelProvider;

import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;

public class ZeroingModRecipesGen extends RecipeProvider {
   public ZeroingModRecipesGen(PackOutput pOutput, CompletableFuture<HolderLookup.Provider> registries) {
      super(pOutput, registries);
   }

   protected void buildRecipes(RecipeOutput pWriter) {
   }
}
