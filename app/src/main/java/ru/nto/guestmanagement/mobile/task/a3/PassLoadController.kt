package ru.nto.guestmanagement.mobile.task.a3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.nto.guestmanagement.mobile.data.PassRepository
import ru.nto.guestmanagement.mobile.model.PassScreenState
import java.util.concurrent.atomic.AtomicBoolean

class PassLoadController(
    private val repository: PassRepository,
    private val scope: CoroutineScope,
) {
    private val started = AtomicBoolean(false)
    private val mutableState = MutableStateFlow<PassScreenState>(PassScreenState.InitialLoading)
    val state: StateFlow<PassScreenState> = mutableState.asStateFlow()

    fun start() {
        if (started.compareAndSet(false, true)) load()
    }

    fun refresh() {
        val current = mutableState.value as? PassScreenState.Content ?: return
        if (current.isRefreshing) return
        if (mutableState.compareAndSet(current, current.copy(isRefreshing = true))) {
            load(previous = current)
        }
    }

    fun retry() {
        val current = mutableState.value as? PassScreenState.InitialError ?: return
        if (mutableState.compareAndSet(current, PassScreenState.InitialLoading)) load()
    }

    private fun load(previous: PassScreenState.Content? = null) {
        scope.launch {
            mutableState.value = repository.load().fold(
                onSuccess = { data ->
                    PassScreenState.Content(data, isRefreshing = false, isOffline = false)
                },
                onFailure = { error ->
                    previous?.copy(isRefreshing = false, isOffline = true)
                        ?: PassScreenState.InitialError(
                            error.message?.takeUnless { it.isBlank() } ?: "Не удалось загрузить пропуск",
                        )
                },
            )
        }
    }
}
