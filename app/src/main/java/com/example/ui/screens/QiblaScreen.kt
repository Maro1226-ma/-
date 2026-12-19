package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.NoorUiState
import com.example.ui.components.SubScreenTopBar
import com.example.ui.components.performGentleHaptic
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.TajawalFontFamily
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    state: NoorUiState,
    onOpenSettings: () -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val noorColors = LocalNoorColors.current

    var azimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }
    var lastAlignedState by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magSensor == null))) {
            sensorAvailable = false
            return@DisposableEffect onDispose { }
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasGeo = false
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var smoothedAzimuth = 0f
        var initialized = false

        fun updateAzimuth(newDeg: Float) {
            val normalized = (newDeg + 360f) % 360f
            if (!initialized) {
                smoothedAzimuth = normalized
                initialized = true
            } else {
                var delta = normalized - smoothedAzimuth
                while (delta > 180f) delta -= 360f
                while (delta < -180f) delta += 360f
                smoothedAzimuth = (smoothedAzimuth + delta * 0.18f + 360f) % 360f
            }
            azimuth = smoothedAzimuth
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        updateAzimuth(deg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasGeo = true
                    }
                }
                if (rotationSensor == null && hasGravity && hasGeo) {
                    if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                        SensorManager.getOrientation(rotationMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        updateAzimuth(deg)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val qiblaBearing = state.qiblaBearing.toFloat()
    val angleDiff = remember(azimuth, qiblaBearing) {
        var d = qiblaBearing - azimuth
        while (d > 180f) d -= 360f
        while (d < -180f) d += 360f
        d
    }
    val isAligned = sensorAvailable && abs(angleDiff) <= 5f

    LaunchedEffect(isAligned) {
        if (isAligned && !lastAlignedState) {
            performGentleHaptic(context, state.prefs.hapticsEnabled, strong = true)
        }
        lastAlignedState = isAligned
    }

    // Smooth continuous dial & needle rotation
    val dialTarget = if (sensorAvailable) -azimuth else 0f
    val animatedDialRotation by animateFloatAsState(
        targetValue = dialTarget,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "dialRotation"
    )
    val needleRotation = if (sensorAvailable) angleDiff else qiblaBearing
    val animatedNeedleRotation by animateFloatAsState(
        targetValue = needleRotation,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "needleRotation"
    )

    val statusColor by animateColorAsState(
        targetValue = if (isAligned) MaterialTheme.colorScheme.primary else noorColors.gold,
        label = "qiblaStatusColor"
    )

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (onBack != null) {
            SubScreenTopBar(
                title = stringResource(R.string.qibla_title),
                subtitle = state.activeLocationName,
                onBack = onBack
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    if (onBack == null) {
                        Text(
                            text = stringResource(R.string.qibla_title),
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = AmiriFontFamily,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    Text(
                        text = state.activeLocationName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    onClick = onOpenSettings,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.testTag("qibla_change_city")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = noorColors.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = state.activeLocationName,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Alignment Status Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = statusColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("qibla_status_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isAligned) Icons.Rounded.CheckCircle else Icons.Rounded.Explore,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = stringResource(
                            if (isAligned) R.string.qibla_aligned else R.string.qibla_turn_hint
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = statusColor
                    )
                }
            }

            // Astrolabe Qibla Compass
            QiblaAstrolabeCompass(
                dialRotation = animatedDialRotation,
                needleRotation = animatedNeedleRotation,
                isAligned = isAligned,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 330.dp)
                    .aspectRatio(1f)
                    .padding(vertical = 4.dp)
            )

            // Metrics row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QiblaMetricCard(
                    label = stringResource(R.string.qibla_angle_label),
                    value = "${qiblaBearing.roundToInt()}°",
                    modifier = Modifier.weight(1f)
                )
                QiblaMetricCard(
                    label = stringResource(R.string.qibla_distance_label),
                    value = stringResource(
                        R.string.qibla_distance_km,
                        String.format(Locale.US, "%,d", state.distanceToMakkahKm.roundToInt())
                    ),
                    modifier = Modifier.weight(1f)
                )
                QiblaMetricCard(
                    label = stringResource(R.string.qibla_heading_label),
                    value = if (sensorAvailable) "${azimuth.roundToInt()}°" else "—",
                    modifier = Modifier.weight(1f)
                )
            }

            // Sensor Info / Calibration Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (sensorAvailable) {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    } else {
                        noorColors.goldContainer.copy(alpha = 0.6f)
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (sensorAvailable) {
                        MaterialTheme.colorScheme.outlineVariant
                    } else {
                        noorColors.gold.copy(alpha = 0.35f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = if (sensorAvailable) MaterialTheme.colorScheme.primary else noorColors.gold,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Text(
                        text = stringResource(
                            if (sensorAvailable) R.string.qibla_calibration_tip else R.string.qibla_sensor_missing
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Start
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun QiblaAstrolabeCompass(
    dialRotation: Float,
    needleRotation: Float,
    isAligned: Boolean,
    modifier: Modifier = Modifier
) {
    val noorColors = LocalNoorColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVar = MaterialTheme.colorScheme.surfaceContainerHigh
    val onSurface = MaterialTheme.colorScheme.onSurface
    val goldColor = noorColors.gold
    val goldBright = noorColors.goldShimmer
    val outlineColor = MaterialTheme.colorScheme.outline
    val textMeasurer = rememberTextMeasurer()

    val glowColor = if (isAligned) primaryColor else goldColor

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension / 2f * 0.94f

        // Outer ambient glow halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = if (isAligned) 0.28f else 0.10f), Color.Transparent),
                center = center,
                radius = radius * 1.12f
            ),
            radius = radius * 1.08f,
            center = center
        )

        // Base compass body
        drawCircle(
            color = surfaceColor,
            radius = radius,
            center = center
        )
        drawCircle(
            color = glowColor.copy(alpha = if (isAligned) 0.85f else 0.4f),
            radius = radius,
            center = center,
            style = Stroke(width = if (isAligned) 5.dp.toPx() else 2.5.dp.toPx())
        )
        drawCircle(
            color = surfaceVar.copy(alpha = 0.55f),
            radius = radius * 0.82f,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        // Top fixed phone indicator triangle
        val topIndicator = Path().apply {
            moveTo(center.x, center.y - radius - 2.dp.toPx())
            lineTo(center.x - 8.dp.toPx(), center.y - radius - 14.dp.toPx())
            lineTo(center.x + 8.dp.toPx(), center.y - radius - 14.dp.toPx())
            close()
        }
        drawPath(topIndicator, color = primaryColor)

        // Rotating degree dial + Arabic cardinal markers
        rotate(degrees = dialRotation, pivot = center) {
            for (deg in 0 until 360 step 5) {
                val isCardinal = deg % 90 == 0
                val isMajor = deg % 30 == 0
                val rad = Math.toRadians(deg.toDouble() - 90.0)
                val innerRatio = when {
                    isCardinal -> 0.82f
                    isMajor -> 0.87f
                    else -> 0.91f
                }
                val start = Offset(
                    x = center.x + (radius * innerRatio * cos(rad)).toFloat(),
                    y = center.y + (radius * innerRatio * sin(rad)).toFloat()
                )
                val end = Offset(
                    x = center.x + (radius * 0.96f * cos(rad)).toFloat(),
                    y = center.y + (radius * 0.96f * sin(rad)).toFloat()
                )
                drawLine(
                    color = when {
                        deg == 0 -> primaryColor
                        isCardinal -> goldColor
                        isMajor -> outlineColor
                        else -> outlineColor.copy(alpha = 0.45f)
                    },
                    start = start,
                    end = end,
                    strokeWidth = if (isCardinal) 3.dp.toPx() else if (isMajor) 1.8.dp.toPx() else 1.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Cardinal letters: ش (N), ق (E), ج (S), غ (W)
            val cardinals = listOf(
                0.0 to "ش",
                90.0 to "ق",
                180.0 to "ج",
                270.0 to "غ"
            )
            cardinals.forEach { (deg, label) ->
                val rad = Math.toRadians(deg - 90.0)
                val textRadius = radius * 0.70f
                val measured = textMeasurer.measure(
                    text = label,
                    style = TextStyle(
                        fontFamily = TajawalFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (deg == 0.0) primaryColor else onSurface.copy(alpha = 0.72f)
                    )
                )
                val tx = center.x + (textRadius * cos(rad)).toFloat() - measured.size.width / 2f
                val ty = center.y + (textRadius * sin(rad)).toFloat() - measured.size.height / 2f
                drawText(measured, topLeft = Offset(tx, ty))
            }
        }

        // Subtle 8-point Islamic geometric star in background
        val starRadius = radius * 0.42f
        val starColor = primaryColor.copy(alpha = 0.08f)
        for (rotation in listOf(0f, 45f)) {
            rotate(degrees = rotation, pivot = center) {
                val half = starRadius * 0.72f
                drawRect(
                    color = starColor,
                    topLeft = Offset(center.x - half, center.y - half),
                    size = Size(half * 2f, half * 2f)
                )
                drawRect(
                    color = goldColor.copy(alpha = 0.22f),
                    topLeft = Offset(center.x - half, center.y - half),
                    size = Size(half * 2f, half * 2f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        // Qibla directional pointer needle
        rotate(degrees = needleRotation, pivot = center) {
            val pointerLength = radius * 0.76f
            val tailLength = radius * 0.26f

            // Forward arrow (Gold / Emerald)
            val northPath = Path().apply {
                moveTo(center.x, center.y - pointerLength)
                lineTo(center.x - 13.dp.toPx(), center.y)
                lineTo(center.x + 13.dp.toPx(), center.y)
                close()
            }
            drawPath(
                northPath,
                brush = Brush.verticalGradient(
                    colors = listOf(goldBright, if (isAligned) primaryColor else goldColor),
                    startY = center.y - pointerLength,
                    endY = center.y
                )
            )

            // Tail pointer
            val tailPath = Path().apply {
                moveTo(center.x, center.y + tailLength)
                lineTo(center.x - 9.dp.toPx(), center.y)
                lineTo(center.x + 9.dp.toPx(), center.y)
                close()
            }
            drawPath(tailPath, color = outlineColor.copy(alpha = 0.45f))

            // Stylized Kaaba marker cube near needle tip
            val kaabaSize = 18.dp.toPx()
            val kaabaTop = center.y - radius * 0.90f - kaabaSize / 2f
            drawRect(
                color = Color(0xFF141816),
                topLeft = Offset(center.x - kaabaSize / 2f, kaabaTop),
                size = Size(kaabaSize, kaabaSize)
            )
            // Gold Kiswa band
            drawRect(
                color = goldBright,
                topLeft = Offset(center.x - kaabaSize / 2f, kaabaTop + kaabaSize * 0.28f),
                size = Size(kaabaSize, kaabaSize * 0.16f)
            )
        }

        // Center jewel pivot
        drawCircle(color = surfaceColor, radius = 12.dp.toPx(), center = center)
        drawCircle(
            color = if (isAligned) primaryColor else goldColor,
            radius = 8.dp.toPx(),
            center = center
        )
    }
}

@Composable
private fun QiblaMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
