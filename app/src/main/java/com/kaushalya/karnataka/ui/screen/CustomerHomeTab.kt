package com.kaushalya.karnataka.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.ui.theme.KarnatakaGold
import com.kaushalya.karnataka.ui.viewmodel.CustomerDashboardViewModel
import com.kaushalya.karnataka.ui.viewmodel.SortOption
import com.kaushalya.karnataka.ui.viewmodel.ViewMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerHomeTab(
    modifier: Modifier = Modifier,
    isKannada: Boolean,
    onWorkerClick: (String) -> Unit,
    viewModel: CustomerDashboardViewModel = hiltViewModel()
) {
    val workers  by viewModel.workers.collectAsStateWithLifecycle()
    val filter   by viewModel.filter.collectAsStateWithLifecycle()
    val viewMode by viewModel.viewMode.collectAsStateWithLifecycle()

    var showFilters by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {

        // ── Search bar ────────────────────────────────────────
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = filter.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text(if (isKannada) "ಹೆಸರು, ವೃತ್ತಿ ಹುಡುಕಿ..." else "Search name, trade…") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                trailingIcon = {
                    if (filter.query.isNotBlank()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Filled.Clear, null)
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
            // Filter button
            Badge(
                containerColor = if (isFilterActive(filter))
                    MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.surfaceVariant
            ) {
                IconButton(onClick = { showFilters = !showFilters }) {
                    Icon(
                        if (showFilters) Icons.Filled.FilterListOff else Icons.Filled.FilterList,
                        contentDescription = "Filters",
                        tint = if (isFilterActive(filter))
                            MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            // View mode toggle
            IconButton(onClick = viewModel::toggleViewMode) {
                Icon(
                    if (viewMode == ViewMode.LIST) Icons.Filled.GridView else Icons.Filled.ViewList,
                    contentDescription = "Toggle view"
                )
            }
        }

        // ── Category chips ────────────────────────────────────
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filter.category == null,
                    onClick = { viewModel.onCategoryChange(null) },
                    label = { Text(if (isKannada) "ಎಲ್ಲ" else "All") },
                    leadingIcon = { if (filter.category == null) Icon(Icons.Filled.Check, null, Modifier.size(14.dp)) }
                )
            }
            items(TradeCategory.entries) { cat ->
                FilterChip(
                    selected = filter.category == cat,
                    onClick = { viewModel.onCategoryChange(if (filter.category == cat) null else cat) },
                    label = { Text(if (isKannada) cat.displayKn else cat.displayEn, fontSize = 12.sp) }
                )
            }
        }

        // ── Expanded filter panel ─────────────────────────────
        AnimatedVisibility(
            visible = showFilters,
            enter = expandVertically() + fadeIn(),
            exit  = shrinkVertically() + fadeOut()
        ) {
            FilterPanel(
                filter    = filter,
                isKannada = isKannada,
                onDistrictChange  = viewModel::onDistrictChange,
                onMinRatingChange = viewModel::onMinRatingChange,
                onSortChange      = viewModel::onSortChange,
                onReset           = viewModel::resetFilters
            )
        }

        // ── Results count + sort label ────────────────────────
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isKannada) "${workers.size} ಕಾರ್ಮಿಕರು ಕಂಡುಬಂದರು"
                       else "${workers.size} artisans found",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Outlined.Sort, null, Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = if (isKannada) filter.sortBy.labelKn else filter.sortBy.labelEn,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // ── Worker list / grid ────────────────────────────────
        if (workers.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.SearchOff, null, Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                    Text(
                        text = if (isKannada) "ಯಾವುದೇ ಕಾರ್ಮಿಕ ಕಂಡುಬಂದಿಲ್ಲ"
                               else "No artisans found",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                    if (isFilterActive(filter)) {
                        TextButton(onClick = viewModel::resetFilters) {
                            Text(if (isKannada) "ಫಿಲ್ಟರ್ ತೆರವು" else "Clear Filters")
                        }
                    }
                }
            }
        } else {
            AnimatedContent(
                targetState = viewMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "view_mode"
            ) { mode ->
                when (mode) {
                    ViewMode.LIST -> LazyColumn(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(workers, key = { it.id }) { worker ->
                            WorkerListCard(worker, isKannada) { onWorkerClick(worker.id) }
                        }
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                    ViewMode.GRID -> LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(workers, key = { it.id }) { worker ->
                            WorkerGridCard(worker, isKannada) { onWorkerClick(worker.id) }
                        }
                    }
                }
            }
        }
    }
}

