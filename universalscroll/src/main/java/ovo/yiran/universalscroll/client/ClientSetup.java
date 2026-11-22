package ovo.yiran.universalscroll.client;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import ovo.yiran.universalscroll.UniversalScroll;
import ovo.yiran.universalscroll.item.SaligiaItem;
import ovo.yiran.universalscroll.item.ShortArcBladeItem;

/** 客户端注册：蝴蝶结 3D 模型层、物品渲染扩展、短弧刀蓄力模型谓词。 */
@EventBusSubscriber(modid = UniversalScroll.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {
    }

    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SakuraRibbonModel.LAYER, SakuraRibbonModel::createBodyLayer);
        event.registerLayerDefinition(DuckHeadwearModel.LAYER, DuckHeadwearModel::createBodyLayer);
        event.registerLayerDefinition(CyberShadesModel.LAYER, CyberShadesModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new SakuraRibbonClientExtensions(), UniversalScroll.SAKURA_RIBBON.get());
        event.registerItem(new DuckHeadwearClientExtensions(), UniversalScroll.DUCK_HEADWEAR.get());
        event.registerItem(new CyberShadesClientExtensions(), UniversalScroll.CYBER_SHADES.get());
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(UniversalScroll.SHORT_ARC_BLADE.get(),
                ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "charging"),
                (stack, level, entity, seed) -> {
                    if (entity == null || entity.getUseItem() != stack) {
                        return 0.0F;
                    }
                    int elapsed = stack.getUseDuration(entity) - entity.getUseItemRemainingTicks();
                    return Math.min(1.0F, elapsed / (float) ShortArcBladeItem.CHARGE_TICKS);
                }));

        event.enqueueWork(() -> ItemProperties.register(UniversalScroll.SALIGIA.get(),
                ResourceLocation.fromNamespaceAndPath(UniversalScroll.MODID, "sin"),
                (stack, level, entity, seed) -> SaligiaItem.getForm(stack)));
    }
}
