package com.casic.otitan.templates.room

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import com.casic.otitan.templates.common.FileHeader
import com.casic.otitan.templates.common.Layouts
import com.casic.otitan.templates.common.ModuleContext
import com.casic.otitan.templates.common.Naming
import com.casic.otitan.templates.common.registerActivity
import java.io.File

fun RecipeExecutor.roomActivityRecipe(
    moduleData: ModuleTemplateData,
    activityClass: String,
    layoutName: String,
    activityTitle: String,
    packageName: String,
) {
    generateRoomCrudStack(
        ctx = ModuleContext(moduleData, packageName),
        feature = Naming.featureFromActivity(activityClass),
        pageClass = activityClass,
        layoutName = layoutName,
        pageTitle = activityTitle,
        isActivity = true,
    )
}

fun RecipeExecutor.roomFragmentRecipe(
    moduleData: ModuleTemplateData,
    fragmentClass: String,
    layoutName: String,
    packageName: String,
) {
    generateRoomCrudStack(
        ctx = ModuleContext(moduleData, packageName),
        feature = Naming.featureFromFragment(fragmentClass),
        pageClass = fragmentClass,
        layoutName = layoutName,
        pageTitle = fragmentClass,
        isActivity = false,
    )
}

private fun RecipeExecutor.generateRoomCrudStack(
    ctx: ModuleContext,
    feature: String,
    pageClass: String,
    layoutName: String,
    pageTitle: String,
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
    val ktHeader = FileHeader.kotlin()

    listOf(
        if (isActivity) "activity" else "fragment",
        "viewmodel",
        "repository",
        "bean",
        "database",
    ).forEach { createDirectory(ctx.dir(it)) }

    val pageFile = File(ctx.dir(if (isActivity) "activity" else "fragment"), "$pageClass.kt")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.kt")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.kt")
    val entityFile = File(ctx.dir("bean"), "$entityClass.kt")
    val daoFile = File(ctx.dir("database"), "$daoClass.kt")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    save(
        """
package $beanPackage

import androidx.room.Entity
import com.casic.otitan.common.bean.BaseDaoBean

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
import com.casic.otitan.common.annotation.RoomObservedEntity
import $beanPackage.$entityClass

$ktHeader
/**
 * 接入步骤：
 * 1. 模块依赖 common / core-db，并 ksp room-processor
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

import com.casic.otitan.core.db.RoomDataRepository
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

    save(
        """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import com.casic.otitan.common.base.BaseViewModel
import com.casic.otitan.core.bean.RequestOptions
import $beanPackage.$entityClass
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    application: Application,
    private val repository: $repositoryClass,
) : BaseViewModel(application) {

    fun loadAll() {
        launchRequest(
            options = RequestOptions.cancellable(),
            flow = { repository.findAll() },
        ) { list ->
            // TODO: 绑定到 LiveData / 界面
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

    if (isActivity) {
        save(
            """
package $pagePackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import com.casic.otitan.common.base.BaseActivity

$ktHeader
@AndroidEntryPoint
class $pageClass : BaseActivity<$viewModelClass, $bindingClass>() {

    override fun getLayoutId(): Int = R.layout.$layoutName

    override fun setTitleBar(): String = "$pageTitle"

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
        // 示例：mViewModel.loadAll()
    }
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
import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import com.casic.otitan.common.base.BaseFragment

$ktHeader
@AndroidEntryPoint
class $pageClass : BaseFragment<$viewModelClass, $bindingClass>() {

    companion object {
        @JvmStatic
        fun newInstance(): $pageClass {
            val args = Bundle()
            return $pageClass().apply { arguments = args }
        }
    }

    override fun getLayoutId(): Int = R.layout.$layoutName

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
        // 示例：mViewModel.loadAll()
    }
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
    open(pageFile)
    open(layoutFile)
}
