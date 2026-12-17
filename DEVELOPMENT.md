# 开发指南

本仓库汇总 1.21.1 / NeoForge 环境下的模组工程源码，仅含源码、资源与构建脚本。`libs/` 下的依赖 jar、构建产物、缓存均不入库。

## 1. 工程清单

| 目录 | modid | 说明 |
|---|---|---|
| tetra | tetra | 本体源码（ARR 许可，条款见目录内 README） |
| mutil | mutil | 本体依赖库（MIT） |
| art_of_forging | art_of_forging | 锻造扩展 |
| extraholopage | extraholopage | 全息球页面扩展 |
| fluxoftetra | fluxoftetra | 模块化工具扩展 |
| forgotten-her | forgottenher | 独立模组 |
| geotetraarmor | geotetraarmor | GeckoLib 护甲渲染 |
| jeitetra | jeitetra | JEI 配方展示插件 |
| morerequirement | morerequirement | 图纸条件扩展 |
| more_mod_tetra | more_mod_tetra | 综合性扩展（材料、法杖、卷轴、联动） |
| simplejadetetra | simplejadetetra | Jade 信息展示 |
| tetracelium | tetracelium | 大型材料与工具扩展 |
| tetracompat | tetracompat | 第三方模组联动 |
| tetrajs | tetrajs | KubeJS 支持 |
| tetramodify_core | tetra_modify_core | 核心库 |
| tetratic-combat-expanded-1.21 | tetratic_combat_expanded | 战斗扩展 |
| tetrawear | tetrawear | 装备扩展 |
| tetrawhetstone | tetrawhetstone | 磨石系统 |
| tetra_addition | tetra_addition | 内容补充 |
| tetra_attribute_rebalancing | tetra_attribute_rebalancing | 属性重平衡 |
| tetra_data_kubejs | tetra_data_kubejs | 数据侧 KubeJS |
| tetra_gateways | tetra_gateways | Gateways 联动 |
| tetra_inherit_enchant | tetra_inherit_enchant | 附魔继承 |
| tetra_insight | tetra_insight | 全息界面信息增强 |
| tetra_material_overhaul | tetra_material_overhaul | 材料重制 |
| tetra_over_honing | tetra_over_honing | 进阶研磨 |
| tetra_view | tetra_view | 视图扩展 |
| traveloptics | traveloptics | 法术与 BOSS 武器扩展 |
| universalscroll | universalscroll | 通用卷轴与头饰/道具 |
| vvaddon | vvaddon | 附加内容 |
| white-blessing | whiteblessing | 独立模组 |
| cdprfps | — | 非 Gradle 工程，纯脚本+源码，用 `build.ps1` 打包 |
| createdelightcore-patch | — | 字节码补丁源码片段，无独立构建 |

## 2. 环境要求

- JDK 21（所有工程 `java.toolchain.languageVersion = 21`）
- Gradle 9.6.1，各工程自带 wrapper；`jeitetra`、`tetrawear`、`tetra_insight` 没有 wrapper，需用本机 Gradle 9.6.1 或从同类工程复制 `gradle/` 与 `gradlew*`
- NeoForge ModDevGradle 2.0.141
- 可访问 `maven.neoforged.net`、Maven Central；受限网络下需要镜像或本地构件

## 3. 依赖准备

`libs/` 不入库，克隆后需自行放入。`tetra 1.21.1` 与 `mutil 1.21.1` 为第三方授权受限内容，仅作编译依赖，不随本仓库分发，需自行取得。

各工程 `build.gradle` 引用文件名如下（放入对应工程的 `libs/`）：

