# More Mod Tetra 1.20.1 → 1.21.1 / NeoForge 21.1.238 移植记录

## 1. 源信息与产物

| 项目 | 值 |
| --- | --- |
| 源 | More Mod Tetra 2.4.22（Forge 1.20.1） |
| 目标 | Minecraft 1.21.1 / NeoForge 21.1.238 / Java 21 |
| modId | `more_mod_tetra`（未变） |
| 包名 | `com.inolia_zaicek.more_mod_tetra`（未变） |
| 工程 | `d:\mod移植\2026-11-13\addons\more_mod_tetra` |
| 产物 | `d:\mod移植\2026-11-13\deploy-mods\more_mod_tetra-1.21-1.21.1-2.4.22.jar` |
| 构建 | `.\gradlew build --offline --console=plain`（JDK 21.0.12，BUILD SUCCESSFUL） |
| 硬依赖 | tetra `[7.0.0,)`、curios `[9.5.1,)`、neoforge `[21.1.0,)` |

工程沿用本仓库既有流水线：禁用 `createMinecraftArtifacts`，使用已生成的
`build/moddev/artifacts` 与本地 `libs/`（tetra 7.0.0、mutil、curios 9.5.1）离线编译。

## 2. 代码侧主要改动

### 2.1 注册与元数据

- `RegistryObject<T>` / `@ObjectHolder` → `DeferredHolder<T, T>` / `DeferredRegister`
  （NeoForge 21.1 已移除前者）；物品、药水效果等注册表字段全部改为 `DeferredHolder`。
- 主类构造改为 NeoForge 注入式：
  `public MoreModTetra(IEventBus modEventBus, ModContainer modContainer)`，
  配置改用 `modContainer.registerConfig(ModConfig.Type.COMMON, MMTConfig.SPEC)`；
  删除 `FMLJavaModLoadingContext` / `ModLoadingContext.get()`。
- `tetra:scroll_rolled` 的静态注入改为
  `BuiltInRegistries.ITEM.get(ResourceLocation.parse("tetra:scroll_rolled"))`。
- `net.minecraftforge.registries.ForgeRegistries` 引用全部移除（本工程无实际枚举用法，
  仅剩 import；需要注册表查询的改为 `BuiltInRegistries`）。

### 2.2 Minecraft 1.21 / NeoForge API

- `ResourceLocation` 构造器私有：`new ResourceLocation(ns, path)` →
  `ResourceLocation.fromNamespaceAndPath(ns, path)`；单参 → `ResourceLocation.parse(...)`。
- Tick 事件：
  - `EntityTickEvent.Pre/Post`（`net.neoforged.neoforge.event.tick`），实体取用需
    `(LivingEntity)event.getEntity()`；
  - `PlayerTickEvent` → `PlayerTickEvent.Post`，`event.player` → `event.getEntity()`；
  - `ClientTickEvent.Post`（去掉 `TickEvent.Phase.END` 判断）。
- 事件结果：Forge `Event.Result` 已移除；`EffectLevelEvent` 内新增自有
  `Result { DEFAULT, ALLOW, DENY }` 与 `setCanceled/isCanceled`；
  `@Cancelable` → `implements ICancellableEvent`。
- 伤害事件：`LivingDamageEvent` 拆分为 `Pre/Post`，`getAmount/setAmount` →
  `getNewDamage/setNewDamage`；`LivingIncomingDamageEvent` 仍用 `getAmount/setAmount`
  （已按事件类型分别处理）。
- 属性修饰符：1.21 使用 `ResourceLocation` 作为 id，
  `AttributeModifier(ResourceLocation, amount, Operation)`；
  原 `UUID.fromString(...)` 常量与字符串 id 统一转为
  `ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "<uuid小写>")`；
  `Operation.ADDITION/MULTIPLY_BASE/MULTIPLY_TOTAL` →
  `ADD_VALUE/ADD_MULTIPLIED_BASE/ADD_MULTIPLIED_TOTAL`；
  `getName()/getId()/getAmount()/getOperation()` → `id()/amount()/operation()`。
- Curios 9.5.1：`getAttributeModifiers` 返回
  `Multimap<Holder<Attribute>, AttributeModifier>`；新增
  `MMTCuriousHelper.Curios$toHolders(...)` 做 Attribute→Holder 包装；
  `CuriosApi.getCuriosHelper().getCuriosHandler(...)` → `CuriosApi.getCuriosInventory(...)`。
- 药水效果：`LivingEntity.getActiveEffectsMap()` 的 key 为 `Holder<MobEffect>`，
  `MobEffectInstance` 构造/`hasEffect` 需要 Holder；
  `MobEffectInstance` 的 `duration/amplifier` 字段不可直接写，
  `MMTEffectHelper` 改为重建 `MobEffectInstance` 后 `addEffect`。
- `MobEffect.addAttributeModifier` 第二参由 `String` 改为 `ResourceLocation`。
- 物品 NBT：`ItemStack.getOrCreateTag()/getTag()/addTagElement` 在 1.21 移除，
  新增 `Util/MMTItemTagHelper`（基于 `DataComponents.CUSTOM_DATA` 的 `CustomData#getUnsafe()`）
  统一替代；`CompoundTag` 写回语义与旧 `getTag()` 等价。
- 其它：
  - `Registry.getValue(ResourceLocation)` → `Registry.get(...)`；
    `Registry.getRegistryKey()` → `Registry.key()`。
  - `EntityType` 标签查询改为 `entityType.is(TagKey)`；
    `getMobType()==MobCategory.UNDEAD/ARTHROPOD` → `getType().is(EntityTypeTags.UNDEAD/ARTHROPOD)`。
  - `DamageSource.isIndirect()` → `!isDirect()`。
  - `RecipeProvider` 增加 `CompletableFuture<HolderLookup.Provider>` 构造参数，
    `buildRecipes(RecipeOutput)`。
  - `Item.appendHoverText` 第二参改为 `Item.TooltipContext`。
  - 附魔常量重命名：`INFINITY_ARROWS/ POWER_ARROWS / PUNCH_ARROWS / FLAMING_ARROWS`
    → `INFINITY / POWER / PUNCH / FLAME`；等级查询改用 `Holder<Enchantment>`。
  - `BonemealableBlock.isValidBonemealTarget` 去掉 boolean 参数。
  - TheCenturyGate 的 Forge Capability → `level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null)`。
  - `DeferredSpawnEggItem.fromEntityType` → `SpawnEggItem.byId(...)`。
  - tetra 7：`ModuleModel` → `IModuleModel`（`module.model` 包）；
    `super.getModelCacheKey` → `IModularItem.super.getModelCacheKey`。

### 2.3 网络

- 旧 `SimpleChannel` / `NetworkEvent.Context` / `DistExecutor` 全部移除。
- `MMTPlayerFlyPacketS2C` 改为 `CustomPacketPayload` + `StreamCodec`，
  类型 id `more_mod_tetra:mmt_fly`；
- `MMTNetworkHandler` 改为 `@EventBusSubscriber(Bus.MOD)` +
  `RegisterPayloadHandlersEvent` + `PayloadRegistrar.playToClient(...)`；
- 发送端改用 `PacketDistributor.sendToPlayer(...)`；
- 删除 `GhostSwordChannel` / `TerraRayChannel` 及其包（依赖缺失模组，且为纯兼容联动）。

## 3. 裁剪清单

### 3.1 删除的 Java 类（缺失前置模组 / 不可落地 API）

共 276 个源文件保留；删除项分三类：

1. 依赖缺失模组的类（沿用此前 219 个类裁剪结果）：irons_spellbooks、malum、goety、
   botania/extrabotany、eidolon、torchesbecomesunlight、alexscaves、ars_nouveau、
   biomancy、enigmaticlegacy、fantasy_ending、caerula_arbor、more_tetra_tools、
   goety_revelation、traveloptics、familiarslib 等。
2. 本轮删除的实现类：
   - `Effect/MMTITetraProxy`、`Event/IngotDrop/MMTIngotDrop`
   - `Effect/MMT/Edge/MTT/Tick{Fire,Freeze,Lightning,Wither}Proficiency`
   - `Effect/MMT/Curios/DamageUp/{Ars/ArsCuriosMagicDamageUp, Iron/AFCuriosMagicDamageUp,
     Iron/IronCuriosMagicDamageUp, Tacz/TaczCuriosProjectileDamageUp}`
   - `Mixins/Attributeslib/AttributeEventsMixin`、`Mixins/Goety/MMTWandUtilMixin`
   - `Modular/Goety/ModularGoetyWandItem`
   - `Util/IronUtil`、`Util/TerraUtil`、`Util/MMTCuriosHelper2`
