package com.gametechbc.traveloptics.entity.mobs.aquamancer;

import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class AquamancerRenderer extends AbstractSpellCastingMobRenderer {
   public AquamancerRenderer(Context context) {
      super(context, new AquamancerModel());
      this.addRenderLayer(new AquamancerEmissiveLayer(this));
      this.addRenderLayer(new AquamancerEyeEmissiveLayer(this));
   }
}
