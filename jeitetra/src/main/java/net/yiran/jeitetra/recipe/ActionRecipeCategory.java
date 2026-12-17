package net.yiran.jeitetra.recipe;

import java.util.List;
import java.util.Map.Entry;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbility;
import net.yiran.jeitetra.util.Drawables;
import net.yiran.jeitetra.util.I18nWrapper;
import net.yiran.jeitetra.util.ItemUtil;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.tetra.blocks.workbench.action.ConfigActionImpl;
import se.mickelus.tetra.blocks.workbench.gui.ToolRequirementGui;
import se.mickelus.tetra.properties.PropertyHelper;

public class ActionRecipeCategory extends AbstractRecipeCategory<ConfigActionImpl> {
   public static RecipeType<ConfigActionImpl> recipeType = RecipeType.create("jeitetra", "action", ConfigActionImpl.class);
   public Minecraft mc = Minecraft.getInstance();

   public ActionRecipeCategory(IGuiHelper guiHelper) {
      this(
         Component.translatable("jeitetra.action.title"),
         guiHelper.createDrawableItemLike(BuiltInRegistries.ITEM.get(ResourceLocation.parse("tetra:geode"))),
         150,
         42
      );
   }

   protected ActionRecipeCategory(Component title, IDrawable icon, int width, int height) {
      super(recipeType, title, icon, width, height);
   }

   public void setRecipe(IRecipeLayoutBuilder builder, ConfigActionImpl configAction, IFocusGroup iFocusGroup) {
      IRecipeSlotBuilder inputSlotBuilder = builder.addInputSlot(66, 1).setBackground(Drawables.SLOT, 0, 0);
      List<ItemStack> items = ItemUtil.getItemsFromItemPredicate(configAction.requirement);
      if (items != null && !items.isEmpty()) {
         inputSlotBuilder.addItemStacks(items);
      }
   }

   public void draw(ConfigActionImpl recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
      if (recipe.requiredTools == null || recipe.requiredTools.levelMap.isEmpty()) {
         return;
      }

      Entry<ItemAbility, Float> entry = recipe.requiredTools.levelMap.entrySet().stream().findFirst().get();
      ItemAbility toolAction = entry.getKey();
      Float level = entry.getValue();
      GuiElement group = new GuiElement(0, 0, 150, 42);
      ToolRequirementGui element = new ToolRequirementGui(40, 1, toolAction);
      element.updateRequirement(level.intValue(), this.mc.player != null ? PropertyHelper.getPlayerToolLevel(this.mc.player, toolAction) : 0);
      group.addChild(element);
      GuiString loot = new GuiString(1, 20, I18nWrapper.get("jeitetra.action.loot.info"));
      group.addChild(loot);
      GuiString text = new GuiString(1, 30, recipe.lootTable.toString());
      group.addChild(text);
      group.draw(guiGraphics, 0, 0, this.mc.getWindow().getGuiScaledWidth(), this.mc.getWindow().getGuiScaledHeight(), (int)mouseX, (int)mouseY, 1.0F);
      group.updateFocusState(0, 0, (int)mouseX, (int)mouseY);
      if (element.getTooltipLines() != null) {
         guiGraphics.renderComponentTooltip(this.mc.font, element.getTooltipLines(), (int)mouseX, (int)mouseY);
      }
   }
}
