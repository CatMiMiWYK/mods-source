package com.gametechbc.traveloptics.entity.mobs.testwizard;

import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobModel;
import net.minecraft.resources.ResourceLocation;

public class TestWizardModel extends AbstractSpellCastingMobModel {
   public static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("traveloptics", "geo/test_wizard.geo.json");
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/test_wizard.png");
   public static final ResourceLocation ANIMATION = ResourceLocation.fromNamespaceAndPath("traveloptics", "animations/casting_animations.animation.json");

   public ResourceLocation getModelResource(AbstractSpellCastingMob object) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(AbstractSpellCastingMob object) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(AbstractSpellCastingMob object) {
      return ANIMATION;
   }
}
