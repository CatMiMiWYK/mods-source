package com.inolia_zaicek.more_mod_tetra.Register.Effect;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class RuinationTime extends MobEffect {
   private static final String ATTACK_DAMAGE_UUID = "A0AA4F8F-4D64-0A5D-BC6E-C88641EDE535";
   private static final String ATTACK_SPEED_UUID = "D7099725-68C6-6536-7245-39A1785807BA";
   private static final String SPEED_UUID = "7E93AB10-CDFD-C6DC-7118-DFACE7450204";
   private static final double NUMBER = 0.1;

   public RuinationTime() {
      super(MobEffectCategory.BENEFICIAL, 0);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "a0aa4f8f-4d64-0a5d-bc6e-c88641ede535"), 0.1, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.ATTACK_SPEED, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "d7099725-68c6-6536-7245-39a1785807ba"), 0.1, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.MOVEMENT_SPEED, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "7e93ab10-cdfd-c6dc-7118-dface7450204"), 0.1, Operation.ADD_MULTIPLIED_TOTAL);
   }
}
