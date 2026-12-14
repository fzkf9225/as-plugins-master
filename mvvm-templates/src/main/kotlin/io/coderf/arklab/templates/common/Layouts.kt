package io.coderf.arklab.templates.common

/**
 * ViewBinding 空壳布局（无 `<layout>` / `<data>`）。
 * 需要 DataBinding（`@{}` / `<variable>`）时，生成后自行包一层 `<layout>`，
 * 并将页面基类改为 `BaseActivity` / `BaseFragment`。
 */
object Layouts {

    fun blankFrame(): String = """
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/default_background" />
""".trimIndent() + "\n"

    fun blankItemFrame(): String = """
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:padding="16dp"
    android:background="@color/white" />
""".trimIndent() + "\n"

    fun formScaffold(activityClass: String): String = """
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/default_background"
    tools:context=".activity.$activityClass">

    <ScrollView
        android:id="@+id/scroll_view"
        android:layout_width="0dp"
        android:layout_height="0dp"
        android:background="@color/white"
        app:layout_constraintBottom_toTopOf="@+id/verify_submit"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintVertical_weight="1">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content" />
    </ScrollView>

    <io.coderf.arklab.common.widget.customview.CornerButton
        android:id="@+id/verify_submit"
        android:layout_width="match_parent"
        android:layout_height="@dimen/height_xxxl"
        android:gravity="center"
        android:text="提交"
        android:textColor="@color/white"
        android:textSize="@dimen/font_size_xxl"
        app:bgColor="@color/themeColor"
        app:radius="0dp"
        app:strokeWidth="0dp"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintTop_toBottomOf="@+id/scroll_view" />
</androidx.constraintlayout.widget.ConstraintLayout>
""".trimIndent() + "\n"

    fun navHostActivity(
        fragmentContainerId: String,
        navGraph: String,
        activityClass: String,
    ): String = """
<?xml version="1.0" encoding="utf-8"?>
<androidx.fragment.app.FragmentContainerView xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/$fragmentContainerId"
    android:name="androidx.navigation.fragment.NavHostFragment"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/default_background"
    app:defaultNavHost="true"
    app:navGraph="@navigation/$navGraph"
    tools:context=".activity.$activityClass" />
""".trimIndent() + "\n"

    fun navGraph(
        navGraphId: String,
        navFragmentId: String,
        fragmentFqn: String,
        label: String,
        toolsLayout: String,
    ): String = """
<?xml version="1.0" encoding="utf-8"?>
<navigation xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:id="@+id/$navGraphId"
    app:startDestination="@+id/$navFragmentId">

    <fragment
        android:id="@+id/$navFragmentId"
        android:name="$fragmentFqn"
        android:label="$label"
        tools:layout="@layout/$toolsLayout" />
</navigation>
""".trimIndent() + "\n"
}
