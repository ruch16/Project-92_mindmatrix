package com.kaushalya.karnataka.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaushalya.karnataka.data.db.entity.PriceUnit
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import com.kaushalya.karnataka.data.db.entity.Worker

private val DAYS = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")
private val DAYS_KN = listOf("ಸೋಮ","ಮಂಗಳ","ಬುಧ","ಗುರು","ಶುಕ್ರ","ಶನಿ","ಭಾನು")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardServicesTab(
    services: List<ServiceCard>,
    worker: Worker?,
    editing: ServiceCard?,
    isKannada: Boolean,
    isSaving: Boolean,
    onNew: () -> Unit,
    onEdit: (ServiceCard) -> Unit,
    onDelete: (ServiceCard) -> Unit,
    onSave: (ServiceCard) -> Unit,
    onCancel: () -> Unit
) {
    AnimatedContent(
        targetState = editing != null,
        transitionSpec = {
            if (targetState) {
                slideInHorizontally(initialOffsetX = { it }) + fadeIn() togetherWith
                    slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
            } else {
                slideInHorizontally(initialOffsetX = { -it }) + fadeIn() togetherWith
                    slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
            }
        },
        label = "service_edit_anim"
    ) { isEditing ->
        if (isEditing && editing != null) {
            ServiceEditForm(
                card = editing,
                worker = worker,
                isKannada = isKannada,
                isSaving = isSaving,
                onSave = onSave,
                onCancel = onCancel
            )
        } else {
            ServiceListView(
                services = services,
                isKannada = isKannada,
                onNew = onNew,
                onEdit = onEdit,
                onDelete = onDelete
            )
        }
    }
}

// ── Service list ──────────────────────────────────────────────
@Composable
private fun ServiceListView(
    services: List<ServiceCard>,
    isKannada: Boolean,
    onNew: () -> Unit,
    onEdit: (ServiceCard) -> Unit,
    onDelete: (ServiceCard) -> Unit
) {
    var deleteTarget by remember { mutableStateOf<ServiceCard?>(null) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isKannada) "ನನ್ನ ಸೇವೆಗಳು (${services.size})"
                               else "My Services (${services.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalButton(onClick = onNew) {
                        Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isKannada) "ಹೊಸ ಸೇವೆ" else "New")
                    }
                }
            }

            if (services.isEmpty()) {
                item { EmptyServicesCard(isKannada, onNew) }
            } else {
                items(services, key = { it.id }) { card ->
                    ServiceListCard(
                        card = card,
                        isKannada = isKannada,
                        onEdit = { onEdit(card) },
                        onDelete = { deleteTarget = card }
                    )
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = onNew,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Service")
        }
    }

    // Delete dialog
    deleteTarget?.let { card ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            icon  = { Icon(Icons.Filled.Delete, null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(if (isKannada) "ಅಳಿಸಲು ಖಚಿತಪಡಿಸಿ" else "Delete Service?") },
            text  = { Text(if (isKannada) "'${card.title}' ಅಳಿಸಲಾಗುವುದು."
                           else "'${card.title}' will be deleted permanently.") },
            confirmButton = {
                TextButton(onClick = { onDelete(card); deleteTarget = null }) {
                    Text(if (isKannada) "ಅಳಿಸಿ" else "Delete",
                        color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(if (isKannada) "ರದ್ದು" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ServiceListCard(
    card: ServiceCard,
    isKannada: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (isKannada && card.titleKannada.isNotBlank())
                            card.titleKannada else card.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = if (isKannada) card.tradeCategory()?.displayKn ?: ""
                               else card.tradeCategory()?.displayEn ?: "",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Edit, null, Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.Delete, null, Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.error)
                    }
                }
            }

            if (card.description.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (isKannada && card.descriptionKannada.isNotBlank())
                        card.descriptionKannada else card.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    maxLines = 2
                )
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (card.priceMin > 0 || card.priceMax > 0) {
                    SuggestionChip(
                        onClick = {},
                        label = {
                            val p = if (card.priceMin > 0 && card.priceMax > 0)
                                "₹%.0f–%.0f".format(card.priceMin, card.priceMax)
                            else "₹%.0f".format(maxOf(card.priceMin, card.priceMax))
                            Text("$p/${card.priceUnit.displayEn}", fontSize = 11.sp)
                        },
                        icon = { Icon(Icons.Outlined.CurrencyRupee, null, Modifier.size(12.dp)) }
                    )
                }
                if (card.serviceLocation.isNotBlank()) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text(card.serviceLocation, fontSize = 11.sp) },
                        icon  = { Icon(Icons.Outlined.LocationOn, null, Modifier.size(12.dp)) }
                    )
                }
                if (card.experienceYears > 0) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("${card.experienceYears}y exp", fontSize = 11.sp) },
                        icon  = { Icon(Icons.Outlined.WorkHistory, null, Modifier.size(12.dp)) }
                    )
                }
                if (card.isAiGenerated) {
                    SuggestionChip(
                        onClick = {},
                        label = { Text("AI", fontSize = 11.sp) },
                        icon  = { Icon(Icons.Outlined.AutoAwesome, null, Modifier.size(12.dp)) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    )
                }
            }

            // Tags
            if (card.tags.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    card.tags.take(4).forEach { tag ->
                        SuggestionChip(onClick = {}, label = { Text("#$tag", fontSize = 10.sp) })
                    }
                }
            }
        }
    }
}

