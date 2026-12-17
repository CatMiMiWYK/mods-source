# tetracelium 1.3.1 → Minecraft 1.21.1 / NeoForge 21.1.238 移植说明

## 1. 源版本与产物

| 项目 | 值 |
| --- | --- |
| 原 jar | `2026-11-13/reference/work/addons/tetracelium.jar`（Forge 1.20.1，1.3.1） |
| 反编译源 | `2026-11-13/reference/work/addons/tetracelium_dec`（32 个 .java + 1 个内部类，共 33 个 class） |
| 新工程 | `2026-11-13/addons/tetracelium` |
| 产物 | `build/libs/tetracelium-1.21-1.21.1-1.3.1.jar`（295,285 字节） |
| 目标 | Minecraft 1.21.1 / NeoForge 21.1.238 / Java 21 |
| modId | `tetracelium`（未变） |
| 公开包名/类名 | 未变（`se.mickelus.tetracelium.*`） |

## 2. 数量核对

| 类别 | 原 jar | 新 jar | 差异与原因 |
| --- | --- | --- | --- |
| class 文件 | 33 | 33 | 32 个顶层类 + 1 个匿名内部类；原 `FarmersDelightCuttingRecipeProvider$FinishedRecipeConditionWrapper` 被 1.21 的 `RecipeOutput` 包装器取代（仍计入匿名类） |
| mixin 配置 | 1 | 1 | `tetracelium.mixins.json`，去掉 refmap，`compatibilityLevel: JAVA_21` |
| Mixin 类 | 1 | 1 | `CuttingBoardBlockEntityMixin` |
| AT 文件 | 1 | 1 | `META-INF/accesstransformer.cfg`，SRG 名改为官方名 |
| assets 文件 | 120 | 120 | 原样复制 |
| data 文件 | 183 | 183 | 内容按 1.21.1 迁移，另有目录重命名见下 |
| 元数据 | `mods.toml` | `neoforge.mods.toml` | Forge→NeoForge 必需 |
| 构建缓存 | `.cache/*` | 无 | Forge 构建缓存，不随产物发布 |

数据目录重命名（内容文件数不变）：

- `data/tetracelium/recipes/` → `data/tetracelium/recipe/`
- `data/minecraft/tags/items/` → `data/minecraft/tags/item/`
- `data/forge/loot_modifiers/` → `data/neoforge/loot_modifiers/`

## 3. Mixin 与 AT 清单

### Mixin

- 文件：`src/main/java/se/mickelus/tetracelium/mixin/CuttingBoardBlockEntityMixin.java`
- 目标：`vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity#processStoredItemUsingTool(ItemStack, Player)Z`
- 注入：`@At("RETURN")`，返回值 true 且工具为 `IModularItem` 时调用 `applyUsageEffects(player, stack, 2.0)`
- `@Mixin(remap = false)`：1.21.1 运行时为官方名，FD 目标无需 remap；配置中无 refmap
- 配置：`tetracelium.mixins.json`，`required: true`（与原配置一致；FD 未安装时该类不会被加载，mixin 不会尝试应用）

### Access Transformer

```
public net.minecraft.world.level.biome.Biome getTemperature (Lnet/minecraft/core/BlockPos;)F
```

- 原 SRG：`public net.minecraft.world.level.biome.Biome m_47505_ (Lnet/minecraft/core/BlockPos;)F`
- 1.21.1 中该方法仍为 `private`，AT 已改为官方名并在 `neoforge.mods.toml` 通过 `[[accessTransformers]] file = "META-INF/accesstransformer.cfg"` 声明
- 说明：移植后的代码不再直接调用该方法（与原反编译源码一致，原 AT 实际未被代码引用）；AT 保留用于保持清单一致

## 4. 兼容性统计（按 33 个源 class）

| 状态 | 数量 |
| --- | --- |
| ✅ 直接等价迁移 | 24 |
| ⚠️ 有语义/依赖适配，需运行期验证 | 9 |
| ❌ 无法迁移/删除功能 | 0 |

明细：

