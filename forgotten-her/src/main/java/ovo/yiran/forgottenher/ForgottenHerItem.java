package ovo.yiran.forgottenher;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 食用型物品「忘不掉的那个她」。
 * <p>
 * 食用后按概率分支：99% 全部负面效果 + 60 秒镜头旋转，0.01% 全部正面效果（无限时长），
 * 剩下 0.99% 什么也不会发生。
 */
public class ForgottenHerItem extends Item {

    /** 0.01%：全部正面效果，永久。 */
    private static final double RARE_CHANCE = 0.0001D;
    /** 99%：全部负面效果 + 镜头旋转。 */
    private static final double CURSE_CHANCE = 0.99D;
    /** 镜头旋转总时长：60 秒。 */
    public static final int VERTIGO_DURATION = 20 * 60;

    public ForgottenHerItem(Properties properties) {
        super(properties);
    }

    public static FoodProperties foodProperties() {
        return new FoodProperties.Builder()
                .nutrition(4)
                .saturationModifier(0.6F)
                .alwaysEdible()
                .build();
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        ItemStack result = super.finishUsingItem(stack, level, livingEntity);
        if (level.isClientSide || !(livingEntity instanceof ServerPlayer player)) {
            return result;
        }

        RandomSource random = player.getRandom();
        double roll = random.nextDouble();
        if (roll < RARE_CHANCE) {
            applyEveryEffect(player, MobEffectCategory.BENEFICIAL, MobEffectInstance.INFINITE_DURATION);
        } else if (roll < RARE_CHANCE + CURSE_CHANCE) {
            applyEveryEffect(player, MobEffectCategory.HARMFUL, VERTIGO_DURATION);
        }
        // 剩余 0.99%：按字面实现，什么都不发生。
        return result;
    }

    /**
     * 遍历原版药水效果注册表，把指定类别的效果全部施加给玩家。
     * 镜头旋转效果自身也被标记为 HARMFUL，因此会随负面分支一起生效。
     */
    private static void applyEveryEffect(ServerPlayer player, MobEffectCategory category, int duration) {
        for (Holder.Reference<MobEffect> holder : BuiltInRegistries.MOB_EFFECT.holders().toList()) {
            if (holder.value().getCategory() != category) {
                continue;
            }
            player.addEffect(new MobEffectInstance(holder, duration, 0, false, true, true));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.forgottenher.forgotten_her.1").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.forgottenher.forgotten_her.2").withStyle(ChatFormatting.DARK_GRAY));
    }
}
