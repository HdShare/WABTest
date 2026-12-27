package io.github.hdshare.wabtest.core.test

import com.highcapable.yukihookapi.hook.factory.injectModuleResources
import io.github.hdshare.wabtest.hook.HostData.appContext
import io.github.hdshare.wabtest.util.JsonUtil

object TestManager {
    private const val JSON_FILE = "abtest.json"

    fun getList(): Map<String, List<TestItem>> {
        val ctx = appContext.also { it.injectModuleResources() }
        val json = ctx.assets.open(JSON_FILE).bufferedReader().use { it.readText() }
        return JsonUtil.fromJson(json)
    }

    fun getOptionAlias(options: List<ConfigOption>, value: String?): String? {
        return value?.let {
            options.firstOrNull { it.value == value }?.alias ?: "未知$value"
        }
    }
}
