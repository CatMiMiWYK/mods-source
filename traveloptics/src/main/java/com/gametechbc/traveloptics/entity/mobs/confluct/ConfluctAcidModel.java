package com.gametechbc.traveloptics.entity.mobs.confluct;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class ConfluctAcidModel extends GeoModel<ConfluctAcidEntity> {
   public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/confluct.geo.json");
   public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/cube_slime.animation.json");
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/confluct/confluct_base.png");

   public ResourceLocation getModelResource(ConfluctAcidEntity object) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(ConfluctAcidEntity object) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(ConfluctAcidEntity animatable) {
      return ANIMATION;
   }

   public void setCustomAnimations(ConfluctAcidEntity animatable, long instanceId, AnimationState<ConfluctAcidEntity> animationState) {
   }
}
