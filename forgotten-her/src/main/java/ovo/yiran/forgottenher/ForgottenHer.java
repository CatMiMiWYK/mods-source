package ovo.yiran.forgottenher;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 忘不掉的那个她：一块按概率决定命运的食物。
 */
@Mod(ForgottenHer.MODID)
public class ForgottenHer {
    public static final String MODID = "forgottenher";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    /** 镜头旋转状态；本身是负面效果，会被“99% 分支”一并施加。 */
    public static final DeferredHolder<MobEffect, MobEffect> VERTIGO = EFFECTS.register("vertigo",
            () -> new VertigoEffect(MobEffectCategory.HARMFUL, 0x8B5CF6));

    public static final DeferredItem<ForgottenHerItem> FORGOTTEN_HER = ITEMS.register("forgotten_her",
            () -> new ForgottenHerItem(new Item.Properties()
                    .food(ForgottenHerItem.foodProperties())));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.forgottenher"))
                    .icon(() -> FORGOTTEN_HER.get().getDefaultInstance())
                    .displayItems((parameters, output) -> output.accept(FORGOTTEN_HER.get()))
                    .build());

    public ForgottenHer(IEventBus modEventBus, ModContainer modContainer) {
        EFFECTS.register(modEventBus);
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }
}
