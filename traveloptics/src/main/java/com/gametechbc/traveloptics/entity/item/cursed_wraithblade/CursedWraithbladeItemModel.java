package com.gametechbc.traveloptics.entity.item.cursed_wraithblade;

import com.gametechbc.traveloptics.item.bossweapon.cursedwraithblade.CursedWraithbladeItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CursedWraithbladeItemModel extends GeoModel<CursedWraithbladeItem> {
   public ResourceLocation getAnimationResource(CursedWraithbladeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/cursed_wraithblade.animation.json");
   }

   public ResourceLocation getModelResource(CursedWraithbladeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/cursed_wraithblade.geo.json");
   }

   public ResourceLocation getTextureResource(CursedWraithbladeItem animatable) {
      return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/cursed_wraithblade/cursed_wraithblade.png");
   }
}
