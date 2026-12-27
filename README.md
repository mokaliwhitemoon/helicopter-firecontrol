# Helicopter Fire Control

Create: Aeronautics 的直升机火控附属模组。当前正式版：**0.20.1A**（Minecraft 1.21.1 / NeoForge）。

## 功能

- 火控核心：用 Create 扳手绑定螺旋桨、陀螺仪轴承和驾驶座，坐上驾驶座后接管飞行。
- 头瞄与按键两种操控方式：鼠标指向的机头/航向跟随、A/D/W/S 回中、Q/E 偏航、H 切换模式。
- 飞行辅助：姿态保持、垂直包线、输入整形、偏航控制与尾桨/多转子拓扑处理。
- 客户端 HUD：动力（0–256）、姿态、航向、速度与高度信息。
- 座舱内外直升机音效（5 层循环声）；公开源码包不附带第三方音频资源，缺少本地 OGG 时自动静默。
- 武器无弹提示。
- 相机适配：第一/第三人称切换、俯仰限幅、Aeronautics Camera Sync 可选支持。
- 兼容空弹巢/导弹发射架检测；默认关闭结构保护开关。

## 依赖

| 模组 | 是否必需 | 版本 |
|---|---|---|
| NeoForge | 必需 | 21.1.x（开发构建 21.1.236） |
| Minecraft | 必需 | 1.21.1 |
| Create | 必需 | 6.0.x |
| Create: Aeronautics (`aeronautics_bundled`) | 必需 | 1.3.x |
| Sable | 必需 | 2.0.x |
| Create: Flight Control | 可选 | 0.5.x |
| Aeronautics Camera Sync | 可选 | 1.4.x |

## 构建

需要 JDK 21 与 Gradle；依赖声明见 `build.gradle`：

```bash
gradle build
```

本仓库只发布源码，不含构建产物或依赖 jar；编译好的模组包见对应 Release 资产。

## 许可

许可见 `LICENSE` 与 `LICENSE.md`。第三方模组（Create、Create: Aeronautics、Sable 等）归各自作者所有。
