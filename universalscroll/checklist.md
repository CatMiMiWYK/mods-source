# 通用卷轴 — 验收清单

## 机制确认（可溯源）
- [x] `ScrollItem#use` 只开文本屏，不应用图纸（`ScrollItem.java#L248-L255`）
- [x] `ScrollItem#useOn` 放置卷轴方块，工作台上为 `OpenScrollBlock`（`ScrollItem.java#L257-L307`）
- [x] `ScrollBlock implements ISchematicProviderBlock`（`ScrollBlock.java#L37、L54-L69`）
- [x] `AbstractWorkbenchBlock#getSchematics` 扫描 5×5×5 并汇总 provider（#L157-L170）
- [x] `GuiSlotDetail#updateSchematicList` 使用 unlocks + `SchematicRegistry.getSchematics(context)`（#L174-L181）
- [x] `DataStore` 仅加载 `tetra` 命名空间（mutil `DataStore.java#L59-L66`）
- [x] `SchematicStore#processData` 设置 `definition.key = 路径`（#L40-L43）
- [x] `WorkbenchTile#setCurrentSchematic` 可同步（#L280-L287）；`MenuProvider` 可打开 GUI
- [x] `WorkbenchContainer` 客户端工厂从额外数据读 BlockPos（`TetraRegistries.java#L428-L429`）
- [x] Tetra 已注册 `WorkbenchScreen`（`ClientSetup.java#L116-L118`）

## 设计
- [x] 单一物品、非 BlockItem、可重复使用
- [x] DataComponent 保存上次选择，不使用旧 NBT
- [x] 选择界面：搜索 + 图标 + 名称 + 类型/来源 + 悬停信息
- [x] 选中后服务端校验并打开工作台图纸详情
- [x] 不可行分支有明确提示（无工作台/无物品/无槽位/条件不满足）
- [x] 未使用 mixin，`neoforge.mods.toml` 不含 `[[mixins]]`
- [x] `unlocks` 并入全部 `tetra:locked` key（否则 locked 图纸全部不可达）

## 构建
- [x] 离线构建成功（Gradle `BUILD SUCCESSFUL`）
- [x] jar 不含 `se/mickelus/tetra`、`se/mickelus/mutil` class（0 个）
- [x] `neoforge.mods.toml`：modId=universalscroll，version=1.0.0，依赖 neoforge/minecraft/tetra
- [x] jar 路径、大小、class 数、资源数已核对
- [x] 已复制到 `D:\mod移植\2026-11-13\deploy-mods`
