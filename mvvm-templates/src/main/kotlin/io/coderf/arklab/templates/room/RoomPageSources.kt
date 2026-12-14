package io.coderf.arklab.templates.room

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import io.coderf.arklab.templates.common.FileHeader
import io.coderf.arklab.templates.common.Layouts
import io.coderf.arklab.templates.common.ModuleContext
import io.coderf.arklab.templates.common.Naming
import io.coderf.arklab.templates.common.SourceLanguage
import io.coderf.arklab.templates.common.registerActivity
import java.io.File

fun RecipeExecutor.roomActivityRecipe(
    moduleData: ModuleTemplateData,
    activityClass: String,
    layoutName: String,
    activityTitle: String,
    packageName: String,
    language: SourceLanguage,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromActivity(activityClass)
    generateRoomCrudStack(
        ctx = ctx,
        feature = feature,
        pageClass = activityClass,
        layoutName = layoutName,
        pageTitle = activityTitle,
        language = language,
        isActivity = true,
    )
}

fun RecipeExecutor.roomFragmentRecipe(
    moduleData: ModuleTemplateData,
    fragmentClass: String,
    layoutName: String,
    packageName: String,
    language: SourceLanguage,
) {
    val ctx = ModuleContext(moduleData, packageName)
    val feature = Naming.featureFromFragment(fragmentClass)
    generateRoomCrudStack(
        ctx = ctx,
        feature = feature,
        pageClass = fragmentClass,
        layoutName = layoutName,
        pageTitle = feature,
        language = language,
        isActivity = false,
    )
}

