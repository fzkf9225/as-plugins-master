package io.coderf.arklab.templates.networkpaging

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
    generateUiState: Boolean,
) {
    val ktHeader = FileHeader.kotlin()
    val fragmentPackage = ctx.pkg("fragment")
    val activityPackage = ctx.pkg("activity")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val adapterPackage = ctx.pkg("adapter")
    val beanPackage = ctx.pkg("bean")
    val statePackage = ctx.pkg("state")
    val spec = ScreenStateSpec(generateUiState, names.feature, statePackage)
    val itemBinding = Naming.layoutToBindingClass(names.itemLayout)
    val activityBinding = Naming.layoutToBindingClass(names.activityLayout)

    listOf("fragment", "viewmodel", "repository", "adapter", "bean").forEach {
        createDirectory(ctx.dir(it))
    }
    if (generateUiState) createDirectory(ctx.dir("state"))
    if (includeActivity) createDirectory(ctx.dir("activity"))
    createDirectory(File(ctx.resOut, "layout"))
    createDirectory(File(ctx.resOut, "navigation"))

    val beanFile = File(ctx.dir("bean"), "${names.beanClass}.kt")
    save(
        """
package $beanPackage

import io.coderf.arklab.common.bean.base.BasePagingBean

$ktHeader
class ${names.beanClass} : BasePagingBean()
""".trimIndent() + "\n",
        beanFile,
    )

    val queryFile = File(ctx.dir("bean"), "${names.queryClass}.kt")
    save(
        """
package $beanPackage

import io.coderf.arklab.core.bean.PagingQuery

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

import ${ctx.appPackage}.databinding.$itemBinding
import $beanPackage.${names.beanClass}
import io.coderf.arklab.common.base.BaseViewHolder
import io.coderf.arklab.common.base.DefaultDiffCallback
import io.coderf.arklab.common.base.viewbinding.BaseVbPagingAdapter

$ktHeader
class ${names.adapterClass} :
    BaseVbPagingAdapter<${names.beanClass}, $itemBinding>(DefaultDiffCallback()) {

    override fun onBindHolder(
        holder: BaseViewHolder<$itemBinding>,
        item: ${names.beanClass}?,
        pos: Int,
    ) {
        if (item == null) return
        // 示例：holder.binding.tvTitle.text = item.title
    }
}
""".trimIndent() + "\n",
        adapterFile,
    )

    val repositoryFile = File(ctx.dir("repository"), "${names.repositoryClass}.kt")
    save(
        """
package $repositoryPackage

import io.coderf.arklab.core.network.NetworkPagingRepository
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

    val pagingStateImport =
        if (generateUiState) {
            "import $statePackage.${spec.uiStateClass}"
        } else {
            "import io.coderf.arklab.core.ui.state.EmptyUiState"
        }
    val pagingVmHeader =
        if (generateUiState) {
            """
class ${names.viewModelClass} @Inject constructor(
    repository: ${names.repositoryClass},
) : NetworkFlowPagingViewModel<${names.beanClass}, ${names.queryClass}, ${spec.uiStateClass}>(
    repository,
    ${spec.uiStateClass}(),
) {
""".trimIndent()
        } else {
            """
class ${names.viewModelClass} @Inject constructor(
    repository: ${names.repositoryClass},
) : NetworkFlowPagingViewModel<${names.beanClass}, ${names.queryClass}, EmptyUiState>(
    repository,
) {
""".trimIndent()
        }

    val viewModelFile = File(ctx.dir("viewmodel"), "${names.viewModelClass}.kt")
    save(
        """
package $viewModelPackage

import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.core.network.NetworkFlowPagingViewModel
import $beanPackage.${names.beanClass}
import $beanPackage.${names.queryClass}
import $repositoryPackage.${names.repositoryClass}
$pagingStateImport
import javax.inject.Inject

$ktHeader
@HiltViewModel
$pagingVmHeader

    override fun createPagingQuery(): ${names.queryClass} = ${names.queryClass}()
}
""".trimIndent() + "\n",
        viewModelFile,
    )

    val stateFile = File(ctx.dir("state"), "${spec.uiStateClass}.kt")
    saveScreenUiState(stateFile, spec, ktHeader)

    val fragmentFile = File(ctx.dir("fragment"), "${names.fragmentClass}.kt")
    save(
        """
package $fragmentPackage

import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import io.coderf.arklab.common.base.BaseSmartPagingFragment
import $adapterPackage.${names.adapterClass}
import $beanPackage.${names.beanClass}
import $viewModelPackage.${names.viewModelClass}
${renderImportsKt(spec, statePackage)}
import kotlinx.coroutines.launch

$ktHeader
@AndroidEntryPoint
class ${names.fragmentClass} :
    BaseSmartPagingFragment<${names.viewModelClass}, ${names.beanClass}>() {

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
${renderOverrideKt(spec)}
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
import ${ctx.appPackage}.databinding.$activityBinding
import io.coderf.arklab.common.base.viewbinding.BaseVbActivity
import io.coderf.arklab.common.viewmodel.EmptyViewModel

$ktHeader
@AndroidEntryPoint
class ${names.activityClass} : BaseVbActivity<EmptyViewModel, $activityBinding>() {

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
    if (generateUiState) open(stateFile)
    open(fragmentFile)
}
