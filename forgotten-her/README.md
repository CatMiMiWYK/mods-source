# 忘不掉的那个她 / The One You Can't Forget

一个 NeoForge 1.21.1（Java 21）的小模组：一件叫「忘不掉的那个她」的食用型物品。

## 概率设定

食用后掷一次 `0 ~ 1` 的随机数（仅服务端判定，判定结果对食用者同步）：

| 概率 | 结果 |
| --- | --- |
| 99% | 施加**全部负面状态效果**（遍历原版药水效果注册表里 `HARMFUL` 类别的所有效果），并附加 60 秒镜头旋转 |
| 0.01% | 施加**全部正面状态效果**（`BENEFICIAL` 类别），时长无限（`-1`），永久生效 |
| 0.99% | 什么都不发生 |

效果列表不是硬编码的，直接取注册表分类，因此原版新增/调整效果时不需要改代码。

## 镜头旋转

镜头效果由独立的自定义状态效果 `forgottenher:vertigo`（晕眩，HARMFUL）承载，时长 1200 tick = 60 秒。

真正的旋转发生在**客户端相机层**：

- `ViewportEvent.ComputeCameraAngles` 里叠加 yaw / pitch / roll 偏移；
- 水平方向约 5 秒自转一圈，垂直方向以正弦来回俯仰 ±32°，附带 ±8° 轻微横滚；
- 只改写本机相机角度，不改玩家实体真实朝向，也不发送任何网络包；
- 因此其他玩家完全不受影响，效果结束、死亡或重连后视角自动恢复原状。

## 物品

- 注册名：`forgottenher:forgotten_her`
- 食物属性：回复 4 点饥饿值、饱和度 0.6，`alwaysEdible`（饱食度满时也能吃）
- 有独立创造模式标签页
- 中英文名与 tooltip 见 `assets/forgottenher/lang/`

## 构建

```bash
./gradlew build
./gradlew deployMods   # 顺便把 jar 复制到 D:/mod移植/2026-11-13/deploy-mods
```

产物：`build/libs/forgottenher-1.21-1.0.0.jar`
