package net.yiran.jeitetra.recipe;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.yanny.aci.api.NumberInterval;
import com.yanny.aci.api.Rect;
import com.yanny.aci.api.RelativeRect;
import com.yanny.aci.compatibility.ScrollableTooltip;
import com.yanny.aci.tooltip.CoreTooltipUtils;
import com.yanny.aci.tooltip.TooltipLine;
import com.yanny.aci.tooltip.TooltipNodePalette;
import com.yanny.ali.api.IDataNode;
import com.yanny.ali.api.IItemNode;
import com.yanny.ali.api.IWidgetUtils;
import com.yanny.ali.compatibility.common.GameplayLootType;
import com.yanny.ali.compatibility.common.GenericUtils;
import com.yanny.ali.jei.compatibility.jei.JeiBaseLoot.Holder;
import com.yanny.ali.jei.compatibility.jei.JeiLootSlotWidget;
import com.yanny.ali.jei.compatibility.jei.JeiScrollWidget;
import com.yanny.ali.jei.compatibility.jei.JeiWidgetWrapper;
import com.yanny.ali.manager.AliClientRegistry;
import com.yanny.ali.manager.PluginManager;
import com.yanny.ali.plugin.client.ClientUtils;
import com.yanny.ali.plugin.client.TooltipUtils;
import com.yanny.ali.plugin.client.widget.LootTableWidget;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.function.Function;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.inputs.RecipeSlotUnderMouse;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.gui.widgets.ISlottedRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbility;
import net.yiran.jeitetra.util.Drawables;
import net.yiran.jeitetra.util.I18nWrapper;
import net.yiran.jeitetra.util.ItemUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import oshi.util.tuples.Pair;
import oshi.util.tuples.Triplet;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.tetra.blocks.workbench.action.ConfigActionImpl;
import se.mickelus.tetra.blocks.workbench.gui.ToolRequirementGui;
import se.mickelus.tetra.properties.PropertyHelper;

public class AliActionRecipeCategory extends ActionRecipeCategory {
   private static final int WIDTH = 162 + JeiScrollWidget.getScrollbarExtraWidth();
   private static final int HEIGHT = 148;
   private static final Map<ResourceLocation, GameplayLootType> LOOT_DATA = Collections.synchronizedMap(new HashMap<>());
   private static final Map<ConfigActionImpl, AliLootRenderState> RENDER_STATES = Collections.synchronizedMap(new IdentityHashMap<>());
   private final Minecraft mc;
   private final IGuiHelper guiHelper;

   public AliActionRecipeCategory(IGuiHelper guiHelper) {
      super(
         Component.translatable("jeitetra.action.title"),
         guiHelper.createDrawableItemLike(BuiltInRegistries.ITEM.get(ResourceLocation.parse("tetra:geode"))),
         WIDTH,
         148
      );
      this.guiHelper = guiHelper;
      this.mc = Minecraft.getInstance();
   }

   public static void updateLootData(byte[] fullCompressedData) {
      LOOT_DATA.clear();
      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         return;
      }

      AliClientRegistry clientRegistry = (AliClientRegistry)PluginManager.getInstance().clientRegistry;
      Pair<Map<ResourceLocation, IDataNode>, Map<ResourceLocation, IDataNode>> decompressed = GenericUtils.decompressLootData(
         clientRegistry, fullCompressedData, level.registryAccess()
      );

