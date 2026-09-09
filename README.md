# as-plugins-master

ArkLab **Android Studio 插件仓库**。各插件独立模块，后续新插件在此并列添加即可。

## 模块

| 模块 | 插件名 | 说明 |
|------|--------|------|
| `mvvm-templates` | ArkLab MVVM Templates | 原生 New → Activity / Fragment 模板（新版 Network / Paging + 旧版 RepositoryImpl） |

## 环境

- Android Studio **Quail 3 \| 2026.1.3**（build 261）
- 本机 JDK **21**（编译用；`gradle.properties` 已配置安装路径）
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

`mvvm-templates/build/distributions/mvvm-templates-1.4.0.zip`

## 安装

1. Settings → Plugins → 卸掉旧版（如有 `ArkLab BaseActivity Templates`）
2. ⚙ → Install Plugin from Disk… → 选 zip
3. 重启 Android Studio

## 新增插件

1. 新建模块目录（如 `foo-plugin/`）
2. 在 `settings.gradle.kts` 中 `include(":foo-plugin")`
3. 参考 `mvvm-templates/build.gradle.kts` 配置 IntelliJ Platform 插件
4. 更新根目录 `build-all.bat` / 本 README

## `mvvm-templates` 模板列表

菜单名带 **新版 / 旧版** 以区分网络栈。新项目优先用新版（Kotlin / Flow）。

### 新版（BaseNetworkRepository / NetworkPagingRepository / NetworkFlowPagingViewModel）

| 菜单名 | 生成内容 |
|--------|----------|
| Network Activity 空白页（新版 BaseNetworkRepository） | Activity + ViewModel + BaseNetworkRepository（可选 Kotlin / Java，不混用） |
| Network Fragment 空白页（新版 BaseNetworkRepository） | Fragment（含 `newInstance`）+ ViewModel + BaseNetworkRepository（可选 Kotlin / Java） |
| NetworkPaging Fragment（新版 Flow / NetworkPagingRepository） | **仅 Kotlin**：Fragment + Adapter + Bean + Query + NetworkFlowPagingViewModel + NetworkPagingRepository |
| NetworkPaging Activity+Fragment（新版 Flow / NetworkPagingRepository） | **仅 Kotlin**：Host Activity + NetworkPaging 全套 |
| 表单 Activity（新版 BaseNetworkRepository） | Activity + ScrollView 骨架 + CornerButton + BaseNetworkRepository（可选 Kotlin / Java） |

### 旧版（RepositoryImpl / PagingRepositoryImpl / BaseRepository）

| 菜单名 | 生成内容 |
|--------|----------|
| BaseActivity 空白页（无网络仓库） | Activity + ViewModel（`createRepository` 返回 null）+ 空白布局 |
| BaseFragment 空白页（无网络仓库） | Fragment（含 `newInstance`）+ ViewModel + 空白布局 |
| SmartPaging Fragment（旧版 Rx / PagingRepositoryImpl） | Fragment + Adapter + item XML + Bean + PagingViewModel + PagingRepositoryImpl（LiveData） |
| SmartFlowPaging Fragment（旧版 Flow / PagingFlowRepositoryImpl） | 同上（FlowPagingViewModel / PagingFlowRepositoryImpl） |
| BaseRecyclerView Fragment（旧版 BaseRepository） | Fragment + Adapter + item XML + Bean + ViewModel + BaseRepository |
| SmartPaging Activity+Fragment（旧版 Rx / PagingRepositoryImpl） | Host Activity + SmartPaging 全套 |
| SmartFlowPaging Activity+Fragment（旧版 Flow / PagingFlowRepositoryImpl） | 同上（Flow） |
| BaseRecyclerView Activity+Fragment（旧版 BaseRepository） | 同上（RecyclerView） |
| 表单 Activity（旧版 BaseRepository） | Activity + ScrollView 骨架 + CornerButton「提交」+ ViewModel + BaseRepository |
