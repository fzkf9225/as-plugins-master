# as-plugins-master

ArkLab **Android Studio 插件仓库**。各插件独立模块，后续新插件在此并列添加即可。

## 模块

| 模块 | 插件名 | 说明 |
|------|--------|------|
| `mvvm-templates` | ArkLab MVVM Templates | 原生 New → Activity / Fragment 模板（ViewBinding 优先，对齐 core-base 4.0 / `BaseViewModel<S>`） |

## 环境

- Android Studio **Rabbit 3 \| 2026.2.3 Patch 1**（build 262）
- 本机编译使用 Android Studio 自带 **JBR 25**（`gradle.properties` 已配置安装路径）
- `gradle.properties` 中 `androidStudioPath` 指向本机 AS 安装目录

## 构建

```bat
REM 构建全部插件
build-all.bat

REM 或只构建 MVVM 模板插件
cd mvvm-templates
build.bat
```

产物示例：

`mvvm-templates/build/distributions/mvvm-templates-2.1.0.zip`

## 安装

1. Settings → Plugins → 卸掉旧版（如有 `ArkLab MVVM Templates` / `ArkLab BaseActivity Templates`）
2. ⚙ → Install Plugin from Disk… → 选 zip
3. 重启 Android Studio

## 新增插件

1. 新建模块目录（如 `foo-plugin/`）
2. 在 `settings.gradle.kts` 中 `include(":foo-plugin")`
3. 参考 `mvvm-templates/build.gradle.kts` 配置 IntelliJ Platform 插件
4. 更新根目录 `build-all.bat` / 本 README

## `mvvm-templates` 模板列表（2.1）

对齐框架：**`BaseVb*` ViewBinding 轨** + **`BaseViewModel<S>`** + **单一 UiState**。  
生成代码仅为 **Kotlin**。模块需开启 `viewBinding = true`（可与 `dataBinding = true` 并存）。

默认 ViewModel 使用 `EmptyUiState`。页面有业务字段要画到界面时，在向导里勾选「生成同名 UiState」，会额外生成 `state` 包并让页面重写 `render()`。表单页本轮不提供该勾选。

仓库（Repository）仍按旧规则生成：网络 / Room / 表单 / 分页模板会一并生成对应仓库，本轮不提供「是否生成仓库」选项。

### 向导中的模板

| 菜单名 | 生成效果 |
|--------|----------|
| 空白 Activity（无网络仓库） | 只有标题栏和空白布局的 Activity，适合先搭页面骨架 |
| 空白 Fragment（无网络仓库） | 带 `newInstance` 的空白 Fragment |
| 网络请求 Activity | Activity + ViewModel + `BaseNetworkRepository`，适合详情 / 提交等单次请求 |
| 网络请求 Fragment | Fragment + ViewModel + 网络仓库 |
| 网络分页列表 Fragment | 下拉刷新、上拉加载的网络列表；列表数据走 `dataFlow` |
| 网络分页列表（含宿主 Activity） | 宿主 Activity 承载上面的网络分页 Fragment |
| 本地 Room Activity | 本地库读写骨架：Entity / Dao / `RoomDataRepository` |
| 本地 Room Fragment | Fragment 版 Room 读写骨架 |
| 本地 Room 分页列表 Fragment | 本地库分页列表，起始页默认 0 |
| 本地 Room 分页列表（含宿主 Activity） | 宿主 Activity 承载 Room 分页 Fragment |
| 表单提交页 | 滚动表单 + 底部提交按钮 + 网络仓库；不额外生成 UiState |

Room 模板**不生成** `@Database`：请把 Entity 加入现有 Database，配置 `ksp room-processor`，并用 Hilt 提供 Dao。

### 需要 DataBinding 时

模板**默认不生成** `<layout>`。若页面要用 `@{}` / `<variable>`：

1. 用模板生成后，将基类改为对应 DataBinding 轨基类
2. 给布局外包一层 `<layout>` + `<data>`
3. 如需 `getLayoutId()`，按 DataBinding 轨自行补回

### 相对 2.0 的主要变化（生成代码）

- 仅生成 Kotlin，向导去掉 Java 语言选项
- `BaseViewModel` 改为 `BaseViewModel<S>`，默认 `EmptyUiState.INITIAL`；勾选后改为本页 `XxxUiState`
- ViewModel 不再注入 `Application`
- 网络 / Room 分页 ViewModel 第三泛型为屏幕状态；列表仍走 `dataFlow`
- Room：`RoomObservedEntity` 位于 `core.db.annotation`，`RoomPagingQuery` 位于 `core.db.bean`
- 表单页保持 EmptyUiState，不提供 UiState 勾选
