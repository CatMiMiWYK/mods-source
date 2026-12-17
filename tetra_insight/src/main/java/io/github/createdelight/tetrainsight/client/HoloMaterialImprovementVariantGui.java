package io.github.createdelight.tetrainsight.client;

import io.github.createdelight.tetrainsight.TetraInsight;
import io.github.createdelight.tetrainsight.integration.tetra.MaterialGlyphTintResolver;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialGlyphTintSnapshot;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLEnvironment;
import se.mickelus.mutil.gui.GuiTexture;
import se.mickelus.mutil.gui.GuiItem.CountMode;
import se.mickelus.tetra.blocks.workbench.gui.GuiModuleGlyph;
import se.mickelus.tetra.gui.GuiItemRolling;
import se.mickelus.tetra.gui.GuiTextures;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementVariantGui;
import se.mickelus.tetra.module.ItemModuleMajor;
import se.mickelus.tetra.module.data.GlyphData;
import se.mickelus.tetra.module.data.ImprovementData;
import se.mickelus.tetra.module.schematic.OutcomePreview;

public class HoloMaterialImprovementVariantGui extends HoloImprovementVariantGui {
   private static final int tetraInsight$SELECTED_COLOR = 9408463;
   private static final Set<String> tetraInsight$loggedMaterialGlyphs = ConcurrentHashMap.newKeySet();
   private final GuiTexture tetraInsight$backdrop;
   private final GuiItemRolling tetraInsight$material;
   private Component tetraInsight$tooltipTitle;
   private boolean tetraInsight$muted;
   private boolean tetraInsight$selected;

   public HoloMaterialImprovementVariantGui(
      int x,
      int y,
      String label,
      int labelStart,
      String schematicKey,
      String slot,
      OutcomePreview preview,
      boolean nextInSeries,
      Consumer<OutcomePreview> onVariantHover,
      Consumer<OutcomePreview> onVariantBlur,
      Consumer<OutcomePreview> onVariantSelect
   ) {
      super(x, y, label, labelStart, preview, nextInSeries, onVariantHover, onVariantBlur, onVariantSelect);
      this.setX(x);
      this.clearChildren();
      this.setWidth(11);
      this.tetraInsight$backdrop = new GuiTexture(0, 0, 11, 11, 68, 0, GuiTextures.workbench);
      this.addChild(this.tetraInsight$backdrop);
      this.addChild(new GuiModuleGlyph(2, 2, 8, 8, tetraInsight$resolveMaterialGlyph(schematicKey, preview, slot)).setShift(false));
      this.tetraInsight$material = new GuiItemRolling(-1, -1)
         .setCountVisibility(CountMode.never)
         .setItems(
            preview.materials == null
               ? new ItemStack[0]
               : Arrays.stream(preview.materials).filter(stack -> stack != null && !stack.isEmpty()).toArray(ItemStack[]::new)
         );
   }

   private static GlyphData tetraInsight$resolveMaterialGlyph(String schematicKey, OutcomePreview preview, String slot) {
      MaterialGlyphTintSnapshot resolvedTint = MaterialGlyphTintResolver.resolve(schematicKey, preview).orElse(null);
      if (resolvedTint != null) {
         GlyphData source = preview.glyph;
         GlyphData tinted = new GlyphData(source.textureLocation, source.textureX, source.textureY, resolvedTint.glyphTint());
         tetraInsight$logResolvedTint(schematicKey, preview, resolvedTint);
         return tinted;
      } else {
         if (preview.itemStack.getItem() instanceof IModularItem modularItem
            && modularItem.getModuleFromSlot(preview.itemStack, slot) instanceof ItemModuleMajor majorModule) {
            ImprovementData improvement = majorModule.getImprovement(preview.itemStack, preview.variantKey);
            if (improvement != null && improvement.glyph != null) {
               return improvement.glyph;
            }
         }

         return preview.glyph;
      }
   }

   private static void tetraInsight$logResolvedTint(String schematicKey, OutcomePreview preview, MaterialGlyphTintSnapshot tint) {
      if (!FMLEnvironment.production) {
         String identity = schematicKey + "|" + preview.variantKey + "|" + tint.materialKey();
         if (tetraInsight$loggedMaterialGlyphs.add(identity)) {
            TetraInsight.LOGGER
               .info(
                  "Resolved material improvement glyph: schematic={}, variant={}, material={}, tint=#{}",
                  new Object[]{schematicKey, preview.variantKey, tint.materialKey(), String.format("%06X", tint.glyphTint() & 16777215)}
               );
         }
      }
   }

   protected void drawChildren(GuiGraphics graphics, int x, int y, int mouseX, int mouseY, int guiLeft, int guiTop, float partialTicks) {
      super.drawChildren(graphics, x, y, mouseX, mouseY, guiLeft, guiTop, partialTicks);
      if (Screen.hasShiftDown()) {
         this.tetraInsight$material
            .draw(graphics, x + this.tetraInsight$material.getX(), y + this.tetraInsight$material.getY(), mouseX, mouseY, guiLeft, guiTop, partialTicks);
      }
   }

   protected void onFocus() {
      super.onFocus();
      this.tetraInsight$backdrop.setColor(16777164);
   }

   protected void onBlur() {
      super.onBlur();
      this.tetraInsight$applyBackdropColor();
   }

   public void setMuted(boolean muted) {
      super.setMuted(muted);
      this.tetraInsight$muted = muted;
      this.tetraInsight$selected = false;
      this.tetraInsight$applyBackdropColor();
   }

   public void tetraInsight$setSelectionState(boolean groupActive, boolean selected, boolean available) {
      this.tetraInsight$muted = !available || groupActive && !selected;
      this.tetraInsight$selected = selected;
      super.setMuted(this.tetraInsight$muted);
      this.tetraInsight$applyBackdropColor();
   }

   public void tetraInsight$setTooltipTitle(String title, int tint) {
      this.tetraInsight$tooltipTitle = Component.literal(title).withStyle(style -> style.withColor(tint));
   }

   public List<Component> getTooltipLines() {
      List<Component> original = super.getTooltipLines();
      if (this.tetraInsight$tooltipTitle == null) {
         return original;
      } else {
         List<Component> tooltip = original == null ? new ArrayList<>() : new ArrayList<>(original);
         if (tooltip.isEmpty()) {
            tooltip.add(this.tetraInsight$tooltipTitle);
         } else {
            tooltip.set(0, this.tetraInsight$tooltipTitle);
         }

         return tooltip;
      }
   }

   private void tetraInsight$applyBackdropColor() {
      this.tetraInsight$backdrop.setColor(this.tetraInsight$selected ? 9408463 : (this.tetraInsight$muted ? 8355711 : 16777215));
   }
}
