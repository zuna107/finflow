package com.finflow.data.local

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.StatFs
import java.util.Locale

data class DeviceSpecReport(
    val totalRamGb: Double,
    val freeStorageMb: Long,
    val isArm64: Boolean,
    val androidApi: Int,
    val ramOk: Boolean,
    val storageOk: Boolean,
    val cpuOk: Boolean,
    val apiOk: Boolean
) {
    val isCompatible: Boolean
        get() = ramOk && storageOk && cpuOk && apiOk

    fun formattedRam(): String = String.format(Locale.US, "%.1f GB", totalRamGb)

    fun formattedStorage(): String = if (freeStorageMb >= 1024L) {
        String.format(Locale.US, "%.1f GB", freeStorageMb / 1024.0)
    } else {
        "$freeStorageMb MB"
    }
}

object DeviceAiSpecChecker {
    const val MIN_RAM_EFFECTIVE_GB = 3.5
    const val MIN_RAM_DISPLAY_LABEL = "Min. 4 GB"
    const val MIN_FREE_STORAGE_MB = 1000L
    const val MIN_ANDROID_API = 28

    fun inspect(context: Context): DeviceSpecReport {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val statFs = StatFs(context.filesDir.absolutePath)
        val freeBytes = statFs.availableBytes

        return evaluate(
            totalRamBytes = memInfo.totalMem,
            freeStorageBytes = freeBytes,
            supportedAbis = Build.SUPPORTED_ABIS.toList(),
            sdkInt = Build.VERSION.SDK_INT
        )
    }

    fun evaluate(
        totalRamBytes: Long,
        freeStorageBytes: Long,
        supportedAbis: List<String>,
        sdkInt: Int
    ): DeviceSpecReport {
        val totalRamGb = totalRamBytes / (1024.0 * 1024.0 * 1024.0)
        val freeStorageMb = freeStorageBytes / (1024L * 1024L)
        val isArm64 = supportedAbis.any { it.equals("arm64-v8a", ignoreCase = true) }

        return DeviceSpecReport(
            totalRamGb = totalRamGb,
            freeStorageMb = freeStorageMb,
            isArm64 = isArm64,
            androidApi = sdkInt,
            ramOk = totalRamGb >= MIN_RAM_EFFECTIVE_GB,
            storageOk = freeStorageMb >= MIN_FREE_STORAGE_MB,
            cpuOk = isArm64,
            apiOk = sdkInt >= MIN_ANDROID_API
        )
    }
}
