# as-plugins-master

ArkLab **Android Studio 插件仓库**。各插件独立模块，后续新插件在此并列添加即可。

## 模块

| 模块 | 插件名 | 说明 |
|------|--------|------|
| `mvvm-templates` | ArkLab MVVM Templates | 原生 New → Activity / Fragment 模板（ViewBinding 优先，对齐 core-base 2.2+ / BaseViewModel 2.x） |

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

`mvvm-templates/build/distributions/mvvm-templates-2.0.0.zip`

## 安装

1. Settings → Plugins → 卸掉旧版（如有 `ArkLab MVVM Templates` / `ArkLab BaseActivity Templates`）
2. ⚙ → Install Plugin from Disk… → 选 zip
3. 重启 Android Studio

## 新增插件

1. 新建模块目录（如 `foo-plugin/`）
2. 在 `settings.gradle.kts` 中 `include(":foo-plugin")`
3. 参考 `mvvm-templates/build.gradle.kts` 配置 IntelliJ Platform 插件
4. 更新根目录 `build-all.bat` / 本 README

## `mvvm-templates` 模板列表（2.0）

对齐框架：**`BaseVb*` ViewBinding 轨** + **无泛型 `BaseViewModel`** + **构造注入仓库**。  
模块需开启 `viewBinding = true`（可与 `dataBinding = true` 并存）。

### ViewBinding 优先

| 菜单名 | 生成内容 |
|--------|----------|
| BaseVbActivity 空白页（ViewBinding） | `BaseVbActivity` + Hilt `BaseViewModel` + 普通 XML |
| BaseVbFragment 空白页（ViewBinding） | `BaseVbFragment`（含 `newInstance`）+ ViewModel + 普通 XML |
| Network Activity 空白页（BaseVb + BaseNetworkRepository） | Activity + ViewModel（注入仓库）+ `BaseNetworkRepository` |
| Network Fragment 空白页（BaseVb + BaseNetworkRepository） | Fragment + ViewModel + Repository |
| NetworkPaging Fragment（Flow / BaseVbPagingAdapter） | **仅 Kotlin**：`BaseSmartPagingFragment` + `NetworkFlowPagingViewModel` + `BaseVbPagingAdapter` |
| NetworkPaging Activity+Fragment（Flow / BaseVb） | **仅 Kotlin**：Host `BaseVbActivity` + NetworkPaging 全套 |
| Room Activity 空白页（BaseVb + RoomDataRepository） | Activity + ViewModel + `RoomDataRepository` + Entity/Dao 骨架 |
| Room Fragment 空白页（BaseVb + RoomDataRepository） | Fragment + ViewModel + Repository + Entity/Dao |
| RoomPaging Fragment（Flow / RoomFlowPagingViewModel） | **仅 Kotlin**：Room 分页列表（起始页默认 0） |
| RoomPaging Activity+Fragment（Flow / BaseVb） | **仅 Kotlin**：Host + RoomPaging 全套 |
| 表单 Activity（BaseVb + BaseNetworkRepository） | 表单骨架 + CornerButton + Network 仓库 |

Room 模板**不生成** `@Database`：请把 Entity 加入现有 Database，配置 `ksp room-processor`，并用 Hilt 提供 Dao。

### 需要 DataBinding 时

模板**默认不生成** `<layout>`。若页面要用 `@{}` / `<variable>`：

1. 用模板生成后，将基类改为 `BaseActivity` / `BaseFragment`（或对应 DataBinding Adapter）
2. 给布局外包一层 `<layout>` + `<data>`
3. 如需 `getLayoutId()`，按 DataBinding 轨自行补回

### 相对 1.x 的破坏点（生成代码）

- 页面默认 `BaseVbActivity` / `BaseVbFragment`，不再默认 `BaseActivity` / `BaseFragment`
- `BaseViewModel` 无 Repository 泛型，无 `createRepository()`
- 网络仓库构造注入；`NetworkFlowPagingViewModel<T, Q>(application, repository)`
- `BaseSmartPagingFragment<VM, T>` 已去掉壳 Binding 泛型
- 已移除旧版 Rx SmartPaging / BaseRepository / BaseRecyclerViewFragment 模板（框架侧对应 API 已废弃或删除）
