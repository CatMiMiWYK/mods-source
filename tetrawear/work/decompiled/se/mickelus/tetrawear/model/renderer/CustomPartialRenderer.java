/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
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
import java.util.Optional;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import se.mickelus.tetrawear.model.data.CustomModelData;
import se.mickelus.tetrawear.model.renderer.custom.CustomPartsHumanoidModel;

public class CustomPartialRenderer<T extends LivingEntity, P extends HumanoidModel<T>> {
    private final CustomPartsHumanoidModel<T> layer;

    public CustomPartialRenderer(CustomPartsHumanoidModel<T> layer) {
        this.layer = layer;
    }

    public void renderModel(CustomModelData modelData, P parentModel, PoseStack matrixStack, MultiBufferSource buffer, int packedLight, T entity, boolean hasGlint) {
        String modelKey = modelData.getModel().toString();
        float r = modelData.getTint().getRedFloat();
        float g = modelData.getTint().getGreenFloat();
        float b = modelData.getTint().getBlueFloat();
        float a = Optional.of(Float.valueOf(modelData.getTint().getAlphaFloat())).filter(value -> value.floatValue() > 0.0f).orElse(Float.valueOf(1.0f)).floatValue();
        parentModel.m_102872_(this.layer);
        this.layer.getRoot().m_171331_().forEach(part -> {
            part.f_104207_ = false;
        });
        this.layer.getRoot().m_171331_().filter(part -> part.m_233562_(modelKey)).flatMap(part -> part.m_171324_(modelKey).m_171331_()).forEach(childPart -> {
            childPart.f_104207_ = true;
        });
        this.layer.getRoot().f_104207_ = true;
        this.layer.getRoot().m_171324_((String)"head").f_104207_ = true;
        this.layer.getRoot().m_171324_((String)"hat").f_104207_ = true;
        this.layer.getRoot().m_171324_((String)"body").f_104207_ = true;
        this.layer.getRoot().m_171324_((String)"right_arm").f_104207_ = true;
        this.layer.getRoot().m_171324_((String)"left_arm").f_104207_ = true;
        this.layer.getRoot().m_171324_((String)"right_leg").f_104207_ = true;
        this.layer.getRoot().m_171324_((String)"left_leg").f_104207_ = true;
        VertexConsumer vertexBuilder = ItemRenderer.m_115184_((MultiBufferSource)buffer, (RenderType)RenderType.m_110431_((ResourceLocation)CustomPartialRenderer.fixResourceLocation(modelData.getTexture())), (boolean)false, (boolean)hasGlint);
        this.layer.getRoot().m_104306_(matrixStack, vertexBuilder, packedLight, OverlayTexture.f_118083_, r, g, b, a);
    }

    private static ResourceLocation fixResourceLocation(ResourceLocation rl) {
        return new ResourceLocation(rl.m_135827_(), "textures/" + rl.m_135815_() + ".png");
    }
}

