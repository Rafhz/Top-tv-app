package com.toptv.tv.ui

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.toptv.tv.BuildConfig
import com.toptv.tv.data.SampleChannels
import com.toptv.tv.update.UpdateManager
import com.toptv.tv.update.UpdateState
import kotlinx.coroutines.launch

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

    val context: Context = LocalContext.current
    val scope = rememberCoroutineScope()
    var updateState by remember { mutableStateOf<UpdateState>(UpdateState.Idle) }

    fun checkForUpdate() {
        if (updateState is UpdateState.Checking || updateState is UpdateState.Downloading) return
        updateState = UpdateState.Checking
        scope.launch {
            updateState = try {
                val info = UpdateManager.fetchLatest()
                if (info.versionCode > BuildConfig.VERSION_CODE) {
                    UpdateState.Available(info)
                } else {
                    UpdateState.UpToDate
                }
            } catch (_: Exception) {
                UpdateState.Error("Não deu para verificar a atualização. Veja a internet e tente de novo.")
            }
        }
    }

    fun startDownload(info: com.toptv.tv.update.UpdateInfo) {
        updateState = UpdateState.Downloading(info, 0)
        scope.launch {
            try {
                val file = UpdateManager.downloadApk(context, info.apkUrl) { progress ->
                    val percent = (progress * 100).toInt().coerceIn(0, 100)
                    updateState = UpdateState.Downloading(info, percent)
                }
                updateState = UpdateState.Ready(info, file)
                val started = UpdateManager.startInstall(context, file)
                if (!started) {
                    updateState = UpdateState.Ready(info, file, needPermission = true)
                }
            } catch (_: Exception) {
                updateState = UpdateState.Error("O download falhou. Tente de novo.")
            }
        }
    }

    fun onUpdateClick() {
        when (val state = updateState) {
            is UpdateState.Available -> startDownload(state.info)
            is UpdateState.Ready -> {
                val started = UpdateManager.startInstall(context, state.file)
                if (!started) {
                    updateState = state.copy(needPermission = true)
                }
            }
            else -> checkForUpdate()
        }
    }

    LaunchedEffect(Unit) {
        checkForUpdate()
    }

    val updateLabel = when (val state = updateState) {
        UpdateState.Idle -> "Atualizar"
        UpdateState.Checking -> "Verificando…"
        UpdateState.UpToDate -> "Atualizado ✓"
        is UpdateState.Available -> "Atualizar ${state.info.versionName}"
        is UpdateState.Downloading -> "Baixando… ${state.progress}%"
        is UpdateState.Ready -> "Instalar ${state.info.versionName}"
        is UpdateState.Error -> "Tentar de novo"
    }
    val updateEnabled = updateState !is UpdateState.Checking && updateState !is UpdateState.Downloading
    val updateHighlighted = updateState is UpdateState.Available || updateState is UpdateState.Ready
    val updateNotice = when (val state = updateState) {
        UpdateState.UpToDate -> "Você está na versão mais recente (${BuildConfig.VERSION_NAME})."
        is UpdateState.Available -> "Nova versão ${state.info.versionName} disponível. Pressione OK em \"$updateLabel\"."
        is UpdateState.Ready -> if (state.needPermission) {
            "Permita instalar apps nesta TV e pressione OK em \"$updateLabel\" de novo."
        } else {
            "Download concluído. Siga o instalador do Android para concluir a atualização."
        }
        is UpdateState.Error -> state.message
        else -> null
    }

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
            updateLabel = updateLabel,
            updateEnabled = updateEnabled,
            updateHighlighted = updateHighlighted,
            updateNotice = updateNotice,
            onUpdateClick = { onUpdateClick() },
        )
    }
}

private fun Set<String>.toggle(id: String): Set<String> =
    if (id in this) this - id else this + id
