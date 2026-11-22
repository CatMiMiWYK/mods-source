package com.gametechbc.traveloptics.entity.projectiles.phantom_bloom;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class PhantomBloomFlyModel extends GeoModel<PhantomBloomFly> {
   private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/phantom_fly.geo.json");
   private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/phantom_fly.animation.json");
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/phantom_fly/phantom_fly.png");

   public ResourceLocation getModelResource(PhantomBloomFly animatable) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(PhantomBloomFly animatable) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(PhantomBloomFly animatable) {
      return ANIMATION;
   }
}