3. 主类与注册表中对应的 import / `init()` / `EVENT_BUS.register(...)` / 物品注册项已同步移除。

> 说明：`expandability`、`packetfixer` 相关支持不打包（按既定原则）。

### 3.2 删除的数据文件（60 个）

仅删除“无 `mod_loaded` 守卫且引用缺失模组命名空间”的数据，避免数据加载报错：

- `data/more_mod_tetra/recipes/arknights/**`：结果物品来自 torchesbecomesunlight（17 个）。
- `data/tetra/materials/inscription_runes/*`：嵌符槽引用 irons_spellbooks 属性（8 个）。
- `data/tetra/materials/fuller_material/caerula_arbor/*`、`metal/.../iron_spell/sound_arcane_ingot.json`（3 个）。
- `data/tetra/modules/**`：mmt_iron_staff（9）、mmt_necklace（3）、mmt_ring（2）、
  mmt_crown/wizard_crown、modular_dark_wand/base_handle（16 个）。
- `data/tetra/schematics/**`：mmt_iron_staff（8）、modular_dark_wand（1）、
  sword 血清/化合物（7）（16 个）。

带 `neoforge:mod_loaded` 条件的数据（材料、配方等约 340 个文件）原样保留：
条件不成立时不会加载，模组缺席时无副作用。

### 3.3 数据格式迁移

- 条件类型 `forge:mod_loaded / forge:and / forge:not / forge:or`
  → `neoforge:*`（1.21 不再注册 `forge:` 条件）。
- 弓模型：`{"type":"draw_N","location":...}`
  → `{"type":"tetra:filtered_grid_texture","location":...,"filter":"draw_N"}`；
  `"type":"static"` 字段删除（tetra 7 默认网格贴图，即既有的“删 static”处理）。

### 3.4 功能降级（未删除、但能力受限）

- 弓：`AbstractArrow.setPierceLevel/setKnockback` 在 1.21 已非公开 API，
  穿透等级与冲击附魔不再写入箭实体；火焰附魔改用 `igniteForSeconds(5)`。
- 快速装填（Quick Charge）改为直接遍历 `ItemEnchantments` 组件读取等级
  （不再依赖 registry 查找）。
- 玩家头颅：`NbtUtils.writeGameProfile` 移除，改写入 `SkullOwner.Name`，
  皮肤纹理是否正常渲染未验证。
- 网络仅保留 `mmt_fly`（Jetpack 飞行同步）；其余旧通道删除。

## 4. 未验证项（未实机测试）

按要求未启动游戏、未触碰实例，以下均未验证：

1. 模组能否在 1.21.1 + tetra 7.0.0 + curios 9.5.1 下正常加载、注册表无重复/缺失。
2. 数据包全量加载（tetra 材料/模块/图纸/配方、`neoforge:mod_loaded` 条件）。
3. 所有 `EntityTickEvent/PlayerTickEvent` 事件在运行期的触发与取消行为。
4. 药水效果通过重建实例更新的实际表现（时长/等级显示与堆叠）。
5. Curios 属性修饰符 Holder 化后的实际属性结算。
6. Jetpack 飞行同步包在客户端/服务端的收发与飞行状态复位。
7. 弓的穿透/冲击缺失对战斗数值的影响；快速装填读取逻辑。
8. 玩家头颅纹理、`SkullOwner` 组件在 1.21 的渲染。
9. 服务端专用环境（dedicated server）下的客户端类隔离（`MMTFlightHandler` 由
   `playToClient` 处理器调用，理论上只在客户端执行）。

## 5. Quark 联动核对（1.21.1 / Quark 4.1-488）

核对基准：`mods.zip` 内 `[夸克] Quark-4.1-488.jar` 的注册名、`assets/quark`
模型与 `assets/quark/lang/en_us.json` 键；`QuarkOddities-1.21.1.jar` 仅为 936 字节占位包。

### 5.1 范围

原 2.4.22 jar 中与 Quark 关联的资源共 16 个文件（2 个 lang + 14 个 data），
与本工程移植后的文件集合完全一致；另在 Java 侧有 4 处 `quark:resilience` 效果引用。
原 jar 内没有 Quark 相关的配方、图纸、战利品表或替换规则，因此无需增删。

### 5.2 逐条核对结果

| 引用 id | 用途 | Quark 4.1-488 核对 | 处理 |
| --- | --- | --- | --- |
| `quark:{red,orange,yellow,green,blue,indigo,violet,white,black}_corundum_cluster`（9 个） | gem 材料 | 均存在（`models/item/*_corundum_cluster.json`、`block.quark.*` 键） | 保留 |
| `quark:indigo_corundum_cluster` | `crafting_effects/material` | 存在（同上，BlockItem） | 保留 |
| `quark:diamond_heart` | socket 材料 | 存在（`item.quark.diamond_heart`） | 保留 |
| `quark:clear_shard` | metal 材料 | 存在（`item.quark.clear_shard`） | 保留 |
| `quark:crab_shell` | rainbow 材料 | 存在（`item.quark.crab_shell`） | 保留 |
| `quark:armor_plate` | skin 材料 `quark_ravager_hide` | **不存在**：无 model/lang/data，Oddities 1.21.1 为占位包 | 改为 `quark:ravager_hide` |
| `quark:resilience` | Java 侧效果（Curios/容器） | 存在（`effect.quark.resilience`） | 保留 |

改名依据：材料 key 与 lang 均为 “Ravager Hide”，1.21.1 Quark 中对应物品为
`quark:ravager_hide`（含 `item.quark.ravager_hide` 与 `models/item/ravager_hide.json`）。

### 5.3 改动与未验证

- 仅修改 `data/tetra/materials/skin/more_mod_tetra/quark_ravager_hide.json`
  的 `material.items`：`quark:armor_plate` → `quark:ravager_hide`。
- 其余 Quark 文件保持原样，条件仍为 `neoforge:mod_loaded` + `modid: quark`。
- 未验证：Quark 各内容模块（Corundum 等）在实机开启状态下材料匹配、
  配方条件与 `quark:resilience` 效果的实际加载；按要求未启动游戏。

## 6. 按指定实例适配（Create-Delight-Project-Rebirth-Community）

核对基准实例：
`D:\PCL 正式版 2.13.0.1\.minecraft\versions\Create-Delight-Project-Rebirth-Community\mods`
（452 个 jar，仅按 `[[mods]]` 段解析自身 modid，避免把依赖段误判为自身）。
本章只按该目录适配，未引入目录外的模组。

### 6.1 联动 modid 对照表

| MMT 联动 modid | 状态 | 实例内实际 jar / 包名 | 处理 |
| --- | --- | --- | --- |
| tetra | 在位且匹配 | `tetra-1.21.1-7.0.0.jar`（`se.mickelus`） | 硬依赖，保留 |
| curios | 在位且匹配 | `curios-neoforge-9.5.1+1.21.1.jar`（`top.theillusivec4`） | 硬依赖，保留 |
| attributeslib | 在位但已改名 | `ApothicAttributes-1.21.1-2.11.0.jar`，modid=`apothic_attributes`，包 `dev.shadowsoffire.apothic_attributes` | 改名+改包恢复 |
| cataclysm | 在位且匹配 | `[灾变] L_Ender's Cataclysm 1.21.1-3.33.jar`（`com.github.L_Ender.cataclysm`） | 恢复 |
| iceandfire | 在位但包名已改 | `IceAndFireCE-2.0-beta.16-1.21.1-neoforge.jar`，modid 仍 `iceandfire`，包改为 `com.iafenvoy.iceandfire` | 改包恢复 |
| jupiter | 在位且匹配 | `jupiter-2.3.7-1.21.1-neoforge.jar`（`com.iafenvoy`） | 保留原门控 |
| uranus | 在位且匹配 | `uranus-2.4.1-bugfix-1.21.1-neoforge.jar`（`com.iafenvoy`） | 保留原门控 |
| quark | 在位且匹配 | `[夸克] Quark-4.1-488.jar`（`org.violetmoon`） | 见第 5 章 |
| youkaishomecoming | 在位且匹配 | `youkaishomecoming-4.2.1.jar`（`dev.xkmc`） | 仅数据/实体标签，无缺类 |
| aether, alexscaves, alexsmobs, aquamirae, ars_nouveau, biomancy, born_in_chaos_v1, botania, caerula_arbor, chapter_of_yuusha_3_core, eeeabsmobs, eidolon, enigmaticlegacy, extrabotany, familiarslib, fantasy_ending, goety, goety_revelation, immortalers_delight, irons_spellbooks, l2complements, legendary_monsters, malum, more_tetra_tools, smc, tacz, terra_entity, torchesbecomesunlight, traveloptics, witherstormmod | 未装 | — | 保持剔除 |

