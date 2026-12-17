# 白的祝福（whiteblessing）

一个 NeoForge 1.21.1 / Java 21 的独立小模组：新增食物「白的祝福」。

## 安装

1. 需要一个 NeoForge 1.21.1（21.1.x）客户端。
2. 把 `whiteblessing-1.21-1.0.0.jar` 放进 `.minecraft/mods/`（整合包实例同理）。
3. 启动游戏，物品位于创造模式物品栏「食物与饮品」页签；生存模式无配方，需通过其它方式获得。

## 食物数值

| 项目 | 数值 |
| --- | --- |
| 饱食度恢复（nutrition） | 20（即 10 格鸡腿，从空直接回满） |
| 饱和度（saturation） | 20（`saturationModifier = 0.5`，饱和度 = nutrition × modifier × 2） |
| 堆叠上限 | 64（原版食物默认值） |
| 可食用时机 | 与普通食物一致，仅在饥饿值未满时可食用 |
| 物品 ID | `whiteblessing:white_blessing` |

## 中文 / 英文

- zh_cn：白的祝福 —— 「洁白的一口，足以喂饱一整天。」
- en_us：White Blessing —— "One pure white bite, enough to fill you for a whole day."

## 构建

```
.\gradlew.bat build
.\gradlew.bat deployJar   # 额外把 jar 复制到 2026-11-13\deploy-mods\
```

产物：`build/libs/whiteblessing-1.21-1.0.0.jar`。
