package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_defeated;

import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;

public class NightwardenDefeatedRenderer extends AbstractSpellCastingMobRenderer {
   public NightwardenDefeatedRenderer(Context renderManager) {
      super(renderManager, new NightwardenDefeatedModel());
   }

   public void render(AbstractSpellCastingMob entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      if (entity instanceof NightwardenDefeatedEntity) {
         float scale = 1.75F;
         poseStack.pushPose();
         poseStack.scale(scale, scale, scale);
         this.getGeoModel().getBone("wings").ifPresent(bone -> bone.setHidden(true));
         this.getGeoModel().getBone("weapon").ifPresent(bone -> bone.setHidden(true));
      }

      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
