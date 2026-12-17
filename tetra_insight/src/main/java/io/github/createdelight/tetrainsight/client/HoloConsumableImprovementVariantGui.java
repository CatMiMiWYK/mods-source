package io.github.createdelight.tetrainsight.client;

import io.github.createdelight.tetrainsight.mixin.tetra.HoloImprovementVariantGuiAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.tetra.gui.GuiItemRolling;
import se.mickelus.tetra.gui.GuiTextures;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementVariantGui;
import se.mickelus.tetra.module.schematic.OutcomePreview;

public class HoloConsumableImprovementVariantGui extends HoloImprovementVariantGui {
   private static final int tetraInsight$MAX_TOOLTIP_MATERIALS = 6;
   private static final int tetraInsight$HOVER_COLOR = 16777164;
   private static final int tetraInsight$SELECTED_COLOR = 9408463;
   private final ItemStack[] tetraInsight$materials;
   private final GuiTexture tetraInsight$materialBackdrop;
   private final GuiItemRolling tetraInsight$material;
   private Component tetraInsight$tooltipTitle;
   private boolean tetraInsight$muted;
   private boolean tetraInsight$selected;

   public HoloConsumableImprovementVariantGui(
      int x,
      int y,
      String label,
      int labelStart,
      OutcomePreview preview,
      boolean nextInSeries,
      Consumer<OutcomePreview> onVariantHover,
      Consumer<OutcomePreview> onVariantBlur,
      Consumer<OutcomePreview> onVariantSelect
   ) {
      super(x, y, label, labelStart, preview, nextInSeries, onVariantHover, onVariantBlur, onVariantSelect);
      this.setX(x);
      this.setWidth(19);
      this.tetraInsight$materials = preview.materials == null
         ? new ItemStack[0]
         : Arrays.stream(preview.materials).filter(stack -> stack != null && !stack.isEmpty()).toArray(ItemStack[]::new);
      this.tetraInsight$materialBackdrop = new GuiTexture(0, 0, 17, 11, 0, 0, GuiTextures.holo);
      this.tetraInsight$material = new GuiItemRolling(-1, -1).setItems(this.tetraInsight$materials);
   }

   protected void drawChildren(GuiGraphics graphics, int x, int y, int mouseX, int mouseY, int guiLeft, int guiTop, float partialTicks) {
      super.drawChildren(graphics, x, y, mouseX, mouseY, guiLeft, guiTop, partialTicks);
      if (Screen.hasShiftDown()) {
         this.tetraInsight$materialBackdrop.draw(graphics, x, y, mouseX, mouseY, guiLeft, guiTop, partialTicks);
         this.tetraInsight$material
            .draw(graphics, x + this.tetraInsight$material.getX(), y + this.tetraInsight$material.getY(), mouseX, mouseY, guiLeft, guiTop, partialTicks);
      }
   }

   protected void onFocus() {
      super.onFocus();
      this.tetraInsight$materialBackdrop.setColor(16777164);
      this.tetraInsight$applySelectionTint(true);
   }

   protected void onBlur() {
      super.onBlur();
      this.tetraInsight$materialBackdrop.setColor(this.tetraInsight$muted ? 8355711 : 16777215);
      this.tetraInsight$applySelectionTint(false);
   }

   public void setMuted(boolean muted) {
      super.setMuted(muted);
      this.tetraInsight$muted = muted;
      this.tetraInsight$selected = false;
      this.tetraInsight$materialBackdrop.setColor(muted ? 8355711 : 16777215);
      this.tetraInsight$applySelectionTint(false);
   }

   public void tetraInsight$setSelectionState(boolean groupActive, boolean selected, boolean available) {
      this.tetraInsight$muted = !available || groupActive && !selected;
      this.tetraInsight$selected = selected;
      super.setMuted(this.tetraInsight$muted);
      this.tetraInsight$materialBackdrop.setColor(this.tetraInsight$muted ? 8355711 : 16777215);
      this.tetraInsight$applySelectionTint(false);
   }

   private void tetraInsight$applySelectionTint(boolean focused) {
      HoloImprovementVariantGuiAccessor access = (HoloImprovementVariantGuiAccessor)this;
      int color = focused ? 16777164 : (this.tetraInsight$selected ? 9408463 : (this.tetraInsight$muted ? 8355711 : 16777215));
      access.tetraInsight$getBackdrop().setColor(color);
      access.tetraInsight$getLabel().setColor(!focused && !this.tetraInsight$selected ? color : 16777164);
   }

   public void tetraInsight$setTooltipTitle(String title, int tint) {
      this.tetraInsight$tooltipTitle = Component.literal(title).withStyle(style -> style.withColor(tint));
   }

   public List<Component> getTooltipLines() {
      List<Component> original = super.getTooltipLines();
      if (original == null) {
         return null;
      } else {
         List<Component> tooltip = new ArrayList<>(original);
         if (this.tetraInsight$tooltipTitle != null) {
            if (tooltip.isEmpty()) {
               tooltip.add(this.tetraInsight$tooltipTitle);
            } else {
               tooltip.set(0, this.tetraInsight$tooltipTitle);
            }
         }

         if (!Screen.hasShiftDown()) {
            tooltip.add(Component.translatable("tetra_insight.holo.improvement.hold_shift_consumables").withStyle(ChatFormatting.DARK_GRAY));
            return tooltip;
         } else {
            tooltip.add(Component.translatable("tetra_insight.holo.improvement.consumables").withStyle(ChatFormatting.GRAY));
            int shown = Math.min(this.tetraInsight$materials.length, 6);

            for (int index = 0; index < shown; index++) {
               ItemStack stack = this.tetraInsight$materials[index];
               tooltip.add(Component.literal("  ").append(stack.getHoverName()).append(stack.getCount() > 1 ? " ×" + stack.getCount() : ""));
            }

            if (this.tetraInsight$materials.length > shown) {
               tooltip.add(
                  Component.translatable("tetra_insight.holo.improvement.more_consumables", new Object[]{this.tetraInsight$materials.length - shown})
                     .withStyle(ChatFormatting.DARK_GRAY)
               );
            }

            return tooltip;
         }
      }
   }
}
