package io.github.hdshare.wabtest.ui.screen.settings

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import com.highcapable.yukihookapi.hook.factory.injectModuleResources
import io.github.hdshare.wabtest.core.expt.ExptManager
import io.github.hdshare.wabtest.core.test.TestManager
import io.github.hdshare.wabtest.ui.host.HostComposeContext
import io.github.hdshare.wabtest.ui.host.HostComposeDialog
import kotlin.system.exitProcess

class SettingDialog(private val host: Activity) : HostComposeDialog(
    host,
    HostComposeContext(host).apply { injectModuleResources() },
) {

    private val groups = TestManager.getList()

    companion object {
        fun Activity.restartApp() {
            finishAffinity()
            startActivity(packageManager.getLaunchIntentForPackage(packageName))
            exitProcess(0)
        }

        fun show(ctx: Activity) {
            try {
                SettingDialog(ctx.apply { injectModuleResources() }).show()
            } catch (error: Exception) {
                AlertDialog.Builder(ctx)
                    .setTitle("发生异常")
                    .setMessage("异常信息:\n$error")
                    .setPositiveButton("重启宿主") { _, _ -> ctx.restartApp() }
                    .show()
            }
        }
    }

    @Composable
    override fun Content() {
        SettingsRoute(
            groups = groups,
            onDismiss = { dismiss() },
            onRestart = { host.restartApp() },
            onDeleteConfig = { if (ExptManager.delMmkvFiles()) host.restartApp() else dismiss() },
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
