package com.casic.otitan.templates.roompaging

import com.android.tools.idea.wizard.template.RecipeExecutor
import com.casic.otitan.templates.common.FileHeader
import com.casic.otitan.templates.common.Layouts
import com.casic.otitan.templates.common.ModuleContext
import com.casic.otitan.templates.common.Naming
import com.casic.otitan.templates.common.registerActivity
import java.io.File

data class RoomPagingNames(
    val feature: String,
    val fragmentClass: String = "${feature}Fragment",
    val activityClass: String = "${feature}Activity",
    val viewModelClass: String = "${feature}ViewModel",
    val repositoryClass: String = "${feature}Repository",
    val adapterClass: String = "${feature}Adapter",
    val entityClass: String = feature,
    val daoClass: String = "${feature}Dao",
    val bridgeClass: String = "${feature}DaoRawQueryBridge",
    val itemLayout: String = "item_${Naming.toSnake(feature)}",
    val activityLayout: String = "activity_${Naming.toSnake(feature)}",
    val navGraph: String = "${Naming.toSnake(feature)}_navigation",
    val fragmentContainerId: String = "${Naming.toSnake(feature)}_fragment_view",
    val navFragmentId: String = "${Naming.toSnake(feature)}_page",
)

fun RecipeExecutor.generateRoomPagingStack(
    ctx: ModuleContext,
    names: RoomPagingNames,
    includeActivity: Boolean,
    activityTitle: String,
) {
    val ktHeader = FileHeader.kotlin()
    val fragmentPackage = ctx.pkg("fragment")
    val activityPackage = ctx.pkg("activity")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val adapterPackage = ctx.pkg("adapter")
    val beanPackage = ctx.pkg("bean")
    val daoPackage = ctx.pkg("database")
    val itemBinding = Naming.layoutToBindingClass(names.itemLayout)
    val activityBinding = Naming.layoutToBindingClass(names.activityLayout)

    listOf("fragment", "viewmodel", "repository", "adapter", "bean", "database").forEach {
        createDirectory(ctx.dir(it))
    }
    if (includeActivity) createDirectory(ctx.dir("activity"))
    createDirectory(File(ctx.resOut, "layout"))
    createDirectory(File(ctx.resOut, "navigation"))

    val entityFile = File(ctx.dir("bean"), "${names.entityClass}.kt")
    save(
        """
package $beanPackage

import androidx.room.Entity
import com.casic.otitan.common.bean.BaseDaoBean

$ktHeader
@Entity(ignoredColumns = ["mCallbacks"])
class ${names.entityClass} : BaseDaoBean() {
    // 在此添加业务字段（@ColumnInfo）
}
""".trimIndent() + "\n",
        entityFile,
    )

    val daoFile = File(ctx.dir("database"), "${names.daoClass}.kt")
    save(
        """
package $daoPackage

import androidx.room.Dao
import com.casic.otitan.common.annotation.RoomObservedEntity
import $beanPackage.${names.entityClass}

$ktHeader
/**
 * 接入步骤：
 * 1. 模块依赖 common / core-db，并 ksp room-processor
 * 2. Sync 后由 KSP 生成 ${names.bridgeClass}
 * 3. 将 ${names.entityClass} 加入现有 @Database(entities = …)
 * 4. Hilt / 手工提供 ${names.daoClass}
 */
@Dao
@RoomObservedEntity(${names.entityClass}::class)
abstract class ${names.daoClass} : ${names.bridgeClass}() {

    override fun getTableName(): String = ${names.entityClass}::class.java.simpleName
}
""".trimIndent() + "\n",
        daoFile,
    )

    val itemLayoutFile = File(ctx.resOut, "layout${File.separator}${names.itemLayout}.xml")
    save(Layouts.blankItemFrame(), itemLayoutFile)

    val adapterFile = File(ctx.dir("adapter"), "${names.adapterClass}.kt")
    save(
        """
package $adapterPackage

import androidx.recyclerview.widget.DiffUtil
import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$itemBinding
import $beanPackage.${names.entityClass}
import com.casic.otitan.common.base.BasePagingAdapter
import com.casic.otitan.common.base.BaseViewHolder

$ktHeader
class ${names.adapterClass} :
    BasePagingAdapter<${names.entityClass}, $itemBinding>(DIFF) {

    override fun onBindHolder(
        holder: BaseViewHolder<$itemBinding>,
        item: ${names.entityClass}?,
        pos: Int,
    ) {
        if (item == null) return
        // 示例：holder.binding.tvName.text = …
    }

    override fun getLayoutId(): Int = R.layout.${names.itemLayout}

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<${names.entityClass}>() {
            override fun areItemsTheSame(
                oldItem: ${names.entityClass},
                newItem: ${names.entityClass},
            ): Boolean = oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: ${names.entityClass},
                newItem: ${names.entityClass},
            ): Boolean = oldItem.id == newItem.id
        }
    }
}
""".trimIndent() + "\n",
        adapterFile,
    )

    val repositoryFile = File(ctx.dir("repository"), "${names.repositoryClass}.kt")
    save(
        """
package $repositoryPackage

import com.casic.otitan.core.bean.RoomPagingQuery
import com.casic.otitan.core.db.RoomPagingRepository
import $beanPackage.${names.entityClass}
import $daoPackage.${names.daoClass}
import javax.inject.Inject

$ktHeader
class ${names.repositoryClass} @Inject constructor(
    dao: ${names.daoClass},
) : RoomPagingRepository<${names.entityClass}, ${names.daoClass}, RoomPagingQuery>(dao)
""".trimIndent() + "\n",
        repositoryFile,
    )

    val viewModelFile = File(ctx.dir("viewmodel"), "${names.viewModelClass}.kt")
    save(
        """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import com.casic.otitan.core.bean.RequestOptions
import com.casic.otitan.core.bean.RoomPagingQuery
import com.casic.otitan.core.db.RoomFlowPagingViewModel
import $beanPackage.${names.entityClass}
import $repositoryPackage.${names.repositoryClass}
import javax.inject.Inject

$ktHeader
@HiltViewModel
class ${names.viewModelClass} @Inject constructor(
    application: Application,
    repository: ${names.repositoryClass},
) : RoomFlowPagingViewModel<${names.entityClass}, RoomPagingQuery>(
    application,
    repository,
) {

    override fun createPagingQuery(): RoomPagingQuery = RoomPagingQuery().apply {
        // keywordsKey = mutableSetOf("name")
        orderBy = "id"
    }

    fun deleteItem(entity: ${names.entityClass}, onDone: () -> Unit = {}) {
        launchRequest(
            options = RequestOptions.cancellable(),
            flow = { pagingRepository.delete(entity) },
        ) {
            onDone()
        }
    }
}
""".trimIndent() + "\n",
        viewModelFile,
    )

    val fragmentFile = File(ctx.dir("fragment"), "${names.fragmentClass}.kt")
    save(
        """
package $fragmentPackage

import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import com.casic.otitan.common.base.BaseSmartPagingFragment
import com.casic.otitan.common.databinding.BaseSmartPagingBinding
import $adapterPackage.${names.adapterClass}
import $beanPackage.${names.entityClass}
import $viewModelPackage.${names.viewModelClass}
import kotlinx.coroutines.launch

$ktHeader
@AndroidEntryPoint
class ${names.fragmentClass} :
    BaseSmartPagingFragment<${names.viewModelClass}, BaseSmartPagingBinding, ${names.entityClass}>() {

    override fun getRecyclerAdapter() = ${names.adapterClass}()

    override fun initData(bundle: Bundle?) {
        super.initData(bundle)
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                mViewModel.dataFlow.collect { pagingData ->
                    adapter.submitData(viewLifecycleOwner.lifecycle, pagingData)
                }
            }
        }
    }
}
""".trimIndent() + "\n",
        fragmentFile,
    )

    if (includeActivity) {
        val activityFile = File(ctx.dir("activity"), "${names.activityClass}.kt")
        val activityLayoutFile = File(ctx.resOut, "layout${File.separator}${names.activityLayout}.xml")
        val navFile = File(ctx.resOut, "navigation${File.separator}${names.navGraph}.xml")

        save(
            """
package $activityPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$activityBinding
import com.casic.otitan.common.base.BaseActivity
import com.casic.otitan.common.viewmodel.EmptyViewModel

$ktHeader
@AndroidEntryPoint
class ${names.activityClass} : BaseActivity<EmptyViewModel, $activityBinding>() {

    override fun getLayoutId(): Int = R.layout.${names.activityLayout}

    override fun setTitleBar(): String = "$activityTitle"

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
    }
}
""".trimIndent() + "\n",
            activityFile,
        )

        save(
            Layouts.navHostActivity(
                fragmentContainerId = names.fragmentContainerId,
                navGraph = names.navGraph,
                activityClass = names.activityClass,
            ),
            activityLayoutFile,
        )

        save(
            Layouts.navGraph(
                navGraphId = names.navGraph,
                navFragmentId = names.navFragmentId,
                fragmentFqn = "$fragmentPackage.${names.fragmentClass}",
                label = names.feature,
                toolsLayout = "base_smart_paging",
            ),
            navFile,
        )

        registerActivity(ctx.manifestOut, "$activityPackage.${names.activityClass}")
        open(activityFile)
        open(activityLayoutFile)
        open(navFile)
    }

    open(entityFile)
    open(daoFile)
    open(adapterFile)
    open(itemLayoutFile)
    open(repositoryFile)
    open(viewModelFile)
    open(fragmentFile)
}
