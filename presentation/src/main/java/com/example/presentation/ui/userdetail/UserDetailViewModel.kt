package com.example.presentation.ui.userdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.model.UserRepository
import com.example.core.model.User
import com.example.core.network.AppException
import com.example.presentation.ui.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class UserDetailViewModel @Inject constructor(
    private val userRepository: UserRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val userId: Int = checkNotNull(savedStateHandle["userId"])

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).also {
        it.tryEmit(Unit)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<UiState<User>> =
        refreshTrigger
            .flatMapLatest {
                userRepository.getUserById(userId)
                    .map<User, UiState<User>> {
                        UiState.Success(it)
                    }
                    .onStart {
                        emit(UiState.Loading)
                    }
                    .catch { e ->
                        val message = when (e) {
                            is AppException -> e.message
                            else -> "Something went wrong"
                        }
                        emit(UiState.Error(message))
                    }
            }
            .distinctUntilChanged()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = UiState.Loading
            )

    fun retry() {
        refreshTrigger.tryEmit(Unit)
    }
}
