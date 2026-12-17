/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.HumanoidModel
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.Sheets
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.client.renderer.texture.TextureAtlas
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.item.ArmorMaterial
 *  net.minecraft.world.item.ArmorMaterials
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.armortrim.ArmorTrim
 */
package se.mickelus.tetrawear.model.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.ArmorTrim;
import se.mickelus.tetrawear.model.data.HumanoidModelLayer;
import se.mickelus.tetrawear.model.data.HumanoidModelPartType;
import se.mickelus.tetrawear.model.data.TrimModelData;
import se.mickelus.tetrawear.model.renderer.ModelPartLookup;
import se.mickelus.tetrawear.trim.TrimHelper;

public class TrimPartialRenderer<T extends LivingEntity, P extends HumanoidModel<T>, M extends HumanoidModel<T>> {
    private final M innerLayer;
    private final M outerLayer;
    private final TextureAtlas armorTrimAtlas;

    public TrimPartialRenderer(M innerLayer, M outerLayer, TextureAtlas armorTrimAtlas) {
        this.innerLayer = innerLayer;
        this.outerLayer = outerLayer;
        this.armorTrimAtlas = armorTrimAtlas;
    }

    public void renderModel(T entity, TrimModelData modelData, P parentModel, PoseStack matrixStack, MultiBufferSource buffer, int packedLight, ItemStack itemStack) {
        ArmorTrim trim = this.getTrim(entity.level().registryAccess(), itemStack);
        if (trim != null) {
            boolean isInner = HumanoidModelLayer.inner.equals((Object)modelData.getLayer());
            M model = isInner ? this.innerLayer : this.outerLayer;
            net.minecraft.core.Holder<ArmorMaterial> armorMaterial = Optional.ofNullable(modelData.getArmorMaterial()).orElse(ArmorMaterials.IRON);
            parentModel.copyPropertiesTo(model);
            this.setPartVisiblity(model, modelData.getParts());
            this.renderTrim(armorMaterial, matrixStack, buffer, packedLight, trim, model, isInner);
        }
    }

    public ArmorTrim getTrim(RegistryAccess registry, ItemStack itemStack) {
        return TrimHelper.getTrim(registry, itemStack);
    }

    private void renderTrim(net.minecraft.core.Holder<ArmorMaterial> material, PoseStack poseStack, MultiBufferSource buffer, int packedLight, ArmorTrim trim, M model, boolean isInner) {
        TextureAtlasSprite texture = this.armorTrimAtlas.getSprite(isInner ? trim.innerTexture(material) : trim.outerTexture(material));
        VertexConsumer vertexconsumer = texture.wrap(buffer.getBuffer(Sheets.armorTrimsSheet(trim.pattern().value().decal())));
        model.renderToBuffer(poseStack, vertexconsumer, packedLight, OverlayTexture.NO_OVERLAY, -1);
    }

    private void setPartVisiblity(M model, HumanoidModelPartType[] parts) {
        model.setAllVisible(false);
        Arrays.stream(parts).forEach(part -> {
            ModelPartLookup.getPart((HumanoidModelPartType)part, (HumanoidModel<? extends LivingEntity>)model).visible = true;
        });
    }
}