      for (Entry<ResourceLocation, IDataNode> entry : decompressed.getA().entrySet()) {
         LOOT_DATA.put(entry.getKey(), new GameplayLootType(entry.getValue(), entry.getKey(), GenericUtils.collectItems(entry.getValue())));
      }
   }

   public static void registerLootData(IRecipeRegistration registration) {
      GenericUtils.register(registration, (recipeRegistration, fullCompressedData) -> updateLootData(fullCompressedData));
   }

   @Override
   public void setRecipe(IRecipeLayoutBuilder builder, ConfigActionImpl configAction, IFocusGroup iFocusGroup) {
      IRecipeSlotBuilder inputSlotBuilder = builder.addInputSlot(66, 1).setBackground(Drawables.SLOT, 0, 0);
      List<ItemStack> items = ItemUtil.getItemsFromItemPredicate(configAction.requirement);
      if (items != null && !items.isEmpty()) {
         inputSlotBuilder.addItemStacks(items);
      }

      this.createAliLootSlots(builder, configAction);
   }

   @Override
   public void createRecipeExtras(IRecipeExtrasBuilder builder, ConfigActionImpl recipe, IFocusGroup focuses) {
      AliLootRenderState state = RENDER_STATES.get(recipe);
      if (state != null && state.widgetWrapper() != null && state.holders() != null) {
         Pair<List<IRecipeWidget>, List<IRecipeSlotDrawable>> additionalWidgets = this.getAliTitleWidgets(state.type());
         List<IRecipeWidget> scrollWidgets = new LinkedList<>((Collection<? extends IRecipeWidget>)additionalWidgets.getA());
         List<IRecipeSlotDrawable> slotDrawables = new LinkedList<>((Collection<? extends IRecipeSlotDrawable>)additionalWidgets.getB());
         scrollWidgets.add(state.widgetWrapper());

         for (int i = 0; i < state.holders().size(); i++) {
            Holder holder = state.holders().get(i);
            final int index = i;
            builder.getRecipeSlots().findSlotByName(this.getAliSlotName(recipe, index)).ifPresent(slotDrawable -> {
               scrollWidgets.add(
                  new JeiLootSlotWidget(
                     slotDrawable,
                     holder.rect().getX(),
                     holder.rect().getY(),
                     (Function<ItemStack, NumberInterval>)(s -> TooltipUtils.getSlotCount((IItemNode)TooltipUtils.getDisplayedOption(holder.options(), s)))
                  )
               );
               slotDrawables.add(slotDrawable);
            });
         }

         Rect renderRect = new Rect(0, 0, 162 + JeiScrollWidget.getScrollbarExtraWidth(), 108);
         JeiScrollWidget scrollWidget = new JeiScrollWidget(
            renderRect, state.widgetWrapper().getRect().width(), state.widgetWrapper().getRect().height() + 10, scrollWidgets
         );
         ShiftedAliScrollWidget shiftedScrollWidget = new ShiftedAliScrollWidget(scrollWidget, 40);
         builder.addSlottedWidget(shiftedScrollWidget, slotDrawables);
         builder.addInputHandler(shiftedScrollWidget);
      }
   }

   @Override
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

   private void createAliLootSlots(IRecipeLayoutBuilder builder, ConfigActionImpl configAction) {
      GameplayLootType type = LOOT_DATA.get(configAction.lootTable);
      if (type == null) {
         RENDER_STATES.remove(configAction);
      } else {
         List<Holder> holders = new LinkedList<>();
         IWidgetUtils utils = this.getJeiUtils(holders);
         RelativeRect rect = new RelativeRect(0, 10, 162, 0);
         AliLootRenderState state = new AliLootRenderState(
            type, new JeiWidgetWrapper(new LootTableWidget(utils, type.entry(), rect, 162)), holders
         );
         RENDER_STATES.put(configAction, state);
         type.inputs().forEach(item -> builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemStack(item));
         type.outputs().forEach(item -> builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(item));

         for (int i = 0; i < holders.size(); i++) {
            Holder holder = holders.get(i);
            IRecipeSlotBuilder slotBuilder = builder.addSlot(RecipeIngredientRole.RENDER_ONLY)
               .setBackground(this.guiHelper.getSlotDrawable(), -1, -1)
               .setSlotName(this.getAliSlotName(configAction, i))
               .setPosition(holder.rect().getX(), holder.rect().getY())
               .addRichTooltipCallback(
                  (slotView, tooltipBuilder) -> {
                     IDataNode option = TooltipUtils.getDisplayedOption(holder.options(), slotView.getDisplayedItemStack().orElse(ItemStack.EMPTY));
                     List<TooltipLine> lines = CoreTooltipUtils.toLines(
                        option.getTooltip(), 0, Minecraft.getInstance().options.advancedItemTooltips, TooltipUtils.getStyle(), TooltipUtils.getNumberOptions()
                     );
                     if (!lines.isEmpty()) {
                        tooltipBuilder.add(new ScrollableTooltip(lines));
                     }
                  }
               );

            for (IDataNode option : holder.options()) {
               slotBuilder.addItemStacks(((IItemNode)option).getItems());
            }
         }
      }
   }

   private Pair<List<IRecipeWidget>, List<IRecipeSlotDrawable>> getAliTitleWidgets(GameplayLootType type) {
      Triplet<Component, Component, Rect> title = GenericUtils.prepareGameplayTitle(type.id(), 162 - JeiScrollWidget.getScrollbarExtraWidth());
      return new Pair(
         List.of(
            this.createTextWidget((Component)title.getA(), 0, 0, false), new TooltipWidget((Component)title.getB(), (Rect)title.getC())
         ),
         List.of()
      );
   }

   @NotNull
   private IRecipeWidget createTextWidget(final Component component, final int x, final int y, final boolean centered) {
      return this.guiHelper.createWidgetFromDrawable(new IDrawable() {
         public int getWidth() {
            return 162;
         }

         public int getHeight() {
            return 8;
         }

         public void draw(GuiGraphics guiGraphics, int xOffset, int yOffset) {
            if (centered) {
               int width = Minecraft.getInstance().font.width(component);
               guiGraphics.drawString(Minecraft.getInstance().font, component, x - width / 2, y, 0, false);
            } else {
               guiGraphics.drawString(Minecraft.getInstance().font, component, x, y, 0, false);
            }
         }
      }, x, 0);
   }

   @NotNull
   private IWidgetUtils getJeiUtils(final List<Holder> holders) {
      return new ClientUtils() {
         @Nullable
         public String getTranslationKey(int index) {
            return null;
         }

         @NotNull
         public TooltipNodePalette getTooltipCache() {
            return ((AliClientRegistry)PluginManager.getInstance().clientRegistry).getTooltipCache();
         }

         @Override
         public void addSlotWidget(List<IDataNode> options, RelativeRect rect) {
            holders.add(new Holder(options, rect));
         }
      };
   }

   private String getAliSlotName(ConfigActionImpl recipe, int index) {
      return "ali_loot_" + System.identityHashCode(recipe) + "_" + index;
   }

   private static record AliLootRenderState(GameplayLootType type, JeiWidgetWrapper widgetWrapper, List<Holder> holders) {
   }

   private static record ShiftedAliScrollWidget(JeiScrollWidget widget, int yOffset) implements ISlottedRecipeWidget, IJeiInputHandler {
      @NotNull
      public ScreenPosition getPosition() {
         ScreenPosition position = this.widget.getPosition();
         return new ScreenPosition(position.x(), position.y() + this.yOffset);
      }

      @NotNull
      public ScreenRectangle getArea() {
         ScreenRectangle area = this.widget.getArea();
         return new ScreenRectangle(area.left(), area.top() + this.yOffset, area.width(), area.height());
      }

      @NotNull
      public Optional<RecipeSlotUnderMouse> getSlotUnderMouse(double mouseX, double mouseY) {
         return this.widget.getSlotUnderMouse(mouseX, mouseY).map(slot -> slot.addOffset(0, this.yOffset));
      }

      public void drawWidget(GuiGraphics guiGraphics, double mouseX, double mouseY) {
         this.widget.drawWidget(guiGraphics, mouseX, mouseY);
      }

      public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
         this.widget.getTooltip(tooltip, mouseX, mouseY);
      }

      public boolean handleInput(double mouseX, double mouseY, IJeiUserInput userInput) {
         return this.widget.handleInput(mouseX, mouseY, userInput);
      }

      public boolean handleMouseScrolled(double mouseX, double mouseY, double scrollDeltaX, double scrollDeltaY) {
         return this.widget.handleMouseScrolled(mouseX, mouseY, scrollDeltaX, scrollDeltaY);
      }

      public boolean handleMouseDragged(double mouseX, double mouseY, Key mouseKey, double dragX, double dragY) {
         return this.widget.handleMouseDragged(mouseX, mouseY, mouseKey, dragX, dragY);
      }
   }

   private static record TooltipWidget(Component component, Rect rect) implements IRecipeWidget {
      @NotNull
      public ScreenPosition getPosition() {
         return new ScreenPosition(this.rect.x(), this.rect.y());
      }

      public void getTooltip(ITooltipBuilder tooltip, double mouseX, double mouseY) {
         if (this.rect.contains((int)mouseX, (int)mouseY)) {
            tooltip.add(this.component);
         }
      }
   }
}
