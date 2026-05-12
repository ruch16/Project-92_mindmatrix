package com.kaushalya.karnataka.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AiState<out T> {
    data object Idle    : AiState<Nothing>()
    data object Loading : AiState<Nothing>()
    data class  Success<T>(val data: T) : AiState<T>()
    data class  Error(val message: String) : AiState<Nothing>()
}

@HiltViewModel
class GeminiViewModel @Inject constructor(
    private val geminiService: GeminiService
) : ViewModel() {

    private val _cleanedText        = MutableStateFlow<AiState<String>>(AiState.Idle)
    val cleanedText: StateFlow<AiState<String>> = _cleanedText.asStateFlow()

    private val _serviceDescription = MutableStateFlow<AiState<String>>(AiState.Idle)
    val serviceDescription: StateFlow<AiState<String>> = _serviceDescription.asStateFlow()

    private val _pricingSuggestion  = MutableStateFlow<AiState<PricingSuggestion>>(AiState.Idle)
    val pricingSuggestion: StateFlow<AiState<PricingSuggestion>> = _pricingSuggestion.asStateFlow()

    private val _workerBio          = MutableStateFlow<AiState<String>>(AiState.Idle)
    val workerBio: StateFlow<AiState<String>> = _workerBio.asStateFlow()

    fun cleanVoiceText(raw: String, language: String = "en") {
        _cleanedText.value = AiState.Loading
        viewModelScope.launch {
            _cleanedText.value = geminiService.cleanVoiceText(raw, language).toAiState()
        }
    }

    fun generateServiceDescription(category: TradeCategory, title: String, language: String = "en") {
        _serviceDescription.value = AiState.Loading
        viewModelScope.launch {
            _serviceDescription.value = geminiService.generateServiceDescription(category, title, language).toAiState()
        }
    }

    fun suggestPricing(category: TradeCategory, title: String, district: String = "Karnataka") {
        _pricingSuggestion.value = AiState.Loading
        viewModelScope.launch {
            _pricingSuggestion.value = geminiService.suggestPricing(category, title, district).toAiState()
        }
    }

    fun generateBio(name: String, trade: TradeCategory, years: Int, location: String, language: String = "en") {
        _workerBio.value = AiState.Loading
        viewModelScope.launch {
            _workerBio.value = geminiService.generateWorkerBio(name, trade, years, location, language).toAiState()
        }
    }

    fun resetCleanedText()       { _cleanedText.value        = AiState.Idle }
    fun resetServiceDescription(){ _serviceDescription.value = AiState.Idle }
    fun resetPricing()           { _pricingSuggestion.value  = AiState.Idle }

    private fun <T> GeminiResult<T>.toAiState(): AiState<T> = when (this) {
        is GeminiResult.Success -> AiState.Success(data)
        is GeminiResult.Error   -> AiState.Error(message)
    }
}
