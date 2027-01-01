package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.L10n
import com.example.ui.theme.GlassDevotionalCard
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.SacredGoldBright
import com.example.ui.theme.SaffronPrimary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun KrishnaAvatarCard(
    language: String,
    activeMode: String,
    isSpeaking: Boolean,
    isListening: Boolean,
    isMuted: Boolean,
    isGenerating: Boolean,
    onModeSelected: (String) -> Unit,
    onMicToggle: () -> Unit,
    onMuteToggle: () -> Unit,
    onReplay: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "krishna_avatar_anim")

    val chakraRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "chakra_rotation"
    )

    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_offset"
    )

    val speechWave by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(380, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lip_sync_wave"
    )

    GlassDevotionalCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Mode Switcher: Text, Voice, Live Experience
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                FilterChip(
                    selected = activeMode == "text",
                    onClick = { onModeSelected("text") },
                    label = { Text(L10n.text(language, "टेक्स्ट", "Text")) }
                )
                FilterChip(
                    selected = activeMode == "voice",
                    onClick = { onModeSelected("voice") },
                    label = { Text(L10n.text(language, "वॉइस", "Voice")) }
                )
                FilterChip(
                    selected = activeMode == "live",
                    onClick = { onModeSelected("live") },
                    label = { Text(L10n.text(language, "लाइव", "Live")) }
                )
            }

            Spacer(Modifier.height(10.dp))

            // 3D Stylized Krishna Avatar with animated golden chakra halo & speech wave visualization
            Box(
                modifier = Modifier.size(186.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.minDimension * 0.46f

                    // Outer divine golden aura
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                if (isSpeaking) SaffronPrimary.copy(alpha = 0.42f * speechWave)
                                else if (isListening) PeacockTeal.copy(alpha = 0.35f)
                                else SacredGoldBright.copy(alpha = 0.25f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.5f
                        )
                    )

                    // Rotating sacred chakra rays
                    rotate(chakraRotation, pivot = center) {
                        drawCircle(
                            color = SacredGoldBright.copy(alpha = 0.45f),
                            radius = outerRadius,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        for (i in 0 until 12) {
                            val angleRad = Math.toRadians(i * 30.0)
                            val x = center.x + (outerRadius * cos(angleRad)).toFloat()
                            val y = center.y + (outerRadius * sin(angleRad)).toFloat()
                            drawCircle(
                                color = SacredGoldBright.copy(alpha = 0.7f),
                                radius = 3.dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }

                    // Active voice lip-sync resonance ring
                    if (isSpeaking || isListening) {
                        val pulseRadius = outerRadius * (0.85f + 0.11f * speechWave)
                        drawCircle(
                            color = if (isListening) PeacockTeal.copy(alpha = 0.65f) else SaffronPrimary.copy(alpha = 0.75f),
                            radius = pulseRadius,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .offset(y = floatOffset.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, SacredGoldBright, CircleShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_krishna_avatar_1797594331990),
                        contentDescription = L10n.text(
                            language,
                            "Digital Certification",
                            "Digital Certification"
                        ),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Subtle lip-sync golden resonance bar at bottom of avatar portrait while speaking
                    if (isSpeaking) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(RoyalBlueDeep.copy(alpha = 0.62f))
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(0.5f, 1.0f, 0.7f, 0.9f, 0.6f).forEach { factor ->
                                    Box(
                                        modifier = Modifier
                                            .width(4.dp)
                                            .height((6 + 10 * speechWave * factor).dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(SacredGoldBright)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            val statusLabel = when {
                isListening -> L10n.text(language, "सुन रहे हैं... बोलिए", "Listening... Speak now")
                isGenerating -> L10n.text(language, "गीता ज्ञान चिंतन हो रहा है...", "Reflecting on Gita wisdom...")
                isSpeaking -> L10n.text(language, "डिजिटल संवाद सक्रिय है", "Digital Certification is speaking")
                activeMode == "live" -> L10n.text(language, "लाइव सत्र सक्रिय", "Live Session Ready")
                else -> L10n.text(language, "शांतिपूर्ण एवं मार्गदर्शन के लिए तत्पर", "Peaceful & Ready to Guide")
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = SacredGoldBright,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Voice Controls: Mic, Mute, Replay, Stop (minimum 48dp touch targets)
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = onMicToggle,
                    modifier = Modifier.testTag("krishna_mic_button"),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isListening) PeacockTeal else MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = L10n.text(language, "बोलें", "Speak"),
                        modifier = Modifier.size(22.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = onMuteToggle,
                    modifier = Modifier.testTag("krishna_mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = L10n.text(language, "म्यूट / अनम्यूट", "Mute or unmute"),
                        modifier = Modifier.size(22.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = onReplay,
                    modifier = Modifier.testTag("krishna_replay_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = L10n.text(language, "पुनः सुनें", "Replay"),
                        modifier = Modifier.size(22.dp)
                    )
                }

                FilledTonalIconButton(
                    onClick = onStop,
                    modifier = Modifier.testTag("krishna_stop_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stop,
                        contentDescription = L10n.text(language, "रोकें", "Stop audio"),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = L10n.text(
                    language,
                    "डिजिटल शैक्षिक व भक्तिमय संवाद (यह कोई लाइव मानव प्रसारण या दिव्य अवतार नहीं है)",
                    "Digital educational & devotional interaction (not a live human broadcast)"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
