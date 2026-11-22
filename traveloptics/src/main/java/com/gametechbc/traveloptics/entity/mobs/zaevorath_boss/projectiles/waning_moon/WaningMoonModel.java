package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.waning_moon;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class WaningMoonModel extends GeoModel<WaningMoonEntity> {
   public static final ResourceLocation MODEL_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/waning_moon.geo.json");
   public static final ResourceLocation TEXTURE_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/waning_moon/waning_moon.png");
   public static final ResourceLocation ANIMATION_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/waning_moon.animation.json");

   public ResourceLocation getModelResource(WaningMoonEntity object) {
      return MODEL_RESOURCE;
   }

   public ResourceLocation getTextureResource(WaningMoonEntity object) {
      return TEXTURE_RESOURCE;
   }

   public ResourceLocation getAnimationResource(WaningMoonEntity animatable) {
      return ANIMATION_RESOURCE;
   }
}
