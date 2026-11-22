package ovo.yiran.universalscroll.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * 把 Sakura 蝴蝶结换成独立的 3D 小黄鸭头饰。
 * <p>
 * 走 {@code getHumanoidArmorModel} 而不是 {@code getGenericArmorModel}：前者由 NeoForge 负责把实体头部的
 * 姿态与可见性复制过来，鸭子才会跟着脑袋转动；后者需要自己复制，漏了就会掉到脚边。
 */
public class SakuraRibbonClientExtensions implements IClientItemExtensions {
    private SakuraRibbonModel model;

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        if (slot != EquipmentSlot.HEAD) {
            return original;
        }
        if (this.model == null) {
            this.model = new SakuraRibbonModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(SakuraRibbonModel.LAYER));
        }
        return this.model;
    }

    @Override
    public void setupModelAnimations(LivingEntity entity, ItemStack stack, EquipmentSlot slot, Model model,
                                     float limbSwing, float limbSwingAmount, float partialTick,
                                     float ageInTicks, float netHeadYaw, float headPitch) {
        if (model instanceof SakuraRibbonModel duck) {
            ModelPart part = duck.duck;
            // 头部朝向已经由护甲层复制；这里以「正戴在头顶」的基准姿态为底，再叠一点呼吸感的浮动与摇晃。
            part.x = SakuraRibbonModel.BASE_X;
            part.y = SakuraRibbonModel.BASE_Y + Mth.sin(ageInTicks * 0.11F) * 0.35F;
            part.z = SakuraRibbonModel.BASE_Z;
            part.xRot = Mth.sin(ageInTicks * 0.09F + 0.4F) * 0.05F;
            part.yRot = SakuraRibbonModel.BASE_YAW + Mth.sin(ageInTicks * 0.06F) * 0.04F;
            part.zRot = SakuraRibbonModel.BASE_TILT + Mth.sin(ageInTicks * 0.07F + 1.2F) * 0.05F;
        }
    }

    @Override
    public int getArmorLayerTintColor(ItemStack stack, LivingEntity entity, ArmorMaterial.Layer layer,
                                      int index, int defaultColor) {
        return -1;
    }
}
