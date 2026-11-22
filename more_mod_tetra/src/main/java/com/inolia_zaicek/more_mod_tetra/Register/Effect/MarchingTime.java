package com.inolia_zaicek.more_mod_tetra.Register.Effect;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class MarchingTime extends MobEffect {
   private static final String ATTACK_DAMAGE_UUID = "5BFF0A2E-4393-64D0-AB9E-EF6DDE26C11C";
   private static final double ATTACK_DAMAGE = 0.2;

   public MarchingTime() {
      super(MobEffectCategory.BENEFICIAL, 0);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "5bff0a2e-4393-64d0-ab9e-ef6dde26c11c"), 0.2, Operation.ADD_MULTIPLIED_TOTAL);
   }
}
