package com.inolia_zaicek.more_mod_tetra.Register.Effect;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class EclipseStarBurstStream extends MobEffect {
   private static final String UUID1 = "1D2DF96C-5A54-9A0B-B4ED-0DAE2A0F9A4F";
   private static final String UUID2 = "996CE9A8-BAFC-BA1A-275A-C294ED30142D";
   private static final String UUID3 = "1CCEA9D3-6416-945F-8448-B2E23B0EF2A6";
   private static final double NUMBER = 0.06;

   public EclipseStarBurstStream() {
      super(MobEffectCategory.BENEFICIAL, 0);
      this.addAttributeModifier(Attributes.ATTACK_SPEED, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "1d2df96c-5a54-9a0b-b4ed-0dae2a0f9a4f"), 0.06, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "996ce9a8-bafc-ba1a-275a-c294ed30142d"), 0.06, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "1ccea9d3-6416-945f-8448-b2e23b0ef2a6"), 0.06, Operation.ADD_MULTIPLIED_TOTAL);
   }
}
