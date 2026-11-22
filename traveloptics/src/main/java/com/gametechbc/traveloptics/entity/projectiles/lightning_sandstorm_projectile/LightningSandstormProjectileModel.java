package com.gametechbc.traveloptics.entity.projectiles.lightning_sandstorm_projectile;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LightningSandstormProjectileModel extends GeoModel<BaseLightningSandstormProjectile> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/lightning_sandstorm.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/models/entity/lightning_sandstorm.png"
   );
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "animations/lightning_sandstorm.animation.json"
   );

   public ResourceLocation getModelResource(BaseLightningSandstormProjectile object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(BaseLightningSandstormProjectile object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(BaseLightningSandstormProjectile animatable) {
      return animationResource;
   }
}
