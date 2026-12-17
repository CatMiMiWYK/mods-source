package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.client.HoloMaterialDossierLifecycleAccess;
import io.github.createdelight.tetrainsight.client.HoloMaterialDossierModalAccess;
import io.github.createdelight.tetrainsight.client.HoloMaterialDossierPanelGui;
import io.github.createdelight.tetrainsight.client.HoloMaterialGroupFoldAccess;
import io.github.createdelight.tetrainsight.client.HoloMaterialSelectionAccess;
import io.github.createdelight.tetrainsight.client.HoloSpecialMaterialDossierAccess;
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
import se.mickelus.mutil.gui.impl.GuiHorizontalScrollable;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.material.HoloMaterialDetailGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.material.HoloMaterialListGui;
import se.mickelus.tetra.module.data.MaterialData;

@Mixin(
   value = {HoloMaterialListGui.class},
   remap = false
)
public abstract class HoloMaterialListGuiMixin
   implements HoloMaterialSelectionAccess,
   HoloMaterialDossierModalAccess,
   HoloMaterialDossierLifecycleAccess,
   HoloSpecialMaterialDossierAccess {
   @Shadow
   @Final
   private GuiHorizontalScrollable groupsScroll;
   @Shadow
   @Final
   private GuiHorizontalLayoutGroup groups;
   @Shadow
   @Final
   private HoloMaterialDetailGui detail;
   @Shadow
   private MaterialData hoveredItem;
   @Unique
   private boolean tetraInsight$dossierModal;
   @Unique
   private HoloMaterialDossierPanelGui tetraInsight$specialDossierPanel;
   @Unique
   private boolean tetraInsight$specialDossierOpen;
   @Unique
   private boolean tetraInsight$specialDetailWasVisible;
   @Unique
   private boolean tetraInsight$specialDetailStateCaptured;

   @Shadow
   private void onSelect(MaterialData material) {
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addSpecialDossier(int x, int y, int width, int height, CallbackInfo ci) {
      HoloMaterialListGui self = (HoloMaterialListGui)(Object)this;
      this.tetraInsight$specialDossierPanel = new HoloMaterialDossierPanelGui(0, 0, width, 205, this::tetraInsight$onSpecialDossierVisibilityChanged);
      self.addChild(this.tetraInsight$specialDossierPanel);
   }

   @Inject(
      method = {"updateGroups"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$configureMaterialGroupFolds(CallbackInfo ci) {
      for (GuiElement child : this.groups.getChildren()) {
         if (child instanceof HoloMaterialGroupFoldAccess group) {
            group.tetraInsight$configureFold(() -> this.tetraInsight$toggleGroup(group));
         }
      }

      this.tetraInsight$refreshGroupLayout();
   }

   @Unique
   private void tetraInsight$toggleGroup(HoloMaterialGroupFoldAccess target) {
      boolean expandTarget = !target.tetraInsight$isExpanded();

      for (GuiElement child : this.groups.getChildren()) {
         if (child instanceof HoloMaterialGroupFoldAccess group) {
            group.tetraInsight$setExpanded(expandTarget && group == target);
         }
      }

      this.tetraInsight$refreshGroupLayout();
   }

   @Unique
   private void tetraInsight$refreshGroupLayout() {
      this.groups.forceLayout();
      this.groupsScroll.markDirty();
      this.groupsScroll.forceRefreshBounds();
   }

   @Inject(
      method = {"onMouseClick"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private void tetraInsight$blockModalRightClick(int mouseX, int mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
      if (this.tetraInsight$dossierModal && button == 1) {
         cir.setReturnValue(true);
      }
   }

   @Override
   public void tetraInsight$setMaterialDossierModal(boolean open) {
      this.tetraInsight$dossierModal = open;
      if (open) {
         this.groupsScroll.updateFocusState(0, 0, -1000000, -1000000);
         this.hoveredItem = null;
         this.groupsScroll.setVisible(false);
      } else if (this.tetraInsight$specialDossierOpen) {
         this.tetraInsight$specialDossierOpen = false;
         if (this.tetraInsight$specialDossierPanel != null) {
            this.tetraInsight$specialDossierPanel.closeImmediately();
            this.tetraInsight$specialDossierPanel.reset();
         }

         this.tetraInsight$restoreSpecialDetailVisibility();
         this.groupsScroll.setVisible(true);
      } else {
         this.groupsScroll.setVisible(true);
      }
   }

   @Override
   public boolean tetraInsight$isMaterialDossierModal() {
      return this.tetraInsight$dossierModal;
   }

   @Override
   public void tetraInsight$resetMaterialDossier() {
      this.tetraInsight$dossierModal = false;
      boolean hadSpecialDossier = this.tetraInsight$specialDossierOpen || this.tetraInsight$specialDetailStateCaptured;
      this.tetraInsight$specialDossierOpen = false;
      this.groupsScroll.updateFocusState(0, 0, -1000000, -1000000);
      this.hoveredItem = null;
      this.onSelect(null);
      this.groupsScroll.setVisible(true);
      if (this.tetraInsight$specialDossierPanel != null) {
         this.tetraInsight$specialDossierPanel.reset();
      }

      if (hadSpecialDossier) {
         this.tetraInsight$restoreSpecialDetailVisibility();
      }

      ((HoloMaterialDossierLifecycleAccess)this.detail).tetraInsight$resetMaterialDossier();
   }

   @Override
   public void tetraInsight$openSpecialMaterial(ItemStack stack) {
      if (stack != null && !stack.isEmpty() && this.tetraInsight$specialDossierPanel != null) {
         if (!this.tetraInsight$specialDossierOpen) {
            this.tetraInsight$specialDetailWasVisible = this.detail.isVisible();
            this.tetraInsight$specialDetailStateCaptured = true;
         }

         this.tetraInsight$specialDossierOpen = true;
         this.tetraInsight$dossierModal = true;
         this.groupsScroll.updateFocusState(0, 0, -1000000, -1000000);
         this.hoveredItem = null;
         this.groupsScroll.setVisible(false);
         this.detail.setVisible(false);
         this.tetraInsight$specialDossierPanel.updateSpecial(stack);
         this.tetraInsight$specialDossierPanel.open();
      }
   }

   @Unique
   private void tetraInsight$onSpecialDossierVisibilityChanged(boolean visible) {
      if (!visible) {
         this.tetraInsight$specialDossierOpen = false;
         this.tetraInsight$dossierModal = false;
         this.tetraInsight$restoreSpecialDetailVisibility();
         this.groupsScroll.setVisible(true);
      }
   }

   @Unique
   private void tetraInsight$restoreSpecialDetailVisibility() {
      if (this.tetraInsight$specialDetailStateCaptured) {
         this.detail.setVisible(this.tetraInsight$specialDetailWasVisible);
         this.tetraInsight$specialDetailStateCaptured = false;
      }
   }

   @Override
   public boolean tetraInsight$selectMaterial(String materialKey) {
      MaterialData material = DataManager.instance
         .materialData
         .getData()
         .values()
         .stream()
         .filter(candidate -> candidate != null && materialKey.equals(candidate.key))
         .findFirst()
         .orElse(null);
      if (material == null) {
         return false;
      } else {
         this.groupsScroll.updateFocusState(0, 0, -1000000, -1000000);
         this.hoveredItem = null;
         this.onSelect(material);
         return true;
      }
   }
}
