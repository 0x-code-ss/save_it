package com.phi.nance.ui.screens.savings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phi.nance.domain.model.AmountInput
import com.phi.nance.domain.model.Money
import com.phi.nance.domain.model.SavingsContribution
import com.phi.nance.domain.model.SavingsGoalProgress
import com.phi.nance.domain.usecase.AddSavingsContributionUseCase
import com.phi.nance.domain.usecase.DeleteSavingsContributionUseCase
import com.phi.nance.domain.usecase.DeleteSavingsGoalUseCase
import com.phi.nance.domain.usecase.GetSavingsGoalProgressUseCase
import com.phi.nance.domain.usecase.SavingsContributionError
import com.phi.nance.domain.usecase.SavingsContributionResult
import com.phi.nance.domain.usecase.SavingsGoalError
import com.phi.nance.domain.usecase.SavingsGoalResult
import com.phi.nance.domain.usecase.UpdateSavingsContributionUseCase
import com.phi.nance.domain.usecase.UpdateSavingsGoalUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SavingsGoalDetailDialog {
    data object EditGoal : SavingsGoalDetailDialog
    data object DeleteGoal : SavingsGoalDetailDialog
    data class ContributionEditor(val contributionId: Long? = null) : SavingsGoalDetailDialog
    data class DeleteContribution(val contributionId: Long) : SavingsGoalDetailDialog
}

