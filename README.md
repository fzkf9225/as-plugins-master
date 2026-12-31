# as-plugins-master

Android Studio 插件仓库。两套框架已经拆开，各用独立插件，不要混装生成。

## 模块

| 模块 | 插件名 | 对应框架 |
|------|--------|----------|
| `mvvm-templates` | ArkLab MVVM Templates | `mvvm-component-master`（ArkLab，ViewBinding + `BaseViewModel<S>`） |
| `otitan-templates` | Otitan MVVM Templates | `android-architecture-master`（DataBinding + `BaseViewModel`） |

## 环境

- Android Studio **Rabbit 3 \| 2026.2.3 Patch 1**（build 262）
- 本机编译使用 Android Studio 自带 **JBR 25**（`gradle.properties` 已配置安装路径）
- `gradle.properties` 中 `androidStudioPath` 指向本机 AS 安装目录

## 构建

```bat
REM 构建全部插件
build-all.bat

REM 只构建 ArkLab 模板
cd mvvm-templates
build.bat

REM 只构建架构 / Otitan 模板
cd otitan-templates
build.bat
```

产物示例：

- `mvvm-templates/build/distributions/mvvm-templates-2.1.0.zip`
- `otitan-templates/build/distributions/otitan-templates-1.0.0.zip`

## 安装

1. Settings → Plugins → 卸掉旧版共用插件（如有 `ArkLab MVVM Templates` / `ArkLab BaseActivity Templates`）
2. 按当前工程安装对应 zip：ArkLab 工程装 ArkLab 插件，architecture 工程装 Otitan 插件。两套可以同时装着，向导里靠「ArkLab｜」「架构｜」前缀区分。
3. ⚙ → Install Plugin from Disk… → 选 zip
4. 重启 Android Studio

## 新增插件

1. 新建模块目录（如 `foo-plugin/`）
2. 在 `settings.gradle.kts` 中 `include(":foo-plugin")`
3. 参考现有模块的 `build.gradle.kts` 配置 IntelliJ Platform 插件
4. 更新根目录 `build-all.bat` / 本 README

## `mvvm-templates`（ArkLab 2.1）

对齐框架：**`BaseVb*` ViewBinding 轨** + **`BaseViewModel<S>`** + **单一 UiState**。  
生成代码仅为 **Kotlin**。模块需开启 `viewBinding = true`。

默认 ViewModel 使用 `EmptyUiState`。页面有业务字段要画到界面时，勾选「生成同名 UiState」。表单页不提供该勾选。

网络 / Room / 表单 / 分页模板会一并生成对应仓库。

| 菜单名 | 生成效果 |
|--------|----------|
| ArkLab｜空白 Activity（无网络仓库） | 只有标题栏和空白布局的 Activity |
| ArkLab｜空白 Fragment（无网络仓库） | 带 `newInstance` 的空白 Fragment |
| ArkLab｜网络请求 Activity / Fragment | 页面 + ViewModel + `BaseNetworkRepository` |
| ArkLab｜网络分页列表 | 下拉刷新、上拉加载；列表走 `dataFlow` |
| ArkLab｜本地 Room Activity / Fragment | Entity / Dao / `RoomDataRepository` |
| ArkLab｜本地 Room 分页列表 | 本地库分页，起始页默认 0 |
| ArkLab｜表单提交页 | 滚动表单 + 底部提交按钮 + 网络仓库 |

## `otitan-templates`（架构 1.0）

对齐框架：**DataBinding 轨** `BaseActivity` / `BaseFragment` + 无泛型 `BaseViewModel(Application)` + `RequestUi`。  
生成代码仅为 **Kotlin**。模块需开启 `dataBinding = true`。布局会自动包 `<layout>`。

| 菜单名 | 生成效果 |
|--------|----------|
| 架构｜空白 Activity（无网络仓库） | 只有标题栏和空白 DataBinding 布局的 Activity |
| 架构｜空白 Fragment（无网络仓库） | 带 `newInstance` 的空白 Fragment |
| 架构｜网络请求 Activity / Fragment | 页面 + ViewModel + `BaseNetworkRepository` |
| 架构｜网络分页列表 | `BaseSmartPagingFragment` + `NetworkFlowPagingViewModel` |
| 架构｜本地 Room Activity / Fragment | Entity / Dao / `RoomDataRepository` |
| 架构｜本地 Room 分页列表 | 本地库分页，起始页默认 0 |
| 架构｜表单提交页 | 滚动表单 + CornerButton + 网络仓库 |

Room 模板都不生成 `@Database`：请把 Entity 加入现有 Database，配置 `ksp room-processor`，并用 Hilt 提供 Dao。