> 注意：`alexscavesup`、`alexsmobsup`、`alexsdelight`、`torchmaster` 等文件名含关键词，
> 但自身 modid 不匹配，不计入在位。

### 6.2 恢复的类（从 2.4.22 反编译源码）

共恢复 36 个 java 文件 + 1 个 mixin + 1 个网络负载：

- **Cataclysm（`cataclysm`，19 个）**：
  `Effect/Cataclysm/{AbyssalCurse, BlazingBrand, BlessingOfAmethyst, BoneFracture,
  CataclysmStun, GhostForm, Monstrous, TearsOfThunder}`、
  `Effect/Cataclysm/Core/{AbyssalFinish, Analysis, BlazingAbsorb, IAmStorm, IAmStormTick,
  LavaDriver, OverPostmortal}`、`Effect/Cataclysm/Storm/{UnceasingStorm, UnceasingStormTick}`、
  `Effect/Cataclysm/Witherite/{WitheriteA, WitheriteB}`、
  `ArmorEffect/Cataclysm/{CursiumSuit, IgnitiumSuit}`。
- **IceAndFire（`iceandfire`，17 个）**：
  `Effect/Iceandfire/{GhostSword, UndeadHydra, UnlimitedPhantasmalBladeWorks, WaterPower,
  WeaknessRealm, WitherRealm}`、
  `Effect/Iceandfire/FireDragonSteel/{FireDragonBloodCoating, FireDragonPower,
  FireDragonPowerTime, FireDragonsteelMaterial}`、Ice/Lightning 同构各 4 个、
  Ice/Lightning 的 `*DragonsteelMaterial` 共 3 个。
- **属性联动（`apothic_attributes`）**：`Mixins/Attributeslib/AttributeEventsMixin`
  （目标改为 `dev.shadowsoffire.apothic_attributes.impl.AttributeEvents`）。
- **网络**：`Network/Packet/GhostSwordPacket` 重写为 `CustomPacketPayload`
  （C2S，id `more_mod_tetra:ghost_sword`），并在 `MMTNetworkHandler` 用
  `playToServer` 注册；`GhostSword` 改用 `PacketDistributor.sendToServer`。
- **主类注册**：`MoreModTetra` 恢复 Cataclysm 的 16 项 FORGE 总线注册与 16 项客户端
  统计条 `init()`；恢复 IceAndFire 的 9 项注册、`UndeadHydra` 注册、客户端
  `init()`，以及 `WaterPower/WeaknessRealm/WitherRealm` 的无条件统计条初始化。
  `GhostSword`/`UnlimitedPhantasmalBladeWorks` 仍按原逻辑在
  `!uranus && !jupiter` 时才注册/初始化（本实例二者均在位，因此这两项不生效）。

### 6.3 改名 / 改包映射

| 旧（2.4.22 / 1.20.1） | 新（1.21.1 实例） | 依据 |
| --- | --- | --- |
| modid `attributeslib` | `apothic_attributes` | ApothicAttributes 2.11.0 |
| 包 `dev.shadowsoffire.attributeslib.impl.AttributeEvents` | `dev.shadowsoffire.apothic_attributes.impl.AttributeEvents` | jar 类清单；`canBenefitFromDrawSpeed(ItemStack)` 仍为私有实例方法 |
| `attributeslib:bleeding / sundering / grievous` | `apothic_attributes:bleeding / sundering / grievous` | `assets/apothic_attributes/lang/en_us.json` |
| 包 `com.github.alexthe666.iceandfire.entity.EntityGhostSword` | `com.iafenvoy.iceandfire.entity.GhostSwordEntity` | IceAndFireCE jar |
| 实体注册 `IafEntityRegistry.GHOST_SWORD` | `BuiltInRegistries.ENTITY_TYPE.get("iceandfire:ghost_sword")`（避免引入 architectury 编译依赖） | IafEntities 字段为 `dev.architectury...RegistrySupplier` |
| `GhostSwordEntity(EntityType, Level, LivingEntity, double)` | 新构造需追加 `ItemStack`（传入 `iceandfire:ghost_sword` 物品） | javap |
| tetra `ModularCrossbowItem` | `AbstractModularCrossbowItem` | tetra 7.0.0 类清单 |
| `iceandfire:dragonscales_amythest`（数据物品） | `iceandfire:dragonscales_amethyst` | IceAndFireCE 注册名/模型为正确拼写；原写法在该包不存在 |

代码侧 `WhiteAttack`、`ModularAmulet`、`CuriosBlindnessClear` 的
`isLoaded("attributeslib")` 与效果 id 命名空间已一并改为 `apothic_attributes`；
`data/tetra/materials/white_material/attributeslib/*.json` 三份材料的条件
`modid` 也改为 `apothic_attributes`（材料 key 仍保留 `attributeslib_*`，属内部 id，不影响加载）。

### 6.4 保持剔除

- 未安装联动模组的类与数据继续剔除，不新增依赖。
- `Effect/AlexCave/RadioactiveMaterial` 仍剔除：它依赖 `alexscaves`（未装），
  仅因字符串含 “cataclysm” 被早期扫描命中，不属于 Cataclysm 联动。
- GhostSword 相关类虽恢复并可编译，但按原门控在本实例（有 jupiter+uranus）不会注册。

### 6.5 数据核对

- 扫描 `data/**` 中 `cataclysm:` / `iceandfire:` / `youkaishomecoming:` 共 92 个 id：
  - 物品类 id 全部在对应 jar 中存在（含 `ancient_metal_ingot`、`cursium_ingot`、
    `dragonsteel_*_ingot`、`hydra_heart`、`sea_serpent_scales_*` 等）。
  - 未命中的均为实体 id（如 `cataclysm:the_harbinger`、`iceandfire:fire_dragon`、
    `youkaishomecoming:cirno`），位于 `tags/entity_types/bosses.json` 且
    `required:false`，不构成加载错误。
- 仅修正 1 个物品 id：`iceandfire:dragonscales_amythest` → `dragonscales_amethyst`。

### 6.6 编译依赖调整

`build.gradle` 新增 `compileOnly`（仅编译期，不打包、不作为运行依赖）：

- `libs/cataclysm-1.21.1-3.33.jar`
- `libs/iceandfire-2.0-beta.16.jar`
- `libs/apothic_attributes-2.11.0.jar`

三个 jar 均取自上述实例目录并改名放入 `libs/`。

### 6.7 未验证项（未实机测试）

1. `AttributeEventsMixin` 在 ApothicAttributes 2.11.0 运行期的注入是否成功
   （目标方法名已确认存在，但未实机验证弓/弩蓄力收益）。
2. GhostSword C2S 包在真实客户端点击时的实体生成、`GhostSwordEntity` 新构造参数
   与拾取物品表现（且本实例 jupiter+uranus 在位时该功能按原逻辑禁用）。
3. Cataclysm 效果 id（`EFFECTSTUN / EFFECTWETNESS / EFFECTGHOST_*` 等）在 3.33 的
   实际数值与叠加表现；`getActiveEffectsMap()` 的 Holder 化写入是否与模组自身同步一致。
4. IceAndFire 龙类实体 id（`iceandfire:fire_dragon` 等）在 IceAndFireCE 中是否保持
   原 id，及龙钢/龙血涂层的伤害修正实际生效情况。
5. 恢复的 `@EventBusSubscriber(bus = Bus.GAME)` 自动注册与主类显式注册在原模组中
   同时存在，是否会在运行期造成处理器重复触发（沿用原 2.4.22 行为，未实测）。
6. 数据侧 Cataclysm/IceAndFire 材料、配方、图纸在 1.21.1 条件加载全量通过与否。

## 7. 机械动力（create）联动核对

