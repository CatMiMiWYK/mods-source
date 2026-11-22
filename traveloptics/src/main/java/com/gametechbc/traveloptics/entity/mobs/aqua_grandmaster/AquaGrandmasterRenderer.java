package com.gametechbc.traveloptics.entity.mobs.aqua_grandmaster;

import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class AquaGrandmasterRenderer extends AbstractSpellCastingMobRenderer {
   public AquaGrandmasterRenderer(Context context) {
      super(context, new AquaGrandmasterModel());
      this.addRenderLayer(new AquaGrandmasterEmissiveLayer(this));
   }
}
