package ovo.yiran.universalscroll.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/**
 * 赛博朋克墨镜的客户端渲染：只替换头盔栏的护甲模型。
 * <p>
 * 头部姿态由 NeoForge 复制，因此不需要额外动画；镜片是静态的，戴上去就该稳稳贴在脸上。
 */
public class CyberShadesClientExtensions implements IClientItemExtensions {
    private CyberShadesModel model;

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        if (slot != EquipmentSlot.HEAD) {
            return original;
        }
        if (this.model == null) {
            this.model = new CyberShadesModel(
                    Minecraft.getInstance().getEntityModels().bakeLayer(CyberShadesModel.LAYER));
        }
        return this.model;
    }

    @Override
    public int getArmorLayerTintColor(ItemStack stack, LivingEntity entity, ArmorMaterial.Layer layer,
                                      int index, int defaultColor) {
        return -1;
    }
}
