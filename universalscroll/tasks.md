# 通用卷轴 — 实施任务

- [x] T1 工程脚手架
  - 复制 `addons/geotetraarmor` 的 `build.gradle`、`settings.gradle`、`gradle.properties`、`gradle/`、`gradlew*`、`libs/` 到 `addons/universalscroll`。
  - 修改 `mod_id=universalscroll`、`mod_version=1.0.0`、`archivesName`；版本号不带 `1.21.1-` 前缀。

- [x] T2 主类与注册
  - `ovo.yiran.universalscroll.UniversalScroll`（`@Mod("universalscroll")`）。
  - 注册：`items`（`universal_scroll`）、`data_components`（`selected_schematic`）、`tetra:default` 创造标签、`SelectSchematicPayload`。

- [x] T3 物品行为
  - `UniversalScrollItem extends Item`：`use`（浏览）/ `useOn`（仅 `AbstractWorkbenchBlock` 带 pos 打开界面）、tooltip、上次选择。
  - 客户端入口 `client/ClientHooks#openSelection`。

- [x] T4 选择界面
  - `client/SchematicSelectionScreen`：搜索框、滚动列表、16×16 glyph 图标、名称/键/来源/类型、悬停信息、点击发送 payload。
  - 数据源 `SchematicRegistry.getAllSchematics()`。

- [x] T5 服务端校验与打开工作台
  - `SelectSchematicPayload` + `SchematicService`：距离、方块实体、目标物品、槽位、`matchesRequirements`、`setCurrentSchematic`、`openMenu(tile, pos)`。
  - 失败分支给出 action bar 消息。
  - 实现期补充：`unlocks` 需并入所有 `tetra:locked` key，否则 75/343 张原版图纸会被误判为未解锁（详见 spec §3.4）。

- [x] T6 资源
  - 模型（parent `tetra:item/scroll_rolled`）、`zh_cn.json`、`en_us.json`、`neoforge.mods.toml`（无 mixin，故无 `[[mixins]]`）。

- [x] T7 离线构建与产物校验
  - `BUILD SUCCESSFUL`，`universalscroll-1.21-1.0.0.jar`，25,534 B，8 个 class，5 个资源文件（含 mods.toml、2 语言、1 模型），jar 内无 `se/mickelus/**`。

- [x] T8 交付与报告
  - 已复制到 `D:\mod移植\2026-11-13\deploy-mods`。
