package com.gametechbc.traveloptics.entity.mobs.void_tome;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class VoidTomeModel extends GeoModel<VoidTomeEntity> {
   public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/void_tome.geo.json");
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/void_tome.png");
   public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/flying_book.animation.json");

   public ResourceLocation getModelResource(VoidTomeEntity object) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(VoidTomeEntity object) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(VoidTomeEntity object) {
      return ANIMATION;
   }
}
