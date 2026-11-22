package com.gametechbc.traveloptics.entity.mobs.fading_mage;

import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobModel;
import net.minecraft.resources.ResourceLocation;

public class FadingMageModel extends AbstractSpellCastingMobModel {
   public static final ResourceLocation modelResource = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/fading_mage.geo.json");
   public static final ResourceLocation textureResource = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/models/entity/nightwarden/nightwarden_defeated.png"
   );
   public static final ResourceLocation animationResource = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "animations/nightwarden_defeated.animation.json"
   );

   public ResourceLocation getModelResource(AbstractSpellCastingMob object) {
      return modelResource;
   }

   public ResourceLocation getTextureResource(AbstractSpellCastingMob object) {
      return textureResource;
   }

   public ResourceLocation getAnimationResource(AbstractSpellCastingMob animatable) {
      return animationResource;
   }
}
