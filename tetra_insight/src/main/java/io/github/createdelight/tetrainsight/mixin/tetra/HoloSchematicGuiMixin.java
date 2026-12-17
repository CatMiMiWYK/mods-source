package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.client.HoloHoningTargetAccess;
import io.github.createdelight.tetrainsight.client.HoloImprovementButtonAccess;
import io.github.createdelight.tetrainsight.client.HoloImprovementCountAccess;
import io.github.createdelight.tetrainsight.client.HoloMaterialImpactButtonGui;
import io.github.createdelight.tetrainsight.client.HoloMaterialImpactPanelGui;
import io.github.createdelight.tetrainsight.client.HoloSchematicImprovementEntryAccess;
import io.github.createdelight.tetrainsight.client.HoloSchematicVariantNavigationAccess;
import io.github.createdelight.tetrainsight.client.HoloSortMaterialScalingAccess;
import io.github.createdelight.tetrainsight.integration.tetra.TetraDataProbe;
import io.github.createdelight.tetrainsight.integration.tetra.model.TranslationProvenance;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.impl.GuiHorizontalLayoutGroup;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloImprovementButton;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloMaterialTranslationGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloSchematicGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloSortButton;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.schematic.HoloVariantDetailGui;
import se.mickelus.tetra.module.schematic.OutcomePreview;
import se.mickelus.tetra.module.schematic.UpgradeSchematic;

@Mixin(
   value = {HoloSchematicGui.class},
   remap = false
)
public abstract class HoloSchematicGuiMixin implements HoloSchematicImprovementEntryAccess, HoloHoningTargetAccess, HoloSchematicVariantNavigationAccess {
   @Shadow
   @Final
   private Consumer<OutcomePreview> onVariantOpen;
   @Shadow
   @Final
   private HoloVariantDetailGui detail;
   @Shadow
   @Final
   private GuiElement listGroup;
   @Shadow
   @Final
   private HoloMaterialTranslationGui translation;
   @Shadow
   @Final
   private HoloSortButton sortbutton;
   @Shadow
   private OutcomePreview selectedVariant;
   @Unique
   private HoloImprovementButton tetraInsight$improvementEntry;
   @Unique
   private HoloMaterialImpactButtonGui tetraInsight$materialImpactButton;
   @Unique
   private HoloMaterialImpactPanelGui tetraInsight$materialImpactPanel;

