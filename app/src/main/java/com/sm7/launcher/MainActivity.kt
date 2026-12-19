package com.sm7.launcher

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.CalendarContract
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.sm7.launcher.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var weekOffset = 0
    private val mainHandler = Handler(Looper.getMainLooper())
    private var hasAutoLaunchedThisSession = false

    private val prefs by lazy {
        getSharedPreferences("sm7_launcher_prefs", Context.MODE_PRIVATE)
    }

    private val mapCandidates = listOf(
        QuickAppItem("티맵", "com.skt.tmap.ku", isMapApp = true),
        QuickAppItem("네이버지도", "com.nhn.android.nmap", isMapApp = true),
        QuickAppItem("카카오맵", "net.daum.android.map", isMapApp = true)
    )

    // 우측 2x3 빠른 실행 앱 그리드 (6개)
    private val quickApps = listOf(
        QuickAppItem("전화", "com.android.dialer"),
        QuickAppItem("티맵", "com.skt.tmap.ku", isMapApp = true),
        QuickAppItem("네이버지도", "com.nhn.android.nmap", isMapApp = true),
        QuickAppItem("카카오맵", "net.daum.android.map", isMapApp = true),
        QuickAppItem("유튜브 뮤직", "com.google.android.apps.youtube.music"),
        QuickAppItem("설정", "com.android.settings")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ensureDefaultMapConfigured()
        updateMapSlotLabel()
        setupMapSlot()
        setupWeekCalendar()
        setupQuickAppsGrid()

        if (isAutoLaunchEnabled() && !hasAutoLaunchedThisSession) {
            hasAutoLaunchedThisSession = true
            scheduleAutoLaunchMap()
        }
    }

    override fun onResume() {
        super.onResume()
        updateMapSlotLabel()
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacksAndMessages(null)
    }

    private fun scheduleAutoLaunchMap() {
        mainHandler.postDelayed({
            if (!isFinishing && !isDestroyed) {
                val targetPkg = getActiveMapPackage()
                recordLastUsedMap(targetPkg)
                AppLauncher.launchInLeftSlot(this, targetPkg)
            }
        }, 450L)
    }

    private fun isAutoLaunchEnabled(): Boolean {
        return prefs.getBoolean(KEY_AUTO_LAUNCH, true)
    }

    private fun setAutoLaunchEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_LAUNCH, enabled).apply()
        val state = if (enabled) "켜짐" else "꺼짐"
        Toast.makeText(this, "좌측 지도 자동 실행: $state", Toast.LENGTH_SHORT).show()
    }

    private fun ensureDefaultMapConfigured() {
        val pm = packageManager
        val detected = mapCandidates.firstOrNull { pm.getLaunchIntentForPackage(it.packageName) != null }
            ?.packageName ?: mapCandidates.first().packageName

        if (prefs.getString(KEY_LAST_MAP, null).isNullOrBlank()) {
            prefs.edit().putString(KEY_LAST_MAP, detected).apply()
        }
        if (prefs.getString(KEY_PINNED_MAP, null).isNullOrBlank()) {
            prefs.edit().putString(KEY_PINNED_MAP, detected).apply()
        }
    }

    private fun getMapMode(): String {
        return prefs.getString(KEY_MAP_MODE, MODE_LAST_USED) ?: MODE_LAST_USED
    }

    private fun getActiveMapPackage(): String {
        val fallback = mapCandidates.first().packageName
        return if (getMapMode() == MODE_PINNED) {
            prefs.getString(KEY_PINNED_MAP, null)
                ?: prefs.getString(KEY_LAST_MAP, fallback)
                ?: fallback
        } else {
            prefs.getString(KEY_LAST_MAP, null)
                ?: prefs.getString(KEY_PINNED_MAP, fallback)
                ?: fallback
        }
    }

    private fun recordLastUsedMap(packageName: String) {
        prefs.edit().putString(KEY_LAST_MAP, packageName).apply()
        updateMapSlotLabel()
    }

    private fun setPinnedMap(packageName: String, label: String, switchToPinned: Boolean = true) {
        val editor = prefs.edit()
            .putString(KEY_PINNED_MAP, packageName)
            .putString(KEY_LAST_MAP, packageName)
        if (switchToPinned) {
            editor.putString(KEY_MAP_MODE, MODE_PINNED)
        }
        editor.apply()
        updateMapSlotLabel()
        val modeText = if (switchToPinned) "고정" else "마지막 사용"
        Toast.makeText(this, "좌측 지도: '$label' ($modeText)", Toast.LENGTH_SHORT).show()
    }

    private fun setMapMode(mode: String) {
        prefs.edit().putString(KEY_MAP_MODE, mode).apply()
        updateMapSlotLabel()
        val label = if (mode == MODE_PINNED) "선택한 지도 고정" else "마지막 사용 지도 유지"
        Toast.makeText(this, "모드 변경: $label", Toast.LENGTH_SHORT).show()
    }

    private fun updateMapSlotLabel() {
        val mode = getMapMode()
        val pkg = getActiveMapPackage()
        val label = mapCandidates.firstOrNull { it.packageName == pkg }?.label ?: pkg
        val modeBadge = if (mode == MODE_PINNED) "고정" else "최근 사용"
        val autoBadge = if (isAutoLaunchEnabled()) "자동 실행 ON" else "자동 실행 OFF"
        binding.tvSlotTitle.text = "$label · $modeBadge"
        binding.tvSlotSubtitle.text = "$autoBadge · 탭: 지도 실행 · 길게 누르기: 설정"
    }

    private fun setupMapSlot() {
        binding.leftSlotContainer.setOnClickListener {
            val targetPkg = getActiveMapPackage()
            recordLastUsedMap(targetPkg)
            AppLauncher.launchInLeftSlot(this, targetPkg)
        }
        binding.leftSlotContainer.setOnLongClickListener {
            showMapModeAndPickerDialog()
            true
        }
    }

    private fun showMapModeAndPickerDialog() {
        val currentMode = getMapMode()
        val autoOn = isAutoLaunchEnabled()
        val pinnedPkg = prefs.getString(KEY_PINNED_MAP, mapCandidates.first().packageName)
        val pinnedLabel = mapCandidates.firstOrNull { it.packageName == pinnedPkg }?.label ?: "티맵"

        val options = arrayOf(
            if (currentMode == MODE_LAST_USED) "✓ 마지막 사용 지도 계속 띄우기 (현재)" else "마지막 사용 지도 계속 띄우기",
            if (currentMode == MODE_PINNED) "✓ 선택한 지도 고정: $pinnedLabel (현재)" else "선택한 지도 고정 (현재: $pinnedLabel)",
            "지도 앱 선택해서 고정하기...",
            if (autoOn) "자동 실행 끄기 (현재: ON)" else "자동 실행 켜기 (현재: OFF)"
        )

        AlertDialog.Builder(this)
            .setTitle("좌측 지도 앱 동작 설정")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> {
                        setMapMode(MODE_LAST_USED)
                        AppLauncher.launchInLeftSlot(this, getActiveMapPackage())
                    }
                    1 -> {
                        setMapMode(MODE_PINNED)
                        AppLauncher.launchInLeftSlot(this, getActiveMapPackage())
                    }
                    2 -> showMapPickerDialog()
                    3 -> {
                        setAutoLaunchEnabled(!autoOn)
                        updateMapSlotLabel()
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("닫기", null)
            .show()
    }

    private fun showMapPickerDialog() {
        val labels = mapCandidates.map { it.label }.toTypedArray()
        val currentIdx = mapCandidates.indexOfFirst { it.packageName == getActiveMapPackage() }
            .coerceAtLeast(0)

        AlertDialog.Builder(this)
            .setTitle("계속 띄울 지도 앱 선택")
            .setSingleChoiceItems(labels, currentIdx) { dialog, which ->
                val chosen = mapCandidates[which]
                setPinnedMap(chosen.packageName, chosen.label, switchToPinned = true)
                AppLauncher.launchInLeftSlot(this, chosen.packageName)
                dialog.dismiss()
            }
            .setNegativeButton("취소", null)
            .show()
    }

    private fun openGoogleCalendar() {
        val calIntent = packageManager.getLaunchIntentForPackage(GOOGLE_CALENDAR_PKG)
        if (calIntent != null) {
            calIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(calIntent)
            return
        }
        val fallback = Intent(Intent.ACTION_VIEW).apply {
            data = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").build()
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(fallback)
        } catch (e: Exception) {
            Toast.makeText(this, "구글 캘린더 앱이 설치되어 있지 않습니다", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupWeekCalendar() {
        binding.btnPrevWeek.setOnClickListener {
            weekOffset -= 1
            renderWeekCalendar()
        }
        binding.btnNextWeek.setOnClickListener {
            weekOffset += 1
            renderWeekCalendar()
        }
        binding.tvWeekTitle.setOnClickListener { openGoogleCalendar() }
        binding.weekCalendarRow.setOnClickListener { openGoogleCalendar() }
        binding.btnOpenGoogleCalendar.setOnClickListener { openGoogleCalendar() }
        renderWeekCalendar()
    }

    private fun renderWeekCalendar() {
        val today = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.SUNDAY
            add(Calendar.WEEK_OF_YEAR, weekOffset)
            set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
        }

        val headerFormat = SimpleDateFormat("yyyy년 M월", Locale.KOREA)
        binding.tvWeekTitle.text = headerFormat.format(cal.time)

        val dayNames = listOf("일", "월", "화", "수", "목", "금", "토")
        binding.weekCalendarRow.removeAllViews()

        for (i in 0 until 7) {
            val isToday = cal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)

            val col = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setPadding(2, 6, 2, 6)
            }

            val tvDow = TextView(this).apply {
                text = dayNames[i]
                textSize = 11f
                gravity = Gravity.CENTER
                setTextColor(
                    when (i) {
                        0 -> Color.parseColor("#E07A7A")
                        6 -> Color.parseColor("#7AA2E0")
                        else -> ContextCompat.getColor(this@MainActivity, R.color.text_secondary)
                    }
                )
            }

            val sizePx = (28 * resources.displayMetrics.density).toInt()
            val tvDay = TextView(this).apply {
                text = cal.get(Calendar.DAY_OF_MONTH).toString()
                textSize = 13f
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                    topMargin = (4 * resources.displayMetrics.density).toInt()
                }
                if (isToday) {
                    setBackgroundResource(R.drawable.bg_day_today)
                    setTextColor(Color.parseColor("#0D0D0F"))
                } else {
                    setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                }
            }

            col.addView(tvDow)
            col.addView(tvDay)
            binding.weekCalendarRow.addView(col)
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
    }

    private fun setupQuickAppsGrid() {
        binding.rvQuickApps.layoutManager = GridLayoutManager(this, 2)
        binding.rvQuickApps.adapter = QuickAppsAdapter(
            items = quickApps,
            onClick = { item ->
                if (item.isMapApp) {
                    recordLastUsedMap(item.packageName)
                    if (getMapMode() == MODE_PINNED) {
                        prefs.edit().putString(KEY_PINNED_MAP, item.packageName).apply()
                        updateMapSlotLabel()
                    }
                }
                AppLauncher.launchInLeftSlot(this, item.packageName)
            },
            onLongClick = { item ->
                if (item.isMapApp) {
                    setPinnedMap(item.packageName, item.label, switchToPinned = true)
                    true
                } else {
                    false
                }
            }
        )
    }

    companion object {
        private const val KEY_MAP_MODE = "map_mode"
        private const val KEY_LAST_MAP = "last_used_map_package"
        private const val KEY_PINNED_MAP = "pinned_map_package"
        private const val KEY_AUTO_LAUNCH = "auto_launch_map"
        private const val MODE_LAST_USED = "last_used"
        private const val MODE_PINNED = "pinned"
        private const val GOOGLE_CALENDAR_PKG = "com.google.android.calendar"
    }
}
