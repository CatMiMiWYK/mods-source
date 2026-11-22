package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.luna_bolt;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LunaBoltModel extends GeoModel<LunaBoltEntity> {
   public static final ResourceLocation MODEL_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/catalytic_bolt.geo.json");
   public static final ResourceLocation TEXTURE_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/moon_bolt/moon_bolt.png");
   public static final ResourceLocation ANIMATION_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/catalytic_bolt.animation.json");

   public ResourceLocation getModelResource(LunaBoltEntity object) {
      return MODEL_RESOURCE;
   }

   public ResourceLocation getTextureResource(LunaBoltEntity object) {
      return TEXTURE_RESOURCE;
   }

   public ResourceLocation getAnimationResource(LunaBoltEntity animatable) {
      return ANIMATION_RESOURCE;
   }
}
