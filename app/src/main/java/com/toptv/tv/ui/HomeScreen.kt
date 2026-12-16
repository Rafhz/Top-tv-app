package com.toptv.tv.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toptv.tv.data.Channel
import com.toptv.tv.ui.theme.Accent
import com.toptv.tv.ui.theme.BgBottom
import com.toptv.tv.ui.theme.BgTop
import com.toptv.tv.ui.theme.Gold
import com.toptv.tv.ui.theme.Surface
import com.toptv.tv.ui.theme.SurfaceHigh
import com.toptv.tv.ui.theme.TextMuted
import com.toptv.tv.ui.theme.TextPrimary
import com.toptv.tv.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    channels: List<Channel>,
    favorites: Set<String>,
    selectedTab: HomeTab,
    onTabChange: (HomeTab) -> Unit,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenChannel: (String) -> Unit,
    updateLabel: String,
    updateEnabled: Boolean,
    updateHighlighted: Boolean,
    updateNotice: String?,
    onUpdateClick: () -> Unit,
) {
    val categories = remember(channels) {
        listOf("Todos") + channels.map { it.category }.distinct()
    }
    val visible = channels.filter { channel ->
        val tabOk = selectedTab == HomeTab.Channels || channel.id in favorites
        val categoryOk = selectedCategory == "Todos" || channel.category == selectedCategory
        tabOk && categoryOk
    }
    val firstCardFocus = remember { FocusRequester() }

    LaunchedEffect(selectedTab, selectedCategory) {
        delay(80)
        runCatching { firstCardFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 56.dp, vertical = 34.dp),
        ) {
            HomeHeader(
                selectedTab = selectedTab,
                onTabChange = onTabChange,
                favoritesCount = favorites.size,
                updateLabel = updateLabel,
                updateEnabled = updateEnabled,
                updateHighlighted = updateHighlighted,
                onUpdateClick = onUpdateClick,
            )

            if (updateNotice != null) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = updateNotice,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 4.dp),
                )
                Spacer(Modifier.height(16.dp))
            } else {
                Spacer(Modifier.height(22.dp))
            }

            if (selectedTab == HomeTab.Channels) {
                CategoryRow(
                    categories = categories,
                    selectedCategory = selectedCategory,
                    onCategoryChange = onCategoryChange,
                )
                Spacer(Modifier.height(22.dp))
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (visible.isEmpty()) {
                    EmptyFavorites()
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        contentPadding = PaddingValues(top = 6.dp, bottom = 18.dp, start = 4.dp, end = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalArrangement = Arrangement.spacedBy(22.dp),
                    ) {
                        itemsIndexed(visible, key = { _, channel -> channel.id }) { index, channel ->
                            ChannelCard(
                                channel = channel,
                                isFavorite = channel.id in favorites,
                                modifier = if (index == 0) {
                                    Modifier.focusRequester(firstCardFocus)
                                } else {
                                    Modifier
                                },
                                onOpen = { onOpenChannel(channel.id) },
                                onToggleFavorite = { onToggleFavorite(channel.id) },
                            )
                        }
                    }
                }
            }

            FooterHints(showFavoriteHint = selectedTab == HomeTab.Channels)
        }
    }
}

