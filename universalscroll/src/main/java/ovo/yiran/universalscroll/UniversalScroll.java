package ovo.yiran.universalscroll;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Unit;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import ovo.yiran.universalscroll.effect.RedArmyGuardEffect;
import ovo.yiran.universalscroll.effect.VertigoEffect;
import ovo.yiran.universalscroll.client.ClientConfig;
import ovo.yiran.universalscroll.item.CinemaTicketItem;
import ovo.yiran.universalscroll.item.CyberShadesItem;
import ovo.yiran.universalscroll.item.DuckHeadwearItem;
import ovo.yiran.universalscroll.item.ForgottenHerItem;
import ovo.yiran.universalscroll.item.LangzuBookItem;
import ovo.yiran.universalscroll.item.RedArmyArmorItem;
import ovo.yiran.universalscroll.item.RedStarItem;
import ovo.yiran.universalscroll.item.RedStarSkyItem;
import ovo.yiran.universalscroll.item.SakuraRibbonItem;
import ovo.yiran.universalscroll.item.SaligiaItem;
import ovo.yiran.universalscroll.item.ShortArcBladeItem;
import ovo.yiran.universalscroll.item.WhiteBlessingItem;
import ovo.yiran.universalscroll.logic.CinemaCommand;
import ovo.yiran.universalscroll.logic.CinemaEvent;
import ovo.yiran.universalscroll.logic.DuckLegion;
import ovo.yiran.universalscroll.logic.MidnightEgg;
import ovo.yiran.universalscroll.logic.RedArmyArmorSet;
import ovo.yiran.universalscroll.logic.RedStarShow;
import ovo.yiran.universalscroll.logic.ServerConfig;
import ovo.yiran.universalscroll.net.SelectSchematicPayload;
import ovo.yiran.universalscroll.net.SkyScreenAdjustPayload;
import ovo.yiran.universalscroll.net.SkyScreenPayload;
import ovo.yiran.universalscroll.registry.ModParticles;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * 白的百宝箱（万能的卷轴）附属。
 * <p>
 * 机制依据（tetra 7.0.0）：卷轴物品本身不会应用 schematic，只有被放置到工作台旁时，
 * 才会通过 {@code ScrollBlock -> ScrollTile -> AbstractWorkbenchBlock#getSchematics}
 * 进入工作台的图纸列表；真正的应用发生在 {@code WorkbenchTile#craft}。
 * 因此本附属在选择图纸后，直接把玩家带到工作台的图纸详情页，不伪造“凭空合成”。
 */
@Mod(UniversalScroll.MODID)
public class UniversalScroll {
    public static final String MODID = "universalscroll";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, MODID);
    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, MODID);
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, MODID);

    public static final DeferredItem<UniversalScrollItem> UNIVERSAL_SCROLL =
            ITEMS.register("universal_scroll", UniversalScrollItem::new);

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MODID);

    /** 百宝卷轴方块：汇总全部图纸与合成效果，放在工作台附近即可直接使用。 */
    public static final DeferredHolder<Block, Block> OMNI_SCROLL_BLOCK = BLOCKS.register("omni_scroll",
            () -> new OmniScrollBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(0.3F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    /** 百宝卷轴物品；强制附魔光效以呈现鎏金质感。 */
    public static final DeferredItem<OmniScrollItem> OMNI_SCROLL = ITEMS.register("omni_scroll",
            () -> new OmniScrollItem(OMNI_SCROLL_BLOCK.get(), new Item.Properties()
                    .stacksTo(1)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));

    // ---------------- 《龙族》联动内容 ----------------

    /** 路明非的短弧刀：银色弧刃、圆形镡、现代简洁装具。 */
    public static final DeferredItem<ShortArcBladeItem> SHORT_ARC_BLADE = ITEMS.register("short_arc_blade",
            () -> new ShortArcBladeItem(new Item.Properties()
                    .stacksTo(1)
                    .attributes(ShortArcBladeItem.createAttributes(ShortArcBladeItem.TIER, 9.0F, -2.0F))));

    /** 蝴蝶结专用的护甲材质：不提供护甲值，只用于承载头饰模型与贴图。 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> SAKURA_ARMOR = ARMOR_MATERIALS.register(
            "sakura_ribbon", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 0),
                    0,
                    SoundEvents.ARMOR_EQUIP_LEATHER,
                    () -> Ingredient.of(Items.STRING),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(MODID, "sakura_ribbon"))),
                    0.0F,
                    0.0F));

    /** Sakura 的蝴蝶结：戴在头上，持续缓慢恢复生命。 */
    public static final DeferredItem<SakuraRibbonItem> SAKURA_RIBBON = ITEMS.register("sakura_ribbon",
            () -> new SakuraRibbonItem(SAKURA_ARMOR, new Item.Properties().stacksTo(1)));

    /** 小黄鸭头饰·小号的护甲材质：头盔 5 点护甲，不打折扣。 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> DUCK_ARMOR = ARMOR_MATERIALS.register(
            "duck_headwear", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 5),
                    15,
                    SoundEvents.ARMOR_EQUIP_LEATHER,
                    () -> Ingredient.of(Items.STRING),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(MODID, "duck_headwear"))),
                    0.0F,
                    0.0F));

    /** 小黄鸭头饰·小号：5 点护甲、沿用 Sakura 语音，没有任何回血。 */
    public static final DeferredItem<DuckHeadwearItem> DUCK_HEADWEAR = ITEMS.register("duck_headwear",
            () -> new DuckHeadwearItem(DUCK_ARMOR, new Item.Properties().stacksTo(1)));

    /** 赛博朋克墨镜的护甲材质：头盔 3 点护甲，贴图同时供自绘头部模型使用。 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> CYBER_SHADES_ARMOR = ARMOR_MATERIALS.register(
            "cyber_shades", () -> new ArmorMaterial(
                    Map.of(ArmorItem.Type.HELMET, 3),
                    9,
                    SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(Items.GLASS_PANE),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(MODID, "cyber_shades"))),
                    0.0F,
                    0.0F));

    /** 赛博朋克墨镜：戴上先说「早上好，夜之城！」，之后随机念台词。 */
    public static final DeferredItem<CyberShadesItem> CYBER_SHADES = ITEMS.register("cyber_shades",
            () -> new CyberShadesItem(CYBER_SHADES_ARMOR, new Item.Properties().stacksTo(1)));

    /** 四卷《龙族》可读书。 */
    public static final DeferredItem<LangzuBookItem> LANGZU_BOOK_1 = ITEMS.register("langzu_book_1",
            () -> new LangzuBookItem(1, new Item.Properties().stacksTo(1)));
    public static final DeferredItem<LangzuBookItem> LANGZU_BOOK_2 = ITEMS.register("langzu_book_2",
            () -> new LangzuBookItem(2, new Item.Properties().stacksTo(1)));
    public static final DeferredItem<LangzuBookItem> LANGZU_BOOK_3 = ITEMS.register("langzu_book_3",
            () -> new LangzuBookItem(3, new Item.Properties().stacksTo(1)));
    public static final DeferredItem<LangzuBookItem> LANGZU_BOOK_4 = ITEMS.register("langzu_book_4",
            () -> new LangzuBookItem(4, new Item.Properties().stacksTo(1)));

    /** 由 whiteblessing 合并进来的「白的祝福」：营养 20、饱和度系数 0.5、堆叠 64。 */
    public static final FoodProperties WHITE_BLESSING_FOOD = new FoodProperties.Builder()
            .nutrition(20)
            .saturationModifier(0.5F)
            .build();

    public static final DeferredItem<WhiteBlessingItem> WHITE_BLESSING = ITEMS.register("white_blessing",
            () -> new WhiteBlessingItem(new Item.Properties().food(WHITE_BLESSING_FOOD)));

    /** 炼金刀剑·七宗罪：一件刀匣道具，右键依次抽出七柄刀剑。 */
    public static final DeferredItem<SaligiaItem> SALIGIA = ITEMS.register("saligia",
            () -> new SaligiaItem(new Item.Properties()
                    .stacksTo(1)
                    .attributes(SaligiaItem.createAttributes(SaligiaItem.TIER, 9.0F, -2.0F))));

    /** 由 forgottenher 合并进来的「忘不掉的那个她」：4 饥饿 / 0.6 饱和度 / 始终可食用。 */
    public static final DeferredItem<ForgottenHerItem> FORGOTTEN_HER = ITEMS.register("forgotten_her",
            () -> new ForgottenHerItem(new Item.Properties()
                    .food(ForgottenHerItem.foodProperties())));

    /** 镜头眩晕：没有数值效果，仅在客户端推动相机角度；标记为 HARMFUL 以便随负面分支施加。 */
    public static final DeferredHolder<MobEffect, MobEffect> VERTIGO = EFFECTS.register("vertigo",
            () -> new VertigoEffect(MobEffectCategory.HARMFUL, 0x8B5CF6));

    // ---------------- 红军主题 ----------------

    /** 红军军装材质：护甲合计 100，韧性 5.0/件，击退抗性 1.0/件（属性上限即 1.0）。 */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> RED_ARMY_ARMOR = ARMOR_MATERIALS.register(
            "red_army", () -> new ArmorMaterial(
                    Map.of(
                            ArmorItem.Type.HELMET, 22,
                            ArmorItem.Type.CHESTPLATE, 34,
                            ArmorItem.Type.LEGGINGS, 26,
                            ArmorItem.Type.BOOTS, 18),
                    22,
                    SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.of(Items.IRON_INGOT),
                    List.of(new ArmorMaterial.Layer(
                            ResourceLocation.fromNamespaceAndPath(MODID, "red_army"))),
                    5.0F,
                    1.0F));

    /** 红军八角帽（无法破坏）。 */
    public static final DeferredItem<RedArmyArmorItem> RED_ARMY_CAP = ITEMS.register("red_army_cap",
            () -> new RedArmyArmorItem(RED_ARMY_ARMOR, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(550).component(DataComponents.UNBREAKABLE, new Unbreakable(true))));
    /** 红军军装上衣（无法破坏）。 */
    public static final DeferredItem<RedArmyArmorItem> RED_ARMY_TUNIC = ITEMS.register("red_army_tunic",
            () -> new RedArmyArmorItem(RED_ARMY_ARMOR, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(640).component(DataComponents.UNBREAKABLE, new Unbreakable(true))));
    /** 红军军装长裤（无法破坏）。 */
    public static final DeferredItem<RedArmyArmorItem> RED_ARMY_TROUSERS = ITEMS.register("red_army_trousers",
            () -> new RedArmyArmorItem(RED_ARMY_ARMOR, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(600).component(DataComponents.UNBREAKABLE, new Unbreakable(true))));
    /** 红军绑腿军靴（无法破坏）。 */
    public static final DeferredItem<RedArmyArmorItem> RED_ARMY_BOOTS = ITEMS.register("red_army_boots",
            () -> new RedArmyArmorItem(RED_ARMY_ARMOR, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(500).component(DataComponents.UNBREAKABLE, new Unbreakable(true))));

    /** 全套“铁壁”来源效果；真正的 80% 减伤在 RedArmyArmorSet 中结算。 */
    public static final DeferredHolder<MobEffect, MobEffect> RED_ARMY_GUARD = EFFECTS.register(
            "red_army_guard", RedArmyGuardEffect::new);

    /** 五角星：右键播放 42.6 秒演出，冷却 60 秒。 */
    public static final DeferredItem<RedStarItem> RED_STAR = ITEMS.register("red_star",
            () -> new RedStarItem(new Item.Properties().stacksTo(1)));

    /** 红星·天幕：右键在天空铺开粒子幕布播片，冷却 100 秒。 */
    public static final DeferredItem<RedStarSkyItem> RED_STAR_SKY = ITEMS.register("red_star_sky",
            () -> new RedStarSkyItem(new Item.Properties().stacksTo(1)));

    /** 观影纪念票：露天影院散场奖励，纯纪念、无功能。 */
    public static final DeferredItem<CinemaTicketItem> CINEMA_TICKET = ITEMS.register("cinema_ticket",
            () -> new CinemaTicketItem(new Item.Properties().stacksTo(16)));

    /** 演出配乐（整首 42.6 秒，流式播放）。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> RED_STAR_MUSIC = SOUNDS.register(
            "music.red_star", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(MODID, "music.red_star")));

    /** 七宗罪当前抽出的刀剑序号（0 傲慢 … 6 色欲）。 */
    public static final Supplier<DataComponentType<Integer>> SALIGIA_FORM =
            DATA_COMPONENTS.registerComponentType("saligia_form", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    /** “Sakura，最好啦！”语音（自制 TTS 替代品，不随公开仓库分发）。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> SAKURA_VOICE = SOUNDS.register("voice.sakura_best",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(MODID, "voice.sakura_best")));
    /** 短弧刀蓄力音效。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> BLADE_CHARGE = SOUNDS.register(
            "item.short_arc_blade.charge", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(MODID, "item.short_arc_blade.charge")));
    /** 短弧刀爆发音效。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> BLADE_RELEASE = SOUNDS.register(
            "item.short_arc_blade.release", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(MODID, "item.short_arc_blade.release")));
    /** 七宗罪抽刀音效（复用金属滑出音色）。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> SALIGIA_DRAW = SOUNDS.register(
            "item.saligia.draw", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(MODID, "item.saligia.draw")));

    /** 赛博墨镜戴上的固定首句：「早上好，夜之城！」 */
    public static final DeferredHolder<SoundEvent, SoundEvent> CYBER_SHADES_GREETING = SOUNDS.register(
            "voice.cyber_shades.greeting", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(MODID, "voice.cyber_shades.greeting")));

    /** 赛博墨镜的台词集锦：整段 109 秒作为一个音效，佩戴期间按随机间隔重播。 */
    public static final DeferredHolder<SoundEvent, SoundEvent> CYBER_SHADES_LINES = SOUNDS.register(
            "voice.cyber_shades.lines", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(MODID, "voice.cyber_shades.lines")));

    /** 独立创造模式标签：白的百宝箱。 */
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.universalscroll"))
                    .icon(() -> UNIVERSAL_SCROLL.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(UNIVERSAL_SCROLL.get());
                        output.accept(OMNI_SCROLL.get());
                        output.accept(SHORT_ARC_BLADE.get());
                        output.accept(SAKURA_RIBBON.get());
                        output.accept(DUCK_HEADWEAR.get());
                        output.accept(CYBER_SHADES.get());
                        output.accept(LANGZU_BOOK_1.get());
                        output.accept(LANGZU_BOOK_2.get());
                        output.accept(LANGZU_BOOK_3.get());
                        output.accept(LANGZU_BOOK_4.get());
                        output.accept(WHITE_BLESSING.get());
                        output.accept(SALIGIA.get());
                        output.accept(FORGOTTEN_HER.get());
                        output.accept(RED_STAR.get());
                        output.accept(RED_STAR_SKY.get());
                        output.accept(CINEMA_TICKET.get());
                        output.accept(RED_ARMY_CAP.get());
                        output.accept(RED_ARMY_TUNIC.get());
                        output.accept(RED_ARMY_TROUSERS.get());
                        output.accept(RED_ARMY_BOOTS.get());
                    })
                    .build());

    /**
     * 最近一次选中的图纸。1.21.1 下使用 DataComponent，不写物品旧 NBT。
     */
    public static final Supplier<DataComponentType<ResourceLocation>> SELECTED_SCHEMATIC =
            DATA_COMPONENTS.registerComponentType("selected_schematic", builder -> builder
                    .persistent(ResourceLocation.CODEC)
                    .networkSynchronized(ResourceLocation.STREAM_CODEC));

    public UniversalScroll(IEventBus modEventBus, ModContainer modContainer) {
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        DATA_COMPONENTS.register(modEventBus);
        TABS.register(modEventBus);
        SOUNDS.register(modEventBus);
        ARMOR_MATERIALS.register(modEventBus);
        EFFECTS.register(modEventBus);
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        modEventBus.addListener(this::onRegisterPayloads);
        modEventBus.addListener(this::addToCreativeTabs);
        // 天幕片源（客户端）与活动开关（服务端）各一份配置。
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        modContainer.registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);

        NeoForge.EVENT_BUS.addListener(SakuraRibbonItem::onEquipmentChange);
        NeoForge.EVENT_BUS.addListener(SakuraRibbonItem::onPlayerTick);
        // 小号鸭头饰只在戴上瞬间播语音；不注册任何 tick 监听，确保没有回血。
        NeoForge.EVENT_BUS.addListener(DuckHeadwearItem::onEquipmentChange);
        NeoForge.EVENT_BUS.addListener(CyberShadesItem::onEquipmentChange);
        NeoForge.EVENT_BUS.addListener(CyberShadesItem::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(RedArmyArmorSet::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(RedArmyArmorSet::onFall);
        NeoForge.EVENT_BUS.addListener(RedArmyArmorSet::onIncomingDamage);
        NeoForge.EVENT_BUS.addListener(UniversalScroll::onServerTick);
        NeoForge.EVENT_BUS.addListener(UniversalScroll::onRegisterCommands);

        raiseAttributeCaps();
    }

    /** 原版 armor 属性上限 30、韧性上限 20；放开上限，让“护甲 100”真的落在属性上。 */
    private static void raiseAttributeCaps() {
        try {
            Field field = RangedAttribute.class.getDeclaredField("maxValue");
            field.setAccessible(true);
            if (Attributes.ARMOR.value() instanceof RangedAttribute armor) {
                field.set(armor, 512.0D);
            }
            if (Attributes.ARMOR_TOUGHNESS.value() instanceof RangedAttribute toughness) {
                field.set(toughness, 512.0D);
            }
        } catch (Throwable ignored) {
            // 反射失败时退化为原版上限，不影响其它功能。
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        RedStarShow.tickAll();
        MinecraftServer server = event.getServer();
        CinemaEvent.tick(server);
        MidnightEgg.tick(server);
        DuckLegion.tick(server);
    }

    /** 服务端命令：/cinema 露天影院之夜的开关与投票。 */
    private static void onRegisterCommands(RegisterCommandsEvent event) {
        CinemaCommand.register(event.getDispatcher());
    }

    /** 「白的祝福」原本位于原版「食物与饮品」页签，合并后保持同一归入位置。 */
    private void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(WHITE_BLESSING.get());
        }
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(SelectSchematicPayload.TYPE, SelectSchematicPayload.STREAM_CODEC, SelectSchematicPayload::handle);
        registrar.playToClient(SkyScreenPayload.TYPE, SkyScreenPayload.STREAM_CODEC, SkyScreenPayload::handle);
        registrar.playToServer(SkyScreenAdjustPayload.TYPE, SkyScreenAdjustPayload.STREAM_CODEC,
                SkyScreenAdjustPayload::handle);
    }
}
