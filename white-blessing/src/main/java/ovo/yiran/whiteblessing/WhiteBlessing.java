package ovo.yiran.whiteblessing;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 「白的祝福」：一个简单的食用型物品附属。
 * <p>
 * 食物数值：nutrition = 20（回满 10 格饱食度），saturationModifier = 0.5，
 * 即恢复 20 点饱和度；物品默认堆叠 64。
 */
@Mod(WhiteBlessing.MODID)
public class WhiteBlessing {
    public static final String MODID = "whiteblessing";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    /** 恢复 20 点饱食度、20 点饱和度。 */
    public static final FoodProperties BLESSING_FOOD = new FoodProperties.Builder()
            .nutrition(20)
            .saturationModifier(0.5F)
            .build();

    public static final DeferredItem<WhiteBlessingItem> WHITE_BLESSING = ITEMS.register("white_blessing",
            () -> new WhiteBlessingItem(new Item.Properties().food(BLESSING_FOOD)));

    public WhiteBlessing(IEventBus modEventBus, ModContainer modContainer) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(this::addToCreativeTabs);
    }

    /** 放入原版「食物与饮品」创造模式标签页。 */
    private void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(WHITE_BLESSING.get());
        }
    }
}
