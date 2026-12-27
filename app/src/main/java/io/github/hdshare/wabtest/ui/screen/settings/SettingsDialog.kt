package io.github.hdshare.wabtest.ui.screen.settings

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.highcapable.yukihookapi.hook.factory.injectModuleResources
import io.github.hdshare.wabtest.core.expt.ExptManager
import io.github.hdshare.wabtest.core.test.TestManager
import io.github.hdshare.wabtest.ui.host.HostComposeContext
import io.github.hdshare.wabtest.ui.host.HostComposeDialog
import io.github.wlui.components.loading.WLLoading
import io.github.wlui.theme.WLTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.system.exitProcess

class SettingsDialog(private val host: Activity) : HostComposeDialog(
    host,
    HostComposeContext(host).apply { injectModuleResources() },
) {

    companion object {
        fun Activity.restartApp() {
            finishAffinity()
            startActivity(packageManager.getLaunchIntentForPackage(packageName))
            exitProcess(0)
        }

        fun show(ctx: Activity) {
            try {
                SettingsDialog(ctx).show()
            } catch (error: Exception) {
                showError(ctx, error)
            }
        }

        private fun showError(ctx: Activity, error: Exception) {
            if (ctx.isFinishing || ctx.isDestroyed) return
            AlertDialog.Builder(ctx)
                .setTitle("发生异常")
                .setMessage("异常信息:\n$error")
                .setPositiveButton(SettingsAction.RESTART.title) { _, _ -> ctx.restartApp() }
                .show()
        }
    }

    @Composable
    override fun Content() {
        val settings by produceState<SettingsState?>(null) {
            try {
                val sections = withContext(Dispatchers.IO) { TestManager.getList() }
                val beta = sections["beta"].orEmpty()
                value = SettingsState(beta + sections["stable"].orEmpty(), beta.size)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                dismiss()
                showError(host, error)
            }
        }
        val state = settings
        if (state == null) {
            WLTheme {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { WLLoading() }
            }
            return
        }
        SettingsRoute(
            state = state,
            onDismiss = { dismiss() },
            onRestart = { host.restartApp() },
            onDeleteConfig = ExptManager::delMmkvFiles,
            onOpenLink = { url ->
                try {
                    host.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, "没有可打开链接的应用", Toast.LENGTH_SHORT).show()
                }
            },
        )
    }
}
