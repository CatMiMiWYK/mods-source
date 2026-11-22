package com.gametechbc.traveloptics.entity.mobs.testwizard;

import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class TestWizardRenderer extends AbstractSpellCastingMobRenderer {
   public TestWizardRenderer(Context context) {
      super(context, new TestWizardModel());
   }
}
