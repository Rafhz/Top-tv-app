package com.toptv.tv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.toptv.tv.data.SampleChannels

enum class HomeTab(val label: String) {
    Channels("Canais"),
    Favorites("Favoritos"),
}

@Composable
fun TopTvApp() {
    val channels = remember { SampleChannels.list }
    var favorites by remember { mutableStateOf(setOf<String>()) }
    var selectedTab by remember { mutableStateOf(HomeTab.Channels) }
    var selectedCategory by remember { mutableStateOf("Todos") }
    var playingId by remember { mutableStateOf<String?>(null) }

    val playingIndex = channels.indexOfFirst { it.id == playingId }

    if (playingIndex >= 0) {
        val channel = channels[playingIndex]
        PlayerScreen(
            channel = channel,
            isFavorite = channel.id in favorites,
            onBack = { playingId = null },
            onToggleFavorite = { favorites = favorites.toggle(channel.id) },
            onPrevious = {
                playingId = channels[(playingIndex - 1 + channels.size) % channels.size].id
            },
            onNext = {
                playingId = channels[(playingIndex + 1) % channels.size].id
            },
        )
    } else {
        HomeScreen(
            channels = channels,
            favorites = favorites,
            selectedTab = selectedTab,
            onTabChange = { selectedTab = it },
            selectedCategory = selectedCategory,
            onCategoryChange = { selectedCategory = it },
            onToggleFavorite = { favorites = favorites.toggle(it) },
            onOpenChannel = { playingId = it },
        )
    }
}

private fun Set<String>.toggle(id: String): Set<String> =
    if (id in this) this - id else this + id