// ── Filter panel ──────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterPanel(
    filter: com.kaushalya.karnataka.ui.viewmodel.WorkerFilter,
    isKannada: Boolean,
    onDistrictChange: (String) -> Unit,
    onMinRatingChange: (Float) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onReset: () -> Unit
) {
    var showSortDrop by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // District
            OutlinedTextField(
                value = filter.district,
                onValueChange = onDistrictChange,
                label = { Text(if (isKannada) "ಜಿಲ್ಲೆ" else "District") },
                leadingIcon = { Icon(Icons.Outlined.LocationOn, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            // Min rating slider
            Column {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isKannada) "ಕನಿಷ್ಠ ರೇಟಿಂಗ್" else "Min Rating",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(filter.minRating.toInt()) {
                            Icon(Icons.Filled.Star, null, Modifier.size(12.dp), tint = KarnatakaGold)
                        }
                        Text(
                            text = if (filter.minRating == 0f) (if (isKannada) "ಯಾವುದಾದರೂ" else "Any")
                                   else "%.0f+".format(filter.minRating),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Slider(
                    value = filter.minRating,
                    onValueChange = onMinRatingChange,
                    valueRange = 0f..5f,
                    steps = 4
                )
            }

            // Sort dropdown
            ExposedDropdownMenuBox(expanded = showSortDrop, onExpandedChange = { showSortDrop = it }) {
                OutlinedTextField(
                    value = if (isKannada) filter.sortBy.labelKn else filter.sortBy.labelEn,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (isKannada) "ವಿಂಗಡಿಸಿ" else "Sort By") },
                    leadingIcon = { Icon(Icons.Outlined.Sort, null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(showSortDrop) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                    shape = RoundedCornerShape(10.dp)
                )
                ExposedDropdownMenu(expanded = showSortDrop, onDismissRequest = { showSortDrop = false }) {
                    SortOption.entries.forEach { opt ->
                        DropdownMenuItem(
                            text = { Text(if (isKannada) opt.labelKn else opt.labelEn) },
                            onClick = { onSortChange(opt); showSortDrop = false }
                        )
                    }
                }
            }

            TextButton(onClick = onReset, modifier = Modifier.align(Alignment.End)) {
                Icon(Icons.Filled.FilterListOff, null, Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isKannada) "ಫಿಲ್ಟರ್ ತೆರವು" else "Reset Filters")
            }
        }
    }
}

// ── Worker list card ──────────────────────────────────────────
@Composable
fun WorkerListCard(worker: Worker, isKannada: Boolean, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            WorkerAvatar(worker = worker, size = 60)

            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isKannada && worker.nameKannada.isNotBlank()) worker.nameKannada else worker.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (worker.isVerified) {
                        Icon(Icons.Filled.Verified, null, Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Text(
                    text = if (isKannada && worker.tradeKannada.isNotBlank()) worker.tradeKannada else worker.trade,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (worker.district.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Outlined.LocationOn, null, Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text(
                            text = listOfNotNull(worker.village.ifBlank { null }, worker.district)
                                .joinToString(", "),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (worker.totalReviews > 0) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Filled.Star, null, Modifier.size(12.dp), tint = KarnatakaGold)
                            Text("%.1f (${worker.totalReviews})".format(worker.averageRating),
                                style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
                        }
                    }
                    if (worker.yearsExperience > 0) {
                        Text("${worker.yearsExperience}y exp",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }
            Icon(Icons.Filled.ChevronRight, null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
        }
    }
}

// ── Worker grid card ──────────────────────────────────────────
@Composable
private fun WorkerGridCard(worker: Worker, isKannada: Boolean, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WorkerAvatar(worker = worker, size = 64)
            Text(
                text = if (isKannada && worker.nameKannada.isNotBlank()) worker.nameKannada else worker.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (isKannada && worker.tradeKannada.isNotBlank()) worker.tradeKannada else worker.trade,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1
            )
            if (worker.district.isNotBlank()) {
                Text(
                    text = worker.district,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    maxLines = 1
                )
            }
            if (worker.totalReviews > 0) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Icon(Icons.Filled.Star, null, Modifier.size(12.dp), tint = KarnatakaGold)
                    Text("%.1f".format(worker.averageRating), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

// ── Shared avatar composable ──────────────────────────────────
@Composable
fun WorkerAvatar(worker: Worker, size: Int) {
    if (worker.profileImageUri != null) {
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(worker.profileImageUri).crossfade(true).build(),
            contentDescription = null,
            modifier = Modifier.size(size.dp).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        Surface(
            modifier = Modifier.size(size.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = worker.name.firstOrNull()?.uppercase() ?: "?",
                    style = if (size >= 60) MaterialTheme.typography.titleLarge
                            else MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

private fun isFilterActive(filter: com.kaushalya.karnataka.ui.viewmodel.WorkerFilter) =
    filter.category != null || filter.district.isNotBlank() || filter.minRating > 0f
