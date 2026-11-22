package ovo.yiran.whiteblessing;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 「白的祝福」物品本体；食用逻辑完全由原版 {@code FoodProperties} 承担。
 */
public class WhiteBlessingItem extends Item {
    public WhiteBlessingItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.whiteblessing.white_blessing.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
