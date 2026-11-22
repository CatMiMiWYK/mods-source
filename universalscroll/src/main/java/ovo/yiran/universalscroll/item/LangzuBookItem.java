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
import ovo.yiran.universalscroll.client.ClientHooks;

import java.util.List;

/**
 * 《龙族》四卷本的可阅读书。
 * <p>
 * 正文与封面都放在本地资源里（assets/universalscroll/langzu、textures/gui），
 * 由 {@code client.LangzuBookScreen} 按章节与字符宽度分页显示。
 */
public class LangzuBookItem extends Item {
    private final int volume;

    public LangzuBookItem(int volume, Properties properties) {
        super(properties);
        this.volume = volume;
    }

    public int getVolume() {
        return volume;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            ClientHooks.openBook(volume);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String key = "item.universalscroll.langzu_book_" + volume;
        tooltip.add(Component.translatable(key + ".description").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(key + ".usage").withStyle(ChatFormatting.DARK_GRAY));
    }
}
