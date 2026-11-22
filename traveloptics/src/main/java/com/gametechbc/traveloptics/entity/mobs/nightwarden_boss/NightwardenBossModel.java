package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss;

import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobModel;
import net.minecraft.resources.ResourceLocation;

public class NightwardenBossModel extends AbstractSpellCastingMobModel {
   public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/nightwarden.geo.json");
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/nightwarden/nightwarden.png");
   public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/casting_animations.animation.json");

   public ResourceLocation getModelResource(AbstractSpellCastingMob object) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(AbstractSpellCastingMob object) {
      if (object instanceof NightwardenBossEntity nightwarden && nightwarden.hasPendingResurgence()) {
         return ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/entity/nightwarden/nightwarden_resurgence.png");
      }

      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(AbstractSpellCastingMob object) {
      return ANIMATION;
   }
}
