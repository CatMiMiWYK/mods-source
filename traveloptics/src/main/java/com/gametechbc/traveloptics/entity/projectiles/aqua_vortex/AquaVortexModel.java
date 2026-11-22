package com.gametechbc.traveloptics.entity.projectiles.aqua_vortex;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AquaVortexModel extends GeoModel<AquaVortexEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/aqua_vortex.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/aqua_vortex.png");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/aqua_vortex.animation.json");

   public ResourceLocation getModelResource(AquaVortexEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(AquaVortexEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(AquaVortexEntity animatable) {
      return animationResource;
   }
}
