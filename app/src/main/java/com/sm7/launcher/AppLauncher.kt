package com.sm7.launcher

import android.app.Activity
import android.app.ActivityOptions
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.util.DisplayMetrics
import android.widget.Toast

object AppLauncher {

    fun launchInLeftSlot(activity: Activity, packageName: String) {
        val intent = activity.packageManager.getLaunchIntentForPackage(packageName)
        if (intent == null) {
            Toast.makeText(activity, "앱이 설치되어 있지 않습니다: $packageName", Toast.LENGTH_SHORT).show()
            return
        }

        intent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            try {
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                activity.windowManager.defaultDisplay.getRealMetrics(metrics)

                val leftWidth = (metrics.widthPixels * 0.70f).toInt().coerceAtLeast(320)
                val bounds = Rect(0, 0, leftWidth, metrics.heightPixels)

                val options = ActivityOptions.makeBasic().apply {
                    setLaunchBounds(bounds)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        try {
                            val method = ActivityOptions::class.java.getMethod(
                                "setLaunchWindowingMode",
                                Int::class.javaPrimitiveType
                            )
                            method.invoke(this, 5) // WINDOWING_MODE_FREEFORM (펌웨어 지원 시)
                        } catch (_: Exception) {
                            // 미지원 펌웨어는 bounds만 적용
                        }
                    }
                }
                activity.startActivity(intent, options.toBundle())
                return
            } catch (_: Exception) {
                // Fallback below
            }
        }

        try {
            activity.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(activity, "앱 실행 실패: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
