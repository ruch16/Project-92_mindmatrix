package com.kaushalya.karnataka.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kaushalya.karnataka.ai.AiState
import com.kaushalya.karnataka.ai.GeminiViewModel
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.ui.theme.KarnatakaGold

@Composable
fun DashboardAiTab(
    worker: Worker?,
    services: List<ServiceCard>,
    isKannada: Boolean,
    onApplyBio: (String) -> Unit,
    onApplyBioKannada: (String) -> Unit,
    onApplySkills: (List<String>) -> Unit,
    onApplyDescription: (serviceId: String, description: String, isKannada: Boolean) -> Unit = { _, _, _ -> },
    geminiViewModel: GeminiViewModel = hiltViewModel()
) {
    val descState    by geminiViewModel.serviceDescription.collectAsStateWithLifecycle()
    val pricingState by geminiViewModel.pricingSuggestion.collectAsStateWithLifecycle()
    val bioState     by geminiViewModel.workerBio.collectAsStateWithLifecycle()
    val cleanedState by geminiViewModel.cleanedText.collectAsStateWithLifecycle()

    // Local state for selected service to run AI on
    var selectedService by remember { mutableStateOf(services.firstOrNull()) }
    var tagResult       by remember { mutableStateOf<String?>(null) }
    var tagLoading      by remember { mutableStateOf(false) }

    // Sync selected service when list changes
    LaunchedEffect(services) {
        if (selectedService == null && services.isNotEmpty()) {
            selectedService = services.first()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Header ────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.tertiaryContainer,
                            MaterialTheme.colorScheme.primaryContainer
                        )
                    ),
                    RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(32.dp)
                )
                Column {
                    Text(
                        text = if (isKannada) "Gemini AI ಸಹಾಯಕ" else "Gemini AI Assistant",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isKannada) "ನಿಮ್ಮ ಪ್ರೊಫೈಲ್‌ಗೆ AI ಶಕ್ತಿ"
                               else "Supercharge your profile with AI",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                    )
                }
            }
        }

        // ── Service selector (for service-based tools) ────────
        if (services.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isKannada) "ಸೇವೆ ಆಯ್ಕೆ" else "Select Service for AI",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    services.forEach { svc ->
                        FilterChip(
                            selected  = selectedService?.id == svc.id,
                            onClick   = { selectedService = svc },
                            label     = { Text(svc.title.ifBlank { svc.titleKannada }, fontSize = 13.sp) },
                            leadingIcon = {
                                if (selectedService?.id == svc.id)
                                    Icon(Icons.Filled.Check, null, Modifier.size(14.dp))
                            }
                        )
                    }
                }
            }
        }

        // ── 1. Generate Service Description ──────────────────
        AiToolCard(
            icon       = Icons.Filled.Description,
            iconTint   = MaterialTheme.colorScheme.primary,
            titleEn    = "Generate Service Description",
            titleKn    = "ಸೇವೆ ವಿವರಣೆ ರಚಿಸಿ",
            subtitleEn = "AI writes a professional description for your service",
            subtitleKn = "AI ನಿಮ್ಮ ಸೇವೆಗೆ ವೃತ್ತಿಪರ ವಿವರಣೆ ಬರೆಯುತ್ತದೆ",
            isKannada  = isKannada,
            isLoading  = descState is AiState.Loading,
            onRun = {
                val svc   = selectedService ?: services.firstOrNull() ?: return@AiToolCard
                val trade = worker?.tradeCategory ?: TradeCategory.OTHER
                geminiViewModel.generateServiceDescription(trade, svc.title, if (isKannada) "kn" else "en")
            }
        ) {
            AiResultBox(
                state      = descState,
                isKannada  = isKannada,
                applyLabel = if (isKannada) "ವಿವರಣೆ ಅನ್ವಯಿಸಿ" else "Apply Description",
                onApply    = { text ->
                    selectedService?.let { svc ->
                        onApplyDescription(svc.id, text, isKannada)
                    }
                    geminiViewModel.resetServiceDescription()
                },
                onDismiss  = { geminiViewModel.resetServiceDescription() }
            )
        }

        // ── 2. Suggest Pricing ────────────────────────────────
        AiToolCard(
            icon       = Icons.Filled.CurrencyRupee,
            iconTint   = KarnatakaGold,
            titleEn    = "Suggest Pricing",
            titleKn    = "ಬೆಲೆ ಸೂಚಿಸಿ",
            subtitleEn = "Get market-based pricing for your trade in Karnataka",
            subtitleKn = "ಕರ್ನಾಟಕದ ಮಾರ್ಕೆಟ್ ದರ ಆಧಾರಿತ ಬೆಲೆ ಸೂಚನೆ",
            isKannada  = isKannada,
            isLoading  = pricingState is AiState.Loading,
            onRun = {
                val svc   = selectedService ?: services.firstOrNull() ?: return@AiToolCard
                val trade = worker?.tradeCategory ?: TradeCategory.OTHER
                geminiViewModel.suggestPricing(trade, svc.title, worker?.district ?: "Karnataka")
            }
        ) {
            AnimatedVisibility(pricingState is AiState.Success || pricingState is AiState.Error) {
                when (val s = pricingState) {
                    is AiState.Success -> {
                        Card(
                            shape  = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = KarnatakaGold.copy(alpha = 0.1f))
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Column {
                                        Text(if (isKannada) "ಕನಿಷ್ಠ" else "Min",
                                            style = MaterialTheme.typography.labelSmall)
                                        Text("₹%.0f".format(s.data.minPrice),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold, color = KarnatakaGold)
                                    }
                                    Column {
                                        Text(if (isKannada) "ಗರಿಷ್ಠ" else "Max",
                                            style = MaterialTheme.typography.labelSmall)
                                        Text("₹%.0f".format(s.data.maxPrice),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold, color = KarnatakaGold)
                                    }
                                    Column {
                                        Text(if (isKannada) "ಏಕಮ" else "Per",
                                            style = MaterialTheme.typography.labelSmall)
                                        Text(s.data.unit.replace("PER_", "").lowercase().replaceFirstChar { it.uppercase() },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(s.data.reasoning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                                TextButton(onClick = { geminiViewModel.resetPricing() },
                                    contentPadding = PaddingValues(0.dp)) {
                                    Text(if (isKannada) "ಮುಚ್ಚಿ" else "Dismiss")
                                }
                            }
                        }
                    }
                    is AiState.Error -> AiErrorRow(s.message) { geminiViewModel.resetPricing() }
                    else -> {}
                }
            }
        }

        // ── 3. Improve Profile / Generate Bio ────────────────
        AiToolCard(
            icon       = Icons.Filled.PersonSearch,
            iconTint   = MaterialTheme.colorScheme.secondary,
            titleEn    = "Improve Profile",
            titleKn    = "ಪ್ರೊಫೈಲ್ ಸುಧಾರಿಸಿ",
            subtitleEn = "Generate a professional bio for your portfolio",
            subtitleKn = "ನಿಮ್ಮ ಪೋರ್ಟ್‌ಫೋಲಿಯೊಗೆ ವೃತ್ತಿಪರ ಪರಿಚಯ ರಚಿಸಿ",
            isKannada  = isKannada,
            isLoading  = bioState is AiState.Loading,
            onRun = {
                val trade = worker?.tradeCategory ?: TradeCategory.OTHER
                val exp   = worker?.yearsExperience ?: 0
                val loc   = worker?.district?.ifBlank { "Karnataka" } ?: "Karnataka"
                geminiViewModel.generateBio(
                    name           = worker?.name ?: "",
                    trade          = trade,
                    years          = exp,
                    location       = loc,
                    language       = if (isKannada) "kn" else "en"
                )
            }
        ) {
            AiResultBox(
                state      = bioState,
                isKannada  = isKannada,
                applyLabel = if (isKannada) "Bio ಅನ್ವಯಿಸಿ" else "Apply Bio",
                onApply    = { text ->
                    if (isKannada) onApplyBioKannada(text) else onApplyBio(text)
                    geminiViewModel.resetCleanedText()
                },
                onDismiss  = { geminiViewModel.resetCleanedText() }
            )
        }

        // ── 4. Generate Work Tags ─────────────────────────────
        AiToolCard(
            icon       = Icons.Filled.Tag,
            iconTint   = MaterialTheme.colorScheme.tertiary,
            titleEn    = "Generate Work Tags",
            titleKn    = "ಕೆಲಸ ಟ್ಯಾಗ್‌ಗಳು ರಚಿಸಿ",
            subtitleEn = "Get searchable skill tags for your trade",
            subtitleKn = "ನಿಮ್ಮ ವೃತ್ತಿಗೆ ಸಂಬಂಧಿಸಿದ ಟ್ಯಾಗ್‌ಗಳು ಪಡೆಯಿರಿ",
            isKannada  = isKannada,
            isLoading  = tagLoading,
            onRun = {
                tagLoading = true
                val trade = worker?.tradeCategory?.displayEn ?: "Artisan"
                geminiViewModel.cleanVoiceText(
                    raw = "List 8 short searchable skill tags for a $trade in Karnataka. Return ONLY comma-separated lowercase tags, no explanation.",
                    language = "en"
                )
            }
        ) {
            // cleanedText is reused here for tag generation response
            AnimatedVisibility(cleanedState is AiState.Success || cleanedState is AiState.Error) {
                when (val s = cleanedState) {
                    is AiState.Success -> {
                        val parsedTags = s.data.split(",").map { it.trim().lowercase()
                            .replace(" ", "_").take(20) }.filter { it.isNotBlank() }.take(8)
                        tagLoading = false
                        Card(
                            shape  = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (isKannada) "ಸೂಚಿತ ಟ್ಯಾಗ್‌ಗಳು" else "Suggested Tags",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.tertiary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    parsedTags.forEach { tag ->
                                        SuggestionChip(onClick = {}, label = { Text("#$tag", fontSize = 11.sp) })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(onClick = {
                                        onApplySkills(parsedTags)
                                        geminiViewModel.resetCleanedText()
                                    }) {
                                        Icon(Icons.Filled.Add, null, Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isKannada) "ಕೌಶಲ್ಯಕ್ಕೆ ಸೇರಿಸಿ" else "Add to Skills")
                                    }
                                    TextButton(onClick = { geminiViewModel.resetCleanedText(); tagLoading = false }) {
                                        Text(if (isKannada) "ರದ್ದು" else "Dismiss")
                                    }
                                }
                            }
                        }
                    }
                    is AiState.Error -> { tagLoading = false; AiErrorRow(s.message) { geminiViewModel.resetCleanedText() } }
                    else -> {}
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

// ── Shared AI tool card template ──────────────────────────────
@Composable
private fun AiToolCard(
    icon: ImageVector,
    iconTint: Color,
    titleEn: String,
    titleKn: String,
    subtitleEn: String,
    subtitleKn: String,
    isKannada: Boolean,
    isLoading: Boolean,
    onRun: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape  = RoundedCornerShape(10.dp),
                        color  = iconTint.copy(alpha = 0.12f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(icon, null, Modifier.size(22.dp), tint = iconTint)
                        }
                    }
                    Column {
                        Text(
                            text = if (isKannada) titleKn else titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isKannada) subtitleKn else subtitleEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                        )
                    }
                }
                FilledTonalButton(
                    onClick = onRun,
                    enabled = !isLoading,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.PlayArrow, null, Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isKannada) "ಚಲಾಯಿಸಿ" else "Run", fontSize = 12.sp)
                    }
                }
            }
            content()
        }
    }
}

// ── Generic AI result box ─────────────────────────────────────
@Composable
private fun AiResultBox(
    state: AiState<String>,
    isKannada: Boolean,
    applyLabel: String,
    onApply: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(state is AiState.Success || state is AiState.Error) {
        when (state) {
            is AiState.Success -> Card(
                shape  = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.AutoAwesome, null, Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.tertiary)
                        Text(if (isKannada) "AI ಫಲಿತಾಂಶ" else "AI Result",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary)
                    }
                    Text(state.data, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { onApply(state.data) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Filled.Check, null, Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(applyLabel, fontSize = 12.sp)
                        }
                        TextButton(onClick = onDismiss,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                            Text(if (isKannada) "ರದ್ದು" else "Dismiss", fontSize = 12.sp)
                        }
                    }
                }
            }
            is AiState.Error -> AiErrorRow(state.message, onDismiss)
            else -> {}
        }
    }
}

@Composable
private fun AiErrorRow(message: String, onDismiss: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(8.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.ErrorOutline, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
            Text(message, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
        }
        TextButton(onClick = onDismiss, contentPadding = PaddingValues(4.dp)) {
            Text("✕", style = MaterialTheme.typography.labelSmall)
        }
    }
}
