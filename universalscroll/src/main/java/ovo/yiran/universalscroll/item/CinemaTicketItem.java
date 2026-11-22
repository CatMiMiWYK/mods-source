package ovo.yiran.universalscroll.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * 观影纪念票：露天影院散场时发给在场玩家的纪念品。
 * <p>
 * 纯纪念用途，没有任何右键效果，也不进合成表——只在创造页签和活动奖励里出现。
 */
public class CinemaTicketItem extends Item {
    public CinemaTicketItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.cinema_ticket.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.universalscroll.cinema_ticket.quote")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
