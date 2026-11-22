package ovo.yiran.universalscroll.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 「白的祝福」：由独立附属 whiteblessing 合并进来的食用物品。
 * <p>
 * 数值保持不变：nutrition = 20（回满 10 格饱食度），saturationModifier = 0.5，
 * 默认堆叠 64。食用逻辑完全由原版 {@code FoodProperties} 承担。
 */
public class WhiteBlessingItem extends Item {
    public WhiteBlessingItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.white_blessing.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }
}
