# MineCrpg

MineCrpg 是面向 Minecraft 1.21.1 / NeoForge 的 TRPG 框架，配套示例规则集为 `xteamy-ruleset`。

## 模块职责

- `MineCrpg`：规则集无关的运行时与扩展接口，负责角色数据、动作、回合、战斗生命周期、伤害管线、导航、持久化、网络同步、HUD 基础设施和客户端适配。
- `xteamy-ruleset`：具体规则和内容，负责属性定义、检定、动作内容、伤害公式、战斗规则、AI、世界时间策略、NPC 内容和 HUD 布局。

核心原则：规则集定义游戏规则，MineCrpg 决定规则如何运行。

## 开发环境

- Minecraft 1.21.1
- NeoForge 21.1.268
- Java 21
- Gradle Wrapper 9.2.1

## 构建

```powershell
.\gradlew.bat build --console=plain --no-daemon --offline
```

## 目录

- `src/main/java/com/mantodea/minecrpg/`：框架源码
- `xteamy-ruleset/src/main/java/com/mantodea/xteamy/ruleset/`：规则集源码
- `xteamy-ruleset/runs/client/ldlib2/assets/minecrpg/ui/`：待评审的 LDLib2 XML 界面
- `src/main/resources/` 与 `xteamy-ruleset/src/main/resources/`：模组元数据、语言文件、材质和 Mixin 配置

## 界面流程

新增 HUD 和界面先在 `xteamy-ruleset/runs/client/ldlib2/assets/minecrpg/ui/` 编写 LDLib2 XML，完成布局评审后再迁移为 Java 实现。
