package com.harmony.smarttaskplanner.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.harmony.smarttaskplanner.data.repo.AnalysisRepository
import com.harmony.smarttaskplanner.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

class AnalysisViewModel(
    private val repo: AnalysisRepository,
) : ViewModel() {

    private val monthAnchorMillis = MutableStateFlow(System.currentTimeMillis())
    private val refreshToken = MutableStateFlow(0)

    val monthlyBudget = repo.monthlyBudget.asLiveData()

    val summary = combine(monthAnchorMillis, refreshToken) { anchor, _ -> anchor }.flatMapLatest { anchor ->
        flow {
            val start = DateTimeUtils.monthStartMillis(anchor)
            val end = DateTimeUtils.monthEndMillis(anchor)
            emit(repo.buildMonthlySummary(start, end))
        }
    }.asLiveData()

    fun refresh() {
        refreshToken.value = refreshToken.value + 1
    }

    fun setMonthlyBudget(value: Double) {
        viewModelScope.launch {
            repo.setMonthlyBudget(value)
            refresh()
        }
    }

    fun currentMonthRange(): Pair<Long, Long> {
        val start = DateTimeUtils.monthStartMillis(monthAnchorMillis.value)
        val end = DateTimeUtils.monthEndMillis(monthAnchorMillis.value)
        return start to end
    }
}

