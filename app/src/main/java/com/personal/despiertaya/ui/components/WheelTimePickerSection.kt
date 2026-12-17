package com.personal.despiertaya.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.despiertaya.alarm.AlarmScheduler
import com.personal.despiertaya.data.model.AlarmEntity
import com.personal.despiertaya.ui.theme.CardSlate
import com.personal.despiertaya.ui.theme.SurfaceElevated
import com.personal.despiertaya.ui.theme.TextPrimary
import com.personal.despiertaya.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlin.math.abs

@Composable
fun WheelTimePickerSection(
    hour24: Int,
    minute: Int,
    daysOfWeekMask: Int,
    onTimeChanged: (newHour24: Int, newMinute: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val initialHour12 = remember(hour24) {
        when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
    }
    val initialIsPm = remember(hour24) { hour24 >= 12 }

    var selectedHour12 by remember(hour24) { mutableIntStateOf(initialHour12) }
    var selectedMinute by remember(minute) { mutableIntStateOf(minute) }
    var selectedIsPm by remember(hour24) { mutableIntStateOf(initialIsPm) }

    val currentHour24 = to24Hour(selectedHour12, selectedIsPm)

    var nowMillis by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000L)
            nowMillis++
        }
    }

    val countdownText = remember(currentHour24, selectedMinute, daysOfWeekMask, nowMillis) {
        val previewAlarm = AlarmEntity(
            hour = currentHour24,
            minute = selectedMinute,
            daysOfWeekMask = daysOfWeekMask,
            isEnabled = true
        )
        val triggerMillis = AlarmScheduler.computeNextTriggerMillis(previewAlarm)
        AlarmScheduler.formatTimeUntilDetailed(triggerMillis)
    }

    val hoursList = remember { (1..12).map { String.format("%02d", it) } }
    val minutesList = remember { (0..59).map { String.format("%02d", it) } }
    val periodsList = remember { listOf("a.m.", "p.m.") }

    val itemHeight = 56.dp
    val accent = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = countdownText,
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(itemHeight * 3)
                .clip(RoundedCornerShape(20.dp))
                .background(CardSlate),
            contentAlignment = Alignment.Center
        ) {
            // Central horizontal pill behind active selection
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(itemHeight)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceElevated)
                    .border(
                        width = 1.dp,
                        color = accent.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp)
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                WheelColumn(
                    items = hoursList,
                    initialIndex = selectedHour12 - 1,
                    infinite = true,
                    itemHeight = itemHeight,
                    modifier = Modifier.weight(1f),
                    onSelectedIndexChanged = { idx ->
                        val newHour12 = idx + 1
                        if (newHour12 != selectedHour12) {
                            selectedHour12 = newHour12
                            onTimeChanged(to24Hour(newHour12, selectedIsPm), selectedMinute)
                        }
                    }
                )

                Text(
                    text = ":",
                    style = TextStyle(
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                WheelColumn(
                    items = minutesList,
                    initialIndex = selectedMinute,
                    infinite = true,
                    itemHeight = itemHeight,
                    modifier = Modifier.weight(1f),
                    onSelectedIndexChanged = { idx ->
                        if (idx != selectedMinute) {
                            selectedMinute = idx
                            onTimeChanged(to24Hour(selectedHour12, selectedIsPm), idx)
                        }
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                WheelColumn(
                    items = periodsList,
                    initialIndex = if (selectedIsPm) 1 else 0,
                    infinite = false,
                    itemHeight = itemHeight,
                    textSize = 22.sp,
                    modifier = Modifier.weight(0.9f),
                    onSelectedIndexChanged = { idx ->
                        val isPm = idx == 1
                        if (isPm != selectedIsPm) {
                            selectedIsPm = isPm
                            onTimeChanged(to24Hour(selectedHour12, isPm), selectedMinute)
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WheelColumn(
    items: List<String>,
    initialIndex: Int,
    infinite: Boolean,
    itemHeight: Dp,
    modifier: Modifier = Modifier,
    textSize: androidx.compose.ui.unit.TextUnit = 34.sp,
    onSelectedIndexChanged: (Int) -> Unit
) {
    val count = items.size
    val totalCount = if (infinite) count * 2000 else count
    val startListIndex = if (infinite) {
        (count * 1000) + initialIndex.coerceIn(0, count - 1)
    } else {
        initialIndex.coerceIn(0, count - 1)
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startListIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val haptic = LocalHapticFeedback.current

    val centerListIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                startListIndex
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                visibleItems.minByOrNull { item ->
                    val itemCenter = item.offset + item.size / 2
                    abs(itemCenter - viewportCenter)
                }?.index ?: startListIndex
            }
        }
    }

    var lastReportedListIndex by remember { mutableIntStateOf(startListIndex) }

    LaunchedEffect(centerListIndex) {
        if (centerListIndex != lastReportedListIndex) {
            lastReportedListIndex = centerListIndex
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            val realIndex = ((centerListIndex % count) + count) % count
            onSelectedIndexChanged(realIndex)
        }
    }

    LazyColumn(
        state = listState,
        flingBehavior = flingBehavior,
        contentPadding = PaddingValues(vertical = itemHeight),
        modifier = modifier.height(itemHeight * 3)
    ) {
        items(totalCount) { listIndex ->
            val realIndex = ((listIndex % count) + count) % count
            val isSelected = listIndex == centerListIndex
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = items[realIndex],
                    style = TextStyle(
                        fontSize = textSize,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isSelected) TextPrimary else TextSecondary,
                    modifier = Modifier.alpha(if (isSelected) 1f else 0.32f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun to24Hour(hour12: Int, isPm: Boolean): Int {
    return if (isPm) {
        if (hour12 == 12) 12 else hour12 + 12
    } else {
        if (hour12 == 12) 0 else hour12
    }
}
