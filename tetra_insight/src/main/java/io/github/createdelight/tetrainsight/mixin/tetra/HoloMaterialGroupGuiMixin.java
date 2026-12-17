package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.client.HoloGroupFoldController;
import io.github.createdelight.tetrainsight.client.HoloMaterialGroupFoldAccess;
import java.util.List;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.mutil.gui.GuiElement;
import se.mickelus.mutil.gui.animation.KeyframeAnimation;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.material.HoloMaterialGroupGui;
import se.mickelus.tetra.module.data.MaterialData;

@Mixin(
   value = {HoloMaterialGroupGui.class},
   remap = false
)
public abstract class HoloMaterialGroupGuiMixin implements HoloMaterialGroupFoldAccess {
   @Shadow
   @Final
   private GuiElement materialsContainer;
   @Shadow
   @Final
   private KeyframeAnimation[] itemAnimations;
   private HoloGroupFoldController<MaterialData> tetraInsight$fold;

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$addFoldControl(
      int x,
      int y,
      String category,
      List<MaterialData> materials,
      int animationOffset,
      Consumer<MaterialData> onHover,
      Consumer<MaterialData> onBlur,
      Consumer<MaterialData> onSelect,
      CallbackInfo ci
   ) {
      this.tetraInsight$fold = new HoloGroupFoldController<>(
         (GuiElement)(Object)this, this.materialsContainer, HoloMaterialGroupGui.class.getName(), category, materials, this.itemAnimations, 7
      );
   }

   @Inject(
      method = {"animateIn"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$restoreFoldAfterAnimation(CallbackInfo ci) {
      if (this.tetraInsight$fold != null) {
         this.tetraInsight$fold.reapplyLayout();
      }
   }

   @Inject(
      method = {"updateSelection"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$pinSelectedMaterial(MaterialData selected, CallbackInfo ci) {
      if (this.tetraInsight$fold != null) {
         this.tetraInsight$fold.updateSelection(selected);
      }
   }

   @Override
   public void tetraInsight$configureFold(Runnable onToggle) {
      if (this.tetraInsight$fold != null) {
         this.tetraInsight$fold.configureFold(onToggle);
      }
   }

   @Override
   public boolean tetraInsight$isExpanded() {
      return this.tetraInsight$fold != null && this.tetraInsight$fold.isExpanded();
   }

   @Override
   public void tetraInsight$setExpanded(boolean expanded) {
      if (this.tetraInsight$fold != null) {
         this.tetraInsight$fold.setExpanded(expanded);
      }
   }
}
