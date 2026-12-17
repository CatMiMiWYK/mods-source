package net.yiran.jeitetra.recipe;

import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.yiran.jeitetra.ingredient.ItemEffectIngredient;
import net.yiran.jeitetra.ingredient.MaterialDataIngredient;
import net.yiran.jeitetra.ingredient.renderer.MaterialRecipeIngredientRenderer;
import net.yiran.jeitetra.util.Drawables;
import net.yiran.jeitetra.util.GuiCustomData;
import net.yiran.jeitetra.util.GuiElementRecipeWidget;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.data.MaterialData;

public class MaterialRecipeCategory extends AbstractRecipeCategory<MaterialData> {
   public static RecipeType<MaterialData> recipeType = RecipeType.create("jeitetra", "material", MaterialData.class);
   public Minecraft mc = Minecraft.getInstance();
   public static Object[] prarm = new String[]{"n", "n", "n", "n", "n", "n", "n", "n", "n", "n", "n", "n", "n", "n", "n"};

   public MaterialRecipeCategory(IGuiHelper guiHelper) {
      super(
         recipeType,
         Component.translatable("jeitetra.material.title"),
         guiHelper.createDrawableItemLike(BuiltInRegistries.ITEM.get(ResourceLocation.parse("tetra:dragon_sinew"))),
         175,
         200
      );
   }

   public void createRecipeExtras(IRecipeExtrasBuilder builder, MaterialData recipe, IFocusGroup focuses) {
      GuiCustomData element = new GuiCustomData(0, 25, 175, 175, recipe);
      GuiElementRecipeWidget widget = new GuiElementRecipeWidget(element, new ScreenPosition(0, 0), 175, 200);
      builder.addWidget(widget);
      builder.addGuiEventListener(widget);
      super.createRecipeExtras(builder, recipe, focuses);
   }

   public void setRecipe(IRecipeLayoutBuilder iRecipeLayoutBuilder, MaterialData materialData, IFocusGroup iFocusGroup) {
      if (materialData.effects != null) {
         Set<ItemEffect> effects = materialData.effects.getValues();
         if (!effects.isEmpty()) {
            iRecipeLayoutBuilder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addIngredients(ItemEffectIngredient.INSTANCE, effects.stream().toList());
         }
      }

      iRecipeLayoutBuilder.addSlot(RecipeIngredientRole.INPUT, 60, 1)
         .setCustomRenderer(MaterialDataIngredient.INSTANCE, MaterialRecipeIngredientRenderer.INSTANCE)
         .addIngredient(MaterialDataIngredient.INSTANCE, materialData);
      List<ItemStack> items = getItems(materialData);
      if (items != null && !items.isEmpty()) {
         iRecipeLayoutBuilder.addSlot(RecipeIngredientRole.INPUT, 5, 1).setBackground(Drawables.SLOT, 0, 0).addIngredients(VanillaTypes.ITEM_STACK, items);
      }
   }

   @Nullable
   public static List<ItemStack> getItems(MaterialData data) {
      return data.material != null ? List.of(data.material.getApplicableItemStacks()) : null;
   }

   public void draw(MaterialData recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
      guiGraphics.blit(
         ResourceLocation.fromNamespaceAndPath("jeitetra", "textures/gui/background2.png"), -8, -8, 192, 220, 0.0F, 0.0F, 192, 220, 192, 220
      );
   }
}
