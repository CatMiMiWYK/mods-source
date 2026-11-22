package com.gametechbc.traveloptics.entity.mobs.snow_fox;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SnowFoxModel extends GeoModel<SnowFoxEntity> {
   public ResourceLocation getModelResource(SnowFoxEntity object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/fox.geo.json");
   }

   public ResourceLocation getTextureResource(SnowFoxEntity object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/snow_fox/snow_fox.png");
   }

   public ResourceLocation getAnimationResource(SnowFoxEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/brown_fox.animation.json");
   }
}
