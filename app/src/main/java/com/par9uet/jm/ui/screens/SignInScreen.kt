package com.par9uet.jm.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import com.kizitonwose.calendar.compose.CalendarState
import com.kizitonwose.calendar.compose.ContentHeightMode
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.CalendarMonth
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.OutDateStyle
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.yearMonth
import com.par9uet.jm.data.models.COMIC_API_SOURCE_BUILTIN
import com.par9uet.jm.data.models.COMIC_API_SOURCE_MIXED
import com.par9uet.jm.data.models.SignInHistoryMonth
import com.par9uet.jm.data.models.SignInHistoryOption
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.store.UserManager
import com.par9uet.jm.ui.components.DialogEnterAnimation
import com.par9uet.jm.ui.models.CommonUIState
import com.par9uet.jm.ui.theme.ExtendedTheme
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionStandardEasing
import com.par9uet.jm.ui.viewModel.UserViewModel
import com.par9uet.jm.utils.FULL_SIGN_REWARD_HINT
import com.par9uet.jm.utils.REWARD_CALENDAR_MONTH_COUNT
import com.par9uet.jm.utils.buildRewardCalendarMonths
import com.par9uet.jm.utils.checkInSubmissionKey
import com.par9uet.jm.utils.datePickerMillisToLocalDate
import com.par9uet.jm.utils.formatMakeupStatus
import com.par9uet.jm.utils.fullSignRewardSubmissionKey
import com.par9uet.jm.utils.hasObtainedMonthReward
import com.par9uet.jm.utils.isMakeupDateAllowed
import com.par9uet.jm.utils.isMonthFullySigned
import com.par9uet.jm.utils.isRewardMonthCurrent
import com.par9uet.jm.utils.localDateToDatePickerMillis
import com.par9uet.jm.utils.obtainedRewardMonthCount
import java.time.LocalDate
import kotlin.math.max
import kotlinx.coroutines.flow.filter
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel

private val weekTextMap = mapOf(
    1 to "一",
    2 to "二",
    3 to "三",
    4 to "四",
    5 to "五",
    6 to "六",
    7 to "七",
)

