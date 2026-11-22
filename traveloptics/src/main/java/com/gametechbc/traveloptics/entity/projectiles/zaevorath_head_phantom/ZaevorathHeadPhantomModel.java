package com.gametechbc.traveloptics.entity.projectiles.zaevorath_head_phantom;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ZaevorathHeadPhantomModel extends GeoModel<ZaevorathHeadPhantomEntity> {
   private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/zaevorath_head.geo.json");
   private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/zaevorath_head.animation.json");
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/zaevorath/zaevorath_nature_phantom.png"
   );

   public ResourceLocation getModelResource(ZaevorathHeadPhantomEntity object) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(ZaevorathHeadPhantomEntity object) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(ZaevorathHeadPhantomEntity animatable) {
      return ANIMATION;
   }
}
