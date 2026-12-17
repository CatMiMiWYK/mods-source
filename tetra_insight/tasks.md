# Tasks：tetra_insight 1.21.1 显示问题

- [x] T1 加载/mixin/注册核对：mod 已加载，无 mixin 报错，55 条 client mixin，HoloGui 相关 mixin 已 apply
- [x] T2 数据链路核对：改善/变体/原理图/材料候选索引与 reload listener 均正常
- [x] T3 玩家截图逐张核对：5 张截图分别落在结构页/系统页/模块化成品 tooltip/原理图 tooltip/创造列表，均非本 mod 注入点（见 spec §2.2）
- [x] T4 源码对照：`MaterialInsightIndex` 组件字符串匹配导致通配失效（spec §3.2）
- [x] T5 修改 `MaterialInsightIndex.java`：`customDataString` + `snapshot`/`findProfiles` 取值 + `candidateCount` + 索引统计日志
- [x] T6 修改 `MaterialTooltipHandler.java`：一次性 `Material tooltip probe` 日志
- [x] T7 修改 `GuiSlotDetailMixin.java`：一次性工作台标签生效日志
- [x] T8 `gradlew build --offline` 通过，覆盖 outputs jar，记录大小与 SHA256
- [x] T9 `outputs\port-notes.md` 追加根因、改动、玩家侧复测路径
- [x] T10 向父会话回报：根因（观察位置不重合 + 材料匹配退化）、修复内容、需玩家按 spec §5 复测并回传日志
