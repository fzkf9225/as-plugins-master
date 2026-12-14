package io.coderf.arklab.templates.network

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import io.coderf.arklab.templates.common.FileHeader
import io.coderf.arklab.templates.common.Layouts
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.SourceLanguage
import io.coderf.arklab.templates.common.registerActivity
import java.io.File

fun RecipeExecutor.networkActivityRecipe(
    moduleData: ModuleTemplateData,
    activityClass: String,
    layoutName: String,
    activityTitle: String,
    packageName: String,
    language: SourceLanguage,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val featureName = Naming.featureFromActivity(activityClass)
    val viewModelClass = "${featureName}ViewModel"
    val repositoryClass = "${featureName}Repository"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val activityPackage = ctx.pkg("activity")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val ext = if (language == SourceLanguage.KOTLIN) "kt" else "java"

    createDirectory(ctx.dir("activity"))
    createDirectory(ctx.dir("viewmodel"))
    createDirectory(ctx.dir("repository"))

    val activityFile = File(ctx.dir("activity"), "$activityClass.$ext")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.$ext")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.$ext")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    if (language == SourceLanguage.KOTLIN) {
        val ktHeader = FileHeader.kotlin()
        save(
            """
package $activityPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbActivity

$ktHeader
@AndroidEntryPoint
class $activityClass : BaseVbActivity<$viewModelClass, $bindingClass>() {

    override fun setTitleBar(): String = "$activityTitle"

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
    }
}
""".trimIndent() + "\n",
            activityFile,
        )
        saveNetworkViewModelKt(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ktHeader)
        saveNetworkRepositoryKt(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    } else {
        val header = FileHeader.java()
        save(
            """
package $activityPackage;

import android.os.Bundle;

import dagger.hilt.android.AndroidEntryPoint;
import ${ctx.appPackage}.databinding.$bindingClass;
import $viewModelPackage.$viewModelClass;
import io.coderf.arklab.common.base.viewbinding.BaseVbActivity;

$header
@AndroidEntryPoint
public class $activityClass extends BaseVbActivity<$viewModelClass, $bindingClass> {

    @Override
    public String setTitleBar() {
        return "$activityTitle";
    }

    @Override
    public void initView(Bundle savedInstanceState) {
    }

    @Override
    public void initData(Bundle bundle) {
    }
}
""".trimIndent() + "\n",
            activityFile,
        )
        saveNetworkViewModelJava(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, header)
        saveNetworkRepositoryJava(repositoryFile, repositoryPackage, repositoryClass, ctx, header)
    }

    save(Layouts.blankFrame(), layoutFile)

    registerActivity(ctx.manifestOut, "$activityPackage.$activityClass")
    open(activityFile)
    open(viewModelFile)
    open(repositoryFile)
    open(layoutFile)
}

fun RecipeExecutor.networkFragmentRecipe(
    moduleData: ModuleTemplateData,
    fragmentClass: String,
    layoutName: String,
    packageName: String,
    language: SourceLanguage,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromFragment(fragmentClass)
    val viewModelClass = "${feature}ViewModel"
    val repositoryClass = "${feature}Repository"
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val fragmentPackage = ctx.pkg("fragment")
    val viewModelPackage = ctx.pkg("viewmodel")
    val repositoryPackage = ctx.pkg("repository")
    val ext = if (language == SourceLanguage.KOTLIN) "kt" else "java"

    createDirectory(ctx.dir("fragment"))
    createDirectory(ctx.dir("viewmodel"))
    createDirectory(ctx.dir("repository"))

    val fragmentFile = File(ctx.dir("fragment"), "$fragmentClass.$ext")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.$ext")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.$ext")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    if (language == SourceLanguage.KOTLIN) {
        val ktHeader = FileHeader.kotlin()
        save(
            """
package $fragmentPackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbFragment

$ktHeader
@AndroidEntryPoint
class $fragmentClass : BaseVbFragment<$viewModelClass, $bindingClass>() {

    companion object {
        @JvmStatic
        fun newInstance(): $fragmentClass {
            val args = Bundle()
            return $fragmentClass().apply { arguments = args }
        }
    }

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
    }
}
""".trimIndent() + "\n",
            fragmentFile,
        )
        saveNetworkViewModelKt(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ktHeader)
        saveNetworkRepositoryKt(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    } else {
        val header = FileHeader.java()
        save(
            """
package $fragmentPackage;

import android.os.Bundle;

import dagger.hilt.android.AndroidEntryPoint;
import ${ctx.appPackage}.databinding.$bindingClass;
import $viewModelPackage.$viewModelClass;
import io.coderf.arklab.common.base.viewbinding.BaseVbFragment;

$header
@AndroidEntryPoint
public class $fragmentClass extends BaseVbFragment<$viewModelClass, $bindingClass> {

    public static $fragmentClass newInstance() {
        Bundle args = new Bundle();
        $fragmentClass fragment = new $fragmentClass();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected void initView(Bundle savedInstanceState) {
    }

    @Override
    protected void initData(Bundle bundle) {
    }
}
""".trimIndent() + "\n",
            fragmentFile,
        )
        saveNetworkViewModelJava(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, header)
        saveNetworkRepositoryJava(repositoryFile, repositoryPackage, repositoryClass, ctx, header)
    }

    save(Layouts.blankFrame(), layoutFile)

    open(fragmentFile)
    open(viewModelFile)
    open(repositoryFile)
    open(layoutFile)
}

