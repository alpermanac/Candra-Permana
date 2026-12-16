package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.DzikirPreset
import com.example.ui.DaarutTazkiaUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SanctuaryEmeraldMid
import com.example.ui.theme.SanctuaryGoldHighlight
import com.example.ui.theme.SanctuarySuccess
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun IbadahScreen(
    uiState: DaarutTazkiaUiState,
    onIncrementTasbih: () -> Unit,
    onResetTasbih: () -> Unit,
    onSelectDzikir: (DzikirPreset) -> Unit,
    onSelectTasbihTarget: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Kiblat & Tasbih Digital",
                    style = MaterialTheme.typography.headlineMedium.copy(fontFamily = AmiriFontFamily),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Penunjuk arah Ka'bah real-time dan penghitung dzikir harian.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("tab_kiblat")
                ) {
                    Text("Arah Kiblat")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("tab_tasbih")
                ) {
                    Text("Tasbih Digital")
                }
            }

            if (selectedTab == 0) {
                QiblaCompassSection(uiState = uiState)
            } else {
                DigitalTasbihSection(
                    uiState = uiState,
                    onIncrement = onIncrementTasbih,
                    onReset = onResetTasbih,
                    onSelectDzikir = onSelectDzikir,
                    onSelectTarget = onSelectTasbihTarget
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun QiblaCompassSection(uiState: DaarutTazkiaUiState) {
    val haptic = LocalHapticFeedback.current
    val qiblaBearing = uiState.schedule.qiblaBearingDegrees.toFloat()
    val hasSensor = uiState.compassReading.hasSensor
    val azimuth = if (hasSensor) uiState.compassReading.azimuthDegrees else 0f

    val qiblaRelativeAngle = normalizeSignedAngle(qiblaBearing - azimuth)
    val isAligned = hasSensor && abs(qiblaRelativeAngle) <= 5f

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val animatedNeedleRotation by animateFloatAsState(
        targetValue = qiblaRelativeAngle,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.78f),
        label = "qiblaNeedle"
    )
    val animatedDialRotation by animateFloatAsState(
        targetValue = -azimuth,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.78f),
        label = "compassDial"
    )
    val statusColor by animateColorAsState(
        targetValue = if (isAligned) SanctuarySuccess else MaterialTheme.colorScheme.primary,
        label = "qiblaStatusColor"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            width = if (isAligned) 2.dp else 1.dp,
            color = if (isAligned) SanctuarySuccess else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                color = statusColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isAligned) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = SanctuarySuccess,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = when {
                            !hasSensor -> "Mode Sudut Statis (Tanpa Sensor Magnetik)"
                            isAligned -> "Arah Kiblat Tepat!"
                            else -> "Putar perangkat hingga jarum sejajar atas"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor
                    )
                }
            }

            val qiblaDesc = stringResource(id = R.string.cd_qibla_compass)
            val outlineColor = MaterialTheme.colorScheme.outlineVariant
            val primaryColor = MaterialTheme.colorScheme.primary
            val onSurfaceColor = MaterialTheme.colorScheme.onSurface

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val dialSize = minOf(maxWidth - 24.dp, 260.dp)
                Box(
                    modifier = Modifier
                        .size(dialSize)
                        .semantics { contentDescription = qiblaDesc },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val radius = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Outer compass ring
                        drawCircle(
                            color = outlineColor.copy(alpha = 0.45f),
                            radius = radius - 4f,
                            center = center
                        )
                        drawCircle(
                            color = if (isAligned) SanctuarySuccess.copy(alpha = 0.08f) else primaryColor.copy(alpha = 0.05f),
                            radius = radius - 14f,
                            center = center
                        )

                        // Rotating compass ticks
                        rotate(degrees = animatedDialRotation, pivot = center) {
                            for (deg in 0 until 360 step 15) {
                                val rad = (deg - 90) * PI / 180.0
                                val isMajor = deg % 90 == 0
                                val innerR = if (isMajor) radius - 28f else radius - 18f
                                val outerR = radius - 8f
                                val start = Offset(
                                    center.x + (innerR * cos(rad)).toFloat(),
                                    center.y + (innerR * sin(rad)).toFloat()
                                )
                                val end = Offset(
                                    center.x + (outerR * cos(rad)).toFloat(),
                                    center.y + (outerR * sin(rad)).toFloat()
                                )
                                drawLine(
                                    color = if (deg == 0) Color(0xFFD32F2F) else onSurfaceColor.copy(alpha = if (isMajor) 0.7f else 0.3f),
                                    start = start,
                                    end = end,
                                    strokeWidth = if (isMajor) 4f else 2f,
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Device top reference marker
                        drawLine(
                            color = primaryColor,
                            start = Offset(center.x, 0f),
                            end = Offset(center.x, 18f),
                            strokeWidth = 6f,
                            cap = StrokeCap.Round
                        )

                        // Qibla golden pointer needle
                        rotate(degrees = animatedNeedleRotation, pivot = center) {
                            val needlePath = Path().apply {
                                moveTo(center.x, center.y - radius * 0.74f)
                                lineTo(center.x - 16f, center.y + 18f)
                                lineTo(center.x, center.y + 4f)
                                lineTo(center.x + 16f, center.y + 18f)
                                close()
                            }
                            drawPath(
                                path = needlePath,
                                color = if (isAligned) SanctuarySuccess else SanctuaryGoldHighlight
                            )
                            drawCircle(
                                color = SanctuaryEmeraldMid,
                                radius = 14f,
                                center = center
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 6f,
                                center = center
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Sudut Kiblat",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f°", qiblaBearing),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Jarak ke Ka'bah",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${uiState.schedule.distanceToMakkahKm} km",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (!hasSensor) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Perangkat ini tidak melaporkan sensor kompas magnetik. Arahkan ${qiblaBearing.toInt()}° searah jarum jam dari Utara Sejati (sekitar Barat Laut untuk Indonesia).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitalTasbihSection(
    uiState: DaarutTazkiaUiState,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onSelectDzikir: (DzikirPreset) -> Unit,
    onSelectTarget: (Int) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val count = uiState.preferences.tasbihCount
    val target = uiState.preferences.tasbihTarget
    val activeDzikir = uiState.activeDzikir
    val progress = if (target > 0) ((count % target).let { if (it == 0 && count > 0) target else it }.toFloat() / target.toFloat()) else 0f

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(uiState.dzikirPresets, key = { it.id }) { preset ->
                FilterChip(
                    selected = preset.id == activeDzikir.id,
                    onClick = { onSelectDzikir(preset) },
                    label = { Text(preset.latin) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = activeDzikir.arabic,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = AmiriFontFamily,
                        fontSize = 34.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = activeDzikir.latin,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "\"${activeDzikir.meaning}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Interactive Tasbih Tap Pad
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        .clickable {
                            val nextCount = count + 1
                            if (target > 0 && nextCount % target == 0) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onIncrement()
                        }
                        .testTag("tasbih_tap_button"),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(176.dp),
                        strokeWidth = 10.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        strokeCap = StrokeCap.Round
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 44.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (target > 0) "Target $target • Putaran ${count / target}" else "Tanpa batas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Ketuk untuk berdzikir",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(33, 99, 100, 0).forEach { tgt ->
                            FilterChip(
                                selected = target == tgt,
                                onClick = { onSelectTarget(tgt) },
                                label = { Text(if (tgt == 0) "Bebas" else "$tgt") },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onReset,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("tasbih_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Reset")
                    }
                }
            }
        }
    }
}

private fun normalizeSignedAngle(angle: Float): Float {
    var res = ((angle % 360f) + 360f) % 360f
    if (res > 180f) res -= 360f
    return res
}
