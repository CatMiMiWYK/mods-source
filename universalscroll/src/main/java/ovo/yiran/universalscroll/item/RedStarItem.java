package ovo.yiran.universalscroll.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import ovo.yiran.universalscroll.client.ClientHooks;
import ovo.yiran.universalscroll.logic.RedStarShow;

import java.util.List;

/**
 * 五角星：右键播放整首《新·浪淘沙》配乐与 42.6 秒粒子演出，冷却 60 秒。
 */
public class RedStarItem extends Item {
    public static final int COOLDOWN_TICKS = 1200;

    public RedStarItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (level.isClientSide()) {
            ClientHooks.startRedStarShow();
            return InteractionResultHolder.success(stack);
        }
        if (level instanceof ServerLevel server) {
            RedStarShow.start(server, player);
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.red_star.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.universalscroll.red_star.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.universalscroll.red_star.quote")
                .withStyle(ChatFormatting.RED));
    }
}
