package com.toptv.tv.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toptv.tv.data.Channel
import com.toptv.tv.ui.theme.Accent
import com.toptv.tv.ui.theme.Gold
import com.toptv.tv.ui.theme.TextPrimary
import com.toptv.tv.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    channel: Channel,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val backFocus = remember { FocusRequester() }
    val accent = Color(channel.accent)

    LaunchedEffect(channel.id) {
        delay(80)
        runCatching { backFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // Área de vídeo simulada. O player real entra aqui depois.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.50f), Color(0xFF05070B)),
                        radius = 900f,
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LogoBadge(channel = channel, size = 116.dp)
            Spacer(Modifier.height(24.dp))
            Text(
                text = channel.name,
                color = TextPrimary,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "#${channel.number}  •  ${channel.category}",
                color = TextSecondary,
                fontSize = 18.sp,
            )
            Spacer(Modifier.height(22.dp))
            Box(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.40f), RoundedCornerShape(999.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 9.dp),
            ) {
                Text(
                    text = "Prévia da interface — o vídeo será conectado depois",
                    color = TextSecondary,
                    fontSize = 14.sp,
                )
            }
        }

        // Barra superior
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.65f), Color.Transparent),
                    ),
                )
                .padding(horizontal = 44.dp, vertical = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .background(Accent, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "AO VIVO",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
            }
            Spacer(Modifier.padding(horizontal = 7.dp))
            Text(
                text = channel.name,
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.padding(horizontal = 5.dp))
            Text(
                text = "#${channel.number}",
                color = TextSecondary,
                fontSize = 18.sp,
            )
        }

        // Controles inferiores
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.70f)),
                    ),
                )
                .padding(horizontal = 44.dp, vertical = 34.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ControlButton(
                label = "Voltar",
                accent = accent,
                modifier = Modifier.focusRequester(backFocus),
                onClick = onBack,
            )
            ControlButton(
                label = "‹  Canal anterior",
                accent = accent,
                onClick = onPrevious,
            )
            ControlButton(
                label = if (isFavorite) "★  Favorito" else "☆  Favoritar",
                accent = accent,
                highlighted = isFavorite,
                onClick = onToggleFavorite,
            )
            ControlButton(
                label = "Canal seguinte  ›",
                accent = accent,
                onClick = onNext,
            )
        }
    }
}

@Composable
private fun ControlButton(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.08f else 1f, label = "buttonScale")
    val background by animateColorAsState(
        targetValue = when {
            focused -> accent
            highlighted -> accent.copy(alpha = 0.24f)
            else -> Color(0xFF151B27)
        },
        label = "buttonBackground",
    )
    val textColor = when {
        focused -> Color.White
        highlighted -> Gold
        else -> TextPrimary
    }
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(background, shape)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color.White else Color.White.copy(alpha = 0.10f),
                shape = shape,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 14.dp),
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
