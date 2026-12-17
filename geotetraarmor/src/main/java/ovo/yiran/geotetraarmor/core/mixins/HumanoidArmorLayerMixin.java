package ovo.yiran.geotetraarmor.core.mixins;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import ovo.yiran.geotetraarmor.items.ModularArmorItem;
import ovo.yiran.geotetraarmor.model.ModularGeoArmorRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = HumanoidArmorLayer.class, remap = false)
public abstract class HumanoidArmorLayerMixin<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public HumanoidArmorLayerMixin(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Shadow
    protected abstract void setPartVisibility(A model, EquipmentSlot slot);

    // 1.21.1 的 HumanoidArmorLayer 有两个 renderArmorPiece（official mapping 已核对）：
    //   6 参  (PoseStack, MultiBufferSource, T, EquipmentSlot, int, A) —— 方法体只是转发到 12 参版本，是死方法；
    //   12 参 (..., A, float x6) —— render 方法四个槽位（CHEST/LEGS/FEET/HEAD）实际调用的就是它。
    // 因此必须注入 12 参重载，否则注入体永不执行（mixin 仍能 apply 成功，不会报错，但盔甲不渲染）。
    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;FFFFFF)V", at = @At(value = "HEAD"))
    private void t$renderArmorPiece(PoseStack poseStack, MultiBufferSource buffer, T livingEntity, EquipmentSlot slot, int packedLight, A model,
            float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch,
            CallbackInfo ci) {
        // 头盔统一交给 CustomHeadLayerMixin，避免 HEAD 槽在两个渲染层里重复绘制
        if (slot == EquipmentSlot.HEAD) {
            return;
        }
        ItemStack itemStack = livingEntity.getItemBySlot(slot);
        if (itemStack.getItem() instanceof ModularArmorItem armorItem && armorItem.getEquipmentSlot() == slot) {
            for (ModularGeoArmorRenderer renderer : armorItem.geoArmorRenderers(itemStack, livingEntity)) {
                this.getParentModel().copyPropertiesTo(model);
                this.setPartVisibility(model, slot);
                renderer.prepForRender(livingEntity, itemStack, slot, model);
                renderer.renderToBuffer(poseStack,
                        buffer.getBuffer(RenderType.armorCutoutNoCull(renderer.getGeoModel().getTextureResource(armorItem))),
                        packedLight, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            }
        }
    }
}
