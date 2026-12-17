package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.client.HoloMaterialDossierButtonGui;
import io.github.createdelight.tetrainsight.client.HoloMaterialDossierLifecycleAccess;
import io.github.createdelight.tetrainsight.client.HoloMaterialDossierModalAccess;
import io.github.createdelight.tetrainsight.client.HoloMaterialDossierPanelGui;
import io.github.createdelight.tetrainsight.integration.tetra.MaterialInsightIndex;
import io.github.createdelight.tetrainsight.integration.tetra.model.MaterialProfileSnapshot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.tetra.items.modular.impl.holo.gui.HoloGui;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.material.HoloMaterialDetailGui;
import se.mickelus.tetra.module.data.MaterialData;

@Mixin(
   value = {HoloMaterialDetailGui.class},
   remap = false
)
public abstract class HoloMaterialDetailGuiMixin implements HoloMaterialDossierLifecycleAccess {
   @Shadow
   @Final
   private GuiElement content;
   @Unique
   private HoloMaterialDossierButtonGui tetraInsight$dossierButton;
   @Unique
   private HoloMaterialDossierPanelGui tetraInsight$dossierPanel;
   @Unique
   private String tetraInsight$materialKey = "";
   @Unique
   private boolean tetraInsight$dossierAvailable;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addMaterialDossier(int x, int y, int width, CallbackInfo ci) {
      HoloMaterialDetailGui self = (HoloMaterialDetailGui)(Object)this;
      this.tetraInsight$dossierButton = new HoloMaterialDossierButtonGui(Math.max(2, width - 58), 2, () -> {
         this.tetraInsight$dossierPanel.toggle();
         this.tetraInsight$dossierButton.setActive(this.tetraInsight$dossierPanel.isVisible());
      });
      this.tetraInsight$dossierButton.setVisible(false);
      self.addChild(this.tetraInsight$dossierButton);
      this.tetraInsight$dossierPanel = new HoloMaterialDossierPanelGui(0, -76, width, 205, this::tetraInsight$setDossierModal);
      self.addChild(this.tetraInsight$dossierPanel);
   }

   @Inject(
      method = {"update"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$updateMaterialDossier(MaterialData selected, MaterialData hovered, CallbackInfo ci) {
      MaterialData displayed = hovered != null ? hovered : selected;
      if (displayed != null && displayed.key != null) {
         MaterialProfileSnapshot profile = MaterialInsightIndex.findProfile(displayed.key).orElse(null);
         boolean available = profile != null;
         this.tetraInsight$dossierAvailable = available;
         this.tetraInsight$dossierButton.setEnabled(available);
         this.tetraInsight$dossierButton.update(available ? MaterialInsightIndex.usageCount(displayed.key) : 0);
         this.tetraInsight$materialKey = displayed.key;
         this.tetraInsight$dossierPanel.update(profile);
         this.tetraInsight$dossierButton.setVisible(!this.tetraInsight$dossierPanel.isVisible());
         this.tetraInsight$dossierButton.setActive(this.tetraInsight$dossierPanel.isVisible());
      } else {
         this.tetraInsight$materialKey = "";
         this.tetraInsight$dossierAvailable = false;
         this.tetraInsight$dossierButton.setVisible(false);
         this.tetraInsight$dossierPanel.update(null);
      }
   }

   @Inject(
      method = {"hide"},
      at = {@At("HEAD")},
      remap = false
   )
   private void tetraInsight$closeMaterialDossier(CallbackInfo ci) {
      if (this.tetraInsight$dossierPanel != null) {
         this.tetraInsight$dossierPanel.closeImmediately();
      }
   }

   @Unique
   private void tetraInsight$setDossierModal(boolean open) {
      this.content.updateFocusState(0, 0, -1000000, -1000000);
      this.content.setVisible(!open);
      this.tetraInsight$dossierButton.setVisible(!open && !this.tetraInsight$materialKey.isBlank());
      this.tetraInsight$dossierButton.setEnabled(this.tetraInsight$dossierAvailable);
      this.tetraInsight$dossierButton.setActive(open);
      ((HoloMaterialDossierModalAccess)HoloGui.getInstance()).tetraInsight$setMaterialDossierModal(open);
   }

   @Override
   public void tetraInsight$resetMaterialDossier() {
      if (this.tetraInsight$dossierPanel != null) {
         this.tetraInsight$dossierPanel.reset();
      }

      this.tetraInsight$materialKey = "";
      this.tetraInsight$dossierAvailable = false;
      if (this.tetraInsight$dossierButton != null) {
         this.tetraInsight$dossierButton.setVisible(false);
         this.tetraInsight$dossierButton.setActive(false);
      }

      this.content.setVisible(true);
   }
}