### 7.1 实例在位情况

- 主模组在位：`[机械动力] create-1.21.1-6.0.10.jar`，自身 `modId = "create"`。
- 实例内另有大量 create 附属（createdeco、createaddition、create_connected 等），
  与 MMT 的 create 联动无关，不参与本次核对。

### 7.2 原 2.4.22 包内 create 联动全集（仅 2 项，均为材料数据）

| 文件 | 内容 | 条件 |
| --- | --- | --- |
| `data/tetra/materials/metal/more_mod_tetra/create/andesite_alloy.json` | `material.items = create:andesite_alloy`；效果 `industrial_protection`、`unbreaking`；`contexts.armor` | `mod_loaded: create` |
| `data/tetra/materials/metal/more_mod_tetra/create/brass_ingot.json` | `material.items = create:brass_ingot`；效果 `industrial_protection`、`unbreaking`；`contexts.armor` | `mod_loaded: create` |

核对依据（三重扫描原 jar，结果一致）：

1. 全部条目路径匹配 `create` → 仅上述 2 个 json（外加其目录项）；
2. 全部 `data/**` json 匹配 `"modid": "create"` → 仅上述 2 个；
3. 反编译 Java 匹配 `isLoaded("create")` 与 `"create:` → 无命中；
   原包类文件中的“isLoaded + create”同时出现属其他字符串误配（如
   `DeferredRegister.create` 与其它 modid 判断），逐一反编译核对后无 create 分支。

结论：原包没有 create 的类引用、配方、图纸、战利品表或替换规则，
只有两份 Tetra 金属材料。

### 7.3 当前移植包状态（保留且生效）

- 两份材料 json 均保留，材料 `key`（`andesite_alloy`、`brass_ingot`）未改。
- 条件已随全量迁移由 `forge:mod_loaded` 改为 `neoforge:mod_loaded`，
  `modid` 仍为 `create`。
- `create:andesite_alloy`、`create:brass_ingot` 在 Create 6.0.10 中均存在
  （model 与 texture 均已核对）。
- 材料引用的 `more_mod_tetra:industrial_protection` 在 MMT 中仍注册：
  `MMTEffectsRegister.IndustrialProtection` + `Effect/MMT/IndustrialProtection/*`
  + `Register/Effect/IndustrialProtection` 均在。
- 中英文 lang 键（`tetra.material.andesite_alloy/brass_ingot` 及 `.prefix`）均保留。
- 已校验 `deploy-mods` 内 jar：两份文件存在且条件为
  `neoforge:mod_loaded` + `create` → **无需改动、无需重建**。

### 7.4 未验证项

- Create 在场时两份材料是否实际出现在 Tetra 材料列表、`industrial_protection`
  数值与护甲上下文效果的实际表现；按要求未启动游戏。

## 8. 总线注册修复（NeoForge IModBusEvent 校验）

### 8.1 现象（来自 Create-Delight 实例 2026-11-21 日志）

`logs/latest.log` 报：

```
Failed to create mod instance. ModID: more_mod_tetra
java.lang.IllegalArgumentException: Method ...MoreModTetra.commonSetup(FMLCommonSetupEvent)
  has @SubscribeEvent annotation, but takes an argument that is not valid for this bus
	at ...MoreModTetra.init(MoreModTetra.java:281)
Caused by: IModBusEvent events are not allowed on the common NeoForge bus! Use a mod bus instead.
```

原因：`MoreModTetra` 类级注解为 `@EventBusSubscriber(..., bus = Bus.GAME)`，
且 `init()` 内 `NeoForge.EVENT_BUS.register(this)`；而
`commonSetup(FMLCommonSetupEvent)`、`gatherData(GatherDataEvent)` 属于
`IModBusEvent`。Forge 1.20.1 不校验总线类型，NeoForge 21.1（bus 8.0.5）会直接拒绝，
导致 Mod 实例构造抛异常、两个 setup 均不执行。

### 8.2 修改

- 移除 `MoreModTetra` 类级 `@EventBusSubscriber(..., bus = Bus.GAME)`，该类不再参与
  GAME 总线自动注册（即“GAME 类里不出现 IModBusEvent 方法”）。
- `init(IEventBus bus)` 开头改为 `bus.register(this)`：`commonSetup(FMLCommonSetupEvent)`
  与 `gatherData(GatherDataEvent)` 的 `@SubscribeEvent` 方法只注册到 mod 总线。
- 删除 `NeoForge.EVENT_BUS.register(this)`（该类已无 GAME 总线 `@SubscribeEvent` 方法）。
- 删除 `bus.addListener(this::commonSetup)`：`commonSetup` 已由 `bus.register(this)`
  注册，避免重复注册。
- `clientSetup(FMLClientSetupEvent)`、`buildCreativeTab(BuildCreativeModeTabContentsEvent)`
  无 `@SubscribeEvent`，继续通过 `bus.addListener(...)` 挂 mod 总线，保持不变。

修复后字节码校验：类上已无 `EventBusSubscriber` 注解；
`init` 首先执行 `IEventBus.register(Object)`（mod 总线），
BootstrapMethods 仅含 `buildCreativeTab` 与 `clientSetup` 两个监听器。

### 8.3 全工程同类问题扫描

按“使用 mod 总线事件（RegisterEvent / RegisterPayloadHandlersEvent /
BuildCreativeModeTabContentsEvent / FML*SetupEvent / GatherDataEvent / ModelEvent 等）
的类”逐一核对总线归属：

| 文件 | 总线 | 结论 |
| --- | --- | --- |
| `MoreModTetra` | GAME → **mod 总线显式注册** | 本次修复（唯一命中问题） |
| `ModelProvider/ZeroingDataGenerators` | MOD | 正确 |
| `Network/MMTNetworkHandler` | MOD | 正确 |

其余类仅使用 `NeoForge.EVENT_BUS.register(...)` 注册 GAME 总线事件，
未发现其它 `IModBusEvent` 方法混入；`NeoForge.EVENT_BUS.register(this)` 仅主类一处，已删除。

### 8.4 构建与产物

- `.\gradlew.bat build --offline --console=plain` → `BUILD SUCCESSFUL`
- 产物：`d:\mod移植\2026-11-13\deploy-mods\more_mod_tetra-1.21-1.21.1-2.4.22.jar`
  （2,786,354 字节，2026-11-21 17:34）

### 8.5 未验证项

- 未实机启动：仅确认编译通过与字节码注解正确；`commonSetup/clientSetup` 是否在
  1.21.1 运行期按预期执行、以及 Create-Delight 实例的 createdelightcore
  配置时序崩溃（整合包侧问题，未改动）是否仍在，均未验证。

## 9. 资源路径与 Mixin 声明修复（2026-11-21 实机日志）

### 9.1 非 ASCII 贴图路径

现象（实例 `logs/latest.log`）：

```
Invalid path in pack: more_mod_tetra:textures/item/module/mmt_iron_staff/冰霜.png, ignoring
```

1.21 资源路径只接受 ASCII，该文件被资源包直接丢弃。

修改：`assets/more_mod_tetra/textures/item/module/mmt_iron_staff/冰霜.png`
→ `frost.png`（文件字节未变，366 B）。

引用核查：全源码检索 `冰霜` 与 `frost`，该贴图在模型 JSON、模块/物品定义、
lang、数据文件中均无路径引用；`data/tetra/modules/mmt_iron_staff/core/spell_core.json`
的 `availableTextures` 只列 `default/fire/ice/...` 等 ASCII 名，原 2.4.22 包内
`冰霜.png` 同样未被引用（属上游遗留的孤立资源）。因此本次仅改名为 ASCII，
不新增纹理变体、不改任何定义。

### 9.2 Mixin 未加载

现象：jar 内含 `more_mod_tetra.mixins.json`（`required: true`），但三个 mixin
均未加载。

根因：NeoForge 1.21 不读取 jar MANIFEST 的 `MixinConfigs`，必须在
`META-INF/neoforge.mods.toml` 用 `[[mixins]]` 声明；本工程缺失该节点。

修改：

- `neoforge.mods.toml` 追加：

  ```toml
  [[mixins]]
  config="more_mod_tetra.mixins.json"
  ```

