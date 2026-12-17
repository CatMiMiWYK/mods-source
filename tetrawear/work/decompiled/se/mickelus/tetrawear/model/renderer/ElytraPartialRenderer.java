/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.ElytraModel
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.ItemRenderer
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.LivingEntity
 */
package se.mickelus.tetrawear.model.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.ElytraModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import se.mickelus.tetrawear.model.data.ElytraModelData;

public class ElytraPartialRenderer<T extends LivingEntity, M extends HumanoidModel<T>> {
    private static ResourceLocation texture = new ResourceLocation("minecraft", "textures/entity/elytra.png");
    private final ElytraModel<T> elytraModel;

    public ElytraPartialRenderer(ElytraModel<T> elytraModel) {
        this.elytraModel = elytraModel;
    }

    public void renderModel(ElytraModelData modelData, M parentModel, PoseStack matrixStack, MultiBufferSource buffer, int packedLight, T entity, boolean hasGlint, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        VertexConsumer vertexBuilder = ItemRenderer.m_115184_((MultiBufferSource)buffer, (RenderType)RenderType.m_110431_((ResourceLocation)texture), (boolean)false, (boolean)hasGlint);
        matrixStack.m_85836_();
        matrixStack.m_85837_(0.0, 0.0, 0.125);
        parentModel.m_102624_(this.elytraModel);
        this.elytraModel.m_6973_(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        this.elytraModel.m_7695_(matrixStack, vertexBuilder, packedLight, OverlayTexture.f_118083_, 1.0f, 1.0f, 1.0f, 1.0f);
        matrixStack.m_85849_();
    }
}

