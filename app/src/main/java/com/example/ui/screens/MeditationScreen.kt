package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.L10n
import com.example.data.BhagavadGitaRepository
import com.example.ui.theme.GlassDevotionalCard
import com.example.ui.theme.PeacockTeal
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.SacredGoldBright
import kotlinx.coroutines.delay

@Composable
fun MeditationScreen(
    language: String,
    isAudioPlaying: Boolean,
    activeTrackKey: String,
    onToggleAudioTrack: (String) -> Unit,
    onStopAudio: () -> Unit,
    onSpeakText: (String) -> Unit
) {
    var breathingRunning by remember { mutableStateOf(false) }
    var breathPhase by remember { mutableStateOf("inhale") } // inhale, hold, exhale
    var breathSecondsLeft by remember { mutableIntStateOf(4) }

    var meditationRunning by remember { mutableStateOf(false) }
    var meditationSecondsLeft by remember { mutableIntStateOf(300) } // 5 min default

    var sleepTimerMinutes by remember { mutableIntStateOf(0) }

    LaunchedEffect(breathingRunning) {
        if (breathingRunning) {
            while (breathingRunning) {
                breathPhase = "inhale"
                for (s in 4 downTo 1) {
                    if (!breathingRunning) break
                    breathSecondsLeft = s
                    delay(1000)
                }
                breathPhase = "hold"
                for (s in 4 downTo 1) {
                    if (!breathingRunning) break
                    breathSecondsLeft = s
                    delay(1000)
                }
                breathPhase = "exhale"
                for (s in 6 downTo 1) {
                    if (!breathingRunning) break
                    breathSecondsLeft = s
                    delay(1000)
                }
            }
        }
    }

    LaunchedEffect(meditationRunning) {
        if (meditationRunning) {
            while (meditationRunning && meditationSecondsLeft > 0) {
                delay(1000)
                meditationSecondsLeft -= 1
            }
            if (meditationSecondsLeft <= 0) {
                meditationRunning = false
                onSpeakText(
                    L10n.text(
                        language,
                        "आपका ध्यान सत्र पूर्ण हुआ। शांति और कृतज्ञता के साथ आंखें खोलें।",
                        "Your meditation session is complete. Open your eyes with peace and gratitude."
                    )
                )
            }
        }
    }

    LaunchedEffect(sleepTimerMinutes, isAudioPlaying) {
        if (sleepTimerMinutes > 0 && isAudioPlaying) {
            delay(sleepTimerMinutes * 60_000L)
            onStopAudio()
            sleepTimerMinutes = 0
        }
    }

    val circleScale by animateFloatAsState(
        targetValue = when {
            !breathingRunning -> 0.78f
            breathPhase == "inhale" -> 1.08f
            breathPhase == "hold" -> 1.08f
            else -> 0.72f
        },
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "breath_circle"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(22.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_meditation_bg_1797594331285),
                        contentDescription = L10n.text(language, "ध्यान एवं शांति केंद्र", "Meditation and Peace Center"),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = L10n.text(language, "ध्यान एवं शांति केंद्र", "Meditation & Peace Center"),
                                style = MaterialTheme.typography.titleLarge,
                                color = SacredGoldBright
                            )
                            Text(
                                text = L10n.text(
                                    language,
                                    "प्राणायाम, निर्देशित ध्यान, भक्ति संगीत और गीता श्रवण",
                                    "Breathing exercises, guided meditation, devotional audio & Gita listening"
                                ),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }

        // Breathing Exercise
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Spa, contentDescription = null, tint = PeacockTeal)
                        Text(
                            text = L10n.text(language, "प्राणायाम एवं श्वास अभ्यास", "Calm Breathing Exercise"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .scale(circleScale)
                            .clip(CircleShape)
                            .background(PeacockTeal.copy(alpha = 0.22f))
                            .border(2.5.dp, SacredGoldBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when {
                                    !breathingRunning -> L10n.text(language, "तैयार", "Ready")
                                    breathPhase == "inhale" -> L10n.text(language, "श्वास लें", "Inhale")
                                    breathPhase == "hold" -> L10n.text(language, "रोकें", "Hold")
                                    else -> L10n.text(language, "छोड़ें", "Exhale")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = SacredGoldBright,
                                fontWeight = FontWeight.Bold
                            )
                            if (breathingRunning) {
                                Text(
                                    text = "$breathSecondsLeft",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { breathingRunning = !breathingRunning },
                        modifier = Modifier.testTag("toggle_breathing_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SacredGoldBright,
                            contentColor = RoyalBlueDeep
                        )
                    ) {
                        Icon(
                            imageVector = if (breathingRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (breathingRunning) L10n.text(language, "अभ्यास रोकें", "Pause Breathing")
                            else L10n.text(language, "श्वास अभ्यास शुरू करें", "Start Breathing"),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Guided Meditation Timer
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.SelfImprovement, contentDescription = null, tint = SacredGoldBright)
                        Text(
                            text = L10n.text(language, "निर्देशित गीता ध्यान", "Guided Gita Meditation"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 5, 10).forEach { mins ->
                            FilterChip(
                                selected = !meditationRunning && meditationSecondsLeft == mins * 60,
                                onClick = {
                                    meditationRunning = false
                                    meditationSecondsLeft = mins * 60
                                },
                                label = { Text(L10n.text(language, "$mins मिनट", "$mins min")) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val mm = meditationSecondsLeft / 60
                    val ss = meditationSecondsLeft % 60
                    Text(
                        text = String.format("%02d:%02d", mm, ss),
                        style = MaterialTheme.typography.displayLarge,
                        color = SacredGoldBright,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!meditationRunning) {
                                    onSpeakText(
                                        L10n.text(
                                            language,
                                            "आराम से बैठें। रीढ़ सीधी रखें। गहरी श्वास लें और भगवद्गीता के अध्याय 6 के अनुसार मन को शांत एक बिंदु पर टिकाएं।",
                                            "Sit comfortably with a gentle straight spine. Take a deep breath and rest your awareness calmly."
                                        )
                                    )
                                }
                                meditationRunning = !meditationRunning
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SacredGoldBright,
                                contentColor = RoyalBlueDeep
                            )
                        ) {
                            Text(
                                if (meditationRunning) L10n.text(language, "रोकें", "Pause")
                                else L10n.text(language, "ध्यान शुरू करें", "Begin Meditation"),
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                meditationRunning = false
                                meditationSecondsLeft = 300
                            }
                        ) {
                            Text(L10n.text(language, "रीसेट", "Reset"))
                        }
                    }
                }
            }
        }

        // Devotional Background Soundscapes & Sleep Relaxation Audio
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = SacredGoldBright)
                        Text(
                            text = L10n.text(language, "शांतिपूर्ण तानपुरा / ॐ ध्वनि एवं निद्रा ऑडियो", "Devotional Drone & Sleep Relaxation Audio"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    val tracks = listOf(
                        Triple("om_drone", L10n.text(language, "ॐ नाद तानपुरा (136 Hz)", "Om Resonance Drone (136 Hz)"), false),
                        Triple("flute_ambience", L10n.text(language, "वृन्दावन शांत स्वर", "Vrindavan Calm Harmony"), false),
                        Triple("sleep_calm", L10n.text(language, "रात्रि निद्रा विश्राम ध्वनि", "Night Sleep Relaxation Tone"), true)
                    )
                    tracks.forEach { (key, title, isSleep) ->
                        val active = isAudioPlaying && activeTrackKey == key
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) SacredGoldBright.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, if (active) SacredGoldBright else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        imageVector = if (isSleep) Icons.Rounded.Bedtime else Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = SacredGoldBright
                                    )
                                    Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (active) onStopAudio() else onToggleAudioTrack(key)
                                    }
                                ) {
                                    Text(if (active) L10n.text(language, "रोकें", "Stop") else L10n.text(language, "सुनें", "Play"))
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = L10n.text(language, "निद्रा टाइमर (Sleep Timer):", "Sleep Timer:"),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to L10n.text(language, "बंद", "Off"), 10 to "10m", 20 to "20m").forEach { (mins, label) ->
                            FilterChip(
                                selected = sleepTimerMinutes == mins,
                                onClick = { sleepTimerMinutes = mins },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        }

        // Gita Listening Mode & Prayer/Reflection
        item {
            GlassDevotionalCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = L10n.text(language, "गीता श्रवण एवं प्रार्थना", "Gita Listening Mode & Prayer"),
                        style = MaterialTheme.typography.titleMedium,
                        color = SacredGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = L10n.text(
                            language,
                            "हे श्रीकृष्ण, मेरे मन को शांत, करुणामय और कर्तव्यपथ पर अटल रखें। सुख और दुःख में मुझे समत्व बुद्धि प्रदान करें।",
                            "May my mind remain peaceful, compassionate, and steady on the path of righteous duty through joy and sorrow."
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val listeningText = BhagavadGitaRepository.verifiedShlokas
                                    .take(4)
                                    .joinToString("\n\n") { "${it.sanskrit}\n${it.hindiMeaning}" }
                                onSpeakText(listeningText)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SacredGoldBright,
                                contentColor = RoyalBlueDeep
                            )
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(L10n.text(language, "प्रमुख श्लोक सुनें", "Listen to Gita"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
