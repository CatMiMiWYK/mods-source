package io.github.createdelight.tetrainsight.mixin.tetra;

import io.github.createdelight.tetrainsight.client.PersistentVerticalTabButtonAccess;
import io.github.createdelight.tetrainsight.client.TabUnavailableReasonGui;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.mutil.gui.animation.KeyframeAnimation;
import se.mickelus.tetra.gui.GuiKeybinding;
import se.mickelus.tetra.gui.VerticalTabButtonGui;

@Mixin(
   value = {VerticalTabButtonGui.class},
   remap = false
)
public abstract class VerticalTabButtonGuiMixin implements PersistentVerticalTabButtonAccess {
   @Shadow
   protected boolean hasContent;
   @Shadow
   protected boolean isActive;
   @Shadow
   protected GuiString label;
   @Shadow
   protected GuiKeybinding keybinding;
   @Shadow
   protected KeyframeAnimation labelShow;
   @Shadow
   protected KeyframeAnimation labelHide;
   @Shadow
   protected KeyframeAnimation keybindShow;
   @Shadow
   protected KeyframeAnimation keybindHide;
   @Unique
   private boolean tetraInsight$persistentLabel;

   @Override
   public void tetraInsight$setPersistentLabel(@Nullable Component unavailableReason) {
      this.tetraInsight$persistentLabel = true;
      if (unavailableReason != null) {
         VerticalTabButtonGui button = (VerticalTabButtonGui)(Object)this;
         button.addChild(new TabUnavailableReasonGui(button.getWidth(), button::hasFocus, () -> this.hasContent, unavailableReason));
      }

      this.tetraInsight$applyPersistentStyling();
   }

   @Override
   public boolean tetraInsight$hasContent() {
      return this.hasContent;
   }

   @Inject(
      method = {"updateStyling"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$keepLabelStyled(CallbackInfo ci) {
      this.tetraInsight$applyPersistentStyling();
   }

   @Inject(
      method = {"onFocus"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$keepLabelVisibleOnFocus(CallbackInfo ci) {
      this.tetraInsight$applyPersistentStyling();
   }

   @Inject(
      method = {"onBlur"},
      at = {@At("RETURN")},
      remap = false
   )
   private void tetraInsight$keepLabelVisibleOnBlur(CallbackInfo ci) {
      this.tetraInsight$applyPersistentStyling();
   }

   @Unique
   private void tetraInsight$applyPersistentStyling() {
      if (this.tetraInsight$persistentLabel && this.label != null && this.keybinding != null) {
         this.labelShow.stop();
         this.labelHide.stop();
         this.keybindShow.stop();
         this.keybindHide.stop();
         boolean focused = ((VerticalTabButtonGui)(Object)this).hasFocus();
         int color;
         if (this.isActive) {
            color = focused ? 16777164 : 16777215;
         } else if (this.hasContent) {
            color = focused ? 9408431 : 8355711;
         } else {
            color = focused ? 8355711 : 6250335;
         }

         this.label.setColor(color);
         this.label.setOpacity(1.0F);
         this.keybinding.setOpacity(!this.hasContent && !this.isActive ? 0.5F : 1.0F);
      }
   }
}
