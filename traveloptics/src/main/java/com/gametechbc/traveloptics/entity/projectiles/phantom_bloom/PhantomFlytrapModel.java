package com.gametechbc.traveloptics.entity.projectiles.phantom_bloom;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class PhantomFlytrapModel extends GeoModel<PhantomFlytrapEntity> {
   private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/phantom_flytrap.geo.json");
   private static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/phantom_flytrap.animation.json");
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/phantom_flytrap/phantom_flytrap.png");

   public ResourceLocation getModelResource(PhantomFlytrapEntity animatable) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(PhantomFlytrapEntity animatable) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(PhantomFlytrapEntity animatable) {
      return ANIMATION;
   }
}
