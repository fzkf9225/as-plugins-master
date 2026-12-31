package io.coderf.arklab.templates.room

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import io.coderf.arklab.templates.common.FileHeader
import io.coderf.arklab.templates.common.Layouts
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.ScreenStateSpec
import io.coderf.arklab.templates.common.registerActivity
import io.coderf.arklab.templates.common.renderImportsKt
import io.coderf.arklab.templates.common.renderOverrideKt
import io.coderf.arklab.templates.common.saveScreenUiState
import java.io.File

fun RecipeExecutor.roomActivityRecipe(
    moduleData: ModuleTemplateData,
    activityClass: String,
    layoutName: String,
    activityTitle: String,
    packageName: String,
    generateUiState: Boolean,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromActivity(activityClass)
    generateRoomCrudStack(
        ctx = ctx,
        feature = feature,
        pageClass = activityClass,
        layoutName = layoutName,
        pageTitle = activityTitle,
        generateUiState = generateUiState,
        isActivity = true,
    )
}

fun RecipeExecutor.roomFragmentRecipe(
    moduleData: ModuleTemplateData,
    fragmentClass: String,
    layoutName: String,
    packageName: String,
    generateUiState: Boolean,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromFragment(fragmentClass)
    generateRoomCrudStack(
        ctx = ctx,
        feature = feature,
        pageClass = fragmentClass,
        layoutName = layoutName,
        pageTitle = feature,
        generateUiState = generateUiState,
        isActivity = false,
    )
}

private fun RecipeExecutor.generateRoomCrudStack(
    ctx: ModuleContext,
    feature: String,
    pageClass: String,
    layoutName: String,
    pageTitle: String,
    generateUiState: Boolean,
    isActivity: Boolean,
) {
    val viewModelClass = "${feature}ViewModel"
    val repositoryClass = "${feature}Repository"
    val entityClass = feature
    val daoClass = "${feature}Dao"
    val bridgeClass = "${feature}DaoRawQueryBridge"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val pagePackage = if (isActivity) ctx.pkg("activity") else ctx.pkg("fragment")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val beanPackage = ctx.pkg("bean")
    val daoPackage = ctx.pkg("database")
    val statePackage = ctx.pkg("state")
    val spec = ScreenStateSpec(generateUiState, feature, statePackage)
    val ktHeader = FileHeader.kotlin()

    listOf(
        if (isActivity) "activity" else "fragment",
        "viewmodel",
        "repository",
        "bean",
        "database",
    ).forEach { createDirectory(ctx.dir(it)) }
    if (generateUiState) createDirectory(ctx.dir("state"))

    val pageFile = File(ctx.dir(if (isActivity) "activity" else "fragment"), "$pageClass.kt")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.kt")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.kt")
    val entityFile = File(ctx.dir("bean"), "$entityClass.kt")
    val daoFile = File(ctx.dir("database"), "$daoClass.kt")
    val stateFile = File(ctx.dir("state"), "${spec.uiStateClass}.kt")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    save(
        """
package $beanPackage

import androidx.room.Entity
import io.coderf.arklab.common.bean.BaseDaoBean

$ktHeader
@Entity(ignoredColumns = ["mCallbacks"])
class $entityClass : BaseDaoBean() {
    // 在此添加业务字段（@ColumnInfo）
}
""".trimIndent() + "\n",
        entityFile,
    )

    save(
        """
package $daoPackage

import androidx.room.Dao
import io.coderf.arklab.core.db.annotation.RoomObservedEntity
import $beanPackage.$entityClass

$ktHeader
/**
 * 接入步骤：
 * 1. 模块依赖 core-db，并 ksp room-processor
 * 2. Sync 后由 KSP 生成 $bridgeClass
 * 3. 将 $entityClass 加入现有 @Database(entities = …)
 * 4. Hilt / 手工提供 $daoClass（从 Database 取）
 */
@Dao
@RoomObservedEntity($entityClass::class)
abstract class $daoClass : $bridgeClass() {

    override fun getTableName(): String = $entityClass::class.java.simpleName
}
""".trimIndent() + "\n",
        daoFile,
    )

    save(
        """
package $repositoryPackage

import io.coderf.arklab.core.db.RoomDataRepository
import $beanPackage.$entityClass
import $daoPackage.$daoClass
import javax.inject.Inject

$ktHeader
class $repositoryClass @Inject constructor(
    dao: $daoClass,
) : RoomDataRepository<$entityClass, $daoClass>(dao)
""".trimIndent() + "\n",
        repositoryFile,
    )

    val listHint =
        if (generateUiState) {
            """
            // 示例：updateState { it.copy(/* 写入本页字段 */) }
""".trimIndent()
        } else {
            """
            // TODO: 绑定到界面，或勾选生成同名 UiState 后写入本页状态
""".trimIndent()
        }

    save(
        """
package $viewModelPackage

import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseViewModel
${spec.viewModelImport}
import io.coderf.arklab.core.bean.RequestOptions
import $beanPackage.$entityClass
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    private val repository: $repositoryClass,
) : BaseViewModel<${spec.viewModelType}>(${spec.initialStateExpr}) {

    fun loadAll() {
        launchRequest(
            options = RequestOptions.cancellable(),
            flow = { repository.findAll() },
        ) { list ->
            $listHint
        }
    }

    fun upsert(entity: $entityClass) {
        launchRequest(
            options = RequestOptions.cancellable(),
            flow = { repository.upsert(entity) },
        ) {
        }
    }
}
""".trimIndent() + "\n",
        viewModelFile,
    )

    saveScreenUiState(stateFile, spec, ktHeader)

    if (isActivity) {
        save(
            """
package $pagePackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbActivity
${renderImportsKt(spec, statePackage)}

$ktHeader
@AndroidEntryPoint
class $pageClass : BaseVbActivity<$viewModelClass, $bindingClass>() {

    override fun setTitleBar(): String = "$pageTitle"

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
        // 示例：mViewModel.loadAll()
    }
${renderOverrideKt(spec)}
}
""".trimIndent() + "\n",
            pageFile,
        )
    } else {
        save(
            """
package $pagePackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbFragment
${renderImportsKt(spec, statePackage)}

$ktHeader
@AndroidEntryPoint
class $pageClass : BaseVbFragment<$viewModelClass, $bindingClass>() {

    companion object {
        @JvmStatic
        fun newInstance(): $pageClass {
            val args = Bundle()
            return $pageClass().apply { arguments = args }
        }
    }

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
        // 示例：mViewModel.loadAll()
    }
${renderOverrideKt(spec)}
}
""".trimIndent() + "\n",
            pageFile,
        )
    }

    save(Layouts.blankFrame(), layoutFile)

    if (isActivity) {
        registerActivity(ctx.manifestOut, "$pagePackage.$pageClass")
    }

    open(entityFile)
    open(daoFile)
    open(repositoryFile)
    open(viewModelFile)
    if (generateUiState) open(stateFile)
    open(pageFile)
    open(layoutFile)
}
