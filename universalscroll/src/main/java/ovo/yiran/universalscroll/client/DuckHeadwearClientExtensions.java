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
 * 小黄鸭头饰·小号的客户端渲染：用 {@link DuckHeadwearModel}（0.68 倍）替换默认护甲模型。
 * <p>
 * 走 {@code getHumanoidArmorModel}，头部姿态由 NeoForge 负责复制，鸭子会跟着脑袋转。
 */
public class DuckHeadwearClientExtensions implements IClientItemExtensions {
    private DuckHeadwearModel model;

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        if (slot != EquipmentSlot.HEAD) {
            return original;
        }
        if (this.model == null) {
            this.model = new DuckHeadwearModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(DuckHeadwearModel.LAYER));
        }
        return this.model;
    }

    @Override
    public void setupModelAnimations(LivingEntity entity, ItemStack stack, EquipmentSlot slot, Model model,
                                     float limbSwing, float limbSwingAmount, float partialTick,
                                     float ageInTicks, float netHeadYaw, float headPitch) {
        if (model instanceof DuckHeadwearModel duck) {
            ModelPart part = duck.duck;
            // 比原版小黄鸭幅度略小的呼吸浮动，小件大晃会显得在头顶跳。
            part.x = DuckHeadwearModel.BASE_X;
            part.y = DuckHeadwearModel.BASE_Y + Mth.sin(ageInTicks * 0.11F) * 0.24F;
            part.z = DuckHeadwearModel.BASE_Z;
            part.xRot = Mth.sin(ageInTicks * 0.09F + 0.4F) * 0.035F;
            part.yRot = DuckHeadwearModel.BASE_YAW + Mth.sin(ageInTicks * 0.06F) * 0.03F;
            part.zRot = DuckHeadwearModel.BASE_TILT + Mth.sin(ageInTicks * 0.07F + 1.2F) * 0.035F;
        }
    }

    @Override
    public int getArmorLayerTintColor(ItemStack stack, LivingEntity entity, ArmorMaterial.Layer layer,
                                      int index, int defaultColor) {
        return -1;
    }
}
