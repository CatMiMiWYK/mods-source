package com.gametechbc.traveloptics.entity.projectiles.maelstrom_trident_phantom;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MaelstromTridentPhantomModel extends GeoModel<MaelstromTridentPhantomEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/maelstorm_trident_phantom_entity.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/maelstrom_trident_phantom/maelstrom_trident_phantom_entity.png"
   );
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/maelstorm_trident_phantom_entity.animation.json");

   public ResourceLocation getModelResource(MaelstromTridentPhantomEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(MaelstromTridentPhantomEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(MaelstromTridentPhantomEntity animatable) {
      return animationResource;
   }
}