- `Attributeslib.AttributeEventsMixin` 保留并登记（本次更正为“恢复”而非剔除）：
  - 目标为实例在位的 `ApothicAttributes-1.21.1-2.11.0.jar` 中的
    `dev.shadowsoffire.apothic_attributes.impl.AttributeEvents#canBenefitFromDrawSpeed(ItemStack)`；
    javap 已确认该类存在、方法为私有实例方法、描述符
    `(Lnet/minecraft/world/item/ItemStack;)Z`。1.21.1 中 attributeslib 已改名
    ApothicAttributes（modid `apothic_attributes`），并非缺失。
  - 曾一度按“目标未安装”的误判从 `mixins.json` 与源码中移除；本次已恢复源码
    （保留 `@Pseudo`、`remap = false` 与上述注入目标），并重新登记到配置。
    jar 内可见 `Mixins/Attributeslib/AttributeEventsMixin.class`。
  - 作用：Tetra 弓/弩通过该属性获得蓄力收益；`@Pseudo` 保证目标缺失时容错跳过。
  - 保留的 mixin 共三项：`MMTEntityMixin`、`MMTProjectileMixin`、
    `Attributeslib.AttributeEventsMixin`，与 jar 内 class 一一对应。
- 注入点静态核对（未改变现有写法）：
  - `MMTEntityMixin`：`Entity#move(MoverType, Vec3)` 存在，
    `collide(Vec3)` 的返回值在字节码中存入 slot 3；`@ModifyVariable` 的
    `ordinal = 1` 命中该 Vec3 局部量（`LocalVariableDiscriminator` 按类型序数
    匹配，参数位 `pos` 为 0、`vec3` 为 1），`name` 在 ordinal 生效时被忽略。
  - `MMTProjectileMixin`：`Projectile#tick()`、`Projectile#onHit(HitResult)`
    在 1.21.1 均存在且签名一致。

### 9.3 构建方式

按要求改为 `.\gradlew clean build --offline --console=plain`，build 目录整体
重新生成，不再手工删除或复制任何 build 产物/依赖 jar。

为让 clean 后仍能离线构建，`build.gradle` 中 `createMinecraftArtifacts`
由 `enabled = false` 改为 `enabled = true`：NFRT 从
`C:\Users\ROG\.gradle\caches\neoformruntime` 本地缓存复用全部中间结果
（`downloadJson`、`merge`、`rename`、`binaryPatch`、`applyDevTransforms` 均
REUSE/DONE，全程未访问网络），直接生成 `build/moddev/artifacts`。
`libs/` 下仍只有既有的 tetra/mutil/curios，未新增 neoforge 副本。

构建结果：`BUILD SUCCESSFUL`，产物
`d:\mod移植\2026-11-13\deploy-mods\more_mod_tetra-1.21-1.21.1-2.4.22.jar`
（2,785,912 字节，SHA256
`0795FB0572CDEEE77F2B82F16D16E544E8824F6A4ACF8221B20BFCD4BDE25669`）。

### 9.4 产物自检

- jar 内条目全部为 ASCII，无 `冰霜.png`，`.../mmt_iron_staff/frost.png` 存在。
- `META-INF/neoforge.mods.toml` 含 `[[mixins]] config="more_mod_tetra.mixins.json"`。
- `more_mod_tetra.mixins.json` 的 `mixins` 为三项，jar 内对应
  `Mixins/MMTEntityMixin.class`、`Mixins/MMTProjectileMixin.class`、
  `Mixins/Attributeslib/AttributeEventsMixin.class`。
- 源码树（`src/`）递归检查：无中文文件名。

### 9.5 未验证项

- 未实机启动，三个 mixin（含恢复的 `AttributeEventsMixin`）运行期是否实际生效未验证。
- `frost.png` 仍无任何引用，属随包携带的孤立资源，未接入模块纹理列表。
- `createMinecraftArtifacts` 依赖本机 NFRT 缓存；若换机且无缓存，离线构建仍需预热该缓存。

## 10. 旧模型类型（draw_N / static）修复（2026-11-21 实机崩溃）

### 10.1 崩溃现象

实例加载数据包时抛出：

```
com.google.gson.JsonParseException: No deserializer found for module model type: draw_0
```

来源文件：`data/tetra/improvements/bow/blade_bow/bow_blade_socket.json`。
tetra 7.0.0 的 `ModuleModelRegistry` 只注册三种模型类型：
`tetra:grid_texture`、`tetra:filtered_grid_texture`、`tetra:shield`（javap 核对
`TetraMod` 初始化），旧的 `draw_N` 与 `static` 均已不存在。

### 10.2 修改

- `bow_blade_socket.json` 中 3 条旧格式（`draw_0/1/2`）改为同目录
  `bow_blade.json` 的写法：

  ```json
  {
    "type": "tetra:filtered_grid_texture",
    "location": "more_mod_tetra:item/module/bow/more_mod_tetra/bow_blade_socket",
    "filter": "draw_0",
    "renderLayer": "high"
  }
  ```

- 全资源扫描另发现 16 处 `"type": "static"`（crossbow / modular_mmt_bow 下的
  accelerator、stocks、staves、sights、stabilizer、extended_rest 等），同为
  7.0.0 已移除的类型。按既有数据迁移规则删除该字段，回落到默认
  `tetra:grid_texture`；`location`、`tint` 等其余字段原样保留。
- 修复后复查：`draw_[0-9]` 与 `static` 模型类型残留均为 0；
  全部资源 JSON 经 `ConvertFrom-Json` 解析通过。
- `eidolon:worktable` 配方类型仍存在，但该文件已带 `neoforge:mod_loaded: eidolon`
  条件，Eidolon 未安装时不会加载，未改动。

### 10.3 构建与产物

- `build.gradle` 的 `jar` 任务 `destinationDirectory` 指向
  `d:/mod移植/2026-11-13/deploy-mods`，产物由 Gradle 直接写入，不再手工复制。
- `.\gradlew clean build --offline --console=plain` → `BUILD SUCCESSFUL`
- 产物：`d:\mod移植\2026-11-13\deploy-mods\more_mod_tetra-1.21-1.21.1-2.4.22.jar`
  （2,785,806 字节，SHA256
  `309036143A0DC487364691F7683A8BAFCB419F6E8638534CAF8074993AC23CD3`）
- jar 自检：无中文路径；三个 mixin class 与配置仍在；`bow_blade_socket.json`
  为 `filtered_grid_texture` 写法；全包无 `draw_N` / `static` 模型类型。

### 10.4 未验证项

- 未实机启动：弓臂贴图在各拉伸阶段的渲染表现、以及其余 16 处 `static`
  回落为 `grid_texture` 后的实际外观未验证。

## 11. 恢复法杖缺失模块（2026-11-22）

- 证据：创建世界时 ReplacementDeserializer 报缺少 `mmt_iron_staff/head/base_head`。
- 根因不是 Gradle 过滤：`processResources` 仅展开 mods.toml，无 include/exclude/filter；
  标准资源源集指向 src/main/resources。第 3.2 节记录的旧缺依赖裁剪移除了这 9 个
  JSON，但保留了替换定义，造成资源引用不完整；本次撤销这部分裁剪。
- 从 work/decompiled-official/data/tetra/modules/mmt_iron_staff 恢复以下文件至
  src/main/resources/data/tetra/modules/mmt_iron_staff（JSON 解析后语义逐项一致）：
  - head/base_head.json、head/conjurers_head.json、head/spell_head.json
  - handle/base_handle.json、handle/mana_handle.json、handle/resonance_handle.json
  - crystals/base_crystals.json、crystals/staff_socket.json
  - inscription/materials_inscription.json
- build.gradle 的 processResources 增加上述 9 文件存在且非空的前置断言，防止再次静默漏包；
  无手动注入 jar、无新增排除规则，保留 Gradle 直接输出 deploy-mods。
- 替换变体静态核对：spell_core/iron_spell_arcane_essence 来自本附属
  tetra:spell_core_materials/iron_spell_arcane_essence（带 irons_spellbooks 条件）；
  base_head/amethyst 来自 tetra 本体 tetra:gem/amethyst；base_handle/oak 来自
  tetra:wood/oak，均满足模块 materials 前缀与 key 拼接规则。
- 全部替换定义扩展核对：其他存在模块的目标变体均有对应材料；另外两处 Goety
  dark_wand 替换仍引用已裁剪的 modular_dark_wand/handle/base_handle，但它们均带
  goety mod_loaded 条件，按既有未安装联动边界未恢复。不将此项记为全量无缺项。