| # | 类 | 状态 | 说明 |
| --- | --- | --- | --- |
| 1 | TetraceliumMod | ✅ | 构造器注入 `(IEventBus, ModContainer)`；`NeoForge.EVENT_BUS`；`FMLCommonSetupEvent`/`FMLClientSetupEvent`/`GatherDataEvent`；包注册移到构造器并 `addListener(packetHandler::register)` |
| 2 | TetraceliumRegistries | ✅ | `DeferredRegister.create(BuiltInRegistries.ITEM, "tetracelium")` |
| 3 | TetraceliumTextures | ✅ | `ResourceLocation.fromNamespaceAndPath` |
| 4 | ApotheosisCompat | ✅ | `ModList` + `ItemUpgradeRegistry.instance.registerReplacementHook`（签名已核对） |
| 5 | AffixReplacementHook | ⚠️ | 1.21 无裸 NBT，改用 `DataComponents.CUSTOM_DATA`；Apotheosis 1.21 实际组件语义无法用所给依赖验证（未提供 apotheosis jar） |
| 6 | BotaniaCompat | ✅ | `NeoForge.EVENT_BUS` |
| 7 | ManaRepair | ✅ | `PlayerTickEvent.Post`；`ManaItemHandler.instance().requestManaForTool(stack, player, int, true)` 已按 Botania 457 javap 核对 |
| 8 | ManaRepairStatGetter | ✅ | `StatGetterEffectEfficiency` API 未变 |
| 9 | DummyKnifeBladeItem | ✅ | `canPerformAction(ItemStack, ItemAbility)`；不再硬引用 FD 类 |
| 10 | FarmersDelightCompat | ✅ | `NeoForge.EVENT_BUS` |
| 11 | FarmersDelightEvents | ⚠️ | `setCancellationResult` 等 API 已核对；原音效 `SoundEvents.f_12635_` 已失效无法从 SRG 精确反查，改为 `SoundEvents.WOOD_BREAK`（音高 0.8，与 FD 砧板处理音效一致，仅音效差异） |
| 12 | FarmersDelightToolActions | ✅ | `ToolAction("blade_cut")` → `ItemAbility.get("knife_dig")` |
| 13 | FinishedRecipeConditionWrapper | ✅ | 1.21 无 `FinishedRecipe`，改为匿名 `RecipeOutput` 包装，保留“改命名空间 + 加 mod_loaded 条件”行为 |
| 14 | FarmersDelightCuttingRecipeProvider | ⚠️ | `buildRecipes(RecipeOutput)`；构造器新增 `HolderLookup.Provider`；`ICondition` + `withConditions`；`ItemAbilityIngredient.toVanilla` 包装；仅 runData 使用，不影响成品 jar 内已迁移的 JSON |
| 15 | SoulFiredCompat | ✅ | `NeoForge.EVENT_BUS` |
| 16 | SoulFiredEffect | ⚠️ | soul_fire_d 6.1.0 已把 API 拆分到 `prometheus`（不在所给依赖中），改用 `FireRegistry.SOUL_FIRE_TYPE` + 反射 `it.crystalnest.prometheus.api.type.FireTypeChanger.setFireType`（沿用已完成的 art_of_forging 移植先例）；附魔检测改为检查 `minecraft:soul_flame` / `minecraft:soul_fire_aspect` |
| 17 | TwilightForestCompat | ✅ | 事件注册改造；GUI 统计条初始化保持 |
| 18 | ChargingEffect | ✅ | `LivingHurtEvent` → `LivingDamageEvent.Pre`，`setNewDamage` |
| 19 | EnderProjectilesEffect | ✅ | `ProjectileImpactEvent` 未变；`player.noActionTime=40` → `setNoActionTime(40)` |
| 20 | EndershotEffect | ✅ | TF 4.8 仍使用 `PersistentData` 键 `twilightforest:ender`（已 javap 核对 EnderBowItem） |
| 21 | FortifyingEffect | ⚠️ | TF 能力 `CapabilityList.SHIELDS` 移除，改用数据附件 `TFDataAttachments.FORTIFICATION_SHIELDS` + `setShields(player, n, true)` |
| 22 | HydralBondEffect | ✅ | `DamageTypeTags.IS_FIRE`、`LivingDamageEvent.Pre` |
| 23 | IceProjectilesEffect | ✅ | `IceBowItem.customArrow(arrow, firingStack, ammoStack)` 三参版本 |
| 24 | IgnitingEffect | ✅ | `igniteForSeconds`、`ApplyHitTargetEffectsEvent` 未变 |
| 25 | PunishingEffect | ✅ | `LivingDamageEvent.Pre` + `ClientboundAnimatePacket` 广播 |
| 26 | ReanimatingEffect | ⚠️ | `MobType.UNDEAD` → `isInvertedHealAndHarm()`；`TFSounds.LOYAL_ZOMBIE_SUMMON` 在 TF 4.8 已删除，改用 `TFSounds.MINION_SUMMON`；`setTame(true, true)` |
| 27 | SapParticlePacket | ✅ | 新 `CustomPacketPayload.type()`；`writeVec3/readVec3` |
| 28 | SappingEffect | ⚠️ | 包 API/`FoodData.eat` 已核对；粒子类型原为 SRG `f_123811_`，按语义映射为 `ParticleTypes.CRIT`（红色魔法轨迹）；`sendToAllPlayersNear(packet, ServerLevel, BlockPos, double)` |
| 29 | SeekerProjectilesEffect | ✅ | `SeekerBowItem.customArrow` 三参版本 |
| 30 | TwilightBoltEffect | ⚠️ | `TFSounds.SCEPTER_PEARL` 已删除，改用 `TWILIGHT_SCEPTER_USE`；`InputEvent.InteractionKeyMappingTriggered`；`fireProjectile` 在 7.0.0 只保留一个 `piercingLevel` int 参数（power/punch/flame 由 tetra 内部处理） |
| 31 | TwilightBoltPacket | ✅ | 新 `CustomPacketPayload.type()` |
| 32 | VerticalMultishotEffect | ⚠️ | 附魔改用 `RegistryAccess.registryOrThrow` + `getTagEnchantmentLevel(Holder,...)`；`fireProjectile` 参数收敛（见 #30） |
| 33 | CuttingBoardBlockEntityMixin | ✅ | FD 方法签名未变，`remap = false` |

