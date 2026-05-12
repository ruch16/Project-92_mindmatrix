package com.kaushalya.karnataka.ui.screen

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.kaushalya.karnataka.data.db.entity.Review
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.ui.theme.KarnatakaGold
import com.kaushalya.karnataka.ui.theme.LocalAppLanguage
import com.kaushalya.karnataka.ui.viewmodel.CustomerDashboardViewModel
import com.kaushalya.karnataka.ui.viewmodel.WorkerProfileViewModel
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkerPublicProfileScreen(
    workerId: String,
    onNavigateBack: () -> Unit,
    profileViewModel: WorkerProfileViewModel = hiltViewModel(),
    customerViewModel: CustomerDashboardViewModel = hiltViewModel()
) {
    val lang         = LocalAppLanguage.current
    val worker       by profileViewModel.worker.collectAsStateWithLifecycle()
    val serviceCards by profileViewModel.serviceCards.collectAsStateWithLifecycle()
    val reviews      by customerViewModel.viewingReviews.collectAsStateWithLifecycle()
    val userId       by customerViewModel.sessionUserId.collectAsStateWithLifecycle(null)
    val userName     by customerViewModel.sessionUserName.collectAsStateWithLifecycle(null)

    var showReviewSheet by remember { mutableStateOf(false) }
    var showHireDialog  by remember { mutableStateOf<ServiceCard?>(null) }

    LaunchedEffect(workerId) {
        profileViewModel.loadWorker(workerId)
        customerViewModel.openWorker(workerId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(worker?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            // Hire Me bottom bar
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showReviewSheet = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Reviews, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (lang.isKannada) "ವಿಮರ್ಶೆ" else "Review")
                    }
                    Button(
                        onClick = { showHireDialog = serviceCards.firstOrNull() },
                        modifier = Modifier.weight(2f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(Icons.Outlined.Handshake, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (lang.isKannada) "ನೇಮಕ ಮಾಡಿ" else "Hire Me",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    ) { padding ->
        worker?.let { w ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // ── Hero header ───────────────────────────────
                item { PublicProfileHeader(w, lang.isKannada) }

                // ── Bio ───────────────────────────────────────
                val bio = if (lang.isKannada && w.bioKannada.isNotBlank()) w.bioKannada else w.bio
                if (bio.isNotBlank()) {
                    item {
                        PublicSection(if (lang.isKannada) "ಪರಿಚಯ" else "About") {
                            Text(bio, style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                        }
                    }
                }

                // ── Skills ────────────────────────────────────
                if (w.skills.isNotEmpty()) {
                    item {
                        PublicSection(if (lang.isKannada) "ಕೌಶಲ್ಯಗಳು" else "Skills") {
                            androidx.compose.foundation.layout.FlowRow(
                                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)
                            ) {
                                w.skills.forEach { skill ->
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(skill, fontSize = 12.sp) },
                                        icon = { Icon(Icons.Filled.Star, null, Modifier.size(12.dp), tint = KarnatakaGold) }
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Services & Pricing ────────────────────────
                if (serviceCards.isNotEmpty()) {
                    item {
                        PublicSection(if (lang.isKannada) "ಸೇವೆಗಳು ಮತ್ತು ಬೆಲೆ" else "Services & Pricing") {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                serviceCards.forEach { card ->
                                    PublicServiceCard(
                                        card = card,
                                        isKannada = lang.isKannada,
                                        onHire = { showHireDialog = card }
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Photos ────────────────────────────────────
                if (w.photoUris.isNotEmpty()) {
                    item {
                        PublicSection(if (lang.isKannada) "ಕೆಲಸದ ಚಿತ್ರಗಳು" else "Work Photos") {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.heightIn(max = 320.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                userScrollEnabled = false
                            ) {
                                items(w.photoUris) { uri ->
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(uri).crossfade(true).build(),
                                        contentDescription = null,
                                        modifier = Modifier.aspectRatio(1f).clip(RoundedCornerShape(8.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Availability ──────────────────────────────
                val firstCard = serviceCards.firstOrNull()
                if (firstCard != null && firstCard.availabilityDays.isNotEmpty()) {
                    item {
                        PublicSection(if (lang.isKannada) "ಲಭ್ಯತೆ" else "Availability") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    firstCard.availabilityDays.forEach { day ->
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = day,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                                if (firstCard.availableFrom.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Outlined.Schedule, null, Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.primary)
                                        Text(
                                            text = "${firstCard.availableFrom} – ${firstCard.availableTo}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Reviews ───────────────────────────────────
                item {
                    PublicSection(
                        title = if (lang.isKannada) "ಪ್ರತಿಕ್ರಿಯೆಗಳು (${reviews.size})"
                                else "Reviews (${reviews.size})"
                    ) {
                        if (reviews.isEmpty()) {
                            Text(
                                text = if (lang.isKannada) "ಇನ್ನೂ ಯಾವುದೇ ವಿಮರ್ಶೆ ಇಲ್ಲ"
                                       else "No reviews yet — be the first!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                reviews.forEach { review ->
                                    PublicReviewCard(review)
                                }
                            }
                        }
                    }
                }
            }
        } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }

    // ── Add Review bottom sheet ───────────────────────────────
    if (showReviewSheet) {
        AddReviewBottomSheet(
            workerId     = workerId,
            reviewerName = userName ?: "Customer",
            isKannada    = lang.isKannada,
            onSubmit     = { review ->
                customerViewModel.submitReview(review)
                showReviewSheet = false
            },
            onDismiss = { showReviewSheet = false }
        )
    }

    // ── Hire Me confirmation dialog ───────────────────────────
    showHireDialog?.let { card ->
        AlertDialog(
            onDismissRequest = { showHireDialog = null },
            icon = { Icon(Icons.Outlined.Handshake, null, tint = MaterialTheme.colorScheme.primary) },
            title = {
                Text(if (lang.isKannada) "ನೇಮಕ ವಿನಂತಿ" else "Hire Request")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (lang.isKannada)
                            "${worker?.nameKannada ?: worker?.name} ಅವರಿಗೆ '${card.titleKannada.ifBlank { card.title }}' ಸೇವೆಗಾಗಿ ವಿನಂತಿ ಕಳುಹಿಸಲಾಗುವುದು."
                        else
                            "Send a hire request to ${worker?.name} for '${card.title}'.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (card.priceMin > 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "₹%.0f–₹%.0f / ${card.priceUnit.displayEn}".format(card.priceMin, card.priceMax),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Text(
                        text = if (lang.isKannada)
                            "📞 ಸಂಪರ್ಕ: ${worker?.phone ?: ""}"
                        else
                            "📞 Contact: ${worker?.phone ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showHireDialog = null }) {
                    Text(if (lang.isKannada) "ತಿಳಿದಿದೆ" else "Got It")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHireDialog = null }) {
                    Text(if (lang.isKannada) "ರದ್ದು" else "Cancel")
                }
            }
        )
    }
}

// ── Sub-composables ───────────────────────────────────────────

@Composable
private fun PublicProfileHeader(worker: Worker, isKannada: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            WorkerAvatar(worker = worker, size = 90)

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isKannada && worker.nameKannada.isNotBlank()) worker.nameKannada else worker.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                if (worker.isVerified) {
                    Icon(Icons.Filled.Verified, null, Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.primary)
                }
            }

            SuggestionChip(
                onClick = {},
                label = { Text(if (isKannada && worker.tradeKannada.isNotBlank()) worker.tradeKannada else worker.trade) },
                icon = { Icon(Icons.Filled.Work, null, Modifier.size(14.dp)) }
            )

            // Stats row
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (worker.totalReviews > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Filled.Star, null, Modifier.size(16.dp), tint = KarnatakaGold)
                            Text("%.1f".format(worker.averageRating),
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text("${worker.totalReviews} ${if (isKannada) "ವಿಮರ್ಶೆ" else "reviews"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
                if (worker.completedJobs > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${worker.completedJobs}",
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(if (isKannada) "ಕೆಲಸಗಳು" else "jobs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
                if (worker.yearsExperience > 0) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${worker.yearsExperience}y",
                            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(if (isKannada) "ಅನುಭವ" else "exp.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }

            if (worker.district.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.LocationOn, null, Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    Text(
                        text = listOfNotNull(worker.village.ifBlank { null }, worker.taluk.ifBlank { null }, worker.district)
                            .joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PublicSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp),
            color = MaterialTheme.colorScheme.outlineVariant)
        content()
    }
}

@Composable
private fun PublicServiceCard(card: ServiceCard, isKannada: Boolean, onHire: () -> Unit) {
    OutlinedCard(shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (isKannada && card.titleKannada.isNotBlank()) card.titleKannada else card.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                if (card.priceMin > 0 || card.priceMax > 0) {
                    val p = when {
                        card.priceMin > 0 && card.priceMax > 0 ->
                            "₹%.0f–%.0f".format(card.priceMin, card.priceMax)
                        else -> "₹%.0f".format(maxOf(card.priceMin, card.priceMax))
                    }
                    Text("$p / ${if (isKannada) card.priceUnit.displayKn else card.priceUnit.displayEn}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold)
                }
            }
            val desc = if (isKannada && card.descriptionKannada.isNotBlank()) card.descriptionKannada else card.description
            if (desc.isNotBlank()) {
                Text(desc, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (card.experienceYears > 0) {
                    SuggestionChip(onClick = {}, label = { Text("${card.experienceYears}y exp", fontSize = 11.sp) })
                }
                if (card.serviceLocation.isNotBlank()) {
                    SuggestionChip(onClick = {}, label = { Text(card.serviceLocation, fontSize = 11.sp) },
                        icon = { Icon(Icons.Outlined.LocationOn, null, Modifier.size(11.dp)) })
                }
            }
            if (card.tags.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    card.tags.take(4).forEach { SuggestionChip(onClick = {}, label = { Text("#$it", fontSize = 10.sp) }) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                FilledTonalButton(onClick = onHire,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)) {
                    Icon(Icons.Outlined.Handshake, null, Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isKannada) "ನೇಮಕ ಮಾಡಿ" else "Hire", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun PublicReviewCard(review: Review) {
    Card(shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(review.reviewerName.firstOrNull()?.uppercase() ?: "?",
                                style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    Text(review.reviewerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(5) { i ->
                        Icon(
                            imageVector = if (i < review.rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (i < review.rating) KarnatakaGold else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
            if (review.comment.isNotBlank()) {
                Text(review.comment, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f))
            }
            Text(
                text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(review.createdAt)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
            )
        }
    }
}
