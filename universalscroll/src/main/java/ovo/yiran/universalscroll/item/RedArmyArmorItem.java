package ovo.yiran.universalscroll.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import ovo.yiran.universalscroll.UniversalScroll;

import java.util.List;

/** 红军军装部件：沿用原版人形护甲模型，只替换成自己的军装贴图。 */
public class RedArmyArmorItem extends ArmorItem {
    private static final ResourceLocation OUTER = ResourceLocation.fromNamespaceAndPath(
            UniversalScroll.MODID, "textures/models/armor/red_army_layer_1.png");
    private static final ResourceLocation INNER = ResourceLocation.fromNamespaceAndPath(
            UniversalScroll.MODID, "textures/models/armor/red_army_layer_2.png");

    public RedArmyArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot,
                                            ArmorMaterial.Layer layer, boolean innerModel) {
        return innerModel ? INNER : OUTER;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.red_army.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.universalscroll.red_army.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
