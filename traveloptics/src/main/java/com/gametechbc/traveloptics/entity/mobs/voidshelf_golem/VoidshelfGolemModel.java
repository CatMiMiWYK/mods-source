package com.gametechbc.traveloptics.entity.mobs.voidshelf_golem;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class VoidshelfGolemModel extends GeoModel<VoidshelfGolemEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/voidshelf_golem.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/voidshelf_golem/voidshelf_golem_obsidian_camo.png"
   );
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/voidshelf_golem.animation.json");

   public ResourceLocation getModelResource(VoidshelfGolemEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(VoidshelfGolemEntity object) {
      return object.isCamouflage()
         ? ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/voidshelf_golem/voidshelf_golem_chorus_camo.png")
         : textureResource;
   }

   public ResourceLocation getAnimationResource(VoidshelfGolemEntity animatable) {
      return animationResource;
   }
}
