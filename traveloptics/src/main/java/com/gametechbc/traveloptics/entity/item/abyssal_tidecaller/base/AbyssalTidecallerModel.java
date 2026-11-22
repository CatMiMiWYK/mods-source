package com.gametechbc.traveloptics.entity.item.abyssal_tidecaller.base;

import com.gametechbc.traveloptics.item.bossweapon.abyssaltidecaller.AbyssalTidecallerItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AbyssalTidecallerModel extends GeoModel<AbyssalTidecallerItem> {
   public ResourceLocation getAnimationResource(AbyssalTidecallerItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/abyssal_tidecaller.animation.json");
   }

   public ResourceLocation getModelResource(AbyssalTidecallerItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/abyssal_tidecaller.geo.json");
   }

   public ResourceLocation getTextureResource(AbyssalTidecallerItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/abyssal_tidecaller.png");
   }
}
