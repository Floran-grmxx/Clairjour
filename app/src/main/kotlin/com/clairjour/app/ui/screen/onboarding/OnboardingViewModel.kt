package com.clairjour.app.ui.screen.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.clairjour.app.data.prefs.AppLanguage
import com.clairjour.app.data.prefs.SettingsRepository
import com.clairjour.app.data.repository.AddictionRepository
import com.clairjour.app.domain.AddictionType
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

class OnboardingViewModel(
    private val settings: SettingsRepository,
    private val addictions: AddictionRepository
) : ViewModel() {

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { settings.setLanguage(language) }
    }

    /** Guards against a double tap creating the first addiction twice. */
    private var finishing = false

    fun finish(
        language: AppLanguage,
        addictionType: AddictionType,
        addictionName: String,
        startDate: Instant,
        costPerDay: Double?,
        unitPerDay: Double?,
        unitLabel: String?,
        onDone: () -> Unit
    ) {
        if (finishing) return
        finishing = true
        viewModelScope.launch {
            try {
                settings.setLanguage(language)
                addictions.create(
                    name = addictionName.ifBlank { "?" },
                    type = addictionType,
                    startDate = startDate,
                    costPerDay = costPerDay,
                    unitPerDay = unitPerDay,
                    unitLabel = unitLabel,
                    isPrimary = true
                )
                settings.setOnboardingDone(true)
                onDone()
            } catch (exception: Exception) {
                // A failed write (disk full, database error) must not crash the app nor lock
                // the button: the user stays on the last step and can tap again.
                finishing = false
            }
        }
    }

    companion object {
        fun defaultStart(): Instant = Clock.System.now()
    }
}