## 5. 依赖声明

与原 `mods.toml` 的语义保持一致（见 `src/main/resources/META-INF/neoforge.mods.toml`）：

| 依赖 | 类型 | 说明 |
| --- | --- | --- |
| neoforge | required | `[21.1.0,)` |
| minecraft | required | `[1.21.1,1.22)` |
| tetra | required | `[7.0.0,)`，ordering AFTER（原为 Forge 1.20.1 的 tetra 版本范围，已按目标版本调整） |
| farmersdelight | optional | 与原 toml 一致 |
| soul_fire_d | optional | 与原 toml 一致 |
| twilightforest / botania | 未声明 | 与原 toml 一致（软兼容，运行期 `ModList` 检测）；仅作为编译期 `libs/` 依赖 |

编译期依赖 jar（`libs/`）：tetra 7.0.0、mutil 7.0.0、TF 4.8.3345、Botania 457、FarmersDelight 1.3.4、soul_fire_d 6.1.0。未引入 prometheus/cobweb 等额外 jar，也未伪造 stub。

## 6. 主要数据迁移

- `forge:mod_loaded` → `neoforge:mod_loaded`（全部 tetra 数据与 tetracelium 配方）
- 通用 `forge:*` 物品标签 → `c:*`（如 `c:ingots/*`、`c:gems/*`、`c:tools/knife`）
- FD 切割配方：`farmersdelight:tool_action` + `blade_cut` → `farmersdelight:item_ability` + `knife_dig`（tool 变为数组）；结果格式改为 1.21 的 `{"item":{"id":...,"count":...}}`；`forge:dough` → `c:foods/dough`
- `tetra:modular_toolbelt` 配方：`result.nbt` → `result.components.minecraft:custom_data`（与 tetra 7.0.0 自带配方格式一致）
- 全局掉落修改器移到 `data/neoforge/loot_modifiers/global_loot_modifiers.json`；`tetra:item_effect` 谓词在 7.0.0 仍受支持
- 鞘翅/武器模块：`blade_cut` → `knife_dig`；`xpCost` → `experienceCost`（7.0.0 `OutcomeDefinition` 字段）
- 修正 `botania:manasteel_pick` → `botania:manasteel_pickaxe`（Botania 457 实际 id）
- `pack.mcmeta`：`pack_format: 34`，`supported_formats: [34, 48]`

已知数据风险（未改结构，仅记录）：

