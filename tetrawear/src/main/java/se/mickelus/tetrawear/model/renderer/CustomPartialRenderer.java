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
        parentModel.copyPropertiesTo(this.layer);
        this.layer.getRoot().getAllParts().forEach(part -> {
            part.visible = false;
        });
        this.layer.getRoot().getAllParts().filter(part -> part.hasChild(modelKey)).flatMap(part -> part.getChild(modelKey).getAllParts()).forEach(childPart -> {
            childPart.visible = true;
        });
        this.layer.getRoot().visible = true;
        this.layer.getRoot().getChild((String)"head").visible = true;
        this.layer.getRoot().getChild((String)"hat").visible = true;
        this.layer.getRoot().getChild((String)"body").visible = true;
        this.layer.getRoot().getChild((String)"right_arm").visible = true;
        this.layer.getRoot().getChild((String)"left_arm").visible = true;
        this.layer.getRoot().getChild((String)"right_leg").visible = true;
        this.layer.getRoot().getChild((String)"left_leg").visible = true;
        VertexConsumer vertexBuilder = ItemRenderer.getArmorFoilBuffer((MultiBufferSource)buffer, (RenderType)RenderType.armorCutoutNoCull((ResourceLocation)CustomPartialRenderer.fixResourceLocation(modelData.getTexture())), (boolean)hasGlint);
        this.layer.getRoot().render(matrixStack, vertexBuilder, packedLight, OverlayTexture.NO_OVERLAY, net.minecraft.util.FastColor.ARGB32.colorFromFloat(a, r, g, b));
    }

    private static ResourceLocation fixResourceLocation(ResourceLocation rl) {
        return ResourceLocation.fromNamespaceAndPath(rl.getNamespace(), "textures/" + rl.getPath() + ".png");
    }
}