| 工程 | 需要的 jar |
|---|---|
| art_of_forging | tetra-1.21.1-7.0.0、mutil-1.21.1-7.0.0、curios-neoforge-9.5.1+1.21.1、soul-fire-d-neoforge-1.21-6.1.0 |
| extraholopage | tetra、mutil、tetra_material_overhaul-1.21-1.21.1-6.9.0-1.0.1 |
| fluxoftetra | tetra、mutil |
| geotetraarmor | tetra、mutil、geckolib-neoforge-1.21.1-4.9.3 |
| jeitetra | tetra、mutil、jei-1.21.1-neoforge-19.70.0.469、AdvancedLootInfo-neoforge-1.21.1-2.5.0、AdvancedCoreInfo-neoforge-1.21.1-1.5.0（当前为绝对路径引用，见第 6 节） |
| morerequirement | tetra、mutil |
| more_mod_tetra | tetra、mutil、cataclysm-1.21.1-3.33、irons_spellbooks-1.21.1-3.16.3、iceandfire-2.0-beta.16、curios-neoforge-9.5.1+1.21.1、apothic_attributes-2.11.0、traveloptics-1.21.1-7.2.0 |
| simplejadetetra | tetra、Jade-1.21.1-NeoForge-15.10.6 |
| tetracelium | tetra、mutil、twilightforest-1.21.1-4.8.3345-universal、botania-neoforge-1.21.1-457、FarmersDelight-1.21.1-1.3.4、soul-fire-d-neoforge-1.21-6.1.0 |
| tetracompat | tetra、mutil、alexscaves-2.0.10、architectury-13.0.11-neoforge、exdeorum-3.12、FarmersDelight-1.21.1-1.3.4、ftb-ultimine-neoforge-2101.1.16 |
| tetrajs | tetra、mutil、kubejs-neoforge-2101.7.2-build.381、rhino-2101.2.7-build.85、curios-neoforge-9.5.1+1.21.1、tetra_addition-1.21-1.21.1-6.9.0-1.1 |
| tetramodify_core | tetra、mutil |
| tetratic-combat-expanded-1.21 | tetra、mutil、bettercombat-2.0.4-1.21.1-neoforge |
| tetrawear | tetra、mutil |
| tetrawhetstone | tetra、mutil、tetra_addition-1.21-1.21.1-6.9.0-1.1 |
| tetra_addition | tetra、mutil、kubejs-neoforge-2101.7.2-build.381 |
| tetra_attribute_rebalancing | tetra、mutil |
| tetra_data_kubejs | tetra、mutil、kubejs-neoforge-2101.7.2-build.381、rhino-2101.2.7-build.85 |
| tetra_gateways | tetra、mutil、GatewaysToEternity-1.21.1-5.1.0、Placebo-1.21.1-9.9.4、kubejs-neoforge-2101.7.2-build.381、tetrajs-1.21-1.21.1-2001-6.9.0-1.0.2 |
| tetra_inherit_enchant | tetra、mutil、tetra_modify_core-1.21-1.21.1-6.9.0-1.0.10 |
| tetra_insight | tetra、mutil |
| tetra_material_overhaul | tetra、mutil |
| tetra_over_honing | tetra、mutil、tetra_modify_core-1.21-1.21.1-6.9.0-1.0.10 |
| tetra_view | tetra、mutil |
| traveloptics | alexscavesup-0.1.1、apothic_attributes-2.11.0、bettercombat-neoforge-2.0.4+1.21.1、cataclysm-1.21.1-3.33、citadelup-0.1.9、curios-neoforge-9.5.1+1.21.1、geckolib-neoforge-1.21.1-4.9.3、gtbcs_spell_lib-2.2.0-1.21.1、irons_spellbooks-1.21.1-3.16.3、lionfishapi-3.1 |
| universalscroll | tetra、mutil |
| vvaddon | tetra、mutil |

所有工程在 `repositories` 中声明了 `mavenLocal()`。若网络受限或需要离线构建，还需在 `~/.m2/repository` 提供 `net.neoforged:neoform-runtime:2.0.18` 等本地构件。

## 4. 构建

```powershell
cd <工程目录>
.\gradlew.bat compileJava      # 仅编译，定位编译错误
.\gradlew.bat build            # 完整打包
.\gradlew.bat build --offline  # 离线构建
.\gradlew.bat runClient        # 启动客户端（若配置了运行任务）
```