- TF 4.8 已移除 Baobab/Maple 木材，`c:planks/baobab`、`c:planks/maple` 标签在 1.21 无提供者，对应两个材料实际不可获得（数据保留，未删除 TF 兼容块）
- 原数据中 `bow/seeker_stave` 等模块的替换变体键写作 `tri_stave/*`，与模块自身变体键 `seeker_stave/*` 不一致（1.20.1 原样存在），按“保持原数据”原则未改动
- `livingwood.json` 等对其他可选 mod（botania 之外的 naturesaura/thermal 等）的材料仍按原文件保留，未安装时由 `neoforge:mod_loaded` 条件跳过

## 7. 构建

```powershell
cd d:\mod移植\2026-11-13\addons\tetracelium
.\gradlew build --offline --console=plain
```

- JDK 21（`C:\Program Files\Java\jdk-21.0.12`）
- 复用 `geotetraarmor/build/moddev/artifacts`（已复制到本工程），`createMinecraftArtifacts` 已禁用
- 强制 `net.neoforged:accesstransformers:10.0.1`
- 构建结果：`BUILD SUCCESSFUL`，jar 见第 1 节

## 8. 联动缺口修复（2026-11-28）

### 8.1 Apotheosis 判定改为 apothic_attributes

- `compat/apotheosis/ApotheosisCompat`：`modId` 与 `ModList.get().isLoaded(...)` 的判定字符串由 `apotheosis` 改为 1.21.1 实际的 `apothic_attributes`（实例安装 ApothicAttributes 2.11.0），分支不再静默失活。
- 语义说明：`AffixReplacementHook` 只读写 `CUSTOM_DATA` 中的旧版 `affix_data` 复合标签，不引用 Apotheosis 类。若后续安装完整 Apotheosis，其 1.21 词缀数据已迁移为数据组件，本 hook 仍只对携带旧 NBT 的物品生效，属原有实现的语义边界，非本次新引入。

### 8.2 恢复 Twilight Forest / Botania 数据

- 恢复 46 个数据 JSON（材料 13、替换 11、修理 1、图纸 9、改进 4、合成效果 6、战利品修正器 1），数据文件数 137 → 183，与 1.20.1 原包一致；所有文件均带 `neoforge:mod_loaded` 条件（改进 wrap 与 GLM 除外，见下），未安装对应模组时静默跳过。
- 4 个 `data/tetra/improvements/bow/*/wrap.json` 在中间快照中被写成不存在的模型类型 `"type":"static"`（1.20.1 原包为无 type 字段，默认 `tetra:grid_texture`）；tetra 7.0.0 的 `ModuleModelRegistry` 只注册 `tetra:grid_texture` / `tetra:filtered_grid_texture` / `tetra:shield`，故恢复时改写为 `"type":"tetra:grid_texture"`，避免 `JsonParseException`。
- 已核对 restored 数据用到的全部类型在 tetra 7.0.0 均存在：requirement `tetra:slot/material/aspect/improvement/craft_type/module/locked/not/or/and/feature_flag`，outcome `tetra:apply_improvements/apply_list/apply_enchantments`，模型 `tetra:grid_texture`，物品谓词 `tetra:loose`。
- 恢复文件清单（相对 `src/main/resources/data/`）：
  - `tetra/crafting_effects/`：darkwrought、fiery_auto_smelt、fiery_igniting_handle、fiery_igniting_head、leafboon、rootboon
  - `tetra/materials/`：fibre/mana_string；metal/{elementium,fiery_ingot,infused_iron,ironwood,knightmetal,manasteel,sky,steeleaf,terrasteel}；wood/{ancient_wood,dreamwood,livingwood}
  - `tetra/replacements/`：elementium、fiery_ingot、infused_iron、ironwood、knightmetal、livingwood、manasteel、minotaur_axe、sky_ingot、steeleaf、twilight_bows
  - `tetra/repairs/twilight_bows/tri_stave`
  - `tetra/schematics/shared/`：fiery_bond、hone_hydral_bond_2..5、hone_quenched_2..5；`tetra/schematics/sword/twilight_focus`
  - `tetra/improvements/bow/{ender_stave,ice_stave,seeker_stave,tri_stave}/wrap.json`
  - `tetracelium/loot_modifiers/auto_smelt.json`

### 8.3 auto_smelt GLM

