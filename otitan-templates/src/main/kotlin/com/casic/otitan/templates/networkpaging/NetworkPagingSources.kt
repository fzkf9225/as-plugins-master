package com.casic.otitan.templates.networkpaging

import com.android.tools.idea.wizard.template.RecipeExecutor
import com.casic.otitan.templates.common.FileHeader
import com.casic.otitan.templates.common.Layouts
import com.casic.otitan.templates.common.ModuleContext
import com.casic.otitan.templates.common.Naming
import com.casic.otitan.templates.common.registerActivity
import java.io.File

data class NetworkPagingNames(
    val feature: String,
    val fragmentClass: String = "${feature}Fragment",
    val activityClass: String = "${feature}Activity",
    val viewModelClass: String = "${feature}ViewModel",
    val repositoryClass: String = "${feature}Repository",
    val adapterClass: String = "${feature}Adapter",
    val beanClass: String = "${feature}Bean",
    val queryClass: String = "${feature}Query",
    val itemLayout: String = "item_${Naming.toSnake(feature)}",
    val activityLayout: String = "activity_${Naming.toSnake(feature)}",
    val navGraph: String = "${Naming.toSnake(feature)}_navigation",
    val fragmentContainerId: String = "${Naming.toSnake(feature)}_fragment_view",
    val navFragmentId: String = "${Naming.toSnake(feature)}_page",
)

fun RecipeExecutor.generateNetworkPagingStack(
    ctx: ModuleContext,
    names: NetworkPagingNames,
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
    val itemBinding = Naming.layoutToBindingClass(names.itemLayout)
    val activityBinding = Naming.layoutToBindingClass(names.activityLayout)

    listOf("fragment", "viewmodel", "repository", "adapter", "bean").forEach {
        createDirectory(ctx.dir(it))
    }
    if (includeActivity) createDirectory(ctx.dir("activity"))
    createDirectory(File(ctx.resOut, "layout"))
    createDirectory(File(ctx.resOut, "navigation"))

    val beanFile = File(ctx.dir("bean"), "${names.beanClass}.kt")
    save(
        """
package $beanPackage

import com.casic.otitan.common.bean.base.BasePagingBean

$ktHeader
class ${names.beanClass} : BasePagingBean()
""".trimIndent() + "\n",
        beanFile,
    )

    val queryFile = File(ctx.dir("bean"), "${names.queryClass}.kt")
    save(
        """
package $beanPackage

import com.casic.otitan.core.bean.PagingQuery

$ktHeader
class ${names.queryClass} : PagingQuery()
""".trimIndent() + "\n",
        queryFile,
    )

    val itemLayoutFile = File(ctx.resOut, "layout${File.separator}${names.itemLayout}.xml")
    save(Layouts.blankItemFrame(), itemLayoutFile)

    val adapterFile = File(ctx.dir("adapter"), "${names.adapterClass}.kt")
    save(
        """
package $adapterPackage

import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$itemBinding
import $beanPackage.${names.beanClass}
import com.casic.otitan.common.base.BasePagingAdapter
import com.casic.otitan.common.base.BaseViewHolder
import com.casic.otitan.common.base.DefaultDiffCallback

$ktHeader
class ${names.adapterClass} :
    BasePagingAdapter<${names.beanClass}, $itemBinding>(DefaultDiffCallback()) {

    override fun onBindHolder(
        holder: BaseViewHolder<$itemBinding>,
        item: ${names.beanClass}?,
        pos: Int,
    ) {
        if (item == null) return
        // 示例：holder.binding.tvTitle.text = item.title
    }

    override fun getLayoutId(): Int = R.layout.${names.itemLayout}
}
""".trimIndent() + "\n",
        adapterFile,
    )

    val repositoryFile = File(ctx.dir("repository"), "${names.repositoryClass}.kt")
    save(
        """
package $repositoryPackage

import com.casic.otitan.core.network.NetworkPagingRepository
import ${ctx.appPackage}.api.ApiServiceHelper
import $beanPackage.${names.beanClass}
import $beanPackage.${names.queryClass}
import javax.inject.Inject

$ktHeader
class ${names.repositoryClass} @Inject constructor(
    private val api: ApiServiceHelper,
) : NetworkPagingRepository<${names.beanClass}, ${names.queryClass}>(api) {

    override suspend fun fetchPage(
        page: Int,
        pageSize: Int,
        query: ${names.queryClass},
    ): List<${names.beanClass}> {
        return emptyList()
    }
}
""".trimIndent() + "\n",
        repositoryFile,
    )

    val viewModelFile = File(ctx.dir("viewmodel"), "${names.viewModelClass}.kt")
    save(
        """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import com.casic.otitan.core.network.NetworkFlowPagingViewModel
import $beanPackage.${names.beanClass}
import $beanPackage.${names.queryClass}
import $repositoryPackage.${names.repositoryClass}
import javax.inject.Inject

$ktHeader
@HiltViewModel
class ${names.viewModelClass} @Inject constructor(
    application: Application,
    repository: ${names.repositoryClass},
) : NetworkFlowPagingViewModel<${names.beanClass}, ${names.queryClass}>(
    application,
    repository,
) {

    override fun createPagingQuery(): ${names.queryClass} = ${names.queryClass}()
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
import $beanPackage.${names.beanClass}
import $viewModelPackage.${names.viewModelClass}
import kotlinx.coroutines.launch

$ktHeader
@AndroidEntryPoint
class ${names.fragmentClass} :
    BaseSmartPagingFragment<${names.viewModelClass}, BaseSmartPagingBinding, ${names.beanClass}>() {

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

    open(beanFile)
    open(queryFile)
    open(adapterFile)
    open(itemLayoutFile)
    open(repositoryFile)
    open(viewModelFile)
    open(fragmentFile)
}
