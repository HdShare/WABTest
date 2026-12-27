package io.github.hdshare.wabtest.core.expt

import io.github.hdshare.wabtest.hook.HostData
import io.github.hdshare.wabtest.hook.wrapper.ConfigWrapper
import io.github.hdshare.wabtest.hook.wrapper.MMKVWrapper
import io.github.hdshare.wabtest.util.Base64Util
import io.github.hdshare.wabtest.util.JsonUtil
import java.io.File
import java.io.IOException
import java.nio.file.Files

object ExptManager {
    // TODO 切换账号有问题 预期 待修复
    private val uin by lazy { ConfigWrapper.get("system_config_prefs").getUin() }
    private val appKeyName by lazy { "${uin}_WxExptAppKeyMmkv" }
    private val appKeyMmkv by lazy { MMKVWrapper.get(appKeyName, MMKVWrapper.SINGLE_PROCESS_MODE) }
    private val appIdName by lazy { "${uin}_WxExptAppIdMmkv" }
    private val appIdMmkv by lazy { MMKVWrapper.get(appIdName, MMKVWrapper.SINGLE_PROCESS_MODE) }

    private const val FAKE_EXPT_ID = 99999

    private fun getMmkvFiles(): List<File> {
        val rootDir = File(HostData.appContext.filesDir, "mmkv")
        return listOf(File(rootDir, appKeyName), File(rootDir, appIdName))
    }

    fun delMmkvFiles(): Boolean {
        var success = true
        for (file in getMmkvFiles()) {
            try {
                Files.deleteIfExists(file.toPath())
            } catch (_: IOException) {
                success = false
            } catch (_: SecurityException) {
                success = false
            }
        }
        return success
    }

    fun getValue(exptKey: String): String? {
        return if (appKeyMmkv.containsKey(exptKey)) {
            val exptId = appKeyMmkv.getInt(exptKey, FAKE_EXPT_ID)
            val itemStr = if (exptId != FAKE_EXPT_ID) { // 读取 下发
                val defStr = JsonUtil.toJson(ExptItem(exptId))
                appIdMmkv.getString(exptId.toString(), defStr)
            } else { // 读取 伪造
                val defStr = JsonUtil.toJson(ExptItem(FAKE_EXPT_ID))
                appIdMmkv.getString(FAKE_EXPT_ID.toString(), defStr)
            }
            val itemObj = JsonUtil.fromJson<ExptItem>(itemStr)
            val arg = itemObj.args.firstOrNull { arg -> arg.key == exptKey }
            if (arg != null) {
                Base64Util.decode(arg.value)
            } else null
        } else null
    }

    fun putValue(exptKey: String, argValue: String) {
        val exptId = appKeyMmkv.getInt(exptKey, FAKE_EXPT_ID)
        val defStr = JsonUtil.toJson(ExptItem(exptId))
        val itemStr = appIdMmkv.getString(exptId.toString(), defStr)
        val itemObj = JsonUtil.fromJson<ExptItem>(itemStr)
        itemObj.args.apply {
            val arg = firstOrNull { arg -> arg.key == exptKey }
            if (arg != null) {
                arg.value = Base64Util.encode(argValue) // 修改 下发或伪造
            } else {
                add(ExptArg(exptKey, Base64Util.encode(argValue))) // 追加 伪造
            }
        }
        appIdMmkv.putString(exptId.toString(), JsonUtil.toJson(itemObj))
        if (exptId == FAKE_EXPT_ID && !appKeyMmkv.containsKey(exptKey)) {
            appKeyMmkv.putInt(exptKey, FAKE_EXPT_ID) // 写入 伪造
        }
    }
}
