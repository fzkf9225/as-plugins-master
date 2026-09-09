package io.coderf.arklab.templates.network

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import io.coderf.arklab.templates.common.FileHeader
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
    val repositoryClass = "${featureName}RepositoryImpl"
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
import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.BaseActivity

$ktHeader
@AndroidEntryPoint
class $activityClass : BaseActivity<$viewModelClass, $bindingClass>() {

    override fun getLayoutId(): Int = R.layout.$layoutName

    override fun setTitleBar(): String = "$activityTitle"

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
    }
}
""".trimIndent() + "\n",
            activityFile,
        )
        saveNetworkViewModelKt(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ctx, ktHeader)
        saveNetworkRepositoryKt(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    } else {
        val header = FileHeader.java()
        save(
            """
package $activityPackage;

import android.os.Bundle;

import dagger.hilt.android.AndroidEntryPoint;
import ${ctx.appPackage}.R;
import ${ctx.appPackage}.databinding.$bindingClass;
import $viewModelPackage.$viewModelClass;
import io.coderf.arklab.common.base.BaseActivity;

$header
@AndroidEntryPoint
public class $activityClass extends BaseActivity<$viewModelClass, $bindingClass> {

    @Override
    protected int getLayoutId() {
        return R.layout.$layoutName;
    }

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
        saveNetworkViewModelJava(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ctx, header)
        saveNetworkRepositoryJava(repositoryFile, repositoryPackage, repositoryClass, ctx, header)
    }

    saveBlankLayout(layoutFile)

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
    val repositoryClass = "${feature}RepositoryImpl"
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
import ${ctx.appPackage}.R
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.BaseFragment

$ktHeader
@AndroidEntryPoint
class $fragmentClass : BaseFragment<$viewModelClass, $bindingClass>() {

    companion object {
        @JvmStatic
        fun newInstance(): $fragmentClass {
            val args = Bundle()
            return $fragmentClass().apply { arguments = args }
        }
    }

    override fun getLayoutId(): Int = R.layout.$layoutName

    override fun initView(savedInstanceState: Bundle?) {
    }

    override fun initData(bundle: Bundle?) {
    }
}
""".trimIndent() + "\n",
            fragmentFile,
        )
        saveNetworkViewModelKt(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ctx, ktHeader)
        saveNetworkRepositoryKt(repositoryFile, repositoryPackage, repositoryClass, ctx, ktHeader)
    } else {
        val header = FileHeader.java()
        save(
            """
package $fragmentPackage;

import android.os.Bundle;

import dagger.hilt.android.AndroidEntryPoint;
import ${ctx.appPackage}.R;
import ${ctx.appPackage}.databinding.$bindingClass;
import $viewModelPackage.$viewModelClass;
import io.coderf.arklab.common.base.BaseFragment;

$header
@AndroidEntryPoint
public class $fragmentClass extends BaseFragment<$viewModelClass, $bindingClass> {

    public static $fragmentClass newInstance() {
        Bundle args = new Bundle();
        $fragmentClass fragment = new $fragmentClass();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected int getLayoutId() {
        return R.layout.$layoutName;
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
        saveNetworkViewModelJava(viewModelFile, viewModelPackage, repositoryPackage, viewModelClass, repositoryClass, ctx, header)
        saveNetworkRepositoryJava(repositoryFile, repositoryPackage, repositoryClass, ctx, header)
    }

    saveBlankLayout(layoutFile)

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
    ctx: ModuleContext,
    ktHeader: String,
) {
    save(
        """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseView
import io.coderf.arklab.common.base.BaseViewModel
import ${ctx.appPackage}.api.ApiServiceHelper
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    application: Application,
    private val apiServiceHelper: ApiServiceHelper
) : BaseViewModel<$repositoryClass, BaseView>(application) {

    override fun createRepository(): $repositoryClass = $repositoryClass(apiServiceHelper)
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

import io.coderf.arklab.common.base.BaseView
import io.coderf.arklab.core.network.BaseNetworkRepository
import ${ctx.appPackage}.api.ApiServiceHelper

$ktHeader
class $repositoryClass(
    private val api: ApiServiceHelper
) : BaseNetworkRepository<BaseView>(boundApiService = api)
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
    ctx: ModuleContext,
    header: String,
) {
    save(
        """
package $viewModelPackage;

import android.app.Application;

import androidx.annotation.NonNull;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.coderf.arklab.common.base.BaseView;
import io.coderf.arklab.common.base.BaseViewModel;
import ${ctx.appPackage}.api.ApiServiceHelper;
import $repositoryPackage.$repositoryClass;

$header
@HiltViewModel
public class $viewModelClass extends BaseViewModel<$repositoryClass, BaseView> {

    private final ApiServiceHelper apiServiceHelper;

    @Inject
    public $viewModelClass(@NonNull Application application, ApiServiceHelper apiServiceHelper) {
        super(application);
        this.apiServiceHelper = apiServiceHelper;
    }

    @Override
    protected $repositoryClass createRepository() {
        return new $repositoryClass(apiServiceHelper);
    }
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

import io.coderf.arklab.common.base.BaseView;
import io.coderf.arklab.core.network.BaseNetworkRepository;
import io.coderf.arklab.core.request.NoOpRequestUi;
import ${ctx.appPackage}.api.ApiServiceHelper;

$header
public class $repositoryClass extends BaseNetworkRepository<BaseView> {

    private final ApiServiceHelper api;

    public $repositoryClass(ApiServiceHelper api) {
        super(NoOpRequestUi.INSTANCE, null, api);
        this.api = api;
    }
}
""".trimIndent() + "\n",
        repositoryFile,
    )
}

private fun RecipeExecutor.saveBlankLayout(layoutFile: File) {
    save(
        """
<?xml version="1.0" encoding="utf-8"?>
<layout xmlns:android="http://schemas.android.com/apk/res/android">

    <data>
    </data>

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:background="@color/default_background" />
</layout>
""".trimIndent() + "\n",
        layoutFile,
    )
}