- 本次只恢复资源，不恢复此前裁剪的 Iron's Spells Java 玩法联动；完整法杖施法能力
  不在本次补包验证范围。未启动游戏、未修改实例，运行期解析与玩法仍待实机验证。
- 构建：`gradlew clean build --offline --console=plain` 成功，由 Gradle jar 任务直接输出
  `d:\mod移植\2026-11-13\deploy-mods\more_mod_tetra-1.21-1.21.1-2.4.22.jar`。
- 最新包：2,790,845 字节；SHA256
  `697CF22DBFB20918DB6D19AC59BA19D8410914ABF112D9587C804EBD699F1811`。
- 出包自检：上述 9 路径均存在且非空，mmt_iron_staff 下合计 11 个 JSON，所有目录均
  含文件、无空子目录；全包非 ASCII 路径数为 0。ZIP 的目录条目长度为 0 是正常现象，
  不代表该目录无文件。未手工向 jar 注入数据、未复制依赖包、未永久删除源码。

## 12. 配置构建顺序与非法贴图副本修复（2026-11-22）

### 12.1 配置根因和逐项审计

实机已进世界，随后 CuriosStrength.tick 读取 buff 时抛出
`Cannot get config value before spec is built`。根因是 MMTConfig 原先先构建 SPEC，
再 define buff，导致后定义的 ConfigValue 没有关联 spec，并非世界 tick 早于配置加载。
修复为先 define buff，在静态块末尾赋值 `SPEC = BUILDER.build()`；保留根级 buff
路径、默认 false 和原注释，不引入新的配置分组或回退值。

全 src Java 配置审计结果：
- MMTConfig：唯一 ModConfigSpec.Builder；仅一个 define(buff)，现位于 build 之前。
- MoreModTetra：构造函数注册 COMMON / MMTConfig.SPEC，无 ConfigValue.get。
- ModularAmulet：curioTick 内读取 buff，非静态初始化。
- ModularWhiteContainer：curioTick 内读取 buff，非静态初始化。
- CuriosBlindnessClear：实体 tick 事件方法读取 buff，非静态初始化。
- CuriosStrength：实体 tick 方法读取 buff，非静态初始化。
- 全 src 未发现其他 ModConfigSpec / ForgeConfigSpec Builder、配置定义类或静态 get。

Java 类初始化保证外部访问前完成 MMTConfig 静态块，正常服务端 tick 时 COMMON
配置已加载，故仅修正 define/build 顺序，不添加 catch NPE、默认值回退或延迟包装。

### 12.2 Windows 副本贴图留档

三个非法路径均属于本附属 assets/tetra，并非 tetra 本体。逐字节比对正本：
- default_glow (1).png：1987 B，对比 default_glow.png 314 B，共同区间276字节不同。
- default_glow (2).png：3410 B，对比 default_glow.png 314 B，共同区间276字节不同。
- draft (3).png：3842 B，对比 draft.png 4669 B，共同区间3775字节不同。

三者不属于逐字节重复文件；无后缀文件是合法命名的正本，源码引用只发现无后缀
`default_glow`，未发现指向后三份非法名称的引用。保留无后缀正本不动，后三份通过
临时 Gradle archiveInvalidTextureCopies 任务移动到既有工作目录下：
`2026-11-13/work/mmt-invalid-textures-2026-11-22/assets/tetra/textures/...`，
移动前后 SHA256 一致，未永久删除，不更换正本的图像内容。
全 src/main/resources 扫描 ` (N)`、` - 副本`、`~$`、`副本` 命名，仅发现这三份。

### 12.3 两项数据噪声：只记录，不改

- 约2114条 faulty module keys：静态核查发现6个图纸 outcome 引用未保留模块，
  其中2个属于 mmt_ring/inlay（另有 necklace/pendant 3个、crown/crown_ring 1个）。
  Tetra 的 ConfigSchematic 校验 outcome 模块键，失败时跳过图纸并逐键输出 WARN。
  因此缺失联动模块及其残留图纸能够解释此类警告；日志数量不等于独立缺失文件数量，
  可能包含展开/多次加载或重复打印，未读取完整实机日志，不能确认2114条的具体构成。
- 17x16 mip警告：本包定位到
  assets/more_mod_tetra/textures/item/module/mmt_necklace/pendant/narrow_edge.png。
  宽17不能按2连续整除，限制可生成的mip层级；不是配置NPE的原因。本次不改尺寸。

### 12.4 出包与静态自检

- `gradlew clean build --offline --console=plain` 成功，Gradle直接输出 deploy-mods，
  文件名/版本保持 more_mod_tetra-1.21-1.21.1-2.4.22.jar。
- 最新产物：2,783,901 字节；SHA256
  `1E1CD6DAC125B0DDC5F48849BCA41B47DCE58FF83C3113C3E3DC885E3EB18268`。
- javap核对最终jar：define位于字节码偏移21，buff赋值24；build偏移46，SPEC赋值49，
  所有配置定义早于所属spec构建，无后续define。
- jar中副本后缀及非ASCII条目数为0，两个无后缀PNG正本存在，法杖11个模块JSON仍在。
- 未启动游戏、未修改PCL实例。配置tick修复的运行期效果仍需用户实机确认。

## 13. 实体 tick 类型守卫（2026-11-22）

### 13.1 根因、改动与逐项清单

SoulBreakEvent.tick 从 EntityTickEvent.Pre.getEntity 直接强转 LivingEntity；该事件
对掉落物等非生物也触发。所有40个 EntityTickEvent.Pre handler 均补入口
`if (!(event.getEntity() instanceof LivingEntity)) return;`，其余业务代码保持原样。
旧包字节码已对照40个tick方法；isAlive并不代表LivingEntity，不能作为类型判断。

新增守卫的40个类（包名前缀 com.inolia_zaicek.more_mod_tetra 省略）：
- ArmorEffect.Cataclysm.CursiumSuit
- ArmorEffect.MMT.Concept.DeathAndTick
- Effect.Cataclysm.BlessingOfAmethyst
- Effect.Cataclysm.Monstrous
- Effect.Cataclysm.Core.IAmStormTick
- Effect.Cataclysm.Witherite.WitheriteA
- Effect.Iceandfire.WaterPower
- Effect.Iceandfire.WeaknessRealm
- Effect.Iceandfire.WitherRealm
- Effect.Iceandfire.FireDragonSteel.FireDragonPowerTime
- Effect.Iceandfire.IceDragonSteel.IceDragonPowerTime
- Effect.MMT.EntityResonance
- Effect.MMT.FieryPalpitation
- Effect.MMT.HideBladeTick
- Effect.MMT.MinerLantern
- Effect.MMT.ReverseMirror
- Effect.MMT.RipeningHalo
- Effect.MMT.SmallShulkerTick
- Effect.MMT.StandTall
- Effect.MMT.TwinSlash
- Effect.MMT.UnderwaterOperations
- Effect.MMT.UniversePower
- Effect.MMT.Curios.CuriosJump
- Effect.MMT.Curios.BuffClear.CuriosBlindnessClear
- Effect.MMT.Curios.BuffGive.CuriosHaste
- Effect.MMT.Curios.BuffGive.CuriosHealthBoost
- Effect.MMT.Curios.BuffGive.CuriosHeroOfTheVillage
- Effect.MMT.Curios.BuffGive.CuriosJumpBoost
- Effect.MMT.Curios.BuffGive.CuriosLuck
- Effect.MMT.Curios.BuffGive.CuriosNightVision
- Effect.MMT.Curios.BuffGive.CuriosRegeneration
- Effect.MMT.Curios.BuffGive.CuriosResistance
- Effect.MMT.Curios.BuffGive.CuriosSaturation
- Effect.MMT.Curios.BuffGive.CuriosSpeed
- Effect.MMT.Curios.BuffGive.CuriosStrength
- Effect.MMT.Curios.BuffGive.CuriosWaterBreathing
- Effect.MMT.Edge.DragonBreathEdge
- Effect.MMT.Titan.EverythingIsInEverything
- Effect.MMT.Titan.FirstLightHealsTheWorldTick
- Event.SoulBreakEvent

### 13.2 全工程事件类型审计

