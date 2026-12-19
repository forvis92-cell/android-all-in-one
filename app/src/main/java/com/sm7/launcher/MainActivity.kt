package com.sm7.launcher

import android.app.Dialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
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

    // 하단 독 후보 패키지 (기기에 맞게 조정 가능)
    private val naviPackages = listOf(
        "com.skt.tmap.ku",          // 티맵
        "com.nhn.android.nmap",     // 네이버지도
        "net.daum.android.map"      // 카카오맵
    )
    private val musicPackages = listOf(
        "com.google.android.apps.youtube.music",
        "com.spotify.music",
        "com.iloen.melon"
    )

    // 우측 2x3 빠른 실행 앱 그리드 (6개)
    private val quickApps = listOf(
        QuickAppItem("전화", "com.android.dialer"),
        QuickAppItem("티맵", "com.skt.tmap.ku"),
        QuickAppItem("네이버지도", "com.nhn.android.nmap"),
        QuickAppItem("유튜브 뮤직", "com.google.android.apps.youtube.music"),
        QuickAppItem("유튜브", "com.google.android.youtube"),
        QuickAppItem("설정", "com.android.settings")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDock()
        setupWeekCalendar()
        setupQuickAppsGrid()
    }

    private fun setupDock() {
        binding.btnDockHome.setOnClickListener {
            // 현재 런처(홈) 상태 유지
            binding.tvSlotTitle.text = "SM7 COCKPIT"
        }
        binding.btnDockNavi.setOnClickListener {
            AppLauncher.launchFirstInstalled(this, naviPackages, "내비게이션")
        }
        binding.btnDockMusic.setOnClickListener {
            AppLauncher.launchFirstInstalled(this, musicPackages, "음악")
        }
        binding.btnDockApps.setOnClickListener {
            AppLauncher.openAllAppsChooser(this)
        }
        binding.btnDockScreenOff.setOnClickListener {
            showBlackoutOverlay()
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
                setPadding(2, 4, 2, 4)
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
        binding.rvQuickApps.adapter = QuickAppsAdapter(quickApps) { item ->
            AppLauncher.launchInLeftSlot(this, item.packageName)
        }
    }

    private fun showBlackoutOverlay() {
        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val view = View(this).apply {
            setBackgroundColor(Color.BLACK)
            setOnClickListener { dialog.dismiss() }
        }
        dialog.setContentView(view)
        dialog.window?.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        dialog.show()
    }
}
