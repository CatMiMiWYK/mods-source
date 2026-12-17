package net.yiran.jeitetra.recipe;

import java.util.List;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.yiran.jeitetra.util.Drawables;
import net.yiran.jeitetra.util.ItemUtil;
import se.mickelus.tetra.module.ReplacementDefinition;

public class ReplacementRecipeCategory extends AbstractRecipeCategory<ReplacementDefinition> {
   public static RecipeType<ReplacementDefinition> recipeType = RecipeType.create("jeitetra", "replacement", ReplacementDefinition.class);
   public Minecraft mc = Minecraft.getInstance();

   public ReplacementRecipeCategory(IGuiHelper guiHelper) {
      super(
         recipeType,
         Component.translatable("jeitetra.replacement.title"),
         guiHelper.createDrawableItemLike(BuiltInRegistries.ITEM.get(ResourceLocation.parse("tetra:basic_workbench"))),
         Drawables.REPLACE_BACK_GROUND.getWidth() - 12,
         Drawables.REPLACE_BACK_GROUND.getHeight() - 12
      );
   }

   public IDrawable getBackground() {
      return Drawables.REPLACE_BACK_GROUND;
   }

   public void setRecipe(IRecipeLayoutBuilder builder, ReplacementDefinition replacementDefinition, IFocusGroup iFocusGroup) {
      IRecipeSlotBuilder inputSlotBuilder = builder.addInputSlot(36, 16).setBackground(Drawables.SLOT, 0, 0);
      IRecipeSlotBuilder outputSlotBuilder = builder.addOutputSlot(100, 16).setBackground(Drawables.SLOT, 0, 0);
      outputSlotBuilder.addItemStack(replacementDefinition.itemStack);
      List<ItemStack> items = ItemUtil.getItemsFromItemPredicate(replacementDefinition.predicate);
      if (items != null && !items.isEmpty()) {
         inputSlotBuilder.addItemStacks(items);
      }
   }
}
