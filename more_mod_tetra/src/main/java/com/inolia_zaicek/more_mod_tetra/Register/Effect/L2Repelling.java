package com.inolia_zaicek.more_mod_tetra.Register.Effect;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class L2Repelling extends MobEffect {
   private static final String AK_UUID = "E680F8FB-D26F-94B5-B131-AB198945EF2E";
   private static final double AK = 1.0;

   public L2Repelling() {
      super(MobEffectCategory.BENEFICIAL, 0);
      this.addAttributeModifier(Attributes.ATTACK_KNOCKBACK, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "e680f8fb-d26f-94b5-b131-ab198945ef2e"), 1.0, Operation.ADD_VALUE);
   }
}
