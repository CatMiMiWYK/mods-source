package com.inolia_zaicek.more_mod_tetra.Mixins.Attributeslib;

import dev.shadowsoffire.apothic_attributes.impl.AttributeEvents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.items.modular.impl.bow.ModularBowItem;
import se.mickelus.tetra.items.modular.impl.crossbow.AbstractModularCrossbowItem;

@Pseudo
@Mixin({AttributeEvents.class})
public class AttributeEventsMixin {
   @Inject(
      method = {"canBenefitFromDrawSpeed"},
      at = {@At("RETURN")},
      cancellable = true,
      remap = false
   )
   private void canBenefitFromDrawSpeed(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      if (stack.getItem() instanceof ModularBowItem || stack.getItem() instanceof AbstractModularCrossbowItem) {
         cir.setReturnValue(true);
      }
   }
}
