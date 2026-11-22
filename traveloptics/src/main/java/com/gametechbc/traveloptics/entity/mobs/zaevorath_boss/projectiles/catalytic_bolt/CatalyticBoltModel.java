package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CatalyticBoltModel extends GeoModel<CatalyticBoltEntity> {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/catalytic_bolt.geo.json");
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/catalytic_bolt.animation.json");
   private static final ResourceLocation TEXTURE_ACID = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/catalytic_bolt/catalytic_bolt_nature.png");
   private static final ResourceLocation TEXTURE_FIRE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/catalytic_bolt/catalytic_bolt_fire.png");
   private static final ResourceLocation TEXTURE_AQUA = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/catalytic_bolt/catalytic_bolt_aqua.png");

   public ResourceLocation getModelResource(CatalyticBoltEntity object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(CatalyticBoltEntity object) {
      return switch (object.getElement()) {
         case 1 -> TEXTURE_FIRE;
         case 2 -> TEXTURE_AQUA;
         default -> TEXTURE_ACID;
      };
   }

   public ResourceLocation getAnimationResource(CatalyticBoltEntity animatable) {
      return animationResource;
   }
}
