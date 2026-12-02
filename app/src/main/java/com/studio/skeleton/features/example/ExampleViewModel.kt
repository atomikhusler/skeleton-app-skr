package com.studio.skeleton.features.example

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.studio.skeleton.core.data.SafeResult
import com.studio.skeleton.core.data.SampleItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
sealed interface ExampleUiState {
    data object Loading : ExampleUiState
    data object Empty : ExampleUiState
    data class Content(val items: List<SampleItem>) : ExampleUiState
    data class Error(val message: String) : ExampleUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleViewModel(
    private val repository: ExampleRepository,
) : ViewModel() {
    private val retrySignal = MutableStateFlow(0)
    private val mutationError = MutableStateFlow<String?>(null)

    private val itemsStream = retrySignal.flatMapLatest {
        repository.observeItems()
            .map<List<SampleItem>, SafeResult<List<SampleItem>>> { SafeResult.Success(it) }
            .onStart { emit(SafeResult.Loading) }
            .catch { throwable ->
                emit(
                    SafeResult.Error(
                        message = throwable.message ?: "",
                        throwable = throwable,
                    ),
                )
            }
    }

    val uiState: StateFlow<ExampleUiState> = combine(
        itemsStream,
        mutationError,
    ) { itemsResult, pendingError ->
        when {
            pendingError != null -> ExampleUiState.Error(pendingError)
            itemsResult is SafeResult.Loading -> ExampleUiState.Loading
            itemsResult is SafeResult.Error -> ExampleUiState.Error(itemsResult.message)
            itemsResult is SafeResult.Success -> {
                if (itemsResult.data.isEmpty()) {
                    ExampleUiState.Empty
                } else {
                    ExampleUiState.Content(itemsResult.data)
                }
            }
            else -> ExampleUiState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ExampleUiState.Loading,
    )

    fun addItem(title: String) {
        viewModelScope.launch {
            when (val result = repository.addItem(title)) {
                is SafeResult.Error -> mutationError.value = result.message
                is SafeResult.Success -> mutationError.value = null
                SafeResult.Loading -> Unit
            }
        }
    }

    fun deleteItem(id: Long) {
        viewModelScope.launch {
            when (val result = repository.deleteItem(id)) {
                is SafeResult.Error -> mutationError.value = result.message
                is SafeResult.Success -> mutationError.value = null
                SafeResult.Loading -> Unit
            }
        }
    }

    fun retry() {
        mutationError.value = null
        retrySignal.update { it + 1 }
    }

    companion object {
        private const val STOP_TIMEOUT_MILLIS: Long = 5_000L

        fun factory(repository: ExampleRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(ExampleViewModel::class.java)) {
                        return ExampleViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                }
            }
    }
}
