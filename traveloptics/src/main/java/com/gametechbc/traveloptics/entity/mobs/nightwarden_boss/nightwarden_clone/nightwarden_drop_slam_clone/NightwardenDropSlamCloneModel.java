package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_drop_slam_clone;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NightwardenDropSlamCloneModel extends GeoModel<NightwardenDropSlamCloneEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/nightwarden_clone.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/nightwarden/nightwarden_clone.png");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/nightwarden_clone.animation.json");

   public ResourceLocation getModelResource(NightwardenDropSlamCloneEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(NightwardenDropSlamCloneEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(NightwardenDropSlamCloneEntity animatable) {
      return animationResource;
   }
}
