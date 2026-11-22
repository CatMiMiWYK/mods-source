package com.gametechbc.traveloptics.entity.item.titanlord_scepter.tectonic;

import com.gametechbc.traveloptics.item.staff.TitanlordScepterTectonicItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TitanlordScepterTectonicModel extends GeoModel<TitanlordScepterTectonicItem> {
   public ResourceLocation getAnimationResource(TitanlordScepterTectonicItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/titanlords_scepter.animation.json");
   }

   public ResourceLocation getModelResource(TitanlordScepterTectonicItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/titanlords_scepter.geo.json");
   }

   public ResourceLocation getTextureResource(TitanlordScepterTectonicItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/titanlords_scepter_tectonic.png");
   }
}
