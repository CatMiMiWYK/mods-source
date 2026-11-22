package com.gametechbc.traveloptics.entity.projectiles.dimensional_spike;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DimensionalSpikeEntityModel extends GeoModel<DimensionalSpikeEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/dimensional_spike.geo.json");
   public static final ResourceLocation obsidianTextureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/dimensional_spike/dimensional_spike_obsidian.png"
   );
   public static final ResourceLocation endStoneTextureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/dimensional_spike/dimensional_spike_end_stone.png"
   );
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/dimensional_spike.animation.json");

   public ResourceLocation getModelResource(DimensionalSpikeEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(DimensionalSpikeEntity object) {
      return object.isEndStone() ? endStoneTextureResource : obsidianTextureResource;
   }

   public ResourceLocation getAnimationResource(DimensionalSpikeEntity animatable) {
      return animationResource;
   }
}
