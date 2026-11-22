package com.gametechbc.traveloptics.entity.projectiles.dragon_spirit;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DragonSpiritModel extends GeoModel<DragonSpiritEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/dragon_spirit.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/dragon_spirit/dragon_spirit.png");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/dragon_spirit.animation.json");

   public ResourceLocation getModelResource(DragonSpiritEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(DragonSpiritEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(DragonSpiritEntity animatable) {
      return animationResource;
   }
}