- `global_loot_modifiers.json` 原本已列出 `tetracelium:auto_smelt` 但对应文件被删，属于悬挂引用；本次恢复文件。
- 该 GLM 类型 `twilightforest:fiery_pick_smelting` 由 Twilight Forest 注册，TF 未安装时 NeoForge 解析会输出 WARN。为避免无意义告警，文件顶层增加 `"neoforge:conditions":[{"type":"neoforge:mod_loaded","modid":"twilightforest"}]`：NeoForge 的 `LootModifierManager` 使用 `ConditionalOps`，条件不满足时直接跳过解码，TF 安装后恢复正常生效。
- 未安装 TF 时该 GLM 不产生任何行为，与“数据在、模组不在则不激活”的既有策略一致。

### 8.4 replacement 谓词迁移（2026-11-28，修复进世界前崩溃）

崩溃链：`DataStore` 解析 `data/tetra/replacements/*.json` → `ReplacementDeserializer` 用原版 `ItemPredicate.CODEC` + `RegistryOps` 解析 `predicate` → `items` 中出现未注册物品 `twilightforest:steeleaf_pickaxe` → `DataResult.getOrThrow` 抛 `Failed to get element` → 外层包装为 `JsonSyntaxException: Failed to parse replacement data due to faulty predicate`。

根因有两条：

1. **1.20 独有谓词 `tetra:loose`**：tetra 7.0.0 源码的 `ReplacementDeserializer` 只接受两种 predicate —— （a）`type == "tetra:loose"` 时走 `LooseItemPredicate`；（b）其余一律交给原版 `ItemPredicate.CODEC`（可反序列化字段：`items` HolderSet、`count`、`components`、`predicates`）。1.20 的 `{"type":"tetra:loose","keys":[...]}` 在按 path 跨命名空间匹配，原版谓词无法表达。
2. **mutil `DataStore` 不处理 `neoforge:conditions`**：replacement 文件顶层的 `neoforge:mod_loaded` 条件不会被求值，因此“模组未安装”的 replacement 仍会被解析，其中不存在的物品 id 直接导致解析失败。物料（materials）走的是宽容版 `SimpleItemPredicate`（只 WARN 后忽略），所以只有 replacement 会崩。

迁移规则（31 个文件）：

- 20 个 loose 文件（agate/amethyst/bone/bronze/certus_quartz/citrine/copper/electrum/emerald/flint/lead/nickel/obsidian/osmium/ruby/sapphire/serendibite/silver/steel/tin）：把 `keys` 展开为原版 `{"items":[具体 id...]}`，保留“任一匹配”的 OR 语义。
  - 具体 id 来源：扫描实例 `mods/` 内全部 jar 的 `assets/<ns>/models/item/<path>.json`，按 loose 的“只比 path、忽略命名空间”语义收集候选。命中 20 个 key：`immersiveengineering` 的 `*_steel`、`ae2:certus_quartz_*`、`iceandfire:copper/silver_*`、`create_sa:copper_*`；其余 key（flint/bone/bronze/electrum/lead/nickel/osmium/ruby/sapphire/serendibite/tin/agate/amethyst/citrine/emerald/obsidian）在实例中无对应物品，展开为空数组 `{"items":[]}`（可正常反序列化、永不匹配）。
- 11 个恢复的 TF/Botania/NaturesAura replacement（elementium/fiery_ingot/infused_iron/ironwood/knightmetal/livingwood/manasteel/minotaur_axe/sky_ingot/steeleaf/twilight_bows）：`items` 中属于未安装模组命名空间的 id 一律剔除，剩余为空数组；文件与 `conditions` 保留，安装对应模组后需按实际 id 重生成。
- 迁移后对 replacements 中全部 30 个具体 id 做了存在性复核（实例 jar 的 `models/item` 索引），缺失数 0。
- 说明：`tetra:item_effect`（`auto_smelt` GLM 的 `minecraft:match_tool.predicate.type`）是 tetra 自有 `ItemPredicateDeserializer` 的类型，不属于 replacement 谓词；该 GLM 已被 `neoforge:mod_loaded: twilightforest` 文件级条件保护，TF 未安装时不解析，未改动。

类型全量扫描（`data/**/*.json`，迁移后）：