全源码枚举236个 @SubscribeEvent handler；实体tick与相关事件的重点审计结果：
- EntityTickEvent.Pre：40个，修复40处；EntityTickEvent.Post：0个。
- PlayerTickEvent.Post：5个，getEntity返回Player，强类型由事件API保证，无需守卫。
  分别为 UnceasingStormTick、EmergencyRescueCurious、EmergencyRescue、
  IndustrialProtectionTick、IndustrialProtectionCuriousTick。
- LivingDamageEvent.Pre 7个、LivingDeathEvent 9个、LivingDropsEvent 8个、
  LivingExperienceDropEvent 1个、LivingHealEvent 4个、LivingIncomingDamageEvent
  20个，合计49个，getEntity返回LivingEntity，不存在泛Entity无守卫强转问题。
- MobEffect事件 Added/Expired/Remove各1个，均为LivingEntity事件。
- BabyEntitySpawnEvent 1个，由Mob/动物事件API限定实体类型。
- EntityJoinEvent.addMode：已有Projectile instanceof。
- EnderferenceEvent.event：已有LivingEntity instanceof。
- BokushuuIngotEvent.event(EntityInteractSpecific)：getEntity为Player，target已有EndCrystal判断。
- StarBurstStreamEventAndEclipseEvent.aaa(EntityInteract)：getEntity为Player，target已有LivingEntity判断。
- 其余玩家交互事件受PlayerEvent API类型约束；全源码getEntity强转检索未发现另一个
  非tick的泛Entity到LivingEntity无守卫路径。类型正确不等于其它业务逻辑已实机验证。

### 13.3 over_core：外部KubeJS数据问题，未越权修改

只读日志定位两项缺失引用：`more_mod_tetra:extinction_core`、
`alexscavesup:immortal_embryo`。TagLoader和KubeJS输出的是同一个标签错误。
真实标签在实例 `kubejs/data/more_mod_tetra/tags/item/over_core.json`，不在本工程
资源或jar中；其中这两个条目是必需引用。MoreModTetraItemRegister仅在对应
alexscaves / alexscavesup存在时注册这些联动物品。本次不能编造占位物品，且
“不动PCL实例”约束禁止直接编辑这个文件，因此未修改该外部标签。

正确修复是将外部标签这两项移除，或改为
`{"id":"more_mod_tetra:extinction_core","required":false}` 与
`{"id":"alexscavesup:immortal_embryo","required":false}`；需要另行授权处理实例数据。
模组低优先级数据包不能消除高优先级KubeJS标签里的必需引用，不能声称本次新jar
已清除这两条ERROR。其余九个标签值保留，未变更数据。

### 13.4 构建与最终包核对

- `gradlew clean build --offline --console=plain` 成功，由Gradle直接输出deploy-mods。
- more_mod_tetra-1.21-1.21.1-2.4.22.jar：2,784,565字节；SHA256
  `1803F8E4665C7D0170983383900CBCEB69FFE672DC6B3DB69E3384DDD63D6632`。
- 最终jar使用javap逐方法核查：40/40个EntityTickEvent.Pre入口均为getEntity、
  instanceof LivingEntity、非生物return，再进入原业务checkcast；无漏包。
- 非ASCII/Windows副本后缀路径0，法杖11个模块JSON保留。
- 未启动游戏、未改实例、未复制/移动依赖jar、未永久删除源码。
- over_core外部KubeJS错误未修，原因与修改方案见13.3，不计入本次jar修复完成项。

## 14. 图纸 faulty module keys 修复（2026-11-22）

### 14.1 12条警告的构成

latest.log中12条 `Skipping schematic ... faulty module keys` 实际为6张图纸，
渲染线程两轮各打印6条。6张图纸与其自指的目标模块：
- mmt_ring/inlay/cast_time_gem → mmt_ring/inlay/cast_time_gem
- mmt_ring/inlay/cooldown_gem → mmt_ring/inlay/cooldown_gem
- mmt_crown/crown_ring/wizard_crown → mmt_crown/crown_ring/wizard_crown
- mmt_necklace/pendant/narrow_edge → mmt_necklace/pendant/narrow_edge
- mmt_necklace/pendant/mystic_mirror → mmt_necklace/pendant/mystic_mirror
- mmt_necklace/pendant/arcane → mmt_necklace/pendant/arcane

六张图纸的outcomes.moduleKey均指向同名模块文件，而此前数据裁剪只保留了
mmt_ring/inlay/gem.json等同槽位的基础模块，未保留这些变体模块，故键失效。
这些模块并非“确实不存在”：decompiled-official中6份原始定义齐全，且结构为
1.21.1/tetra 7.0.0 可解析的 basic_major_module，无draw_N、static等已移除类型。

### 14.2 改动

按参考源原样恢复6个模块文件到 src/main/resources/data/tetra/modules：
- mmt_ring/inlay/cast_time_gem.json
- mmt_ring/inlay/cooldown_gem.json
- mmt_crown/crown_ring/wizard_crown.json
- mmt_necklace/pendant/narrow_edge.json
- mmt_necklace/pendant/mystic_mirror.json
- mmt_necklace/pendant/arcane.json

未修改图纸、未删除任何数据、未改键名（缺失原因是模块文件未被恢复，键名本身
正确）。恢复后逐文件与参考源做JSON语义比对，6/6一致。

### 14.3 两次扫描

- 扫描前：全853张图纸、879个outcome，其中179个带moduleKey；6个moduleKey
  无法解析，对应上述6张图纸。
- 扫描后：同样179个带moduleKey的outcome全部解析成功，moduleKey缺失0，
  moduleVariant在目标模块variants中匹配失败0。其余700个outcome本身不带
  moduleKey（改善型图纸，正常）。
- 附：19个replacement文件顶层均为数组，Goety两项具备mod_loaded条件；日志中
  goety dark_wand 的JsonArray报错来自实例
  kubejs/data/tetra/replacements/goety/{dark_wand,tetra_dark_wand}.json
  的 `{"replace":true}` 覆盖，不属于本工程数据，未修改。

### 14.4 构建与残留说明

- 输出改为 `D:/mod移植/2026-11-21/traveloptics-port/outputs`（build.gradle jar
  任务destinationDirectory），archiveFileName未变。
- 新包：2,788,159字节；SHA256
  `6399E5CF8F3C2FE6DA8C9C81A5511725B732808F91C1CF3F03BE8C1A12394178`。
- jar自检：6个恢复文件均存在且非空，模块JSON共162个，非法路径0。
- 残留：实例未安装malum，narrow_edge/mystic_mirror的
  `malum:scythe_proficiency` / `malum:arcane_resonance` 属性在该环境下无实际
  效果，但模块引用合法，不再产生faulty警告；irons_spellbooks 3.16.3在位，
  其余4个模块属性可正常解析。未启动游戏，运行期表现待实机确认。

## 15. Iron's Spells / traveloptics 联动全量补齐（2026-11-28）

### 15.1 编译依赖
- `build.gradle` 的 `compileOnly` 新增原地引用实例内已安装 jar，不复制依赖：
  `D:/PCL 正式版 2.13.0.1/.minecraft/versions/Create-Delight-Project-Rebirth-Community/mods/irons_spellbooks-1.21.1-3.16.3.jar`
  与 `traveloptics-1.21.1-7.2.0.jar`。
- 运行时仍需对应模组在位；jar 内不打包这两个依赖。

### 15.2 Java 类（47 个，与 1.20.1 原包文件一一对应，0 遗漏）
- 根包 5：`IronSpellCastingEvent`、`IronSpellTetraActualImpl`、`MMTFreezeTetraEffect`、
  `MMTManaSiphonTetraEffect`、`MMTStatGetterPercentAttribute`。
- `Finish` 9 个 StaffSocket：fire/ice/lightning/evocation/holy/blood/ender/nature/eldritch。
- `Metal` 12 个 ArcaneEdge：上述 9 系 + arcane/cooldown/protection。
- `Fabric` 9 个 ArcaneGuard：同 9 系。
- `FE` 4：`FantasyArcaneEdgeEffect`、`FantasyArcaneGuardEffect`、`FantasyShadow`、`FantasyTrace`。
- `AF` 4：`AFIronSpellTetraActualImpl`、`SoundArcaneEdgeEffect`、`SoundArcaneGuardEffect`、`SoundStaffSocket`。
- `TO` 4：`TOIronSpellTetraActualImpl`、`AquaArcaneEdgeEffect`、`AquaArcaneGuardEffect`、`AquaStaffSocket`。
- 主类按模组条件注册事件与客户端 GUI：irons_spellbooks（26 个）、traveloptics（3 个）、
  familiarslib（3 个）、fantasy_ending（4 个）；客户端在 `clientSetup` 内调用对应 `init/initClient`。

