package com.gametechbc.traveloptics.entity.projectiles.supernova.dying_star;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DyingStarModel extends GeoModel<DyingStarEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/dying_star.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/dying_star/dying_star.png");
   public static final ResourceLocation redTextureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/dying_star/dying_star_red_giant.png");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/dying_star.animation.json");

   public ResourceLocation getModelResource(DyingStarEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(DyingStarEntity object) {
      return object.isAntiMagicVulnerable() ? redTextureResource : textureResource;
   }

   public ResourceLocation getAnimationResource(DyingStarEntity animatable) {
      return animationResource;
   }
}