- requirement/outcome：`tetra:material/aspect/improvement/slot/craft_type/module/not/and/or/apply_improvements/apply_enchantments/apply_list` —— 均为 7.0.0 已注册。
- 模型：`tetra:grid_texture`（4 个 wrap）、`tetra:filtered_grid_texture`（本体模块）—— 均有效，`tetra:static` 已清零。
- 模块：`tetra:basic_module/basic_major_module/multi_major_module` —— 有效。
- 其他：`minecraft:crafting_shaped`、`farmersdelight:cutting/item_ability`、`neoforge:mod_loaded`、`twilightforest:fiery_pick_smelting`（GLM 类型，TF 提供）—— 均为对应加载器/模组自身的合法类型。
- `tetra:loose`、`"keys"` 残留数均为 0。

产物：`outputs/tetracelium-1.21-1.21.1-1.3.1.jar`，298,137 B，SHA256 `986CC4266D687835369BA6839D338E0B6338B5CFAE4120E6E3D95565BC13DF4D`，data JSON 183 个。

### 8.5 loose 候选按真实注册表复核（2026-11-28，取代 8.4 的候选收集方式）

8.4 只扫描了实例 `mods/**/assets/*/models/item`，遗漏原版注册表。本次复核改为：

- **注册表代理集**：原版客户端 jar `1.21.1-NeoForge_21.1.266.jar` 的 `assets/minecraft/models/item/*.json`（1754 项）+ `assets/minecraft/lang/en_us.json` 的 `item./block.minecraft.*` 键；实例 `mods/` 全部 jar 的 `assets/<ns>/models/item/*.json` 与 `assets/<ns>/lang/en_us.json` 的 `item.<ns>.*` 键。合并后共 28,623 个物品 path。
- **判定规则**：严格按 `LooseItemPredicate.matches`（1.20.1 源码第 27-38 行）——取物品注册 id 的 **path** 与 key 做**全等**比较，忽略命名空间、不做前后缀/子串匹配。
- **复核结论**：160 个 key 中仍是 20 个能命中，命中集合与 8.4 完全一致；原版注册表贡献 **0** 个命中。原因：key 全部是 `<材料>_<工具>` 或 `<工具>_<材料>` 形式（如 `flint_sword`、`sword_flint`），而原版仅有材料物品 `minecraft:flint` / `minecraft:bone` / `minecraft:amethyst_shard` / `minecraft:emerald` / `minecraft:obsidian`，path 与 key 不全等。因此**不能**把 `minecraft:flint` 这类材料 id 补进谓词——replacement 的谓词匹配的是被转换的工具物品本身，补入材料会把原版燧石直接转成模块化剑。
- **原 key → 最终 items 对照**（未列出的 key 均为 `[]`）：

| 材料 | key 形态 | 最终 items |
| --- | --- | --- |
| steel | `*_steel` | `immersiveengineering:sword_steel` / `axe_steel` / `pickaxe_steel` / `shovel_steel` / `hoe_steel`（逐工具对应） |
| certus_quartz | `certus_quartz_*` | `ae2:certus_quartz_sword` / `_axe` / `_pickaxe` / `_shovel` / `_hoe`（逐工具对应） |
| copper | `copper_*` | `create_sa:copper_<tool>`、`iceandfire:copper_<tool>`（逐工具对应，5 工具） |
| silver | `silver_*` | `iceandfire:silver_<tool>`（5 工具） |
| agate / amethyst / bone / bronze / citrine / electrum / emerald / flint / lead / nickel / obsidian / osmium / ruby / sapphire / serendibite / tin | 两种形态 | `[]`（原版与已装模组均无该 path 的工具物品） |

- 反向 key（`sword_steel`、`axe_steel` 等）与正向 key 命中同一批 id，因此同一条目合并后的 items 无重复。
- 说明：`certus_*`（不带 quartz）无对应物品；`steel_*`（材料在前）同样无对应物品，只有 IE 的 `*_steel`。原版亦无任何 `*_flint` / `*_bone` 等工具 path。
- 该代理集覆盖实例实际可解析的物品；若后续新增模组，需要按同一规则重新生成候选。

最终产物（覆盖 outputs）：`tetracelium-1.21-1.21.1-1.3.1.jar`，298,138 B，SHA256 `0B4F521EE837555E46A18AD7B005062B355184EF36604A203ACA486ABBA7CF6B`，data JSON 183 个，`tetra:loose` 残留 0。