private fun RecipeExecutor.saveNetworkViewModelKt(
    viewModelFile: File,
    viewModelPackage: String,
    repositoryPackage: String,
    viewModelClass: String,
    repositoryClass: String,
    ktHeader: String,
) {
    save(
        """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseViewModel
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    application: Application,
    private val repository: $repositoryClass,
) : BaseViewModel(application) {

    // 示例：
    // fun load(id: String) {
    //     launchRequest(flow = { repository.load(id) }) { data ->
    //     }
    // }
}
""".trimIndent() + "\n",
        viewModelFile,
    )
}

private fun RecipeExecutor.saveNetworkRepositoryKt(
    repositoryFile: File,
    repositoryPackage: String,
    repositoryClass: String,
    ctx: ModuleContext,
    ktHeader: String,
) {
    save(
        """
package $repositoryPackage

import io.coderf.arklab.core.network.BaseNetworkRepository
import ${ctx.appPackage}.api.ApiServiceHelper
import javax.inject.Inject

$ktHeader
class $repositoryClass @Inject constructor(
    private val api: ApiServiceHelper,
) : BaseNetworkRepository(boundApiService = api) {

    // 示例：
    // fun load(id: String): Flow<RequestResult<Xxx>> = request { api.getXxx(id) }
}
""".trimIndent() + "\n",
        repositoryFile,
    )
}

private fun RecipeExecutor.saveNetworkViewModelJava(
    viewModelFile: File,
    viewModelPackage: String,
    repositoryPackage: String,
    viewModelClass: String,
    repositoryClass: String,
    header: String,
) {
    save(
        """
package $viewModelPackage;

import android.app.Application;

import androidx.annotation.NonNull;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.coderf.arklab.common.base.BaseViewModel;
import $repositoryPackage.$repositoryClass;

$header
@HiltViewModel
public class $viewModelClass extends BaseViewModel {

    private final $repositoryClass repository;

    @Inject
    public $viewModelClass(@NonNull Application application, $repositoryClass repository) {
        super(application);
        this.repository = repository;
    }

    // 示例：launchRequest(flow = { repository.load(id) }, onSuccess = data -> { ... });
}
""".trimIndent() + "\n",
        viewModelFile,
    )
}

private fun RecipeExecutor.saveNetworkRepositoryJava(
    repositoryFile: File,
    repositoryPackage: String,
    repositoryClass: String,
    ctx: ModuleContext,
    header: String,
) {
    save(
        """
package $repositoryPackage;

import javax.inject.Inject;

import io.coderf.arklab.common.impl.DefaultExceptionConverter;
import io.coderf.arklab.core.network.BaseNetworkRepository;
import ${ctx.appPackage}.api.ApiServiceHelper;

$header
public class $repositoryClass extends BaseNetworkRepository {

    private final ApiServiceHelper api;

    @Inject
    public $repositoryClass(ApiServiceHelper api) {
        // Kotlin 默认参数对 Java 不可见，需显式传 tokenRefresher / exceptionConverter
        super(api, null, new DefaultExceptionConverter());
        this.api = api;
    }

    // 示例：return request(() -> api.getXxx(id));
}
""".trimIndent() + "\n",
        repositoryFile,
    )
}
