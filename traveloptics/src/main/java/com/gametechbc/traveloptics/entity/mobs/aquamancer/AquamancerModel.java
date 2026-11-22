package com.gametechbc.traveloptics.entity.mobs.aquamancer;

import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobModel;
import net.minecraft.resources.ResourceLocation;

public class AquamancerModel extends AbstractSpellCastingMobModel {
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/aquamancer.png");
   public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/casting_animations.animation.json");

   public ResourceLocation getTextureResource(AbstractSpellCastingMob object) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(AbstractSpellCastingMob object) {
      return ANIMATION;
   }
}
