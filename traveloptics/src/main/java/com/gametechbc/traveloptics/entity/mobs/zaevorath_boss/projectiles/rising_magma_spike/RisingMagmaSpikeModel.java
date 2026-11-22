package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class RisingMagmaSpikeModel extends GeoModel<RisingMagmaSpikeEntity> {
   public static final ResourceLocation MODEL_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/rising_magma_spike.geo.json");
   public static final ResourceLocation TEXTURE_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/rising_magma_rocks/rising_magma_spike.png");
   public static final ResourceLocation ACID_TEXTURE_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/rising_magma_rocks/rising_acid_spike.png");
   public static final ResourceLocation ANIMATION_RESOURCE = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/rising_magma_rock.animation.json");

   public ResourceLocation getModelResource(RisingMagmaSpikeEntity object) {
      return MODEL_RESOURCE;
   }

   public ResourceLocation getTextureResource(RisingMagmaSpikeEntity object) {
      return object.getElement() == 0 ? ACID_TEXTURE_RESOURCE : TEXTURE_RESOURCE;
   }

   public ResourceLocation getAnimationResource(RisingMagmaSpikeEntity animatable) {
      return ANIMATION_RESOURCE;
   }
}
