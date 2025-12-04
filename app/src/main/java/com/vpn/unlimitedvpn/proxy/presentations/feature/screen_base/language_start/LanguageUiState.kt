package com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.language_start

import com.vpn.unlimitedvpn.proxy.domain.model.LanguageModelNew

sealed interface LanguageUiState {
    data object Idle : LanguageUiState
    data object Loading : LanguageUiState
    data class Error(val e: Throwable): LanguageUiState
    data class Language(
        val listLanguage: List<LanguageModelNew> = emptyList(),
    ) : LanguageUiState
}