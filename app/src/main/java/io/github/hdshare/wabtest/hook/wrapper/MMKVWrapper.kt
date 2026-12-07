package io.github.hdshare.wabtest.hook.wrapper

import com.highcapable.kavaref.KavaRef.Companion.asResolver
import com.highcapable.kavaref.KavaRef.Companion.resolve
import io.github.hdshare.wabtest.hook.HostData.toHostClazz

class MMKVWrapper private constructor(private val mmkv: Any) {

    companion object {
        const val SINGLE_PROCESS_MODE = 1 shl 0
        const val MULTI_PROCESS_MODE = 1 shl 1

        private fun mmkvWithID(mmapID: String, mode: Int): Any {
            return "com.tencent.mmkv.MMKV".toHostClazz().resolve().firstMethod {
                name = "mmkvWithID"
                parameters(String::class, Int::class)
            }.invoke(mmapID, mode)!!
        }

        fun get(name: String, mode: Int): MMKVWrapper {
            return MMKVWrapper(mmkvWithID(name, mode))
        }
    }

    fun containsKey(key: String): Boolean {
        return mmkv.asResolver().firstMethod {
            returnType = Boolean::class
            name = "containsKey"
            parameters(String::class)
        }.invoke<Boolean>(key)!!
    }

    fun putInt(key: String, value: Int) {
        mmkv.asResolver().firstMethod {
            name = "putInt"
            parameters(String::class, Int::class)
        }.invoke(key, value)
    }

    fun getInt(key: String, defValue: Int): Int {
        return mmkv.asResolver().firstMethod {
            returnType = Int::class
            name = "getInt"
            parameters(String::class, Int::class)
        }.invoke<Int>(key, defValue)!!
    }

    fun putString(key: String, value: String) {
        mmkv.asResolver().firstMethod {
            name = "putString"
            parameters(String::class, String::class)
        }.invoke(key, value)
    }

    fun getString(key: String, defValue: String): String {
        return mmkv.asResolver().firstMethod {
            returnType = String::class
            name = "getString"
            parameters(String::class, String::class)
        }.invoke<String>(key, defValue)!!
    }

    fun putBytes(key: String, value: ByteArray) {
        mmkv.asResolver().firstMethod {
            name = "putBytes"
            parameters(String::class, ByteArray::class)
        }.invoke(key, value)
    }

    fun getBytes(key: String, defValue: ByteArray): ByteArray {
        return mmkv.asResolver().firstMethod {
            returnType = ByteArray::class
            name = "getBytes"
            parameters(String::class, ByteArray::class)
        }.invoke<ByteArray>(key, defValue)!!
    }
}
