package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_slash_clone;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NightwardenSlashCloneModel extends GeoModel<NightwardenSlashCloneEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/nightwarden_clone.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/nightwarden/nightwarden_clone.png");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/nightwarden_clone.animation.json");

   public ResourceLocation getModelResource(NightwardenSlashCloneEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(NightwardenSlashCloneEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(NightwardenSlashCloneEntity animatable) {
      return animationResource;
   }
}
