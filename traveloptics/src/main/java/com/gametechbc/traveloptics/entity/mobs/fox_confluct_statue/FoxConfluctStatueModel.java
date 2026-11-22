package com.gametechbc.traveloptics.entity.mobs.fox_confluct_statue;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FoxConfluctStatueModel extends GeoModel<FoxConfluctStatueEntity> {
   private static final ResourceLocation BASE_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/fox_statue/stone_fox_base.png");

   public ResourceLocation getModelResource(FoxConfluctStatueEntity object) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/fox_confluct.geo.json");
   }

   public ResourceLocation getTextureResource(FoxConfluctStatueEntity object) {
      return BASE_TEXTURE;
   }

   public ResourceLocation getAnimationResource(FoxConfluctStatueEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/brown_fox.animation.json");
   }
}