### 15.3 API 迁移要点（1.20.1 → 1.21.1 + irons 3.16.3）
- `LivingHurtEvent` → `LivingIncomingDamageEvent`（NeoForge 1.21.1 已移除旧事件）。
- 属性访问统一改用 `Holder<Attribute>`：本体用 `AttributeRegistry.*` 的 DeferredHolder；
  traveloptics / familiarslib / fantasy_ending 用 `BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation)`
  或 `get(...)`，不再 import 缺失模组类。
- 法力同步：旧 `Messages.sendToPlayer(ClientboundSyncMana)` → `PacketDistributor.sendToPlayer(player, new SyncManaPacket(magicData))`。
- 施法触发：沿用 `SpellSelectionManager#getSelection`、`SpellData#getSpell/attemptInitiateCast`；
  1.21.1 法术数据存放于 `irons_spellbooks:spell_container` 组件，本联动代码不直接读写
  `ISB_Spells` NBT，材料侧仅读取 `minecraft:custom_data`。
- `HASTY`/`getOrCreateTag` 等旧 ItemStack NBT 接口已移除：`FantasyTrace` 的吞噬计数改用
  `DataComponents.CUSTOM_DATA` + `CustomData.copyTag()/of()` 读写。
- `getActiveEffectsMap()` 不再使用，`MobEffectInstance` 直接以 `Holder<MobEffect>` 添加；
  `fantasy_ending:ban_healing` 通过 `BuiltInRegistries.MOB_EFFECT.getHolder(...)` 解析。
- `fantasy_ending` 的 `ModDamageSources.FE_SOURCE` 在缺失源码情况下通过反射读取，
  避免硬编码猜测伤害类型 id；模组缺失时该类不会被注册。
- `MMTITetraProxy` 在 1.21.1 工程中不存在，且旧 `LivingAttackEvent` 桥接已废弃：
  Freeze / ManaSiphon 直接监听 `LivingIncomingDamageEvent`，各 `*TetraActualImpl` 仅保留
  `canImbue` 与客户端 GUI 注册，不伪造代理注入。

### 15.4 数据恢复（全部为原始内容，未裁剪）
- 8 个 Iron's 符文插槽：`data/tetra/materials/inscription_runes/{fire,ice,lightning,holy,blood,ender,evocation,nature}_rune_socket.json`，
  键保持 `irons_spellbooks_<school>_rune_socket`，分类 `inscription_runes`，与 Iron's 自带
  `socket/irons_spellbooks_<school>_rune_socket` 分属不同分类（完整 id 前缀不同），不冲突；
  新增 `neoforge:mod_loaded irons_spellbooks` 条件避免缺失时产生幽灵材料。
- 1 个声音材料：`data/tetra/materials/metal/more_mod_tetra/iron_spell/sound_arcane_ingot.json`，
  新增 `neoforge:mod_loaded familiarslib` 条件。
- 7 张剑油/化合物原理图：`data/tetra/schematics/sword/{absorption_boost,cleansing_serum,corrosive_additive,frenzy_serum,healing_additive,organic_compound,unstable_compound}.json`。
  原包这些原理图实际依赖 `biomancy`（审计标注为 irons 系有误），按事实新增
  `neoforge:mod_loaded biomancy` 条件；实例未装 biomancy，故运行期不加载，文件完整保留。
- 8 个法杖原理图（审计 D1 真丢失）：`schematics/mmt_iron_staff/{head/base_head,head/conjurers_head,head/spell_head,
  handle/base_handle,handle/mana_handle,handle/resonance_handle,crystals/base_crystals,inscription/materials_inscription}.json`。

### 15.5 构建与自检
- `gradlew compileJava --offline` 与 `gradlew clean build --offline` 均 BUILD SUCCESSFUL，0 错误
  （仅既有 `EventBusSubscriber.Bus` 过时警告）。
- 产物：`D:/mod移植/2026-11-21/traveloptics-port/outputs/more_mod_tetra-1.21-1.21.1-2.4.22.jar`，
  2,904,802 字节，SHA256 `5047BE78A4E7CE359C6AC92F8CB4987C24B06F224EBF0F85B0E1D79E24FE8233`。
- jar 自检：`Effect/IronSpell/**` 47 个 class 全部存在；新增 8 符文 + 1 声音材料 + 7 剑油 + 8 法杖
  原理图全部打包且非空。
- 未启动游戏、未修改 PCL 实例；以下 id 未做实机确认：`traveloptics:aqua_spell_power/aqua_magic_resist/aqua_magic`、
  `familiarslib:sound_spell_power/sound_magic_resist/sound_magic`、`fantasy_ending:fantasy_spell_power/fantasy_resist/ban_healing`
  及反射读取的 `ModDamageSources.FE_SOURCE`。若上游实际 id 不同，仅需替换对应常量。

## 16. 日志残留两项定位（2026-11-28）

两项均**不是 jar 侧问题**，jar 内文件经自检已正确，无需改包；需在实例侧配合处理。

### 16.1 `tetra:goety/dark_wand.json` / `tetra_dark_wand.json` 解析失败
- 报错内容：`Expected a JsonArray but was a JsonObject`。
- jar 内实际内容已核对：`data/tetra/replacements/goety/dark_wand.json` 与
  `data/tetra/replacements/goety/tetra_dark_wand.json` 顶层均为 `[ ... ]` 数组，合法。
- 真正来源是实例 KubeJS 覆盖：
  `kubejs/data/tetra/replacements/goety/dark_wand.json`
  与 `kubejs/data/tetra/replacements/goety/tetra_dark_wand.json`，
  两份内容均为 `{"replace":true}`（对象），覆盖了 jar 内数组，导致解析失败。
- 实例侧处理（二选一，任选其一即可）：
  1. 直接删除这两份 KubeJS 覆盖文件（推荐；实例未安装 goety，jar 内替换带
     `neoforge:mod_loaded goety` 条件，不会生效，也不会再报错）；
  2. 若确实想保留覆盖以禁用 jar 内替换，把文件内容改为空数组 `[]`。
- 不要改成 `{"replace":true}` 以外的对象结构；1.21.1 该资源要求顶层为数组。

### 16.2 `more_mod_tetra:over_core` 标签缺失引用
- 报错内容：`Couldn't load tag more_mod_tetra:over_core as it is missing following references:
  more_mod_tetra:extinction_core (from KubeJS File Resource Pack [data])`。
- jar 内没有 `data/more_mod_tetra/tags/item/over_core.json`；`over_core` 在本模组中是
  tetra **材料分类名**，不是物品标签。
- 真正来源是实例 KubeJS：
  `kubejs/data/more_mod_tetra/tags/item/over_core.json`。
  其中 `more_mod_tetra:extinction_core` 为必需条目，而该物品仅在
  `alexscaves` 加载时注册（`AlexsCavesITEM.register(bus)` 条件），测试实例未安装
  `alexscaves`，因此引用缺失。
- 实例侧处理：把该条改为 1.21.1 可选写法：
  `{ "id": "more_mod_tetra:extinction_core", "required": false }`；
  或直接删除这个与模组无关的 KubeJS 标签文件。
- 参考替换内容（其余 9 项保持原样，`alexscavesup:immortal_embryo` 在实例中存在，保留必需）：
  ```json
  {
      "replace": false,
      "values": [
          { "id": "more_mod_tetra:extinction_core", "required": false },
          "alexscavesup:immortal_embryo",
          "more_mod_tetra:abyssal_core",
          "more_mod_tetra:cursium_core",
          "more_mod_tetra:harbinger_core",
          "more_mod_tetra:ignitium_core",
          "more_mod_tetra:storm_core",
          "more_mod_tetra:fire_dragonsteel_core",
          "more_mod_tetra:ice_dragonsteel_core",
          "more_mod_tetra:lightning_dragonsteel_core",
          "more_mod_tetra:ghost_core"
      ]
  }
  ```

### 16.3 本次结论
- 无需重新出包，输出 jar 保持
  `more_mod_tetra-1.21-1.21.1-2.4.22.jar`（SHA256 `5047BE78...FE8233`）不变。
- 未修改实例目录；上述 3 个实例文件需用户按 16.1 / 16.2 自行处理。










