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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.GridView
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.toptv.tv.data.Channel
import kotlinx.coroutines.delay

data class CategoryTab(
    val id: String,
    val label: String,
    val colorful: Boolean = false,
)

val CATEGORY_TABS = listOf(
    CategoryTab("tv", "TV"),
    CategoryTab("jogos", "JOGOS"),
    CategoryTab("destaques", "DESTAQUES"),
    CategoryTab("filmes", "FILMES"),
    CategoryTab("series", "SÉRIES"),
    CategoryTab("kids", "KIDS", colorful = true),
    CategoryTab("anime", "ANIME"),
    CategoryTab("explorar", "EXPLORAR"),
)

private val DestaqueIds = setOf("c01", "c07", "c11", "c14", "c19", "c22")

fun filterChannels(channels: List<Channel>, tabId: String): List<Channel> =
    when (tabId) {
        "tv" -> channels
        "jogos" -> channels.filter { it.category == "Esportes" }
        "destaques" -> channels.filter { it.id in DestaqueIds }
        "filmes" -> channels.filter { it.category == "Filmes" }
        "series" -> channels.filter { it.category == "Séries" }
        "kids" -> channels.filter { it.category == "Infantil" }
        "anime" -> channels.filter { it.category == "Anime" }
        "explorar" -> channels.filter { it.category == "Notícias" || it.category == "Documentário" }
        else -> channels
    }

@Composable
fun HomeScreen(
    channels: List<Channel>,
    favorites: Set<String>,
    selectedTab: String,
    onTabChange: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenChannel: (String) -> Unit,
    updateLabel: String,
    updatePercent: Int?,
    updateEnabled: Boolean,
    updateHighlighted: Boolean,
    updateNotice: String?,
    onUpdateClick: () -> Unit,
) {
    val visible = remember(channels, selectedTab) { filterChannels(channels, selectedTab) }
    var previewId by remember { mutableStateOf<String?>(null) }
    val previewChannel = visible.firstOrNull { it.id == previewId } ?: visible.firstOrNull()
    val firstRowFocus = remember { FocusRequester() }

    LaunchedEffect(selectedTab) {
        previewId = null
        delay(100)
        runCatching { firstRowFocus.requestFocus() }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0B1829), Color(0xFF081120)))),
    ) {
        TvBackground(Modifier.matchParentSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 36.dp, vertical = 22.dp),
        ) {
            TopBar(
                updateLabel = updateLabel,
                updatePercent = updatePercent,
                updateEnabled = updateEnabled,
                updateHighlighted = updateHighlighted,
                onUpdateClick = onUpdateClick,
            )

            Spacer(Modifier.height(10.dp))

            CategoryTabs(
                selectedTab = selectedTab,
                onTabChange = onTabChange,
            )

            if (updateNotice != null) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = updateNotice,
                    color = Color(0xFFBFD8F2),
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .width(320.dp)
                        .fillMaxHeight(),
                ) {
                    Text(
                        text = "Lista de Canais",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp),
                    ) {
                        itemsIndexed(visible, key = { _, channel -> channel.id }) { index, channel ->
                            ChannelRow(
                                channel = channel,
                                isFavorite = channel.id in favorites,
                                modifier = if (index == 0) {
                                    Modifier.focusRequester(firstRowFocus)
                                } else {
                                    Modifier
                                },
                                onFocus = { previewId = channel.id },
                                onOpen = { onOpenChannel(channel.id) },
                                onToggleFavorite = { onToggleFavorite(channel.id) },
                            )
                        }
                    }

                    PressMenuHint()
                }

                Spacer(Modifier.width(26.dp))

                if (previewChannel != null) {
                    PreviewPanel(channel = previewChannel)
                }
            }
        }
    }
}

@Composable
private fun TopBar(
    updateLabel: String,
    updatePercent: Int?,
    updateEnabled: Boolean,
    updateHighlighted: Boolean,
    onUpdateClick: () -> Unit,
) {
    val network = rememberNetworkKind()
    val clock = rememberClock()

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LogoMark(size = 30.dp)
        Spacer(Modifier.width(9.dp))
        Text(
            text = "Top TV",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
        )

        Spacer(Modifier.weight(1f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TopIconButton(
                icon = Icons.Filled.Download,
                label = updateLabel,
                highlighted = updateHighlighted,
                enabled = updateEnabled,
                progressText = updatePercent?.let { "$it%" },
                onClick = onUpdateClick,
            )
            TopIconButton(Icons.Filled.Search, "Buscar")
            TopIconButton(Icons.Filled.FilterList, "Filtro")
            TopIconButton(Icons.Filled.History, "Histórico")
            TopIconButton(Icons.Filled.Person, "Perfil")
            TopIconButton(Icons.Filled.Notifications, "Notificações")
            NetworkIndicator(network)
            Spacer(Modifier.width(6.dp))
            Text(
                text = clock,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TopIconButton(
    icon: ImageVector,
    label: String,
    highlighted: Boolean = false,
    enabled: Boolean = true,
    progressText: String? = null,
    onClick: () -> Unit = {},
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.12f else 1f, label = "iconScale")
    val background by animateColorAsState(
        targetValue = when {
            highlighted -> Color(0xFFE11D48)
            focused -> Color(0xFF24466E)
            else -> Color(0xAA0E2036)
        },
        label = "iconBackground",
    )

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .size(34.dp)
            .background(background, CircleShape)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.14f),
                shape = CircleShape,
            )
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (progressText != null) {
            Text(
                text = progressText,
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = when {
                    highlighted -> Color.White
                    !enabled -> Color(0xFF5B6B80)
                    focused -> Color.White
                    else -> Color(0xFFDCE8F5)
                },
                modifier = Modifier.size(17.dp),
            )
        }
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
    val tint = if (network == NetworkKind.Offline) Color(0xFF5B6B80) else Color(0xFF34D399)

    Box(
        modifier = Modifier
            .size(34.dp)
            .background(Color(0xAA0E2036), CircleShape)
            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = tint,
            modifier = Modifier.size(17.dp),
        )
    }
}

