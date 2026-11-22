package com.gametechbc.traveloptics.entity.projectiles.maelstrom;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MaelstromModel extends GeoModel<MaelstromEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/maelstrom.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/maelstrom.png");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/maelstrom_entity.animation.json");

   public ResourceLocation getModelResource(MaelstromEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(MaelstromEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(MaelstromEntity animatable) {
      return animationResource;
   }
}
