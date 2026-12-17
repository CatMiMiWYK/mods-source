# Spec：tetra_insight 1.21.1「装了但不显示」根因定位与修复

## 1. 目标

给出可证实的根因，只修真实缺陷，产出 jar 到 `D:\mod移植\2026-11-21\traveloptics-port\outputs`，并给出玩家侧可复现的验证路径。

约束：不启动游戏、不改 PCL 实例、禁止 Remove-Item / Copy-Item / Move-Item、依赖原地引用、先证据后修改。

## 2. 证据

### 2.1 加载与注册（1.21.1 实例 `Create-Delight-Project-Rebirth-Community`）

| 项 | 结果 | 证据（logs\latest.log） |
| --- | --- | --- |
| mod 加载 | 正常 | 10:43:54 `Found mod file "tetra_insight-1.21-1.21.1-0.1.6.jar"`；10:43 mod 列表 `Tetra Insight 1.21.1-0.1.6 (tetra_insight)` |
| mixin 配置 | 55 条 client mixin，`defaultRequire=1` | `src\main\resources\tetra_insight.mixins.json` |
| mixin 应用 | 无任何 MixinApplyError / InvalidInjectionException；HoloGui 相关 mixin 必然已 apply（HoloGui 于 10:51:05 打开，若 apply 失败会在此刻崩溃） | 全日志无异常堆栈 |
| 数据索引 | 正常 | 10:46:42–46 `Captured 55 raw ... improvements`、`346 ... variants`、`321 ... schematics`、`Indexed 83693 logical material candidates`、`Resolved material display translations` |
| 客户端 reload | 正常 | 10:46:11 `Loaded 0 manual effect applicability rules with 0 paths`（该数据仅在 1.20.1 参考包 kubejs 中存在，属环境差异） |
| ExtraHoloPage 联动 | mixin 已 apply 且运行 | 10:51:05 `Enabled collapsible holo material groups: implementation=net.yiran.extraholopage.util.MyHoloMaterialGroupGui, compact=7, entries=31, items=31, visible=7` |

### 2.2 玩家截图逐张核对（11-28）

| 截图 | 时间 | 实际界面 | 该界面是否应有 tetra_insight 内容 |
| --- | --- | --- | --- |
| `88dd0bd1-...png` | 11:15:34 | 背包内悬停 **Tetra 模块化锤**（终结龙锭锤） | 无。本 mod 的材料 tooltip 只对**材料原料**（`MaterialData.material` 可应用物品）生效，模块化成品不在其内 |
| `0ccc5832-...png` | 11:09:10 | 背包内悬停 **Tetra 原理图卷轴** | 无。原理图/卷轴不是材料原料 |
| `ded0d751-...png` | 11:08:50 | 创造模式物品栏 **Tetra 标签页**（模组物品列表） | 无。这是列表，不是任何 insight 界面 |
| `3eddf8fc-...png` | 10:52:01 | 全息球 **「系统」(SYST)** 页，仅顶部标签条与背景 | 无。仓库中 55 个 mixin 没有任何 System 页目标 |
| `dd14c2c4-...png` | 10:51:38 | 全息球 **「结构」(STRC)** 页，仅顶部标签条与背景 | 无。同上，无 Structure 页目标 |

补充：后两张中部的乱码浮字（`njoFlaʹa<` / `2Üxf+A`）不属于本 mod 的任何 Gui 元素（本 mod 不向世界层绘制文字），与本次问题无关。

### 2.3 该 mod 内容真正出现的位置（源码 + 1.20.1 参考截图 a–f）

1. **Tetra 工作台详情页**：左侧 A Details / S Craft / D Tweak **常驻标签**；悬停槽位出现 Blade material 材料浮层（参考图 a、b）。触发条件：打开 Tetra 工作台。
2. **全息球 CRAFT 页、已选中模块/变体**：右上与下方出现 **“View N improvements”** 常驻入口、`appl` 图标、材料影响面板、排序分页、过滤输入（参考图 c、d、e、f）。触发条件：全息球 → 合成页 → 选到具体模块与变体。
3. **材料原料物品 tooltip**：显示材料类别、倾向、Shift 展开、H 键提示（`MaterialTooltipHandler`）。
4. **H 键材料档案**：悬停材料后按 H，需背包内有 Tetra 全息球。

玩家 5 张截图均未覆盖上述 4 个位置中的任一实际内容态（CRAFT 页未进入模块选择、工作台未打开、未悬停材料原料）。

## 3. 根因结论

### 3.1 主因：显示链路未断，玩家截图全部落在本 mod 不产生内容的界面

- 全息球「结构/系统」两页在 1.20.1 原版与 1.21.1 移植版都不含 tetra_insight 元素（mixin 清单无对应目标），空白属正常。
- 模块化成品与原理图卷轴的 tooltip 按设计不含材料信息。
- 因而“看不到内容”是**观察位置与本 mod 的注入点不重合**，不是加载或 mixin 失败。

### 3.2 次因（真实代码缺陷，需修）：材料匹配语义在移植中退化

