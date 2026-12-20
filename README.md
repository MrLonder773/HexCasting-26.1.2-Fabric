# Hex Casting 26.1.2 (Fabric) — fork with fixes

This is a fork of [tongspoon512/HexCasting-26.1.2-Fabric](https://github.com/tongspoon512/HexCasting-26.1.2-Fabric), an unofficial port of Hex Casting 0.11.4 to Minecraft 26.1.2. It is not affiliated with or endorsed by the port's author. All credit for the port goes to tongspoon512 and for the original mod to its authors; this fork only adds the fixes listed below.

The `fixes-26.1.2` branch is the default branch. It is rebased on the port's version `0.11.4-122013`. The `main` branch is an unmodified copy of tongspoon512's repository and may lag behind it.

## What is fixed

| Fix | Where to install |
|---|---|
| Dedicated server crash (`NoClassDefFoundError: net/minecraft/client/gui/GlyphSource`) when a player draws an invalid pattern. Reported as issue #1 in tongspoon512's repository. | Server and client |
| Hex Book is empty on a dedicated server (`Unknown entity id` in `greatwork/directrix`). **Partial fix**, see below. Reported as issue #2 in tongspoon512's repository. | Client required, server optional |
| Wall scroll cannot be placed on a wall (the hitbox was too deep and `survives()` rejected it). | Server and client |
| Dull conjure particles (pigment spray): additive blending, no depth writes and linear atlas filtering restored, as in the original 1.20 mod. | Client only |

### Details and limits

- **Hex Book on a dedicated server.** `PatchouliUtils.getRecipe` reads recipes from the singleplayer server, which does not exist on a dedicated server. The fix makes the brainsweep page fall back to a villager so that the book compiles and its categories return. I did not verify how the brainsweep pages look, nor pages with ordinary crafting recipes, on a dedicated server. Sending recipes to the client over the network would be the full solution and is not done here.
- **Particles.** The pipeline is copied from the vanilla `TRANSLUCENT_PARTICLE` one with additive blending and no depth writes. A small client mixin on `QuadParticleRenderState.render` swaps in a linear sampler for these particles only. I checked the result in the game; I did not compare it side by side with the original mod. Colours are unchanged; the Soulglimmer pigment still derives its colours from the player's UUID.

## Requirements

Minimum versions are listed in the port's README below (Fabric section). I tested with Fabric Loader 0.20.1, Fabric API 0.155.5+26.1.2, Fabric Language Kotlin 1.14.2, Cloth Config API 26.1.154, Cardinal Components API 8.0.1 and Patchouli 26.1-94 (required: the mod does not load without it). The port author's addon mod [HexSpoon](https://github.com/tongspoon512/hexspoon) was installed in my setup; without it the world failed to create with `Can't find attribute hexcasting:feeble_mind` and I did not investigate why.

Do not put two Hex Casting jars into `mods` at the same time.

## Tested

Fabric loader 0.20.1, Minecraft 26.1.2, Java 25, singleplayer and a dedicated Fabric server with about 50 other mods. NeoForge was not tested; no NeoForge changes were made.

## Building

Fabric Loom requires Java 25:

```powershell
$env:JAVA_HOME = "path\to\jdk-25"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :Fabric:jar
```

The jar appears in `Fabric/build/libs/` (use the one without `sources` or `dev` in its name).

## Credits and licence

- Original mod: [FallingColors/HexMod](https://github.com/FallingColors/HexMod) by petrak@ (gamma-delta).
- Port: [tongspoon512](https://github.com/tongspoon512).
- Licence: MIT, copyright 2021 gamma-delta, see [LICENSE.txt](./LICENSE.txt) (kept unchanged).

Some of the changes in this fork were written with the help of an AI assistant (Claude). I reviewed them and tested them in the game.

---

_The rest of this file is the original README of the port._

# Hex Casting — Minecraft 26.1.2 / Fabric & NeoForge

**简体中文** | [English](./README.en.md)

Hex Casting 的 **Minecraft 26.1.2（Fabric / NeoForge 双平台）** 移植分支。原模组由 petrak@（gamma-delta）开发，是一个「在空中绘制图案来施法」的魔法模组，灵感来自 PSI。

本仓库基于上游 0.11.4 代码，把 1.20.1 时代的实现迁移到 26.1 的新 API 体系：官方名直出（无混淆、无 remap）、Java 25、渲染走 render state / submit 管线、网络走 payload 体系。`Common` 为共享实现，`Fabric` 与 `NeoForge` 各自只保留平台接线、mixin 与资源条件。

> **26.1.2 拆分说明**：所有非上游内容（HexDebug 剪接台、HexCassettes 磁带、MoreIotas、HexCreating、领域/生活等自有法术、探知透镜组、缓释锯、Hexcessible 施法界面、HexParse、自有配置项）已从本仓库移出，成为独立仓库 **[HexSpoon](https://github.com/tongspoon512/hexspoon)**（目录与本体并列：`../hexspoon`）。本 jar 现在只包含 HexCasting 上游内容，需要这些玩法请同时安装 HexSpoon。

> **个人移植项目声明**
>
> 本仓库是个人学习与存档用途的**非官方移植分支**，与 FallingColors、petrak@（gamma-delta）、object-Object 及 YukkuriC 均无隶属或合作关系，也不代表上述项目的质量与立场。
>
> - 这里的改动**不会提交给上游仓库**，也不建议把本仓库的问题反馈到上游 issue 区。
> - 上游项目本身请以各自官方仓库与文档为准；本仓库只保证「能在 26.1.2 上跑起来」。
> - 仅供个人存档与继续移植使用，并非官方发布版本。遇到问题时请附上完整日志。
> - 上游的 GitHub Actions 工作流（`build_docs.yml`、`pr.yml`）已从本仓库移除，本分支不使用上游 CI。

## 状态一览

| 项 | 状态 |
| --- | --- |
| Minecraft | 26.1.2（`fabric.loom.disableObfuscation=true`，源码名 = 官方名 = 线上名） |
| 加载器 | Fabric Loader ≥ 0.20.1；NeoForge ≥ 26.1.2.85 |
| Java | 25 |
| 构建 | `:Fabric:build`、`:Fabric:jar`、`:NeoForge:jar` 均通过，产出可安装 jar |
| 运行验证 | Fabric：已实机进入世界，施法、指南书与基础交互均已验证；NeoForge：客户端已启动至主菜单，模组/资源/mixin 加载正常（指南书改由 Patchouli 渲染后，两端均需安装 Patchouli ≥ 26.1-94） |
| Forge（1.20.1） | **已移除**；当前只维护 Fabric 与 NeoForge 两个平台 |

`Common` 为共享源码，`Fabric/build.gradle` 与 `NeoForge/build.gradle` 分别把它并入各自的 `compileJava`，因此 `Common` 不是独立的编译产物。`settings.gradle` 当前纳入 `Common`、`Fabric`、`NeoForge` 三个模块。

## NeoForge 平台移植

`NeoForge/` 与 `Fabric/` 平级，复用 `Common` 的 API、施法 VM、方块/物品/实体、客户端逻辑与资源，只补齐平台接线：

- **入口与注册**：[NeoForgeHexInitializer.kt](NeoForge/src/main/java/at/petrak/hexcasting/neoforge/NeoForgeHexInitializer.kt) 负责物品、方块、方块实体、图案、iota 类型、流体、创造模式页签与能力注册；客户端入口为 [NeoForgeClientSetup.kt](NeoForge/src/main/java/at/petrak/hexcasting/neoforge/client/NeoForgeClientSetup.kt)。
- **Kotlin 运行时**：使用**外部** Kotlin for Forge（≥ 6.5.0），不做 jar-in-jar；`neoforge.mods.toml` 将其声明为必需依赖，jar 内不再包含 `kotlin/` 类。
- **mixin 配置**：`hexplat.mixins.json`（Common 共享）、`hexcasting.neoforge.mixins.json`（Altiora 翅膀层、咒术粒子渲染顺序）。最后者不能命名为 `neoforge.mixins.json`，否则会与 NeoForge 内置配置同名冲突并在启动阶段报 `ModLoadingException`。
- **26.1 能力与事件**：物品模型属性、物品/方块 tint、鼠标滚轮、粒子等改用 NeoForge 公开事件，不再复制 Fabric 的客户端注入 mixin。

## 内联图案（Inline）

聊天、物品提示、物品名等界面文本可以直接写出图案，渲染时显示为真实的咒法图案图标，而不是文字。支持的写法（方向 + 角度签名，外层括号可以是 `{}`、`<>`、`[]`、`()`）：

```text
{west aqw}  <south qqqqq>  [east aqaa]  (north aw)
```

- 方向名大小写不敏感，允许 `_`（如 `north_east`）；`HexPattern` 前缀可省略；`\` 开头表示转义，按原文显示。
- 签名后可跟尺寸修饰符：`+` 表示 2 倍、`!` 表示 1.5 倍。
- 悬停会显示写入该图案的卷轴物品与图案名；点击复制 `HexPattern#toString` 文本。
- 卷轴、石板物品的图标上也会叠加对应图案预览。

实现要点（[interop/inline](Common/src/main/java/at/petrak/hexcasting/interop/inline)）：

1. **匹配**：[HexPatternMatcher](Common/src/main/java/at/petrak/hexcasting/interop/inline/HexPatternMatcher.java) 以正则解析上述文本，转换为 `HexPattern` 并包装成 `InlinePatternData`；`HexInterop` 在公共端注册数据类型，客户端注册匹配器与渲染器。
2. **图案放进字体描述**：26.1 的 `Style` 是定值类，Inline 原有的 style component 机制不可用。这里把图案编码进原版 `FontDescription.Resource` 的 id（`hexcasting:inline_pattern/<方向>/<签名>`，空签名记作 `_`），文本组件仍可由原版 codec 正常序列化并跨网络传输。
3. **占位符与字形**：匹配到的整段文字折叠为私有区占位符 `\uE000`，[MixinFontInline](Common/src/main/java/at/petrak/hexcasting/mixin/client/MixinFontInline.java) 拦截 `Font#getGlyphSource`，命中该 id 时返回按图案构建的 `GlyphSource`；绘制与测量走同一入口，因此 `StringSplitter` 计算宽度时也按图案实际宽度排版。
4. **文本入口**：[MixinGuiTextRenderStateInline](Common/src/main/java/at/petrak/hexcasting/mixin/client/MixinGuiTextRenderStateInline.java) 在 `GuiTextRenderState` 构造时改写文本序列，聊天、提示框、物品名等所有 GUI 文本都会先经过 [InlineTextProcessor](Common/src/main/java/at/petrak/hexcasting/interop/inline/InlineTextProcessor.java) 的合并与替换。
5. **物品叠加**：卷轴（小/中/大）与石板通过 `ItemOverlayRenderer` 挂载 [HexPatternOverlayRenderer](Common/src/main/java/at/petrak/hexcasting/interop/inline/HexPatternOverlayRenderer.java)，在图标上绘制图案。

限制：只处理 GUI 文本；告示牌、名字标签等世界空间文本不生效。Inline 的其余能力（物品/实体/头像匹配、叠加渲染等）未移植。

## 安装

### Fabric

1. 安装 Fabric Loader ≥ 0.20.1（对应 26.1.2）。
2. 把构建产物放入实例的 `mods/`：

   ```
   hexcasting-fabric-26.1.2-0.11.4.jar
   ```

3. 同时安装以下前置模组（缺失会直接报硬依赖错误）：

   | 模组 | 最低版本 | 说明 |
   | --- | --- | --- |
   | Fabric API | ≥ 0.155.3+26.1.2 | 26.1 起 mod id 为 `fabric-api`，旧 `fabric` 别名已不存在 |
   | Fabric Language Kotlin | ≥ 1.14.2+kotlin.2.4.21 | 运行时必需 |
   | Cardinal Components API | ≥ 8.0.1 | 需要 base / entity / item / block 等子模块 |
   | Cloth Config | ≥ 26.1.154 | 配置界面 |

   可选：ModMenu（提供配置入口）。

### NeoForge

1. 安装 NeoForge ≥ 26.1.2.85（对应 Minecraft 26.1.2）。
2. 把构建产物放入实例的 `mods/`：

   ```
   hexcasting-neoforge-26.1.2-0.11.4.jar
   ```

3. 同时安装以下前置模组：

   | 模组 | 最低版本 | 说明 |
   | --- | --- | --- |
   | Kotlin for Forge | ≥ 6.5.0 | **必需**；本 jar 不自带 Kotlin 运行时 |
   | Cloth Config | ≥ 26.1.154 | 配置界面 |


> 仓库内以源码形式内嵌了 Inline、Trinkets、Paucal 等依赖的桩件，**不要**再单独安装这些同名模组，否则会出现同名类冲突。**Patchouli 不再内嵌**：它是必需依赖，必须安装真实的 Patchouli（≥ 26.1-94，Fabric / NeoForge 对应版本），否则本模组不会加载。

## 构建

需要 JDK 25（`build.gradle` 中 `release = 25`、`jvmTarget = 25`）。

```bash
./gradlew :Fabric:build      # Fabric 完整构建，含 sources / javadoc jar
./gradlew :Fabric:jar        # Fabric 可安装 jar
./gradlew :NeoForge:jar      # NeoForge 可安装 jar
./gradlew :Fabric:clean      # 清理 Fabric 构建产物
```

产物：

```
Fabric/build/libs/hexcasting-fabric-26.1.2-0.11.4.jar
Fabric/build/libs/hexcasting-fabric-26.1.2-0.11.4-sources.jar
Fabric/build/libs/hexcasting-fabric-26.1.2-0.11.4-javadoc.jar
NeoForge/build/libs/hexcasting-neoforge-26.1.2-0.11.4.jar
```

NeoForge 默认使用本机实例中的 patched jar 进行离线编译，可用 `-PneoForgeLocalPatchedJar=...` 等属性覆盖（见 `gradle.properties`）；Create 集成默认读取实例 `mods/` 下的 Create Adapted jar，可用 `-PcreateNeoForgeJar=...` 覆盖，Kotlin for Forge 同理可用 `-PkotlinForForgeJar=...`。

开发期运行（需要图形环境）：

```bash
./gradlew :Fabric:runClient
./gradlew :Fabric:runServer
./gradlew :Fabric:runDatagen   # 输出到 Fabric/src/generated/resources
```

## 项目结构

```
Common/    平台无关代码：API、施法 VM、方块/物品/实体、数据生成、mixin、客户端 GUI
Fabric/    平台实现：入口、网络、CCA 组件、事件、interop、datagen 接线
NeoForge/  平台实现：入口、注册、网络、能力、事件、平台 mixin
           └─ at/petrak/hexcasting/neoforge/  入口、客户端初始化、mixin、xplat、存储
Forge/     旧 1.20.1 平台，已移除；当前仅维护 Fabric 与 NeoForge
doc/       原版文档源
```

## 26.1 移植要点

迁移过程中主要对齐了以下断裂点，方便后续继续维护：

- **网络**：`registerGlobalReceiver(Identifier, …)` 已移除，全部消息改走 `CustomPacketPayload` + `PayloadTypeRegistry.serverboundPlay()/clientboundPlay()`，由 `FabricPacketHandler` 统一注册 codec 与收发。
- **数据包目录**：26.1 起数据包目录改为单数（`recipe/`、`loot_table/`、`advancement/`），复数旧目录不会被加载。
- **属性**：所有属性查询/注入改用 `Holder<Attribute>`，`HexAttributes.holder(...)` 负责把裸 `Attribute` 桥接回注册表。
- **装备**：`Item.Properties.equipmentSlot(...)` 与 `ArmorMaterial` 旧体系被移除，改用 `equippable(EquipmentSlot)` 与 `net.minecraft.world.item.equipment.*`。
- **战利品**：`LootTableReference` → `NestedLootTable.lootTableReference`；`LootTable.functions` 由数组变为 `List`；服务端重载资源改用 `ReloadableServerResources.fullRegistries()`。
- **渲染**：`BakedModel`、`BlockRenderDispatcher`、`ItemColor`、`ItemProperties`、`LightTexture`、`PlayerRenderer` 等均已移除或改名，改为 render state + `SubmitNodeCollector` 管线（`AvatarRenderer`、`AltioraLayer` 等已重写）。GUI 元素必须提交 4 顶点一组的三角形并归一化绕序，否则会被固定 QUADS 索引缓冲与背面剔除吞掉。
- **GUI**：`Screen` 由 `render` 改为 `extractRenderState(GuiGraphicsExtractor, …)`；`GuiGraphicsExtractor` 提供 `fill`、`text`、`centeredText`、`blit`、`item`、`pose()` 等绘制入口。
- **输入**：`Screen` 的鼠标回调改为 `MouseButtonEvent` / `KeyEvent`，`GuiSpellcasting` 可嵌入其他界面。
- **CCA v8**：item component 形式的附加数据被删除，物品附加数据改为直接构造 adapter；`CardinalComponent` 读写走 `ValueInput` / `ValueOutput`。
- **Datagen**：配方/战利品构建器 codec 化，`RecipeBuilder` 不再有 `getResult()`，`RecipeProvider.buildRecipes()` 的可见性也变了。
- **NeoForge 流体**：26.1 的能力类型为 `ResourceHandler<FluidResource>`（`Capabilities.Fluid.BLOCK`），方块流体交互通过事务式 `insert` / `extract` 实现。
- **NeoForge 客户端**：物品模型属性改用 `RegisterRangeSelectItemModelPropertyEvent` / `RegisterConditionalItemModelPropertyEvent`，物品/方块 tint 改用 `RegisterColorHandlersEvent.ItemTintSources` / `BlockTintSources`，粒子与鼠标滚轮也有公开事件；只有 Altiora 翅膀层与粒子渲染顺序仍需 mixin。
- **NeoForge 资源条件**：26.1 只加载单数数据目录，条件改用 `neoforge:conditions`（配方扁平结构，战利品表用 `neoforge:value` 包装）。

## 已知限制

- **指南书**：由 Patchouli 渲染，已读进度、advancement 锁定、配方页与 `spotlight` 页均沿用 Patchouli 的行为；若某条配方在 26.1 移植中缺失（如 `amethyst_dust_packing`），对应页只显示文字不显示网格。
- **Patchouli**：26.1 已发布（`26.1-94`），为必需依赖；本仓库不再内嵌 Patchouli API 桩件。
- **Trinkets**：未移植，`dev/emi/trinkets` 为桩件，饰品渲染器是空实现（功能可用，视觉不显示）。
- **Pehkui**：Fabric 侧使用 [Pehkui Rebuilt](https://github.com/wuhenqiubai/Pehkui-Rebuilt)（mod id 仍为 `pehkui`，支持 26.1.2）；安装后自动启用缩放图案，未安装时不注册。
- **EMI / JEI**：保留编译期集成与插件入口；EMI 相关代码基于内嵌桩件，NeoForge 侧只接入了 JEI 的 common API。
- **渲染保真度**：26.1 渲染管线重写后，部分特效（画笔、光效、饰品/鞘翅覆盖层等）是按新管线近似实现的，与原版观感可能有差异。
- **验证程度**：Fabric 构建与基础实机流程已通过；NeoForge 已启动到主菜单并确认模组 / 资源 / mixin 加载正常，进入世界后的玩法回归与专用服务器测试仍待补做；启动阶段的问题请附日志。

## 玩法与文档

- 原版在线手册：https://hexcasting.hexxy.media/
- 项目架构与源码导航：[hexparse/项目架构表.md](hexparse/项目架构表.md)
- 更新日志：见 [CHANGELOG.md](./CHANGELOG.md)
- 贡献指南：见 [CONTRIBUTING.md](./CONTRIBUTING.md)

## 致谢与许可

- 原项目：[FallingColors/HexMod](https://github.com/FallingColors/HexMod)，作者 petrak@（gamma-delta）
- 本移植分支遵循原项目许可：[MIT](./LICENSE.txt)