private fun RecipeExecutor.generateRoomCrudStack(
    ctx: ModuleContext,
    feature: String,
    pageClass: String,
    layoutName: String,
    pageTitle: String,
    language: SourceLanguage,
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
    val ext = if (language == SourceLanguage.KOTLIN) "kt" else "java"

    listOf(
        if (isActivity) "activity" else "fragment",
        "viewmodel",
        "repository",
        "bean",
        "database",
    ).forEach { createDirectory(ctx.dir(it)) }

    val pageFile = File(ctx.dir(if (isActivity) "activity" else "fragment"), "$pageClass.$ext")
    val viewModelFile = File(ctx.dir("viewmodel"), "$viewModelClass.$ext")
    val repositoryFile = File(ctx.dir("repository"), "$repositoryClass.$ext")
    val entityFile = File(ctx.dir("bean"), "$entityClass.$ext")
    val daoFile = File(ctx.dir("database"), "$daoClass.$ext")
    val layoutFile = File(ctx.resOut, "layout${File.separator}$layoutName.xml")

    if (language == SourceLanguage.KOTLIN) {
        val ktHeader = FileHeader.kotlin()
        saveRoomEntityKt(entityFile, beanPackage, entityClass, ktHeader)
        saveRoomDaoKt(daoFile, daoPackage, beanPackage, entityClass, daoClass, bridgeClass, ktHeader)
        saveRoomRepositoryKt(
            repositoryFile,
            repositoryPackage,
            daoPackage,
            beanPackage,
            entityClass,
            daoClass,
            repositoryClass,
            ktHeader,
        )
        saveRoomViewModelKt(
            viewModelFile,
            viewModelPackage,
            repositoryPackage,
            beanPackage,
            entityClass,
            viewModelClass,
            repositoryClass,
            ktHeader,
        )
        if (isActivity) {
            save(
                """
package $pagePackage

import android.os.Bundle
import dagger.hilt.android.AndroidEntryPoint
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbActivity

$ktHeader
@AndroidEntryPoint
class $pageClass : BaseVbActivity<$viewModelClass, $bindingClass>() {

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
import ${ctx.appPackage}.databinding.$bindingClass
import $viewModelPackage.$viewModelClass
import io.coderf.arklab.common.base.viewbinding.BaseVbFragment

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
}
""".trimIndent() + "\n",
                pageFile,
            )
        }
    } else {
        val header = FileHeader.java()
        saveRoomEntityJava(entityFile, beanPackage, entityClass, header)
        saveRoomDaoJava(daoFile, daoPackage, beanPackage, entityClass, daoClass, bridgeClass, header)
        saveRoomRepositoryJava(
            repositoryFile,
            repositoryPackage,
            daoPackage,
            beanPackage,
            entityClass,
            daoClass,
            repositoryClass,
            header,
        )
        saveRoomViewModelJava(
            viewModelFile,
            viewModelPackage,
            repositoryPackage,
            beanPackage,
            entityClass,
            viewModelClass,
            repositoryClass,
            header,
        )
        if (isActivity) {
            save(
                """
package $pagePackage;

import android.os.Bundle;

import dagger.hilt.android.AndroidEntryPoint;
import ${ctx.appPackage}.databinding.$bindingClass;
import $viewModelPackage.$viewModelClass;
import io.coderf.arklab.common.base.viewbinding.BaseVbActivity;

$header
@AndroidEntryPoint
public class $pageClass extends BaseVbActivity<$viewModelClass, $bindingClass> {

    @Override
    public String setTitleBar() {
        return "$pageTitle";
    }

    @Override
    public void initView(Bundle savedInstanceState) {
    }

    @Override
    public void initData(Bundle bundle) {
        // 示例：mViewModel.loadAll();
    }
}
""".trimIndent() + "\n",
                pageFile,
            )
        } else {
            save(
                """
package $pagePackage;

import android.os.Bundle;

import dagger.hilt.android.AndroidEntryPoint;
import ${ctx.appPackage}.databinding.$bindingClass;
import $viewModelPackage.$viewModelClass;
import io.coderf.arklab.common.base.viewbinding.BaseVbFragment;

$header
@AndroidEntryPoint
public class $pageClass extends BaseVbFragment<$viewModelClass, $bindingClass> {

    public static $pageClass newInstance() {
        Bundle args = new Bundle();
        $pageClass fragment = new $pageClass();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    protected void initView(Bundle savedInstanceState) {
    }

    @Override
    protected void initData(Bundle bundle) {
        // 示例：mViewModel.loadAll();
    }
}
""".trimIndent() + "\n",
                pageFile,
            )
        }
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

private fun RecipeExecutor.saveRoomEntityKt(
    file: File,
    beanPackage: String,
    entityClass: String,
    header: String,
) {
    save(
        """
package $beanPackage

import androidx.room.Entity
import io.coderf.arklab.common.bean.BaseDaoBean

$header
@Entity(ignoredColumns = ["mCallbacks"])
class $entityClass : BaseDaoBean() {
    // 在此添加业务字段（@ColumnInfo）
}
""".trimIndent() + "\n",
        file,
    )
}

private fun RecipeExecutor.saveRoomEntityJava(
    file: File,
    beanPackage: String,
    entityClass: String,
    header: String,
) {
    save(
        """
package $beanPackage;

import androidx.room.Entity;

import io.coderf.arklab.common.bean.BaseDaoBean;

$header
@Entity(ignoredColumns = {"mCallbacks"})
public class $entityClass extends BaseDaoBean {
    // 在此添加业务字段（@ColumnInfo）
}
""".trimIndent() + "\n",
        file,
    )
}

private fun RecipeExecutor.saveRoomDaoKt(
    file: File,
    daoPackage: String,
    beanPackage: String,
    entityClass: String,
    daoClass: String,
    bridgeClass: String,
    header: String,
) {
    save(
        """
package $daoPackage

import androidx.room.Dao
import io.coderf.arklab.common.annotation.RoomObservedEntity
import $beanPackage.$entityClass

$header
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
        file,
    )
}

private fun RecipeExecutor.saveRoomDaoJava(
    file: File,
    daoPackage: String,
    beanPackage: String,
    entityClass: String,
    daoClass: String,
    bridgeClass: String,
    header: String,
) {
    save(
        """
package $daoPackage;

import androidx.annotation.NonNull;
import androidx.room.Dao;

import io.coderf.arklab.common.annotation.RoomObservedEntity;
import $beanPackage.$entityClass;

$header
/**
 * 接入步骤：
 * 1. 模块依赖 core-db，并 ksp room-processor
 * 2. Sync 后由 KSP 生成 $bridgeClass
 * 3. 将 $entityClass 加入现有 @Database(entities = …)
 * 4. Hilt / 手工提供 $daoClass（从 Database 取）
 */
@Dao
@RoomObservedEntity($entityClass.class)
public abstract class $daoClass extends $bridgeClass {

    @NonNull
    @Override
    public String getTableName() {
        return $entityClass.class.getSimpleName();
    }
}
""".trimIndent() + "\n",
        file,
    )
}

private fun RecipeExecutor.saveRoomRepositoryKt(
    file: File,
    repositoryPackage: String,
    daoPackage: String,
    beanPackage: String,
    entityClass: String,
    daoClass: String,
    repositoryClass: String,
    header: String,
) {
    save(
        """
package $repositoryPackage

import io.coderf.arklab.core.db.RoomDataRepository
import $beanPackage.$entityClass
import $daoPackage.$daoClass
import javax.inject.Inject

$header
class $repositoryClass @Inject constructor(
    dao: $daoClass,
) : RoomDataRepository<$entityClass, $daoClass>(dao)
""".trimIndent() + "\n",
        file,
    )
}

private fun RecipeExecutor.saveRoomRepositoryJava(
    file: File,
    repositoryPackage: String,
    daoPackage: String,
    beanPackage: String,
    entityClass: String,
    daoClass: String,
    repositoryClass: String,
    header: String,
) {
    save(
        """
package $repositoryPackage;

import javax.inject.Inject;

import io.coderf.arklab.core.db.RoomDataRepository;
import $beanPackage.$entityClass;
import $daoPackage.$daoClass;

$header
public class $repositoryClass extends RoomDataRepository<$entityClass, $daoClass> {

    @Inject
    public $repositoryClass($daoClass dao) {
        super(dao);
    }
}
""".trimIndent() + "\n",
        file,
    )
}

private fun RecipeExecutor.saveRoomViewModelKt(
    file: File,
    viewModelPackage: String,
    repositoryPackage: String,
    beanPackage: String,
    entityClass: String,
    viewModelClass: String,
    repositoryClass: String,
    header: String,
) {
    save(
        """
package $viewModelPackage

import android.app.Application
import dagger.hilt.android.lifecycle.HiltViewModel
import io.coderf.arklab.common.base.BaseViewModel
import io.coderf.arklab.core.bean.RequestOptions
import $beanPackage.$entityClass
import $repositoryPackage.$repositoryClass
import javax.inject.Inject

$header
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
            // TODO: 绑定到 LiveData / UiState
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
        file,
    )
}

private fun RecipeExecutor.saveRoomViewModelJava(
    file: File,
    viewModelPackage: String,
    repositoryPackage: String,
    beanPackage: String,
    entityClass: String,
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

    /**
     * launchRequest(flow=…) 以 Kotlin 为主；Java 可改写本 ViewModel 为 Kotlin，
     * 或在 Kotlin 扩展 / 业务层调用 repository.findAll() / upsert()。
     */
    public $repositoryClass getRepository() {
        return repository;
    }
}
""".trimIndent() + "\n",
        file,
    )
}
