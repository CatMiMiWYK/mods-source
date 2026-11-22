package com.gametechbc.traveloptics.entity.projectiles.supernova.supermassive_black_hole;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SupermassiveBlackHoleModel extends GeoModel<SupermassiveBlackHoleEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/supermassive_blackhole.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/supermassive_black_hole/supermassive_blackhole.png"
   );
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/super_massive_blackhole.animation.json");

   public ResourceLocation getModelResource(SupermassiveBlackHoleEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(SupermassiveBlackHoleEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(SupermassiveBlackHoleEntity animatable) {
      return animationResource;
   }
}
