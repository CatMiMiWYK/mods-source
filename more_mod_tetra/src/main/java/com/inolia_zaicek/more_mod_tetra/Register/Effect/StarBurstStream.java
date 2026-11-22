package com.inolia_zaicek.more_mod_tetra.Register.Effect;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class StarBurstStream extends MobEffect {
   private static final String UUID1 = "549B6EFE-0140-540D-9F7A-58AC1D1768CE";
   private static final String UUID2 = "B522A40A-2FD8-FC81-B859-DB4F81A625E5";
   private static final String UUID3 = "23639F6B-AE71-6DA2-472A-41E18EE287B8";
   private static final double NUMBER = 0.02;

   public StarBurstStream() {
      super(MobEffectCategory.BENEFICIAL, 0);
      this.addAttributeModifier(Attributes.ATTACK_SPEED, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "549b6efe-0140-540d-9f7a-58ac1d1768ce"), 0.02, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "b522a40a-2fd8-fc81-b859-db4f81a625e5"), 0.02, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "23639f6b-ae71-6da2-472a-41e18ee287b8"), 0.02, Operation.ADD_MULTIPLIED_TOTAL);
   }
}
