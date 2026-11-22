package ovo.yiran.universalscroll.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Locale;

/**
 * 红星·天幕：右键先进入预览态，把幕布的距离/俯仰/朝向/尺寸调好，回车确认后正式开演。
 * <p>
 * 冷却只加在使用者自己身上（确认开演时由服务端添加）；演出本身由服务端广播一次摆放，
 * 客户端用本地视频纹理逐帧播放。
 */
public class RedStarSkyItem extends Item {
    public static final int COOLDOWN_TICKS = 2000;

    public RedStarSkyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            // 冷却期间右键原本完全无反馈（客户端直接 fail，包都不会发到服务端），
            // 玩家会以为物品坏了。这里给一条 actionbar 提示。
            if (level.isClientSide()) {
                float remainSeconds = player.getCooldowns().getCooldownPercent(this, 0.0F)
                        * COOLDOWN_TICKS / 20.0F;
                player.displayClientMessage(Component.translatable(
                        "message.universalscroll.sky_screen.cooldown",
                        String.format(Locale.ROOT, "%.1f", remainSeconds)), true);
            }
            return InteractionResultHolder.fail(stack);
        }
        if (level.isClientSide()) {
            ClientPreviewHook.open();
            return InteractionResultHolder.success(stack);
        }
        // 服务端什么都不做：真正的开演由预览确认包触发，避免玩家一右键就占用冷却。
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.universalscroll.red_star_sky.description")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.universalscroll.red_star_sky.usage")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("item.universalscroll.red_star_sky.preview")
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("item.universalscroll.red_star_sky.quote")
                .withStyle(ChatFormatting.RED));
    }

    /** 单独一层，避免服务端加载客户端类。 */
    private static final class ClientPreviewHook {
        private ClientPreviewHook() {
        }

        static void open() {
            ovo.yiran.universalscroll.client.ClientHooks.openSkyPreview();
        }
    }
}