@Composable
private fun CategoryTabs(
    selectedTab: String,
    onTabChange: (String) -> Unit,
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items(CATEGORY_TABS, key = { it.id }) { tab ->
            CategoryTabItem(
                tab = tab,
                selected = tab.id == selectedTab,
                onClick = { onTabChange(tab.id) },
            )
        }
    }
}

@Composable
private fun CategoryTabItem(
    tab: CategoryTab,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val scale by animateFloatAsState(if (focused) 1.06f else 1f, label = "tabScale")
    val background by animateColorAsState(
        targetValue = when {
            selected -> Color(0x332A6BA8)
            focused -> Color(0x552A6BA8)
            else -> Color.Transparent
        },
        label = "tabBackground",
    )
    val borderColor = when {
        selected -> Color.White
        focused -> Color(0xFF7DD3FC)
        else -> Color.Transparent
    }

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .background(background, RoundedCornerShape(8.dp))
            .border(if (selected || focused) 2.dp else 0.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 18.dp, vertical = 7.dp),
    ) {
        if (tab.colorful) {
            Text(
                text = colorfulKidsText(),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
        } else {
            Text(
                text = tab.label,
                color = if (selected || focused) Color.White else Color(0xFFE6EEF8),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
        }
    }
}

private fun colorfulKidsText(): AnnotatedString = buildAnnotatedString {
    val colors = listOf(
        Color(0xFFFF5FA2),
        Color(0xFFFFD166),
        Color(0xFF4ADE80),
        Color(0xFF38BDF8),
    )
    val letters = "KIDS"
    letters.forEachIndexed { index, char ->
        pushStyle(SpanStyle(color = colors[index % colors.size]))
        append(char)
        pop()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChannelRow(
    channel: Channel,
    isFavorite: Boolean,
    modifier: Modifier = Modifier,
    onFocus: () -> Unit,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    LaunchedEffect(focused) {
        if (focused) onFocus()
    }

    val scale by animateFloatAsState(if (focused) 1.03f else 1f, label = "rowScale")
    val background by animateColorAsState(
        targetValue = if (focused) Color(0xFF14315B) else Color(0xB30C1B2E),
        label = "rowBackground",
    )
    val borderColor = if (focused) Color(0xFFFFE08A) else Color.White.copy(alpha = 0.06f)
    val shape = RoundedCornerShape(10.dp)

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .fillMaxWidth()
            .height(50.dp)
            .background(background, shape)
            .border(if (focused) 2.dp else 1.dp, borderColor, shape)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClickLabel = "Abrir canal",
                onLongClickLabel = if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos",
                onClick = onOpen,
                onLongClick = onToggleFavorite,
            )
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LogoBadge(channel = channel, size = 34.dp)
        Spacer(Modifier.width(9.dp))
        Text(
            text = "${channel.number} ${channel.name}",
            color = if (focused) Color.White else Color(0xFFEAF1FA),
            fontSize = 14.sp,
            fontWeight = if (focused) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (isFavorite) {
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Favorito",
                tint = Color(0xFFF5B301),
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
private fun RowScope.PreviewPanel(channel: Channel) {
    val accent = Color(channel.accent)

    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(4.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.55f), Color(0xFF050B14)),
                        radius = 900f,
                    ),
                ),
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LogoBadge(channel = channel, size = 86.dp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = channel.name,
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Prévia do canal — pressione OK na lista para assistir",
                    color = Color(0xFFBFD8F2),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                )
            }

            LogoBadge(
                channel = channel,
                size = 36.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .size(30.dp)
                    .background(Color.Black.copy(alpha = 0.45f), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.GridView,
                    contentDescription = "Grade de canais",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .fillMaxHeight()
                        .background(Color(0xFF38BDF8)),
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = channel.name,
                color = Color.White,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${channel.program} · ${channel.schedule}",
                color = Color(0xFFEAF1FA),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }

        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun PressMenuHint() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, start = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "Pressione",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .background(Color(0xFFF5D25B), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            Text(
                text = "MENU",
                color = Color(0xFF1A1A1A),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = "para pesquisar",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