@Composable
private fun HomeHeader(
    selectedTab: HomeTab,
    onTabChange: (HomeTab) -> Unit,
    favoritesCount: Int,
    updateLabel: String,
    updateEnabled: Boolean,
    updateHighlighted: Boolean,
    onUpdateClick: () -> Unit,
) {
    val network = rememberNetworkKind()
    val clock = rememberClock()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LogoMark(size = 46.dp)
            Spacer(Modifier.width(12.dp))
            Row {
                Text(
                    text = "TOP",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                )
                Text(
                    text = "TV",
                    color = Accent,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                )
            }

            Spacer(Modifier.weight(1f))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HeaderIconButton(Icons.Filled.Search, "Buscar")
                HeaderIconButton(Icons.Filled.FilterList, "Filtro")
                HeaderIconButton(Icons.Filled.History, "Histórico")
                HeaderIconButton(Icons.Filled.Person, "Perfil")
                HeaderIconButton(Icons.Filled.Notifications, "Notificações")
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(26.dp)
                        .background(Color.White.copy(alpha = 0.10f)),
                )
                Spacer(Modifier.width(8.dp))
                NetworkIndicator(network)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = clock,
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .background(Color(0xFF0E1420), RoundedCornerShape(999.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(999.dp))
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TabButton(
                    label = HomeTab.Channels.label,
                    selected = selectedTab == HomeTab.Channels,
                    onClick = { onTabChange(HomeTab.Channels) },
                )
                TabButton(
                    label = if (favoritesCount > 0) "${HomeTab.Favorites.label}  $favoritesCount" else HomeTab.Favorites.label,
                    selected = selectedTab == HomeTab.Favorites,
                    onClick = { onTabChange(HomeTab.Favorites) },
                )
            }

            Spacer(Modifier.weight(1f))

            UpdateButton(
                label = updateLabel,
                enabled = updateEnabled,
                highlighted = updateHighlighted,
                onClick = onUpdateClick,
            )
        }
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.12f else 1f, label = "iconScale")
    val background by animateColorAsState(
        targetValue = if (focused) SurfaceHigh else Color(0xFF0E1420),
        label = "iconBackground",
    )

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(44.dp)
            .background(background, CircleShape)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Accent else Color.White.copy(alpha = 0.08f),
                shape = CircleShape,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (focused) TextPrimary else TextSecondary,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun NetworkIndicator(network: NetworkKind) {
    val icon = when (network) {
        NetworkKind.Wifi -> Icons.Filled.Wifi
        NetworkKind.Ethernet -> Icons.Filled.Lan
        NetworkKind.Offline -> Icons.Filled.WifiOff
    }
    val description = when (network) {
        NetworkKind.Wifi -> "Conectado no Wi-Fi"
        NetworkKind.Ethernet -> "Conectado no cabo de rede"
        NetworkKind.Offline -> "Sem conexão"
    }
    val tint = if (network == NetworkKind.Offline) TextMuted else Color(0xFF34D399)

    Box(
        modifier = Modifier
            .size(44.dp)
            .background(Color(0xFF0E1420), CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun UpdateButton(
    label: String,
    enabled: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val background by animateColorAsState(
        targetValue = when {
            highlighted -> Accent
            focused -> SurfaceHigh
            else -> Surface
        },
        label = "updateBackground",
    )
    val textColor = when {
        !enabled -> TextMuted
        highlighted || focused -> TextPrimary
        else -> TextSecondary
    }

    Box(
        modifier = Modifier
            .background(background, RoundedCornerShape(999.dp))
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = when {
                    focused -> Color.White.copy(alpha = 0.55f)
                    highlighted -> Color.Transparent
                    else -> Color.White.copy(alpha = 0.08f)
                },
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 22.dp, vertical = 12.dp),
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun TabButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val background by animateColorAsState(
        targetValue = when {
            selected -> Accent
            focused -> SurfaceHigh
            else -> Color.Transparent
        },
        label = "tabBackground",
    )
    val textColor = if (selected || focused) TextPrimary else TextSecondary

    Box(
        modifier = Modifier
            .background(background, RoundedCornerShape(999.dp))
            .border(
                width = if (focused && !selected) 1.5.dp else 0.dp,
                color = if (focused && !selected) Color.White.copy(alpha = 0.45f) else Color.Transparent,
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 24.dp, vertical = 11.dp),
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun CategoryRow(
    categories: List<String>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
        items(categories) { category ->
            CategoryChip(
                label = category,
                selected = category == selectedCategory,
                onClick = { onCategoryChange(category) },
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val background by animateColorAsState(
        targetValue = when {
            selected -> Accent
            focused -> SurfaceHigh
            else -> Surface
        },
        label = "chipBackground",
    )
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, label = "chipScale")

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(background, RoundedCornerShape(999.dp))
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.07f),
                shape = RoundedCornerShape(999.dp),
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Text(
            text = label,
            color = if (selected || focused) TextPrimary else TextSecondary,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChannelCard(
    channel: Channel,
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.07f else 1f, label = "cardScale")
    val borderColor by animateColorAsState(
        targetValue = if (focused) Accent else Color.White.copy(alpha = 0.06f),
        label = "cardBorder",
    )
    val background by animateColorAsState(
        targetValue = if (focused) SurfaceHigh else Surface,
        label = "cardBackground",
    )
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .aspectRatio(1.15f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(background, shape)
            .border(2.dp, borderColor, shape)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClickLabel = "Abrir canal",
                onLongClickLabel = if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos",
                onClick = onOpen,
                onLongClick = onToggleFavorite,
            )
            .padding(18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LogoBadge(channel = channel, size = 50.dp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isFavorite) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Favorito",
                            tint = Gold,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(
                        text = "#${channel.number}",
                        color = TextSecondary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Column {
                Text(
                    text = channel.name,
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = channel.category,
                    color = TextSecondary,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun EmptyFavorites() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(56.dp),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Nenhum canal favorito ainda",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Na lista de canais, segure OK em um canal para adicionar aos favoritos.",
                color = TextSecondary,
                fontSize = 15.sp,
            )
        }
    }
}

@Composable
private fun FooterHints(showFavoriteHint: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .alpha(0.8f),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HintItem("▲▼◀▶", "Navegar")
        Spacer(Modifier.width(26.dp))
        HintItem("OK", "Abrir canal")
        if (showFavoriteHint) {
            Spacer(Modifier.width(26.dp))
            HintItem("Segure OK", "Favoritar")
        }
    }
}

@Composable
private fun HintItem(key: String, action: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = key,
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = action,
            color = TextSecondary,
            fontSize = 13.sp,
        )
    }
}
