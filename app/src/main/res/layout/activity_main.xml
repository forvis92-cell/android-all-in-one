<!-- 우측 패널 내부 상단 시계: 완전히 숨김 -->
<TextClock
    android:id="@+id/rightClock"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:visibility="gone" />

<!-- 좌측 70% 영역 루트: 위로 쓸어올리는 제스처를 감지할 컨테이너 -->
<FrameLayout
    android:id="@+id/leftStageContainer"
    android:layout_width="0dp"
    android:layout_height="match_parent"
    android:layout_weight="7">

    <!-- 기본 대기/오류 안내 패널 (지도 실행 성공 시 자동 숨김) -->
    <LinearLayout
        android:id="@+id/cockpitPlaceholder"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:gravity="center"
        android:orientation="vertical">

        <TextView
            android:id="@+id/txtStatusTitle"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="SM7 COCKPIT"
            android:textColor="#FFFFFF"
            android:textSize="22sp"
            android:textStyle="bold" />

        <TextView
            android:id="@+id/txtStatusSub"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginTop="8dp"
            android:text="지도를 불러오는 중..."
            android:textColor="#AAAAAA"
            android:textSize="14sp" />
    </LinearLayout>

    <!-- 하단 독: 평소에는 숨김, 아래->위 스와이프 시 올라옴 -->
    <LinearLayout
        android:id="@+id/bottomDock"
        android:layout_width="match_parent"
        android:layout_height="64dp"
        android:layout_gravity="bottom"
        android:background="#CC121212"
        android:gravity="center"
        android:orientation="horizontal"
        android:visibility="gone"
        android:translationY="120dp"
        android:alpha="0">
        <!-- 기존 홈 / 내비 / 음악 / 전체 앱 / 화면 끄기 버튼 유지 -->
    </LinearLayout>

    <!-- 하단 가장자리 터치 감지용 투명 제스처 바 (48dp 높이) -->
    <View
        android:id="@+id/dockGestureZone"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:layout_gravity="bottom"
        android:background="@android:color/transparent" />
</FrameLayout>
