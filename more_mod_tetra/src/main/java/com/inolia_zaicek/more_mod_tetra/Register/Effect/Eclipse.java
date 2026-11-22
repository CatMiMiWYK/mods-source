package com.inolia_zaicek.more_mod_tetra.Register.Effect;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class Eclipse extends MobEffect {
   private static final String UUID1 = "19EE4587-293D-B99F-7D62-A999B3F96001";
   private static final String UUID2 = "B734F2CC-357F-B721-38BB-A09CFEC983BF";
   private static final String UUID3 = "80074D07-FD27-2FC3-1EFC-C86B25C586D1";
   private static final double NUMBER = 0.04;

   public Eclipse() {
      super(MobEffectCategory.BENEFICIAL, 0);
      this.addAttributeModifier(Attributes.ATTACK_SPEED, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "19ee4587-293d-b99f-7d62-a999b3f96001"), 0.04, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "b734f2cc-357f-b721-38bb-a09cfec983bf"), 0.04, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.KNOCKBACK_RESISTANCE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "80074d07-fd27-2fc3-1efc-c86b25c586d1"), 0.04, Operation.ADD_MULTIPLIED_TOTAL);
   }
}
