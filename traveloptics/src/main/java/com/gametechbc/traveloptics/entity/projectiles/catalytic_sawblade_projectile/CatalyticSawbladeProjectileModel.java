package com.gametechbc.traveloptics.entity.projectiles.catalytic_sawblade_projectile;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CatalyticSawbladeProjectileModel extends GeoModel<CatalyticSawbladeProjectileEntity> {
   public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/spectral_sawblade.geo.json");
   public static final ResourceLocation ANIM = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/spectral_sawblade.animation.json");
   public static final ResourceLocation TEXTURE_FIRE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/catalytic_sawblade_projectile/spectral_sawblade_fire.png"
   );
   public static final ResourceLocation TEXTURE_NATURE = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/catalytic_sawblade_projectile/spectral_sawblade_nature.png"
   );
   public static final ResourceLocation TEXTURE_AQUA = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/entity/catalytic_sawblade_projectile/spectral_sawblade_aqua.png"
   );

   public ResourceLocation getModelResource(CatalyticSawbladeProjectileEntity object) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(CatalyticSawbladeProjectileEntity object) {
      return switch (object.getElement()) {
         case 1 -> TEXTURE_FIRE;
         case 2 -> TEXTURE_AQUA;
         default -> TEXTURE_NATURE;
      };
   }

   public ResourceLocation getAnimationResource(CatalyticSawbladeProjectileEntity animatable) {
      return ANIM;
   }
}
