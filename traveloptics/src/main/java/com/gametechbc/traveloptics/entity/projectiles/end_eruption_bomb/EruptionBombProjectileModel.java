package com.gametechbc.traveloptics.entity.projectiles.end_eruption_bomb;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class EruptionBombProjectileModel extends GeoModel<EruptionBombProjectileEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/end_eruption_bomb.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/end_eruption_bomb/end_eruption_bomb.png");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/end_eruption_bomb.animation.json");

   public ResourceLocation getModelResource(EruptionBombProjectileEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(EruptionBombProjectileEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(EruptionBombProjectileEntity animatable) {
      return animationResource;
   }
}