// ── Service edit form ─────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceEditForm(
    card: ServiceCard,
    worker: Worker?,
    isKannada: Boolean,
    isSaving: Boolean,
    onSave: (ServiceCard) -> Unit,
    onCancel: () -> Unit
) {
    var title         by remember(card.id) { mutableStateOf(card.title) }
    var titleKn       by remember(card.id) { mutableStateOf(card.titleKannada) }
    var description   by remember(card.id) { mutableStateOf(card.description) }
    var descriptionKn by remember(card.id) { mutableStateOf(card.descriptionKannada) }
    var priceMin      by remember(card.id) { mutableStateOf(if (card.priceMin > 0) card.priceMin.toLong().toString() else "") }
    var priceMax      by remember(card.id) { mutableStateOf(if (card.priceMax > 0) card.priceMax.toLong().toString() else "") }
    var priceUnit     by remember(card.id) { mutableStateOf(card.priceUnit) }
    var expYears      by remember(card.id) { mutableStateOf(if (card.experienceYears > 0) card.experienceYears.toString() else "") }
    var location      by remember(card.id) { mutableStateOf(card.serviceLocation) }
    var selectedDays  by remember(card.id) { mutableStateOf(card.availabilityDays.toSet()) }
    var availFrom     by remember(card.id) { mutableStateOf(card.availableFrom) }
    var availTo       by remember(card.id) { mutableStateOf(card.availableTo) }
    var tagInput      by remember { mutableStateOf("") }
    var tags          by remember(card.id) { mutableStateOf(card.tags) }
    var selectedCat   by remember(card.id) { mutableStateOf(worker?.tradeCategory ?: TradeCategory.OTHER) }
    var showUnitDrop  by remember { mutableStateOf(false) }
    var showCatDrop   by remember { mutableStateOf(false) }
    var titleError    by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = if (card.title.isBlank())
                    (if (isKannada) "ಹೊಸ ಸೇವೆ" else "New Service")
                else
                    (if (isKannada) "ಸೇವೆ ಸಂಪಾದಿಸಿ" else "Edit Service"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        HorizontalDivider()

        // ── Basic info section ────────────────────────────────
        SectionLabel(if (isKannada) "ಮೂಲ ಮಾಹಿತಿ" else "Basic Info")

        OutlinedTextField(
            value = if (isKannada) titleKn else title,
            onValueChange = { if (isKannada) titleKn = it else title = it; titleError = false },
            label = { Text(if (isKannada) "ಸೇವೆಯ ಹೆಸರು *" else "Service Name *") },
            leadingIcon = { Icon(Icons.Filled.Work, null) },
            isError = titleError,
            supportingText = if (titleError) {{ Text(if (isKannada) "ಹೆಸರು ಅಗತ್ಯ" else "Name is required") }} else null,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
        )

        // Also fill English title if Kannada mode
        if (isKannada && title.isBlank()) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Service Name (English)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Category dropdown
        ExposedDropdownMenuBox(expanded = showCatDrop, onExpandedChange = { showCatDrop = it }) {
            OutlinedTextField(
                value = if (isKannada) selectedCat.displayKn else selectedCat.displayEn,
                onValueChange = {},
                readOnly = true,
                label = { Text(if (isKannada) "ವರ್ಗ" else "Category") },
                leadingIcon = { Icon(Icons.Filled.Category, null) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showCatDrop) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(expanded = showCatDrop, onDismissRequest = { showCatDrop = false }) {
                TradeCategory.entries.forEach { cat ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(cat.displayEn, style = MaterialTheme.typography.bodyMedium)
                                Text(cat.displayKn, style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        },
                        onClick = { selectedCat = cat; showCatDrop = false }
                    )
                }
            }
        }

        // Description
        OutlinedTextField(
            value = if (isKannada) descriptionKn else description,
            onValueChange = { if (isKannada) descriptionKn = it else description = it },
            label = { Text(if (isKannada) "ವಿವರಣೆ" else "Description") },
            leadingIcon = { Icon(Icons.Filled.Description, null) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
            maxLines = 5,
            shape = RoundedCornerShape(12.dp)
        )

        // ── Pricing section ───────────────────────────────────
        SectionLabel(if (isKannada) "ಬೆಲೆ" else "Pricing")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = priceMin,
                onValueChange = { priceMin = it },
                label = { Text(if (isKannada) "ಕನಿಷ್ಠ ₹" else "Min ₹") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = priceMax,
                onValueChange = { priceMax = it },
                label = { Text(if (isKannada) "ಗರಿಷ್ಠ ₹" else "Max ₹") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }

        ExposedDropdownMenuBox(expanded = showUnitDrop, onExpandedChange = { showUnitDrop = it }) {
            OutlinedTextField(
                value = if (isKannada) priceUnit.displayKn else priceUnit.displayEn,
                onValueChange = {},
                readOnly = true,
                label = { Text(if (isKannada) "ಬೆಲೆ ಏಕಮ" else "Price Per") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showUnitDrop) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(12.dp)
            )
            ExposedDropdownMenu(expanded = showUnitDrop, onDismissRequest = { showUnitDrop = false }) {
                PriceUnit.entries.forEach { unit ->
                    DropdownMenuItem(
                        text = { Text(if (isKannada) unit.displayKn else unit.displayEn) },
                        onClick = { priceUnit = unit; showUnitDrop = false }
                    )
                }
            }
        }

        // ── Experience & Location ─────────────────────────────
        SectionLabel(if (isKannada) "ಅನುಭವ ಮತ್ತು ಸ್ಥಳ" else "Experience & Location")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = expYears,
                onValueChange = { expYears = it },
                label = { Text(if (isKannada) "ಅನುಭವ (ವರ್ಷ)" else "Experience (yrs)") },
                leadingIcon = { Icon(Icons.Outlined.WorkHistory, null) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(if (isKannada) "ಸ್ಥಳ" else "Location") },
                leadingIcon = { Icon(Icons.Outlined.LocationOn, null) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }

        // ── Availability ──────────────────────────────────────
        SectionLabel(if (isKannada) "ಲಭ್ಯತೆ" else "Availability")

        // Day chips
        Text(
            text = if (isKannada) "ಲಭ್ಯ ದಿನಗಳು" else "Available Days",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            DAYS.forEachIndexed { i, day ->
                val dayLabel = if (isKannada) DAYS_KN[i] else day
                FilterChip(
                    selected = selectedDays.contains(day),
                    onClick = {
                        selectedDays = if (selectedDays.contains(day))
                            selectedDays - day else selectedDays + day
                    },
                    label = { Text(dayLabel, fontSize = 11.sp) }
                )
            }
        }

        // Time range
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = availFrom,
                onValueChange = { availFrom = it },
                label = { Text(if (isKannada) "ಆರಂಭ" else "From") },
                leadingIcon = { Icon(Icons.Outlined.Schedule, null) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("09:00") }
            )
            OutlinedTextField(
                value = availTo,
                onValueChange = { availTo = it },
                label = { Text(if (isKannada) "ಅಂತ್ಯ" else "To") },
                leadingIcon = { Icon(Icons.Outlined.Schedule, null) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                placeholder = { Text("18:00") }
            )
        }

        // ── Tags ──────────────────────────────────────────────
        SectionLabel(if (isKannada) "ಟ್ಯಾಗ್‌ಗಳು" else "Tags")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = tagInput,
                onValueChange = { tagInput = it },
                label = { Text(if (isKannada) "ಟ್ಯಾಗ್ ಸೇರಿಸಿ" else "Add a tag") },
                leadingIcon = { Icon(Icons.Outlined.Tag, null) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
            IconButton(
                onClick = {
                    val t = tagInput.trim().lowercase().replace(" ", "_")
                    if (t.isNotBlank() && !tags.contains(t)) { tags = tags + t }
                    tagInput = ""
                }
            ) {
                Icon(Icons.Filled.Add, null, tint = MaterialTheme.colorScheme.primary)
            }
        }

        if (tags.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                tags.forEach { tag ->
                    InputChip(
                        selected = false,
                        onClick = { tags = tags - tag },
                        label = { Text("#$tag", fontSize = 12.sp) },
                        trailingIcon = { Icon(Icons.Filled.Close, null, Modifier.size(12.dp)) }
                    )
                }
            }
        }

        // ── Save Button ───────────────────────────────────────
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                val t = (if (isKannada) titleKn.ifBlank { title } else title).trim()
                if (t.isBlank()) { titleError = true; return@Button }
                onSave(
                    card.copy(
                        title               = title.trim(),
                        titleKannada        = titleKn.trim(),
                        description         = description.trim(),
                        descriptionKannada  = descriptionKn.trim(),
                        priceMin            = priceMin.toDoubleOrNull() ?: 0.0,
                        priceMax            = priceMax.toDoubleOrNull() ?: 0.0,
                        priceUnit           = priceUnit,
                        experienceYears     = expYears.toIntOrNull() ?: 0,
                        serviceLocation     = location.trim(),
                        availabilityDays    = selectedDays.toList(),
                        availableFrom       = availFrom,
                        availableTo         = availTo,
                        tags                = tags,
                        updatedAt           = System.currentTimeMillis()
                    )
                )
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(14.dp),
            enabled = !isSaving
        ) {
            if (isSaving) {
                CircularProgressIndicator(Modifier.size(18.dp),
                    color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
            } else {
                Icon(Icons.Filled.Save, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isKannada) "ಉಳಿಸಿ" else "Save Service",
                    fontWeight = FontWeight.Bold, fontSize = 16.sp
                )
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 4.dp)
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
}

@Composable
private fun EmptyServicesCard(isKannada: Boolean, onNew: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Outlined.Work, null, Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
            Text(
                text = if (isKannada) "ಯಾವುದೇ ಸೇವೆ ಇಲ್ಲ" else "No services yet",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Button(onClick = onNew) {
                Icon(Icons.Filled.Add, null, Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (isKannada) "ಮೊದಲ ಸೇವೆ ಸೇರಿಸಿ" else "Add First Service")
            }
        }
    }
}

// Helper extension
private fun ServiceCard.tradeCategory(): TradeCategory? = null
