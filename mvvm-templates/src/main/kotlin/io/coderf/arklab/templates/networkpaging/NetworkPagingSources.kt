package io.coderf.arklab.templates.networkpaging

import com.android.tools.idea.wizard.template.RecipeExecutor
import io.coderf.arklab.templates.common.FileHeader
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.registerActivity
import java.io.File

data class NetworkPagingNames(
    val feature: String,
    val fragmentClass: String = "${feature}Fragment",
    val activityClass: String = "${feature}Activity",
    val viewModelClass: String = "${feature}ViewModel",
    val repositoryClass: String = "${feature}RepositoryImpl",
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
    val header = FileHeader.java()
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

    val beanFile = File(ctx.dir("bean"), "${names.beanClass}.java")
    save(
        """
package $beanPackage;

import io.coderf.arklab.common.bean.base.BasePagingBean;

$header
public class ${names.beanClass} extends BasePagingBean {
}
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
    save(
        """
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android">

    <data>
        <variable
            name="item"
            type="$beanPackage.${names.beanClass}" />
    </data>

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:padding="16dp"
        android:background="@color/white" />
</layout>
""".trimIndent() + "\n",
        itemLayoutFile,
    )

    val adapterFile = File(ctx.dir("adapter"), "${names.adapterClass}.java")
    save(
        """
package $adapterPackage;

import ${ctx.appPackage}.BR;
import ${ctx.appPackage}.R;
import ${ctx.appPackage}.databinding.$itemBinding;
import $beanPackage.${names.beanClass};
import io.coderf.arklab.common.base.BasePagingAdapter;
import io.coderf.arklab.common.base.BaseViewHolder;
import io.coderf.arklab.common.base.DefaultDiffCallback;

$header
public class ${names.adapterClass} extends BasePagingAdapter<${names.beanClass}, $itemBinding> {

    public ${names.adapterClass}() {
        super(new DefaultDiffCallback<>());
    }

    @Override
    public void onBindHolder(BaseViewHolder<$itemBinding> holder, ${names.beanClass} item, int pos) {
        holder.getBinding().setVariable(BR.item, item);
        holder.getBinding().executePendingBindings();
    }

    @Override
    protected int getLayoutId() {
        return R.layout.${names.itemLayout};
    }
}
""".trimIndent() + "\n",
        adapterFile,
    )

    val repositoryFile = File(ctx.dir("repository"), "${names.repositoryClass}.kt")
    save(
        """
package $repositoryPackage

import io.coderf.arklab.common.base.BaseView
import io.coderf.arklab.core.network.NetworkPagingRepository
import ${ctx.appPackage}.api.ApiServiceHelper
import $beanPackage.${names.beanClass}
import $beanPackage.${names.queryClass}

$ktHeader
class ${names.repositoryClass}(
    private val api: ApiServiceHelper
) : NetworkPagingRepository<${names.beanClass}, BaseView, ${names.queryClass}>(
    boundApiService = api
) {

    override suspend fun fetchPage(
        page: Int,
        pageSize: Int,
        query: ${names.queryClass}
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
import io.coderf.arklab.common.base.BaseView
import io.coderf.arklab.core.network.NetworkFlowPagingViewModel
import ${ctx.appPackage}.api.ApiServiceHelper
import $beanPackage.${names.beanClass}
import $beanPackage.${names.queryClass}
import $repositoryPackage.${names.repositoryClass}
import javax.inject.Inject

$ktHeader
@HiltViewModel
class ${names.viewModelClass} @Inject constructor(
    application: Application,
    private val apiServiceHelper: ApiServiceHelper
) : NetworkFlowPagingViewModel<${names.repositoryClass}, ${names.beanClass}, BaseView, ${names.queryClass}>(
    application
) {

    override fun createRepository(): ${names.repositoryClass} {
        return ${names.repositoryClass}(apiServiceHelper)
    }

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
import io.coderf.arklab.common.base.BaseSmartPagingFragment
import io.coderf.arklab.common.databinding.BaseSmartPagingBinding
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
import io.coderf.arklab.common.base.BaseActivity
import io.coderf.arklab.common.viewmodel.EmptyViewModel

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
            """
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools">

    <data>
    </data>

    <androidx.fragment.app.FragmentContainerView
        android:id="@+id/${names.fragmentContainerId}"
        android:name="androidx.navigation.fragment.NavHostFragment"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@color/default_background"
        app:defaultNavHost="true"
        app:navGraph="@navigation/${names.navGraph}"
        tools:context=".activity.${names.activityClass}" />
</layout>
""".trimIndent() + "\n",
            activityLayoutFile,
        )

        save(
            """
<?xml version="1.0" encoding="utf-8"?>
<navigation xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/${names.navGraph}"
    app:startDestination="@+id/${names.navFragmentId}">

    <fragment
        android:id="@+id/${names.navFragmentId}"
        android:name="$fragmentPackage.${names.fragmentClass}"
        android:label="${names.feature}"
        tools:layout="@layout/base_smart_paging" />
</navigation>
""".trimIndent() + "\n",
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
