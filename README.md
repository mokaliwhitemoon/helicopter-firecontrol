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

## 未来开发方向
调整一整套驾驶手感，更换部分函数， 以及实现逻辑。
适配航空学大冒险3(非官方称呼)
优化与完整螺旋桨套件
性能优化以及代码方面优化。
更多的武器设备和更多的cbc火炮提供。
适配其他mmod
努力提供不同的直升机以及通过部分方块来判断重型，中型，小型和轻型直升机。

## 许愿和适配
嗯，如果说你感兴趣的话，你可以去那边许个愿啥的，我看见了会尝试与作者沟通一下，然后适配。
当然，前提是人家乐意沟通。
第三方模组会根据情况来判断。
如果说你想加入开发团队的话，可以和我聊一聊。根据情况会判断，但是项目不大，加入意义很小。
还有源码，这些东西一般来说要基于我的模组做，附属的话可能需要提前做点适配，总之你或者您有这方面的想法，可以向我交流交流，我尽量根据情况给出最大的支持。

## 许可

本项目采用 **PolyForm Noncommercial License 1.0.0**（禁止商业用途）；完整条款见 [LICENSE.md](LICENSE.md)（官方文本：<https://polyformproject.org/licenses/noncommercial/1.0.0>）。第三方模组（Create、Create: Aeronautics、Sable 等）归各自作者所有。