data class SavingsGoalDetailUiState(
    val progress: SavingsGoalProgress? = null,
    val currency: String = "USD",
    val isLoading: Boolean = true,
    val isMissing: Boolean = false,
    val isSaving: Boolean = false,
    val loadError: String? = null,
    val actionError: String? = null,
    val activeDialog: SavingsGoalDetailDialog? = null,
    val navigateBackAfterDelete: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class SavingsGoalDetailViewModel(
    private val goalId: Long,
    private val getProgress: GetSavingsGoalProgressUseCase,
    private val updateGoalUseCase: UpdateSavingsGoalUseCase,
    private val deleteGoalUseCase: DeleteSavingsGoalUseCase,
    private val addContributionUseCase: AddSavingsContributionUseCase,
    private val updateContributionUseCase: UpdateSavingsContributionUseCase,
    private val deleteContributionUseCase: DeleteSavingsContributionUseCase,
    private val currencyFlow: Flow<String>,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val ticker: Flow<Unit>? = null
) : ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)
    private val _uiState = MutableStateFlow(SavingsGoalDetailUiState())
    val uiState: StateFlow<SavingsGoalDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            reloadTrigger.flatMapLatest {
                combine(
                    getProgress.observeGoalProgress(goalId, clock = clock, ticker = ticker),
                    currencyFlow
                ) { progress, currency ->
                    SavingsGoalDetailUiState(
                        progress = progress,
                        currency = currency,
                        isLoading = false,
                        isMissing = progress == null
                    )
                }.catch {
                    emit(
                        _uiState.value.copy(
                            isLoading = false,
                            loadError = "Couldn't load this savings goal. Please try again."
                        )
                    )
                }
            }.collect { loaded ->
                _uiState.update { current ->
                    loaded.copy(
                        isSaving = current.isSaving,
                        actionError = current.actionError,
                        activeDialog = current.activeDialog,
                        navigateBackAfterDelete = current.navigateBackAfterDelete
                    )
                }
            }
        }
    }

    fun openEditGoalDialog() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(activeDialog = SavingsGoalDetailDialog.EditGoal, actionError = null) }
    }

    fun openDeleteGoalDialog() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(activeDialog = SavingsGoalDetailDialog.DeleteGoal, actionError = null) }
    }

    fun openContributionDialog(contributionId: Long? = null) {
        if (_uiState.value.isSaving) return
        _uiState.update {
            it.copy(
                activeDialog = SavingsGoalDetailDialog.ContributionEditor(contributionId),
                actionError = null
            )
        }
    }

    fun openDeleteContributionDialog(contributionId: Long) {
        if (_uiState.value.isSaving) return
        _uiState.update {
            it.copy(
                activeDialog = SavingsGoalDetailDialog.DeleteContribution(contributionId),
                actionError = null
            )
        }
    }

    fun dismissDialog() {
        if (_uiState.value.isSaving) return
        _uiState.update { it.copy(activeDialog = null, actionError = null) }
    }

    fun consumeNavigateBack() {
        _uiState.update { it.copy(navigateBackAfterDelete = false) }
    }

    fun retry() {
        _uiState.update { it.copy(isLoading = true, isMissing = false, loadError = null, actionError = null) }
        reloadTrigger.update { it + 1 }
    }

    fun updateGoal(
        name: String,
        targetAmountText: String,
        targetDate: Long?,
        onSaved: () -> Unit = {}
    ) {
        if (_uiState.value.isSaving) return
        val existingGoal = _uiState.value.progress?.goal ?: return

        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            _uiState.update { it.copy(actionError = SavingsGoalError.InvalidName.message) }
            return
        }

        val parsedAmount = AmountInput.parse(targetAmountText, max = AmountInput.MAX_TOTAL)
        if (parsedAmount is AmountInput.Result.Invalid) {
            _uiState.update { it.copy(actionError = parsedAmount.message) }
            return
        }

        val updated = existingGoal.copy(
            name = trimmedName,
            targetAmount = Money.fromDouble((parsedAmount as AmountInput.Result.Valid).amount),
            targetDate = targetDate
        )

        _uiState.update { it.copy(isSaving = true, actionError = null) }

        viewModelScope.launch {
            try {
                when (val result = updateGoalUseCase(updated)) {
                    is SavingsGoalResult.Saved -> {
                        _uiState.update {
                            it.copy(activeDialog = null, isSaving = false, actionError = null)
                        }
                        onSaved()
                    }
                    is SavingsGoalResult.Rejected -> {
                        _uiState.update {
                            it.copy(isSaving = false, actionError = result.error.message)
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, actionError = SavingsGoalError.SaveFailed.message)
                }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun deleteGoal(onDeleted: () -> Unit = {}) {
        if (_uiState.value.isSaving) return

        _uiState.update { it.copy(isSaving = true, actionError = null) }

        viewModelScope.launch {
            try {
                if (deleteGoalUseCase(goalId)) {
                    _uiState.update {
                        it.copy(
                            activeDialog = null,
                            isSaving = false,
                            actionError = null,
                            navigateBackAfterDelete = true
                        )
                    }
                    onDeleted()
                } else {
                    _uiState.update {
                        it.copy(isSaving = false, actionError = SavingsGoalError.NotFound.message)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionError = "Couldn't delete the savings goal, please try again"
                    )
                }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun saveContribution(
        amountText: String,
        note: String,
        existingContribution: SavingsContribution? = null,
        onSaved: () -> Unit = {}
    ) {
        if (_uiState.value.isSaving) return

        val parsedAmount = AmountInput.parse(amountText, max = AmountInput.MAX_TOTAL)
        if (parsedAmount is AmountInput.Result.Invalid) {
            _uiState.update { it.copy(actionError = parsedAmount.message) }
            return
        }

        val amountMoney = Money.fromDouble((parsedAmount as AmountInput.Result.Valid).amount)
        val cleanNote = note.trim().takeIf { it.isNotEmpty() }
        val contribution = if (existingContribution == null) {
            SavingsContribution(
                goalId = goalId,
                amount = amountMoney,
                timestamp = clock(),
                note = cleanNote
            )
        } else {
            existingContribution.copy(
                amount = amountMoney,
                note = cleanNote
            )
        }

        _uiState.update { it.copy(isSaving = true, actionError = null) }

        viewModelScope.launch {
            try {
                val result = if (existingContribution == null) {
                    addContributionUseCase(contribution)
                } else {
                    updateContributionUseCase(contribution)
                }
                when (result) {
                    is SavingsContributionResult.Saved -> {
                        _uiState.update {
                            it.copy(activeDialog = null, isSaving = false, actionError = null)
                        }
                        onSaved()
                    }
                    is SavingsContributionResult.Rejected -> {
                        _uiState.update {
                            it.copy(isSaving = false, actionError = result.error.message)
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionError = SavingsContributionError.SaveFailed.message
                    )
                }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun deleteContribution(contributionId: Long, onDeleted: () -> Unit = {}) {
        if (_uiState.value.isSaving) return

        _uiState.update { it.copy(isSaving = true, actionError = null) }

        viewModelScope.launch {
            try {
                if (deleteContributionUseCase(contributionId)) {
                    _uiState.update {
                        it.copy(activeDialog = null, isSaving = false, actionError = null)
                    }
                    onDeleted()
                } else {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            actionError = SavingsContributionError.NotFound.message
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        actionError = "Couldn't delete that contribution, please try again"
                    )
                }
            } finally {
                _uiState.update { it.copy(isSaving = false) }
            }
        }
    }

    fun clearActionError() {
        _uiState.update { it.copy(actionError = null) }
    }
}
