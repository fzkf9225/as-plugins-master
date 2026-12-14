package io.coderf.arklab.templates.basemvvm

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import io.coderf.arklab.templates.common.FileHeader
import io.coderf.arklab.templates.common.Layouts
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.SourceLanguage
import io.coderf.arklab.templates.common.registerActivity
import java.io.File

fun RecipeExecutor.baseMvvmActivityRecipe(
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
    val bindingClass = Naming.layoutToBindingClass(layoutName)
    val activityPackage = ctx.pkg("activity")
    val viewModelPackage = ctx.pkg("viewmodel")
    val ext = if (language == SourceLanguage.KOTLIN) "kt" else "java"

    val activityDir = ctx.dir("activity")
    val viewModelDir = ctx.dir("viewmodel")
    createDirectory(activityDir)
    createDirectory(viewModelDir)

    val activityFile = File(activityDir, "$activityClass.$ext")
    val viewModelFile = File(viewModelDir, "$viewModelClass.$ext")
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

        save(
            """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseViewModel
import javax.inject.Inject

$ktHeader
@HiltViewModel
class $viewModelClass @Inject constructor(
    application: Application,
) : BaseViewModel(application)
""".trimIndent() + "\n",
            viewModelFile,
        )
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

        save(
            """
package $viewModelPackage;

import android.app.Application;

import androidx.annotation.NonNull;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.coderf.arklab.common.base.BaseViewModel;

$header
@HiltViewModel
public class $viewModelClass extends BaseViewModel {

    @Inject
    public $viewModelClass(@NonNull Application application) {
        super(application);
    }
}
""".trimIndent() + "\n",
            viewModelFile,
        )
    }

    save(Layouts.blankFrame(), layoutFile)

    registerActivity(ctx.manifestOut, "$activityPackage.$activityClass")
    open(activityFile)
    open(viewModelFile)
    open(layoutFile)
}
