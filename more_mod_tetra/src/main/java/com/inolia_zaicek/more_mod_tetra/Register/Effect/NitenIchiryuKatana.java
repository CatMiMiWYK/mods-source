package com.inolia_zaicek.more_mod_tetra.Register.Effect;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class NitenIchiryuKatana extends MobEffect {
   private static final String ATTACK_DAMAGE_UUID = "82C635F7-EAEB-EF16-9A4D-3F1AC2592389";
   private static final double ATTACK_DAMAGE = 0.15;

   public NitenIchiryuKatana() {
      super(MobEffectCategory.BENEFICIAL, 0);
      this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "82c635f7-eaeb-ef16-9a4d-3f1ac2592389"), 0.15, Operation.ADD_MULTIPLIED_TOTAL);
   }
}
