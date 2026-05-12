// ============================================================
// ui/screen/AddServiceScreen.kt
// ============================================================
package com.kaushalya.karnataka.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.kaushalya.karnataka.ai.AiState
import com.kaushalya.karnataka.ai.GeminiViewModel
import com.kaushalya.karnataka.data.db.entity.PriceUnit
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import com.kaushalya.karnataka.ui.theme.LocalAppLanguage
import com.kaushalya.karnataka.ui.viewmodel.AddServiceViewModel
import com.kaushalya.karnataka.util.VoiceEvent
import java.util.UUID

/**
 * Add / Edit Service Screen.
 *
 * Features:
 *  - Title & description text fields
 *  - 🎙 Kannada voice-to-text via [VoiceInputManager]
 *  - 🤖 AI-assisted description generation via [GeminiViewModel]
 *  - 💰 AI pricing suggestion
 *  - Manual price range entry with unit selector
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AddServiceScreen(
    workerId: String,
    serviceCardId: String? = null,    // null = create, non-null = edit
    tradeCategory: TradeCategory = TradeCategory.OTHER,
    onNavigateBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddServiceViewModel = hiltViewModel(),
    geminiViewModel: GeminiViewModel = hiltViewModel()
) {
    val lang = LocalAppLanguage.current
    val isKannada = lang.isKannada

    // Form state
    var title by remember { mutableStateOf("") }
    var titleKannada by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var descriptionKannada by remember { mutableStateOf("") }
    var priceMin by remember { mutableStateOf("") }
    var priceMax by remember { mutableStateOf("") }
    var selectedUnit by remember { mutableStateOf(PriceUnit.PER_JOB) }
    var showUnitDropdown by remember { mutableStateOf(false) }

    // Voice state
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val isListening by viewModel.isListening.collectAsStateWithLifecycle()

    // AI states
    val descriptionAiState by geminiViewModel.serviceDescription.collectAsStateWithLifecycle()
    val pricingAiState by geminiViewModel.pricingSuggestion.collectAsStateWithLifecycle()
    val cleanedTextState by geminiViewModel.cleanedText.collectAsStateWithLifecycle()

    // Microphone permission
    val micPermission = rememberPermissionState(android.Manifest.permission.RECORD_AUDIO)

    // ── Load existing card for edit ───────────────────────────
    LaunchedEffect(serviceCardId) {
        if (serviceCardId != null) {
            viewModel.loadServiceCard(serviceCardId)
        }
    }

    val existingCard by viewModel.serviceCard.collectAsStateWithLifecycle()
    LaunchedEffect(existingCard) {
        existingCard?.let { card ->
            title = card.title
            titleKannada = card.titleKannada
            description = card.description
            descriptionKannada = card.descriptionKannada
            priceMin = if (card.priceMin > 0) card.priceMin.toLong().toString() else ""
            priceMax = if (card.priceMax > 0) card.priceMax.toLong().toString() else ""
            selectedUnit = card.priceUnit
        }
    }

    // ── Apply AI description suggestion ──────────────────────
    LaunchedEffect(descriptionAiState) {
        if (descriptionAiState is AiState.Success) {
            val text = (descriptionAiState as AiState.Success<String>).data
            if (isKannada) descriptionKannada = text else description = text
            geminiViewModel.resetServiceDescription()
        }
    }

    // ── Apply AI pricing suggestion ───────────────────────────
    LaunchedEffect(pricingAiState) {
        if (pricingAiState is AiState.Success) {
            val suggestion = (pricingAiState as AiState.Success).data
            priceMin = suggestion.minPrice.toLong().toString()
            priceMax = suggestion.maxPrice.toLong().toString()
            runCatching {
                selectedUnit = PriceUnit.valueOf(suggestion.unit)
            }
            geminiViewModel.resetPricing()
        }
    }

    // ── Apply cleaned voice text ──────────────────────────────
    LaunchedEffect(cleanedTextState) {
        if (cleanedTextState is AiState.Success) {
            val cleaned = (cleanedTextState as AiState.Success<String>).data
            if (isKannada) descriptionKannada = cleaned else description = cleaned
            geminiViewModel.resetCleanedText()
        }
    }

    // ── Handle voice recognition events ──────────────────────
    LaunchedEffect(voiceState) {
        when (val state = voiceState) {
            is VoiceEvent.Result -> {
                // Raw voice result → send to Gemini for cleanup
                if (state.text.isNotBlank()) {
                    geminiViewModel.cleanVoiceText(
                        raw = state.text,
                        language = if (isKannada) "kn" else "en"
                    )
                }
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (serviceCardId != null)
                            (if (isKannada) "ಸೇವೆ ಸಂಪಾದಿಸಿ" else "Edit Service")
                        else
                            (if (isKannada) "ಸೇವೆ ಸೇರಿಸಿ" else "Add Service")
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            val card = ServiceCard(
                                id = serviceCardId ?: UUID.randomUUID().toString(),
                                workerId = workerId,
                                title = title.trim(),
                                titleKannada = titleKannada.trim(),
                                description = description.trim(),
                                descriptionKannada = descriptionKannada.trim(),
                                priceMin = priceMin.toDoubleOrNull() ?: 0.0,
                                priceMax = priceMax.toDoubleOrNull() ?: 0.0,
                                priceUnit = selectedUnit,
                                isAiGenerated = descriptionAiState is AiState.Success
                            )
                            viewModel.saveServiceCard(card)
                            onSaved()
                        },
                        enabled = title.isNotBlank()
                    ) {
                        Text(
                            text = if (isKannada) "ಉಳಿಸಿ" else "Save",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Service Title ─────────────────────────────────
            OutlinedTextField(
                value = if (isKannada) titleKannada.ifBlank { title } else title,
                onValueChange = { if (isKannada) titleKannada = it else title = it },
                label = { Text(if (isKannada) "ಸೇವೆಯ ಹೆಸರು" else "Service Title") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                leadingIcon = {
                    Icon(Icons.Outlined.Build, contentDescription = null)
                }
            )

            // ── Description + Voice Input ─────────────────────
            Text(
                text = if (isKannada) "ವಿವರಣೆ" else "Description",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            // Voice recording button
            VoiceMicButton(
                isListening = isListening,
                voiceState = voiceState,
                isKannada = isKannada,
                onStartListening = {
                    if (micPermission.status.isGranted) {
                        viewModel.startVoiceInput(if (isKannada) "kn-IN" else "en-IN")
                    } else {
                        micPermission.launchPermissionRequest()
                    }
                },
                onStopListening = { viewModel.stopVoiceInput() }
            )

            // Show partial voice result as hint
            if (voiceState is VoiceEvent.Partial) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "\"${(voiceState as VoiceEvent.Partial).text}\"",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }

            OutlinedTextField(
                value = if (isKannada) descriptionKannada else description,
                onValueChange = { if (isKannada) descriptionKannada = it else description = it },
                label = {
                    Text(
                        if (isKannada) "ಸೇವೆಯ ವಿವರಣೆ ಬರೆಯಿರಿ ಅಥವಾ ಮೈಕ್ ಬಳಸಿ"
                        else            "Describe the service or use voice input"
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                maxLines = 6,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default)
            )

            // ── AI Assist Buttons ─────────────────────────────
            AiAssistSection(
                isKannada = isKannada,
                serviceTitle = if (isKannada) titleKannada.ifBlank { title } else title,
                tradeCategory = tradeCategory,
                descriptionState = descriptionAiState,
                pricingState = pricingAiState,
                cleanedState = cleanedTextState,
                onGenerateDescription = {
                    val t = if (isKannada) titleKannada.ifBlank { title } else title
                    if (t.isNotBlank()) {
                        geminiViewModel.generateServiceDescription(
                            tradeCategory, t, if (isKannada) "kn" else "en"
                        )
                    }
                },
                onSuggestPricing = {
                    val t = if (isKannada) titleKannada.ifBlank { title } else title
                    if (t.isNotBlank()) {
                        geminiViewModel.suggestPricing(tradeCategory, t)
                    }
                }
            )

            // ── Pricing ───────────────────────────────────────
            Divider()

            Text(
                text = if (isKannada) "ಬೆಲೆ (₹)" else "Pricing (₹)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = priceMin,
                    onValueChange = { priceMin = it },
                    label = { Text(if (isKannada) "ಕನಿಷ್ಠ" else "Min ₹") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = priceMax,
                    onValueChange = { priceMax = it },
                    label = { Text(if (isKannada) "ಗರಿಷ್ಠ" else "Max ₹") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            // Price unit dropdown
            ExposedDropdownMenuBox(
                expanded = showUnitDropdown,
                onExpandedChange = { showUnitDropdown = it }
            ) {
                OutlinedTextField(
                    value = if (isKannada) selectedUnit.displayKn else selectedUnit.displayEn,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (isKannada) "ಬೆಲೆ ಏಕಮ" else "Price Unit") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showUnitDropdown) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = showUnitDropdown,
                    onDismissRequest = { showUnitDropdown = false }
                ) {
                    PriceUnit.entries.forEach { unit ->
                        DropdownMenuItem(
                            text = { Text(if (isKannada) unit.displayKn else unit.displayEn) },
                            onClick = {
                                selectedUnit = unit
                                showUnitDropdown = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ── Voice Microphone Button ───────────────────────────────────

@Composable
private fun VoiceMicButton(
    isListening: Boolean,
    voiceState: VoiceEvent?,
    isKannada: Boolean,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue  = 1.15f,
        animationSpec = infiniteRepeatable(
            tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val statusText = when {
        voiceState is VoiceEvent.Processing ->
            if (isKannada) "AI ಸಂಸ್ಕರಿಸುತ್ತಿದೆ..." else "AI processing..."
        voiceState is VoiceEvent.Listening ->
            if (isKannada) "ಆಲಿಸುತ್ತಿದೆ..." else "Listening…"
        voiceState is VoiceEvent.Ready ->
            if (isKannada) "ಮಾತಾಡಿ..." else "Speak now…"
        voiceState is VoiceEvent.Error ->
            (voiceState as VoiceEvent.Error).message
        isListening ->
            if (isKannada) "ರೆಕಾರ್ಡ್ ಆಗುತ್ತಿದೆ..." else "Recording…"
        else ->
            if (isKannada) "ಕನ್ನಡದಲ್ಲಿ ಮಾತಾಡಿ" else "Tap to speak in Kannada"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isListening)
                    MaterialTheme.colorScheme.errorContainer
                else
                    MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(
            onClick = { if (isListening) onStopListening() else onStartListening() },
            modifier = Modifier
                .size(52.dp)
                .scale(if (isListening) pulse else 1f)
                .background(
                    color = if (isListening) MaterialTheme.colorScheme.error
                            else            MaterialTheme.colorScheme.secondary,
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                contentDescription = "Voice input",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isKannada) "ಧ್ವನಿ ಇನ್‌ಪುಟ್" else "Voice Input",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
            )
        }

        // Waveform indicator
        if (isListening && voiceState is VoiceEvent.RmsLevel) {
            val rms = (voiceState as VoiceEvent.RmsLevel).rms
            WaveformIndicator(rms = rms)
        }
    }
}

@Composable
private fun WaveformIndicator(rms: Float) {
    val normalised = (rms / 12f).coerceIn(0.1f, 1f)
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(28.dp)
    ) {
        repeat(5) { i ->
            val barHeight by animateFloatAsState(
                targetValue = normalised * (0.4f + (i % 3) * 0.2f),
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "bar_$i"
            )
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(barHeight)
                    .background(
                        MaterialTheme.colorScheme.error,
                        RoundedCornerShape(2.dp)
                    )
            )
        }
    }
}

// ── AI Assist Section ─────────────────────────────────────────

@Composable
private fun AiAssistSection(
    isKannada: Boolean,
    serviceTitle: String,
    tradeCategory: TradeCategory,
    descriptionState: AiState<String>,
    pricingState: AiState<*>,
    cleanedState: AiState<String>,
    onGenerateDescription: () -> Unit,
    onSuggestPricing: () -> Unit
) {
    val isDescLoading = descriptionState is AiState.Loading
    val isPriceLoading = pricingState is AiState.Loading
    val isCleanLoading = cleanedState is AiState.Loading

    Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isKannada) "AI ಸಹಾಯ" else "AI Assist",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Generate description
                AssistChip(
                    onClick = onGenerateDescription,
                    enabled = serviceTitle.isNotBlank() && !isDescLoading,
                    label = {
                        if (isDescLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 1.5.dp)
                                Spacer(Modifier.width(4.dp))
                                Text("...", fontSize = 12.sp)
                            }
                        } else {
                            Text(if (isKannada) "ವಿವರಣೆ ಬರೆ" else "Write Description", fontSize = 12.sp)
                        }
                    },
                    leadingIcon = {
                        Icon(Icons.Outlined.Edit, null, Modifier.size(14.dp))
                    }
                )

                // Suggest pricing
                AssistChip(
                    onClick = onSuggestPricing,
                    enabled = serviceTitle.isNotBlank() && !isPriceLoading,
                    label = {
                        if (isPriceLoading) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 1.5.dp)
                                Spacer(Modifier.width(4.dp))
                                Text("...", fontSize = 12.sp)
                            }
                        } else {
                            Text(if (isKannada) "ಬೆಲೆ ಸೂಚಿಸು" else "Suggest Price", fontSize = 12.sp)
                        }
                    },
                    leadingIcon = {
                        Icon(Icons.Outlined.CurrencyRupee, null, Modifier.size(14.dp))
                    }
                )
            }

            if (isCleanLoading) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 1.5.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isKannada) "ಧ್ವನಿ ಸ್ವಚ್ಛಗೊಳಿಸಲಾಗುತ್ತಿದೆ..."
                               else            "Cleaning up voice text…",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