产物默认在 `build/libs/`。注意 `more_mod_tetra` 与 `universalscroll` 的 `jar` 任务把输出目录写死为 `D:\mod移植\2026-11-21\traveloptics-port\outputs`，在其他机器上会写到该路径，必要时自行调整。

## 5. 1.21.1 适配要点

数据与资源

- 目录用单数：`advancement/`、`loot_table/`、`recipe/`、`structure/`；`tags/` 下用 `block/`、`item/`、`entity_type/`。复数目录不会加载。
- `data/<ns>/forge/biome_modifier` 改为 `data/<ns>/neoforge/biome_modifier`。
- 战利品表条目字段用 `value`，不是 1.20 的 `name`。
- 旧 NBT 写入改为 `DataComponents`；与 tetra 交互时用 `ItemStackTagHelper.mutate` 写入。

Mixin 与事件

- NeoForge 1.21 不读 jar 内 MANIFEST 的 `MixinConfigs`，必须在 `META-INF/neoforge.mods.toml` 中用 `[[mixins]] config="xxx.mixins.json"` 声明，否则注入静默失效。
- `@EventBusSubscriber` 类中的 `@SubscribeEvent` 方法必须为 `public static`。
- 事件总线不允许监听抽象基类事件（如 `PlayerInteractEvent`、`PlayerEvent`），需拆分为具体子类方法。

注册与配置

- 物品注册阶段（`RegisterEvent`）禁止读取任何 `ConfigSpec` 值，Tier 的取值方法需返回常量或做 `isLoaded()` 回退，否则触发「Cannot get config value before config is loaded」。
- `ModConfigSpec` 的所有 `define` 必须在 `BUILDER.build()` 之前完成。
- 多个 `ConfigSpec` 调用 `registerConfig` 时必须传唯一文件名，否则都落 `<modid>-common.toml` 冲突崩溃。
- 向其他模组的创造模式页签添加物品前必须判重，重复插入会抛 `IllegalArgumentException`。

属性与菜单

- 属性修饰符改用 `getAttributeModifiers()` / `forEachModifier`；`ENTITY_REACH` / `BLOCK_REACH` 换成 `Attributes.ENTITY_INTERACTION_RANGE` / `BLOCK_INTERACTION_RANGE`。
- 打开工作台菜单用 `player.openMenu(tile, pos)` 双参重载，单参会导致客户端拿不到坐标。

tetra 数据侧

- 图纸加载自 `data/tetra/schematics`，键为 `tetra:<path>`，枚举用 `SchematicRegistry.getAllSchematics()`。
- 旧的 `draw_N` 模型类型已移除，改用 `tetra:filtered_grid_texture` 并把原 `draw_N` 值作为 `filter` 字段。
- 卷轴物品右键只打开文本界面，实际图纸应用发生在工作台侧，由 `ScrollBlock` 提供列表、`WorkbenchTile#craft` 执行。
- 材料的 `items`/`tag` 指向未安装模组的物品时会被全息球材料页静默过滤，需用 `neoforge:mod_loaded` 文件条件控制加载。

## 6. 已知问题

- `jeitetra/build.gradle` 的依赖是绝对路径（`D:/mod移植/...` 与 PCL 实例内的 jei jar），换机或换目录需自行改路径或改为 `libs/` 相对引用。
- `jeitetra`、`tetrawear`、`tetra_insight` 缺少 Gradle wrapper。
- `more_mod_tetra`、`tetracompat` 的 `resources` 中存在 Windows 副本后缀文件（如 `draft (3).png`、`default_glow (1).png`），会导致 `Invalid path in pack` 警告，按需清理。
- `more_mod_tetra` 配方文件分布见 `more_mod_tetra/RECIPE-INDEX.txt`，根级仅 37 个，其余在子目录，合计 124 个。
