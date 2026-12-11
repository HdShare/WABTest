package io.github.hdshare.wabtest.ui.host

import android.app.Activity
import android.app.Application
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.WindowManager
import androidx.activity.ComponentDialog
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.view.WindowCompat

abstract class HostComposeDialog(
    private val host: Activity,
    context: HostComposeContext = HostComposeContext(host),
) : ComponentDialog(context, context.windowThemeResId) {
    private val composeContentId = View.generateViewId()
    private var composeView: ComposeView? = null
    private val hostCallbacks = object : Application.ActivityLifecycleCallbacks {
        override fun onActivityDestroyed(activity: Activity) { if (activity === host) dismiss() }
        override fun onActivityCreated(
            activity: Activity,
            state: Bundle?,
        ) = Unit
        override fun onActivityStarted(activity: Activity) = Unit
        override fun onActivityResumed(activity: Activity) = Unit
        override fun onActivityPaused(activity: Activity) = Unit
        override fun onActivityStopped(activity: Activity) = Unit
        override fun onActivitySaveInstanceState(
            activity: Activity,
            state: Bundle,
        ) = Unit
    }

    init { setOwnerActivity(host) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window?.apply {
            WindowCompat.setDecorFitsSystemWindows(this, false)
            setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
            @Suppress("DEPRECATION")
            statusBarColor = android.graphics.Color.TRANSPARENT
            @Suppress("DEPRECATION")
            navigationBarColor = android.graphics.Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) isNavigationBarContrastEnforced = false
            @Suppress("DEPRECATION")
            setSoftInputMode(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
                } else {
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                },
            )
        }
    }

    override fun onStart() {
        super.onStart()

        composeView = ComposeView(context).apply {
            id = composeContentId
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val dark = isSystemInDarkTheme()

                SideEffect {
                    window?.let { window ->
                        WindowCompat.getInsetsController(window, window.decorView).apply {
                            isAppearanceLightStatusBars = !dark
                            isAppearanceLightNavigationBars = !dark
                        }
                    }
                }

                this@HostComposeDialog.Content()
            }
        }
        setContentView(composeView!!)
        window?.setLayout(MATCH_PARENT, MATCH_PARENT)
        host.application.registerActivityLifecycleCallbacks(hostCallbacks)
    }

    override fun onStop() {
        host.application.unregisterActivityLifecycleCallbacks(hostCallbacks)
        composeView?.disposeComposition()
        composeView = null
        super.onStop()
    }

    @Composable
    protected abstract fun Content()
}
