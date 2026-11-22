package com.gametechbc.traveloptics.entity.projectiles.stellothorn_projectile;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StellothornProjectileModel extends GeoModel<StellothornProjectileEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/stellothorn_projectile.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/stellothorn_projectile/stellothorn.png");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/stellothorn_projectile.animation.json");

   public ResourceLocation getModelResource(StellothornProjectileEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(StellothornProjectileEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(StellothornProjectileEntity animatable) {
      return animationResource;
   }
}