   @Shadow
   private void onVariantSelect(OutcomePreview preview) {
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addPersistentImprovementEntry(int x, int y, int width, int height, Consumer<OutcomePreview> onVariantOpen, CallbackInfo ci) {
      this.tetraInsight$improvementEntry = new HoloImprovementButton(0, 0, () -> {
         if (this.selectedVariant != null) {
            this.onVariantOpen.accept(this.selectedVariant);
         }
      });
      ((HoloImprovementButtonAccess)this.tetraInsight$improvementEntry).tetraInsight$showSelectionPrompt();
      this.tetraInsight$repositionImprovementEntry();
      HoloSchematicGui self = (HoloSchematicGui)(Object)this;
      self.addChild(this.tetraInsight$improvementEntry);
      this.tetraInsight$materialImpactPanel = new HoloMaterialImpactPanelGui(4, 14, () -> this.tetraInsight$materialImpactButton.setActive(false));
      this.tetraInsight$materialImpactButton = new HoloMaterialImpactButtonGui(() -> {
         this.tetraInsight$materialImpactPanel.toggle();
         this.tetraInsight$materialImpactButton.setActive(this.tetraInsight$materialImpactPanel.isVisible());
      });
      this.translation.setVisible(false);
      this.translation.setWidth(0);
      this.listGroup.getChildren(GuiHorizontalLayoutGroup.class).stream().filter(group -> group.getY() == 0).findFirst().ifPresent(group -> {
         ArrayList<GuiElement> existingControls = new ArrayList<>(group.getChildren());
         group.clearChildren();
         group.addChild(this.tetraInsight$materialImpactButton);
         existingControls.forEach(group::addChild);
         group.forceLayout();
      });
      self.addChild(this.tetraInsight$materialImpactPanel);
   }

   @Inject(
      method = {"update"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$resetPersistentImprovementEntry(ItemStack item, String slot, UpgradeSchematic schematic, CallbackInfo ci) {
      this.tetraInsight$refreshImprovementEntry();
      TetraDataProbe.findSchematic(schematic.getKey())
         .filter(snapshot -> snapshot.displayTranslation().provenance() != TranslationProvenance.UNAVAILABLE)
         .ifPresentOrElse(snapshot -> {
            this.tetraInsight$materialImpactPanel.update(snapshot);
            this.tetraInsight$materialImpactButton.setEnabled(true);
         }, () -> this.tetraInsight$materialImpactButton.setEnabled(false));
      this.tetraInsight$materialImpactPanel.close();
   }

   @Inject(
      method = {"update"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$setActualSorterTargets(ItemStack item, String slot, UpgradeSchematic schematic, CallbackInfo ci) {
      ((HoloSortMaterialScalingAccess)this.sortbutton).tetraInsight$setActualMaterialScaling(TetraDataProbe.findActualMaterialScaling(schematic.getKey()));
   }

   @Inject(
      method = {"onVariantSelect"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$updatePersistentImprovementEntry(OutcomePreview preview, CallbackInfo ci) {
      this.tetraInsight$refreshImprovementEntry();
   }

   @Inject(
      method = {"openVariant"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$closeMaterialImpactForVariant(OutcomePreview preview, CallbackInfo ci) {
      this.tetraInsight$materialImpactPanel.close();
   }

   @Inject(
      method = {"onHide"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$closeMaterialImpactWhenHidden(CallbackInfoReturnable<Boolean> cir) {
      this.tetraInsight$materialImpactPanel.close();
   }

   @Unique
   private void tetraInsight$refreshImprovementEntry() {
      if (this.selectedVariant == null) {
         ((HoloImprovementButtonAccess)this.tetraInsight$improvementEntry).tetraInsight$showSelectionPrompt();
      } else {
         int count = ((HoloImprovementCountAccess)this.detail).tetraInsight$improvementCount();
         this.tetraInsight$improvementEntry.updateCount(count);
      }

      this.tetraInsight$repositionImprovementEntry();
   }

   @Unique
   private void tetraInsight$repositionImprovementEntry() {
      HoloSchematicGui self = (HoloSchematicGui)(Object)this;
      this.tetraInsight$improvementEntry.setX(self.getWidth() - this.tetraInsight$improvementEntry.getWidth());
      this.tetraInsight$improvementEntry.setY(0);
   }

   @Override
   public int tetraInsight$improvementEntryX() {
      return this.tetraInsight$improvementEntry.getX();
   }

   @Override
   public int tetraInsight$improvementEntryWidth() {
      return this.tetraInsight$improvementEntry.getWidth();
   }

   @Override
   public int tetraInsight$toolbarContentWidth() {
      return tetraInsight$findToolbarWidth((HoloSchematicGui)(Object)this, 0, 0);
   }

   @Override
   public void tetraInsight$setHoningTarget(ItemStack targetStack) {
      ((HoloHoningTargetAccess)this.detail).tetraInsight$setHoningTarget(targetStack);
   }

   @Override
   public void tetraInsight$openVariantImprovements(OutcomePreview preview) {
      this.onVariantSelect(preview);
      this.onVariantOpen.accept(preview);
   }

   @Unique
   private static int tetraInsight$findToolbarWidth(GuiElement parent, int offsetX, int offsetY) {
      int result = 0;

      for (GuiElement child : parent.getChildren()) {
         int childX = offsetX + child.getX();
         int childY = offsetY + child.getY();
         if (child instanceof GuiHorizontalLayoutGroup && childY == 0) {
            result = Math.max(result, childX + child.getWidth());
         }

         result = Math.max(result, tetraInsight$findToolbarWidth(child, childX, childY));
      }

      return result;
   }
}
