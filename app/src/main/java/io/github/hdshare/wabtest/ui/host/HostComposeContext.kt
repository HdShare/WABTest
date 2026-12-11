package io.github.hdshare.wabtest.ui.host

import android.content.Context
import android.content.res.Configuration
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import androidx.annotation.StyleRes

class HostComposeContext(
    base: Context,

    @StyleRes themeResId: Int = if (
        base.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    ) android.R.style.Theme_Material_NoActionBar else android.R.style.Theme_Material_Light_NoActionBar,
) : ContextThemeWrapper(base, themeResId) {
    internal val windowThemeResId = themeResId
    private val moduleLoader = HostComposeContext::class.java.classLoader!!

    private val composeLoader = object : ClassLoader(Context::class.java.classLoader) {
        override fun findClass(name: String): Class<*> {
            if (name == "androidx.lifecycle.ReportFragment") {
                try {
                    return base.classLoader.loadClass(name)
                } catch (_: ClassNotFoundException) {

                }
            }
            return try {
                moduleLoader.loadClass(name)
            } catch (_: ClassNotFoundException) {
                base.classLoader.loadClass(name)
            }
        }
    }
    private val inflater by lazy { LayoutInflater.from(base).cloneInContext(this) }

    override fun getClassLoader(): ClassLoader = composeLoader

    override fun getSystemService(name: String): Any? =
        if (name == LAYOUT_INFLATER_SERVICE) inflater else super.getSystemService(name)
}
