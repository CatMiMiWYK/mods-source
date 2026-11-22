package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss;

import com.mojang.blaze3d.vertex.PoseStack;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMobRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class NightwardenBossRenderer extends AbstractSpellCastingMobRenderer {
   public NightwardenBossRenderer(Context context) {
      super(context, new NightwardenBossModel());
      this.addRenderLayer(new NightwardenBossEmissiveLayer(this));
   }

   public void render(AbstractSpellCastingMob entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      if (entity instanceof NightwardenBossEntity boss) {
         float scale = 1.75F;
         poseStack.pushPose();
         poseStack.scale(scale, scale, scale);
         this.getGeoModel().getBone("wings").ifPresent(bone -> bone.setHidden(!boss.isShowingWings()));
         this.getGeoModel().getBone("weapon").ifPresent(bone -> {
            boolean validPhase = !boss.isPhase(NightwardenBossEntity.Phase.FIRST);
            bone.setHidden(!validPhase && !boss.isShowingWeapon());
         });
      }

      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }

   protected float getDeathMaxRotation(AbstractSpellCastingMob entityLivingBaseIn) {
      return 0.0F;
   }

   public int getPackedOverlay(AbstractSpellCastingMob animatable, float u, float partialTick) {
      return OverlayTexture.NO_OVERLAY;
   }
}
