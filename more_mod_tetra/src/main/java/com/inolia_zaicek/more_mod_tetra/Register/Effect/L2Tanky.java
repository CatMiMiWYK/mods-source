package com.inolia_zaicek.more_mod_tetra.Register.Effect;
import net.minecraft.resources.ResourceLocation;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;

public class L2Tanky extends MobEffect {
   private static final String HP_UUID = "0B52AA6C-1552-BA78-1575-6C45E81AB318";
   private static final double HP = 0.5;
   private static final String A_UUID = "0B52AA6C-1552-BA78-1575-6C45E81AB318";
   private static final double A = 10.0;
   private static final String AM_UUID = "0B52AA6C-1552-BA78-1575-6C45E81AB318";
   private static final double AM = 4.0;

   public L2Tanky() {
      super(MobEffectCategory.BENEFICIAL, 0);
      this.addAttributeModifier(Attributes.MAX_HEALTH, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "0b52aa6c-1552-ba78-1575-6c45e81ab318"), 0.5, Operation.ADD_MULTIPLIED_TOTAL);
      this.addAttributeModifier(Attributes.ARMOR, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "0b52aa6c-1552-ba78-1575-6c45e81ab318"), 10.0, Operation.ADD_VALUE);
      this.addAttributeModifier(Attributes.ARMOR_TOUGHNESS, ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "0b52aa6c-1552-ba78-1575-6c45e81ab318"), 4.0, Operation.ADD_VALUE);
   }
}