@Composable
fun rememberFirstVisibleMonthAfterScroll(state: CalendarState): CalendarMonth {
    val visibleMonth = remember(state) { mutableStateOf(state.firstVisibleMonth) }
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress }
            .filter { scrolling -> !scrolling }
            .collect { visibleMonth.value = state.firstVisibleMonth }
    }
    return visibleMonth.value
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    userViewModel: UserViewModel = koinActivityViewModel(),
    userManager: UserManager = getKoin().get(),
    localSettingManager: LocalSettingManager = getKoin().get(),
) {
    val mainNavController = LocalMainNavController.current
    val isLogin by userManager.isLoginState.collectAsStateWithLifecycle()
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val userState by userManager.userState.collectAsStateWithLifecycle()
    val userId = userState.data?.id ?: 0
    val supportsMakeup = localSetting.comicApiSource == COMIC_API_SOURCE_BUILTIN ||
        localSetting.comicApiSource == COMIC_API_SOURCE_MIXED
    val today = remember { LocalDate.now() }
    val daysOfWeek = remember { daysOfWeek() }
    val currentMonth = remember(today) { today.yearMonth }
    val startMonth = remember { currentMonth.minusMonths(500) }
    val endMonth = remember { currentMonth.plusMonths(500) }
    val signDataState by userViewModel.signDataState.collectAsStateWithLifecycle()
    val signInState by userViewModel.signInState.collectAsStateWithLifecycle()
    val localCheckInSubmissions by userViewModel.localCheckInSubmissions.collectAsStateWithLifecycle()
    val makeupCheckInState by userViewModel.makeupCheckInState.collectAsStateWithLifecycle()
    val signInHistoryOptionsState by userViewModel.signInHistoryOptionsState.collectAsStateWithLifecycle()
    val selectedSignInHistoryYear by userViewModel.selectedSignInHistoryYear.collectAsStateWithLifecycle()
    val signInHistoryMonthsState by userViewModel.signInHistoryMonthsState.collectAsStateWithLifecycle()
    val claimFullSignRewardState by userViewModel.claimFullSignRewardState.collectAsStateWithLifecycle()
    val localFullSignRewards by userViewModel.localFullSignRewards.collectAsStateWithLifecycle()
    var previewRewardMonth by remember { mutableStateOf<SignInHistoryMonth?>(null) }
    var showMakeupDatePicker by remember { mutableStateOf(false) }
    val signMaxDay by remember {
        derivedStateOf {
            signDataState.data?.dateMap?.entries?.fold(mutableListOf(0, 0)) { acc, item ->
                if (item.value.isSign) {
                    acc[1] += 1
                    acc[0] = max(acc[0], acc[1])
                } else {
                    acc[1] = 0
                }
                acc
            }?.get(0) ?: 0
        }
    }
    LaunchedEffect(isLogin) {
        if (isLogin) {
            userViewModel.getSignInData()
        } else {
            mainNavController.navigate("login")
        }
    }
    LaunchedEffect(isLogin) {
        if (isLogin) {
            userViewModel.getSignInHistoryOptions()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("每日签到") },
                navigationIcon = {
                    IconButton(onClick = { mainNavController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            isRefreshing = signDataState.isLoading,
            onRefresh = {
                if (isLogin) {
                    userViewModel.refreshSignInPage()
                } else {
                    mainNavController.navigate("login")
                }
            }
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 月份标题
                        val state = rememberCalendarState(
                            startMonth = startMonth,
                            endMonth = endMonth,
                            firstVisibleMonth = currentMonth,
                            firstDayOfWeek = daysOfWeek.first(),
                            outDateStyle = OutDateStyle.EndOfGrid,
                        )
                        val visibleMonth = rememberFirstVisibleMonthAfterScroll(state)
                        val title = visibleMonth.yearMonth.toString() + when {
                            signDataState.data != null -> "【${signDataState.data?.eventName ?: ""}】"
                            else -> ""
                        }
                        Text(
                            text = title,
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Medium,
                        )

                        // 日历
                        HorizontalCalendar(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            state = state,
                            calendarScrollPaged = true,
                            contentHeightMode = ContentHeightMode.Fill,
                            monthHeader = {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 2.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        for (dayOfWeek in daysOfWeek) {
                                            Text(
                                                modifier = Modifier.weight(1f),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.labelMedium,
                                                text = weekTextMap[dayOfWeek.value] ?: ""
                                            )
                                        }
                                    }
                                }
                            },
                            dayContent = { day ->
                                if (day.position == DayPosition.MonthDate) {
                                    var isSign = false
                                    var hasExtraBonus = false
                                    val signData = signDataState.data
                                    if (signData != null && day.date.yearMonth == currentMonth) {
                                        val data = signData.dateMap[day.date.dayOfMonth]
                                        isSign = data?.isSign ?: false
                                        hasExtraBonus = data?.hasExtraBonus ?: false
                                    }
                                    Day(
                                        day = day,
                                        isToday = day.date == today,
                                        isSign = isSign,
                                        hasExtraBonus = hasExtraBonus,
                                    )
                                }
                            }
                        )

                        // 连续签到天数
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "已连续签到 ${signMaxDay} 天",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // 签到进度指示器
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            for (i in 0 until 7) {
                                key(i) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (i < signMaxDay) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            ) {
                                                Icon(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .padding(2.dp),
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .size(16.dp)
                                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                                            )
                                        }
                                        Text(
                                            text = "${i + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // 签到奖励信息
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "连续签到3天：额外 ${signDataState.data?.threeDaysCoin ?: 0} 金币 + ${signDataState.data?.threeDaysExp ?: 0} 经验",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "连续签到7天：额外 ${signDataState.data?.sevenDaysCoin ?: 0} 金币 + ${signDataState.data?.sevenDaysExp ?: 0} 经验",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (supportsMakeup) {
                                    Text(
                                        text = formatMakeupStatus(
                                            used = signDataState.data?.makeupUsed,
                                            limit = signDataState.data?.makeupLimit,
                                            available = signDataState.data?.makeupAvailable,
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // 签到与补签按钮
                        val todayDayOfMonth = today.dayOfMonth
                        val isTodaySigned = signDataState.data?.dateMap?.get(todayDayOfMonth)?.isSign == true ||
                            checkInSubmissionKey(userId, today) in localCheckInSubmissions
                        val canMakeup = supportsMakeup &&
                            isLogin &&
                            !signDataState.isLoading &&
                            !makeupCheckInState.isLoading &&
                            signDataState.data?.makeupAvailable == true
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (supportsMakeup) {
                                OutlinedButton(
                                    enabled = canMakeup,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                    shape = MaterialTheme.shapes.large,
                                    onClick = { showMakeupDatePicker = true },
                                ) {
                                    if (makeupCheckInState.isLoading) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                            )
                                            Text("补签中", style = MaterialTheme.typography.labelLarge)
                                        }
                                    } else {
                                        Text("补签", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                            Button(
                                enabled = !signDataState.isLoading && !signInState.isLoading && !isTodaySigned,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = MaterialTheme.shapes.large,
                                onClick = {
                                    if (isLogin) {
                                        userViewModel.signIn()
                                    } else {
                                        mainNavController.navigate("login")
                                    }
                                }
                            ) {
                                when {
                                    signInState.isLoading -> {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Text("签到中", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                    isTodaySigned -> Text("今日已签到", style = MaterialTheme.typography.labelLarge)
                                    else -> Text("签到", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }

                        // 自动签到开关：与启动任务共用 localSetting.autoSignInEnabled
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        localSettingManager.updateAutoSignInEnabled(!localSetting.autoSignInEnabled)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EventAvailable,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "自动签到",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = if (localSetting.autoSignInEnabled) {
                                            "已开启 · 启动应用时今日未签到将自动签到"
                                        } else {
                                            "已关闭 · 启动应用时不会自动签到"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = localSetting.autoSignInEnabled,
                                    onCheckedChange = {
                                        localSettingManager.updateAutoSignInEnabled(it)
                                    },
                                )
                            }
                        }

                        if (isLogin) {
                            // 全签奖励：整月全签后可领取，领取后在下方「历年全签礼」查看
                            val isAllMonthSigned = isMonthFullySigned(
                                signDataState.data?.dateMap?.values?.map { it.isSign }.orEmpty()
                            )
                            val currentYearSelected = selectedSignInHistoryYear?.trim() == today.year.toString()
                            val obtainedCurrentMonth = currentYearSelected && hasObtainedMonthReward(
                                months = signInHistoryMonthsState.data.orEmpty(),
                                year = today.year,
                                month = today.monthValue,
                            )
                            val isFullSignRewardClaimed = obtainedCurrentMonth ||
                                fullSignRewardSubmissionKey(userId, today.year, today.monthValue) in localFullSignRewards
                            val canClaimFullSignReward = signDataState.data != null &&
                                isAllMonthSigned &&
                                !isFullSignRewardClaimed &&
                                !claimFullSignRewardState.isLoading &&
                                !signDataState.isLoading
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                OutlinedButton(
                                    enabled = canClaimFullSignReward,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = MaterialTheme.shapes.large,
                                    onClick = { userViewModel.claimFullSignReward() },
                                ) {
                                    if (claimFullSignRewardState.isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("领取中", style = MaterialTheme.typography.labelLarge)
                                    } else {
                                        Text(
                                            text = when {
                                                isFullSignRewardClaimed -> "本月全签礼已领取"
                                                isAllMonthSigned -> "全签奖励"
                                                else -> "全签奖励（整月签到后可领）"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                                Text(
                                    text = FULL_SIGN_REWARD_HINT,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                if (isLogin) {
                    signInRewardHistoryItems(
                        optionsState = signInHistoryOptionsState,
                        selectedYear = selectedSignInHistoryYear,
                        monthsState = signInHistoryMonthsState,
                        currentYear = today.year,
                        currentMonth = today.monthValue,
                        onRetryOptions = { userViewModel.getSignInHistoryOptions() },
                        onSelectYear = { userViewModel.selectSignInHistoryYear(it) },
                        onRetryMonths = {
                            selectedSignInHistoryYear?.let { userViewModel.selectSignInHistoryYear(it) }
                        },
                        onPreviewMonth = { previewRewardMonth = it },
                    )
                }
            }
        }
    }

    if (showMakeupDatePicker) {
        val initialDate = remember(today) { today.minusDays(1) }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = localDateToDatePickerMillis(initialDate),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    isMakeupDateAllowed(datePickerMillisToLocalDate(utcTimeMillis), today)

                override fun isSelectableYear(year: Int): Boolean = year <= today.year
            }
        )
        DatePickerDialog(
            onDismissRequest = { showMakeupDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = datePickerState.selectedDateMillis != null && !makeupCheckInState.isLoading,
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis ?: return@TextButton
                        val selectedDate = datePickerMillisToLocalDate(selectedMillis)
                        showMakeupDatePicker = false
                        userViewModel.makeupCheckIn(selectedDate)
                    }
                ) {
                    Text("确定")
                }
            },
            dismissButton = {
                TextButton(onClick = { showMakeupDatePicker = false }) {
                    Text("取消")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    val rewardPreview = previewRewardMonth
    if (rewardPreview != null && rewardPreview.img != null) {
        Dialog(
            onDismissRequest = { previewRewardMonth = null },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            DialogEnterAnimation {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.88f)
                        .padding(16.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${rewardPreview.year} 年 ${rewardPreview.month} 月全签礼",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            IconButton(onClick = { previewRewardMonth = null }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "关闭全签礼大图",
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center,
                        ) {
                            SubcomposeAsyncImage(
                                model = rewardPreview.img,
                                contentDescription = "${rewardPreview.year} 年 ${rewardPreview.month} 月全签礼大图",
                                contentScale = ContentScale.Fit,
                                alignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize(),
                                loading = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CircularProgressIndicator()
                                    }
                                },
                                error = {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "图片加载失败，请稍后重试",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Day(
    day: CalendarDay,
    isToday: Boolean = false,
    isSign: Boolean = false,
    hasExtraBonus: Boolean = false,
) {
    val checkIcon = rememberVectorPainter(Icons.Default.Check)
    val starIcon = rememberVectorPainter(Icons.Default.Star)
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer
    Box(
        Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(2.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(
                color = when {
                    isToday -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainer
                },
            ).let { modifier ->
                if (isSign) {
                    modifier.drawBehind {
                        val side1 = size.minDimension * 0.5f
                        val side2 = size.minDimension * 0.3f
                        val path = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(side1, 0f)
                            lineTo(0f, side1)
                            close()
                        }
                        drawPath(path = path, color = secondaryContainerColor)
                        with(checkIcon) {
                            draw(
                                size = Size(side2, side2),
                                colorFilter = ColorFilter.tint(primaryColor)
                            )
                        }
                    }
                } else {
                    modifier
                }.let { modifier ->
                    if (hasExtraBonus) {
                        modifier.drawBehind {
                            val side1 = size.minDimension * 0.5f
                            val side2 = size.minDimension * 0.3f
                            val path = Path().apply {
                                moveTo(size.width, size.height)
                                lineTo(size.width - side1, size.height)
                                lineTo(size.width, size.height - side1)
                                close()
                            }
                            drawPath(path = path, color = secondaryContainerColor)
                            with(starIcon) {
                                translate(
                                    left = size.width - side2,
                                    top = size.height - side2
                                ) {
                                    draw(
                                        size = Size(side2, side2),
                                        colorFilter = ColorFilter.tint(primaryColor)
                                    )
                                }
                            }
                        }
                    } else {
                        modifier
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = day.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = when {
                    day.position == DayPosition.OutDate -> MaterialTheme.colorScheme.onSurfaceVariant
                    isToday -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> Color.Unspecified
                }
            )
        }
    }
}

private const val REWARD_CALENDAR_COLUMNS = 4

private fun rewardYearSummaryLabel(title: String?): String {
    val trimmed = title?.trim().orEmpty()
    return when {
        trimmed.isEmpty() -> "-"
        trimmed.toIntOrNull() != null -> "$trimmed 年"
        else -> trimmed
    }
}

private fun LazyListScope.signInRewardHistoryItems(
    optionsState: CommonUIState<List<SignInHistoryOption>>,
    selectedYear: String?,
    monthsState: CommonUIState<List<SignInHistoryMonth>>,
    currentYear: Int,
    currentMonth: Int,
    onRetryOptions: () -> Unit,
    onSelectYear: (String) -> Unit,
    onRetryMonths: () -> Unit,
    onPreviewMonth: (SignInHistoryMonth) -> Unit,
) {
    val options = optionsState.data.orEmpty()
    val optionsReady = !optionsState.isLoading && !optionsState.isError && options.isNotEmpty()
    val calendarMonths = if (optionsReady && !monthsState.isLoading && !monthsState.isError) {
        buildRewardCalendarMonths(selectedYear, monthsState.data.orEmpty())
    } else {
        emptyList()
    }
    val obtainedCount = obtainedRewardMonthCount(calendarMonths)

    item(key = "sign_in_reward_history_header") {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "历年全签礼",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                if (optionsReady) {
                    Spacer(modifier = Modifier.width(8.dp))
                    RewardYearSelector(
                        options = options,
                        selectedYear = selectedYear,
                        onSelectYear = onSelectYear,
                    )
                }
            }
            Text(
                text = "当月全签后可领全签礼，点击月份图片查看大图",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            when {
                optionsState.isLoading -> HistoryStatusRow("正在加载年份…")
                optionsState.isError -> HistoryErrorRow(
                    message = optionsState.errorMsg ?: "历年全签礼加载失败",
                    onRetry = onRetryOptions,
                )
                options.isEmpty() -> Text(
                    text = "暂无可查询的历年全签礼",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                else -> Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (monthsState.isLoading || monthsState.isError) {
                            "已获得 - / $REWARD_CALENDAR_MONTH_COUNT"
                        } else {
                            "已获得 $obtainedCount / $REWARD_CALENDAR_MONTH_COUNT"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = rewardYearSummaryLabel(selectedYear),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    if (!optionsReady) return

    when {
        monthsState.isLoading -> item(key = "sign_in_reward_history_months_loading") {
            RewardCalendarSkeleton(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
            )
        }
        monthsState.isError -> item(key = "sign_in_reward_history_months_error") {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.errorContainer,
            ) {
                HistoryErrorRow(
                    message = monthsState.errorMsg ?: "历年全签礼加载失败",
                    onRetry = onRetryMonths,
                )
            }
        }
        monthsState.data.isNullOrEmpty() -> item(key = "sign_in_reward_history_months_empty") {
            Surface(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CardGiftcard,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "该年份暂无全签礼记录",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        else -> calendarMonths.chunked(REWARD_CALENDAR_COLUMNS).forEachIndexed { rowIndex, rowMonths ->
            item(key = "sign_in_reward_history_row_$rowIndex") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rowMonths.forEach { month ->
                        RewardMonthCell(
                            month = month,
                            isCurrentMonth = isRewardMonthCurrent(month, currentYear, currentMonth),
                            modifier = Modifier.weight(1f),
                            onClickImage = { onPreviewMonth(month) },
                        )
                    }
                    repeat(REWARD_CALENDAR_COLUMNS - rowMonths.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardYearSelector(
    options: List<SignInHistoryOption>,
    selectedYear: String?,
    onSelectYear: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = LocalAppMotion.current
    Surface(
        modifier = modifier.selectableGroup(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            options.forEach { option ->
                val isSelected = option.title == selectedYear
                val capsuleColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                    animationSpec = if (motion.enabled) {
                        tween(durationMillis = motion.exitMs, easing = motionStandardEasing)
                    } else {
                        snap()
                    },
                    label = "rewardYearCapsuleColor",
                )
                val capsuleTextColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = if (motion.enabled) {
                        tween(durationMillis = motion.exitMs, easing = motionStandardEasing)
                    } else {
                        snap()
                    },
                    label = "rewardYearCapsuleTextColor",
                )
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 46.dp, minHeight = 32.dp)
                        .clip(CircleShape)
                        .background(color = capsuleColor, shape = CircleShape)
                        // 必须带 Role.Tab，读屏才会把 selected 播报为「已选中」而不是 checked。
                        .selectable(
                            selected = isSelected,
                            interactionSource = null,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelectYear(option.title) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.title,
                        modifier = Modifier.padding(horizontal = 8.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = capsuleTextColor,
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardCalendarSkeleton(modifier: Modifier = Modifier) {
    val rows = (REWARD_CALENDAR_MONTH_COUNT + REWARD_CALENDAR_COLUMNS - 1) / REWARD_CALENDAR_COLUMNS
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                repeat(REWARD_CALENDAR_COLUMNS) {
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(3f / 4f)
                                .clip(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.surfaceContainer),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .height(10.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.surfaceContainer),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RewardMonthCell(
    month: SignInHistoryMonth,
    isCurrentMonth: Boolean,
    modifier: Modifier = Modifier,
    onClickImage: () -> Unit,
) {
    val imageUrl = month.img?.takeIf { it.isNotBlank() }
    val monthLabel = "${month.month.trim()}月"
    val cellShape = MaterialTheme.shapes.small
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(cellShape)
                .background(
                    color = if (imageUrl != null) {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = cellShape,
                )
                .then(
                    if (imageUrl == null) {
                        Modifier.dashedBorder(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            shape = cellShape,
                        )
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (isCurrentMonth) {
                        Modifier.border(2.dp, MaterialTheme.colorScheme.primary, cellShape)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (imageUrl != null) {
                        Modifier.clickable(onClickLabel = "查看大图", onClick = onClickImage)
                    } else {
                        Modifier
                    }
                ),
        ) {
            if (imageUrl != null) {
                SubcomposeAsyncImage(
                    model = imageUrl,
                    contentDescription = "${month.year} 年 ${month.month} 月全签礼图片，点击查看大图",
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize(),
                    loading = { RewardImagePlaceholder("", isLoading = true) },
                    error = { RewardImagePlaceholder("加载失败") },
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CardGiftcard,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "未达成",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (isCurrentMonth) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = "本月",
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 1.dp, end = 1.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = if (imageUrl != null) "已获得" else "未达成",
                style = MaterialTheme.typography.labelSmall,
                color = if (imageUrl != null) {
                    ExtendedTheme.colors.success
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                fontWeight = if (imageUrl != null) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
            )
        }
    }
}

private fun Modifier.dashedBorder(
    color: Color,
    shape: Shape,
    strokeWidth: Dp = 1.5.dp,
    dashLength: Dp = 5.dp,
    gapLength: Dp = 4.dp,
): Modifier = drawWithCache {
    val stroke = Stroke(
        width = strokeWidth.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLength.toPx(), gapLength.toPx())),
    )
    val inset = stroke.width / 2f
    val outline = shape.createOutline(
        size = Size(
            (size.width - stroke.width).coerceAtLeast(0f),
            (size.height - stroke.width).coerceAtLeast(0f),
        ),
        layoutDirection = layoutDirection,
        density = this,
    )
    val path = Path().apply { addOutline(outline) }
    onDrawBehind {
        translate(left = inset, top = inset) {
            drawPath(path = path, color = color, style = stroke)
        }
    }
}

@Composable
private fun HistoryStatusRow(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun HistoryErrorRow(message: String, onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
        TextButton(onClick = onRetry) {
            Text("重试")
        }
    }
}

@Composable
private fun RewardImagePlaceholder(text: String, isLoading: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
            )
        }
        if (text.isNotEmpty()) {
            if (isLoading) Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