对照 `tetra_insight-decompiled`（1.20.1）与移植版 `MaterialInsightIndex`：

- 原版：`nbt = stack.hasTag() ? stack.getTag().toString() : ""`；`matchesSource` 中 `source.nbt().isEmpty()` 表示“该物品所有变体通配”。
- 移植版：改为 `stack.getComponents().toString()`，无组件时得到 `"{}"`。
  - `"{}".isEmpty() == false` → **通配分支永久失效**；
  - 比较对象变成**整个组件补丁字符串**，物品只要带耐久/自定义名/KubeJS 或其他 mod 写入的组件，就不再等于源栈的 `"{}"` → **材料 tooltip 漏匹配**；
  - 组件 Map 的字符串顺序不是稳定契约。

该缺陷会让“材料原料 tooltip”这一条最容易被玩家触碰的链路静默失效，必须修回 1.20.1 语义。

### 3.3 观察性缺口

- `MaterialInsightIndex` 构建结果没有日志，无法从日志判断索引是否为空。
- tooltip 命中/未命中没有日志。
- 工作台标签 mixin 是否在该会话生效没有日志（本次会话未开工作台）。

## 4. 修改方案（精确）

### 4.1 `src\main\java\io\github\createdelight\tetrainsight\integration\tetra\MaterialInsightIndex.java`

1. 新增 import：`net.minecraft.core.component.DataComponents`、`net.minecraft.world.item.component.CustomData`、`io.github.createdelight.tetrainsight.TetraInsight`。
2. 新增（恢复 1.20.1 的 `getTag()` 语义）：

```java
private static String customDataString(ItemStack stack) {
   CustomData data = stack.get(DataComponents.CUSTOM_DATA);
   return data == null || data.isEmpty() ? "" : data.copyTag().toString();
}
```

3. `snapshot(MaterialData)` 内 `String nbt = stack.getComponents().toString();` → `customDataString(stack)`。
4. `findProfiles(ItemStack)` 内 `String stackNbt = stack.getComponents().toString();` → `customDataString(stack)`。
5. `matchesSource` 不改（`source.nbt().isEmpty() || source.nbt().equals(stackNbt)`），配合第 2 步恢复通配。
6. `rebuild(...)` 末尾增加一次性 INFO：`"Material insight index: {} profiles, {} sources, {} item ids, {} materials with usages"`。
7. 新增 `public static int candidateCount(String itemId)`（读取 `profilesByItem`，与现有一致加锁）。

### 4.2 `src\main\java\io\github\createdelight\tetrainsight\client\MaterialTooltipHandler.java`

`onTooltip` 首次调用输出一次 INFO：`"Material tooltip probe: item={}, profiles={}, candidates={}, tooltipLines={}"`（`AtomicBoolean` 防刷屏），其余逻辑不变。

### 4.3 `src\main\java\io\github\createdelight\tetrainsight\mixin\tetra\GuiSlotDetailMixin.java`

`tetraInsight$keepWorkbenchTabLabelsVisible` 中，`setPersistentLabels(...)` 之后首次输出一次 INFO：`"Applied persistent workbench tab labels: tabGroup={}"`，用于确认工作台侧 mixin 是否真正生效。

### 4.4 不改动

- 不新增/改动任何 GUI 元素与行为，不为“看起来有内容”而添加界面。
- 不改 holo 折叠、分页、排序、improvements 逻辑（已证实在运行）。
- 不改数据包与 effect applicability。

## 5. 验证

代码侧：

1. `D:\mod移植\2026-11-21\traveloptics-port\work\extraholopage\gradlew.bat -p "D:\mod移植\2026-11-21\traveloptics-port\work\tetra_insight-project" build --offline` → `BUILD SUCCESSFUL`。
2. 覆盖 `outputs\tetra_insight-1.21-1.21.1-0.1.6.jar`，记录大小、SHA256；jar 内 `tetra_insight.mixins.json` 仍 55 条。

玩家侧（禁止本机启动游戏，交父会话转达，需回传 `logs\latest.log`）：

1. 背包悬停**铁锭/木板等材料原料** → 出现材料行；日志 `Material tooltip probe` 中 `profiles>0`。
2. 全息球 → **合成**页 → 选中一个模块与变体 → 右上应出现 “View N improvements”，点开有 `appl` 列表；日志保持 `Enabled collapsible holo material groups ...`。
3. 打开 **Tetra 工作台** → A/S/D 常驻标签；日志出现 `Applied persistent workbench tab labels: tabGroup=...`。
4. 悬停材料 + 背包内有全息球 → 按 H 打开材料档案页。
5. 日志判读：`candidates=0` ⇒ 索引问题；`candidates>0 且 profiles=0` ⇒ 匹配仍有偏差（按日志 item 继续定位）。

## 6. 交付与回滚

- 交付：更新后的 jar + `outputs\port-notes.md` 追加「显示问题根因与修复」章节（本 spec §2–§5 要点）。
- 回滚：还原 `MaterialInsightIndex` 两处取值与 `customDataString` 调用即可；诊断日志可保留。
