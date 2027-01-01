package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.L10n
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.SacredGoldBright
import com.example.ui.theme.SaffronPrimary
import kotlinx.coroutines.delay

@Composable
fun OpeningWelcomeScreen(
    language: String,
    welcomePhotoUri: String?,
    onPhotoSelected: (Uri) -> Unit,
    onContinue: () -> Unit
) {
    var progress by remember { mutableFloatStateOf(0f) }
    var timerPaused by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        timerPaused = false
        if (uri != null) {
            onPhotoSelected(uri)
        }
    }

    LaunchedEffect(timerPaused) {
        if (!timerPaused) {
            val totalMillis = 5000L
            val stepMillis = 50L
            val startStep = (progress * (totalMillis / stepMillis)).toInt()
            val maxSteps = (totalMillis / stepMillis).toInt()
            for (step in startStep..maxSteps) {
                if (timerPaused) break
                progress = step / maxSteps.toFloat()
                delay(stepMillis)
            }
            if (!timerPaused && progress >= 0.99f) {
                onContinue()
            }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "welcome_aura")
    val auraScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalBlueDeep)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_welcome_bg_1797594330062),
            contentDescription = L10n.text(
                language,
                "श्रीकृष्ण भक्ति स्वागत पृष्ठभूमि",
                "Lord Krishna devotional welcome background"
            ),
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            RoyalBlueDeep.copy(alpha = 0.72f),
                            RoyalBlueDeep.copy(alpha = 0.28f),
                            RoyalBlueDeep.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Title + Skip Button
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onContinue,
                        modifier = Modifier.testTag("skip_welcome_button"),
                        border = BorderStroke(1.dp, SacredGoldBright.copy(alpha = 0.8f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = RoyalBlueDeep.copy(alpha = 0.6f),
                            contentColor = SacredGoldBright
                        )
                    ) {
                        Text(
                            text = L10n.text(language, "आगे बढ़ें", "Skip"),
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = L10n.text(language, "स्वागत स्क्रीन छोड़ें", "Skip welcome screen"),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Digital Certification",
                    style = MaterialTheme.typography.headlineLarge,
                    color = SacredGoldBright,
                    textAlign = TextAlign.Center,
                    letterSpacing = 1.4.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "श्रीकृष्ण के ज्ञान से जीवन का मार्गदर्शन।",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFFFFF4D6),
                    textAlign = TextAlign.Center
                )
            }

            // Bottom configurable personal photo bowing respectfully before Shri Krishna
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = RoyalBlueDeep.copy(alpha = 0.78f),
                    border = BorderStroke(1.5.dp, SacredGoldBright.copy(alpha = 0.75f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(136.dp)
                                .scale(auraScale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            SaffronPrimary.copy(alpha = 0.35f),
                                            RoyalBlueDeep.copy(alpha = 0.9f)
                                        )
                                    )
                                )
                                .border(2.5.dp, SacredGoldBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!welcomePhotoUri.isNullOrBlank()) {
                                // Real user photograph preserved directly without face replacement
                                AsyncImage(
                                    model = Uri.parse(welcomePhotoUri),
                                    contentDescription = L10n.text(
                                        language,
                                        "श्रीकृष्ण के समक्ष हाथ जोड़े नमन करते हुए आपकी मूल तस्वीर",
                                        "Your original photograph bowing respectfully with folded hands"
                                    ),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                // Never substitute a stock photo; show respectful namaste placeholder until user uploads
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Text(text = "🙏", fontSize = 36.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = L10n.text(
                                            language,
                                            "आपका मूल फ़ोटो स्थान",
                                            "Your Photo Slot"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SacredGoldBright,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (!welcomePhotoUri.isNullOrBlank()) {
                                L10n.text(
                                    language,
                                    "🙏 श्रीकृष्ण के चरणों में सादर प्रणाम",
                                    "🙏 Bowing respectfully before Lord Krishna"
                                )
                            } else {
                                L10n.text(
                                    language,
                                    "अपनी वास्तविक तस्वीर जोड़ें (कोई स्टॉक फ़ोटो नहीं)",
                                    "Add your original photograph (no stock photo used)"
                                )
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFFFF4D6),
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                timerPaused = true
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("upload_welcome_photo_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SacredGoldBright,
                                contentColor = RoyalBlueDeep
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddAPhoto,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = L10n.text(
                                    language,
                                    if (welcomePhotoUri.isNullOrBlank()) "मेरा फ़ोटो अपलोड करें" else "फ़ोटो बदलें",
                                    if (welcomePhotoUri.isNullOrBlank()) "Upload My Photo" else "Change Photo"
                                ),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = SacredGoldBright,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = L10n.text(
                        language,
                        "शैक्षिक एवं भक्तिमय अनुभव • श्रीमद्भगवद्गीता से प्रेरित",
                        "Educational & devotional experience • Inspired by the Bhagavad Gita"
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
