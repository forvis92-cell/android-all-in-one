package com.sm7.launcher

import android.app.ActivityOptions
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.widget.Toast

object AppLauncher {

    /**
     * Freeform 영역 지정(좌측 70%) -> 인접 실행 -> 일반 실행 순 폴백
     */
    fun launchInLeftSlot(context: Context, packageName: String) {
        val pm = context.packageManager
        val intent = pm.getLaunchIntentForPackage(packageName)
        if (intent == null) {
            Toast.makeText(context, "앱을 찾을 수 없습니다: $packageName", Toast.LENGTH_SHORT).show()
            return
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val dm = context.resources.displayMetrics
        val leftBounds = Rect(0, 0, (dm.widthPixels * 0.70f).toInt(), dm.heightPixels)

        // 1) Freeform 영역 지정 시도
        try {
            val options = ActivityOptions.makeBasic()
            options.setLaunchBounds(leftBounds)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                options.javaClass.getMethod("setLaunchWindowingMode", Int::class.javaPrimitiveType)
                    .invoke(options, 5) // WINDOWING_MODE_FREEFORM
            }
            context.startActivity(intent, options.toBundle())
            return
        } catch (e: Exception) {
            // 2단계 폴백으로 진행
        }

        // 2) 인접(Adjacent) 실행 폴백
        try {
            val adjacentIntent = Intent(intent).apply {
                addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
            }
            context.startActivity(adjacentIntent)
            return
        } catch (e: Exception) {
            // 3단계 폴백으로 진행
        }

        // 3) 일반 실행 폴백
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "실행 실패: $packageName", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 여러 후보 패키지 중 기기에 설치된 첫 번째 앱 실행
     */
    fun launchFirstInstalled(context: Context, candidates: List<String>, fallbackLabel: String) {
        val pm = context.packageManager
        val found = candidates.firstOrNull { pkg -> pm.getLaunchIntentForPackage(pkg) != null }
        if (found != null) {
            launchInLeftSlot(context, found)
        } else {
            Toast.makeText(context, "$fallbackLabel 앱이 설치되어 있지 않습니다", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * 런처 선택창으로 전체 앱 열기
     */
    fun openAllAppsChooser(context: Context) {
        try {
            val mainIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val chooser = Intent.createChooser(mainIntent, "전체 앱")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "전체 앱 목록을 열 수 없습니다", Toast.LENGTH_SHORT).show()
        }
    }
}
