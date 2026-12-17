package net.yiran.jeitetra.recipe;

import java.awt.Color;
import java.util.Arrays;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.yiran.jeitetra.ingredient.ImprovementDataIngredient;
import net.yiran.jeitetra.ingredient.ItemEffectIngredient;
import net.yiran.jeitetra.ingredient.MaterialDataIngredient;
import net.yiran.jeitetra.material.MaterialDataHelper;
import net.yiran.jeitetra.util.GuiCustomData;
import net.yiran.jeitetra.util.GuiElementRecipeWidget;
import net.yiran.jeitetra.util.ModuleData;
import net.yiran.jeitetra.util.TetraReflection;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.data.GlyphData;
import se.mickelus.tetra.module.data.MaterialData;

public class ModuleRecipeCategory extends AbstractRecipeCategory<ModuleData> {
   public static RecipeType<ModuleData> recipeType = RecipeType.create("jeitetra", "module", ModuleData.class);
   public Minecraft mc = Minecraft.getInstance();

   public ModuleRecipeCategory(IGuiHelper guiHelper) {
      super(
         recipeType,
         Component.translatable("jeitetra.module.title"),
         guiHelper.createDrawableItemLike(BuiltInRegistries.ITEM.get(ResourceLocation.parse("tetra:earthpiercer"))),
         175,
         200
      );
   }

   public void setRecipe(IRecipeLayoutBuilder iRecipeLayoutBuilder, ModuleData moduleData, IFocusGroup iFocusGroup) {
      if (moduleData.variantData().effects != null) {
         iRecipeLayoutBuilder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT)
            .addIngredients(ItemEffectIngredient.INSTANCE, moduleData.variantData().effects.getValues().stream().toList());
      }

      MaterialData data = MaterialDataHelper.INSTANCE.getMaterialData(moduleData.variantData().key);
      if (moduleData.itemModule() instanceof ItemModuleMajor moduleMajor) {
         iRecipeLayoutBuilder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT)
            .addIngredients(ImprovementDataIngredient.INSTANCE, Arrays.stream(TetraReflection.getImprovements(moduleMajor)).toList());
      }

      if (data != null) {
         iRecipeLayoutBuilder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
            .addIngredient(MaterialDataIngredient.INSTANCE, MaterialDataHelper.INSTANCE.getMaterialData(moduleData.variantData().key));
      }
   }

   public void createRecipeExtras(IRecipeExtrasBuilder builder, ModuleData recipe, IFocusGroup focuses) {
      GuiCustomData element = new GuiCustomData(0, 25, 175, 175, recipe.variantData());
      GuiElementRecipeWidget widget = new GuiElementRecipeWidget(element, new ScreenPosition(0, 0), 175, 200);
      builder.addWidget(widget);
      builder.addGuiEventListener(widget);
   }

   public void draw(ModuleData recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
      guiGraphics.blit(
         ResourceLocation.fromNamespaceAndPath("jeitetra", "textures/gui/background2.png"), -8, -8, 192, 220, 0.0F, 0.0F, 192, 220, 192, 220
      );
      GlyphData glyphData = recipe.variantData().glyph;
      Color c = new Color(glyphData.tint);
      int size = recipe.itemModule() instanceof ItemModuleMajor ? 16 : 8;
      guiGraphics.setColor((float)c.getRed() / 255.0F, (float)c.getGreen() / 255.0F, (float)c.getBlue() / 255.0F, 1.0F);
      guiGraphics.blit(
         glyphData.textureLocation, 16 - size / 2, 12 - size / 2, 0, (float)glyphData.textureX, (float)glyphData.textureY, size, size, 256, 256
      );
      guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      String name = ItemModule.getName(recipe.itemModule().getUnlocalizedName(), recipe.variantData().key);
      int color = recipe.variantData().key.hashCode() & 16777215 | -872415232;
      Font font = this.mc.font;
      guiGraphics.pose().pushPose();
      guiGraphics.pose().translate(-0.1 + (double)((175.0F - font.getSplitter().stringWidth(name)) / 2.0F), 2.0, 0.0);
      guiGraphics.drawString(font, name, 0, 0, color, false);
      guiGraphics.pose().translate(-0.4, -0.4, 0.0);
      guiGraphics.drawString(font, name, 0, 0, -1, false);
      guiGraphics.pose().popPose();
      super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY);
   }
}
