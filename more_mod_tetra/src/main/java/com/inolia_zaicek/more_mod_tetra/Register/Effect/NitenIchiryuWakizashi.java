package com.inolia_zaicek.more_mod_tetra.Register.Effect;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class NitenIchiryuWakizashi extends MobEffect {
   private static final String ATTACK_SPEED_UUID = "C1BAABF6-6AD4-E676-6B90-D9D09E32FE33";
   private static final double ATTACK_SPEED = 0.25;

   public NitenIchiryuWakizashi() {
      super(MobEffectCategory.BENEFICIAL, 0);
      this.addAttributeModifier(Attributes.ATTACK_SPEED, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "c1baabf6-6ad4-e676-6b90-d9d09e32fe33"), 0.25, Operation.ADD_MULTIPLIED_TOTAL);
   }
}
