package com.gametechbc.traveloptics.entity.projectiles.dragon_spirit_spell_entity;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DragonSpiritSpellModel extends GeoModel<DragonSpiritSpellEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/dragon_spirit.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/dragon_spirit/dragon_spirit.png");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/dragon_spirit.animation.json");

   public ResourceLocation getModelResource(DragonSpiritSpellEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(DragonSpiritSpellEntity object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(DragonSpiritSpellEntity animatable) {
      return animationResource;
   }
}
