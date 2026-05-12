package com.kaushalya.karnataka.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.kaushalya.karnataka.data.db.entity.Review
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.ui.theme.KarnatakaGold
import com.kaushalya.karnataka.ui.viewmodel.DashboardTab

@Composable
fun DashboardHomeTab(
    worker: Worker?,
    services: List<ServiceCard>,
    reviews: List<Review>,
    isKannada: Boolean,
    onAddService: () -> Unit,
    onViewProfile: () -> Unit,
    onTabChange: (DashboardTab) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // ── Hero card ─────────────────────────────────────────
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Avatar
                    if (worker?.profileImageUri != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(worker.profileImageUri).crossfade(true).build(),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = worker?.name?.firstOrNull()?.uppercase() ?: "W",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isKannada && (worker?.nameKannada?.isNotBlank() == true))
                                worker.nameKannada else worker?.name ?: "",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isKannada && (worker?.tradeKannada?.isNotBlank() == true))
                                worker.tradeKannada else worker?.trade ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                        )
                        if ((worker?.totalReviews ?: 0) > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Star, null,
                                    tint = KarnatakaGold, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "%.1f  (${worker?.totalReviews} reviews)".format(worker?.averageRating ?: 0f),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    if (worker?.isVerified == true) {
                        Icon(Icons.Filled.Verified, null,
                            tint = KarnatakaGold, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }

        // ── Stats row ─────────────────────────────────────────
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(Modifier.weight(1f), Icons.Filled.Work,
                    value = "${services.size}",
                    label = if (isKannada) "ಸೇವೆಗಳು" else "Services",
                    color = MaterialTheme.colorScheme.primary)
                StatCard(Modifier.weight(1f), Icons.Filled.CheckCircle,
                    value = "${worker?.completedJobs ?: 0}",
                    label = if (isKannada) "ಕೆಲಸಗಳು" else "Jobs Done",
                    color = MaterialTheme.colorScheme.tertiary)
                StatCard(Modifier.weight(1f), Icons.Filled.Star,
                    value = if ((worker?.totalReviews ?: 0) > 0) "%.1f".format(worker?.averageRating) else "—",
                    label = if (isKannada) "ರೇಟಿಂಗ್" else "Rating",
                    color = KarnatakaGold)
                StatCard(Modifier.weight(1f), Icons.Filled.Engineering,
                    value = "${worker?.yearsExperience ?: 0}y",
                    label = if (isKannada) "ಅನುಭವ" else "Exp.",
                    color = MaterialTheme.colorScheme.secondary)
            }
        }

        // ── Quick Actions ─────────────────────────────────────
        item {
            Text(
                text = if (isKannada) "ತ್ವರಿತ ಕ್ರಿಯೆಗಳು" else "Quick Actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    QuickActionChip(
                        icon = Icons.Filled.Add,
                        label = if (isKannada) "ಸೇವೆ ಸೇರಿಸಿ" else "Add Service",
                        color = MaterialTheme.colorScheme.primary,
                        onClick = onAddService
                    )
                }
                item {
                    QuickActionChip(
                        icon = Icons.Filled.Person,
                        label = if (isKannada) "ಪ್ರೊಫೈಲ್ ಸಂಪಾದಿಸಿ" else "Edit Profile",
                        color = MaterialTheme.colorScheme.secondary,
                        onClick = { onTabChange(DashboardTab.PROFILE) }
                    )
                }
                item {
                    QuickActionChip(
                        icon = Icons.Filled.AutoAwesome,
                        label = if (isKannada) "AI ಸಹಾಯ" else "AI Help",
                        color = MaterialTheme.colorScheme.tertiary,
                        onClick = { onTabChange(DashboardTab.AI) }
                    )
                }
            }
        }

        // ── Skills ────────────────────────────────────────────
        if (worker?.skills?.isNotEmpty() == true) {
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (isKannada) "ಕೌಶಲ್ಯಗಳು" else "Skills",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(worker.skills) { skill ->
                        AssistChip(
                            onClick = {},
                            label = { Text(skill, style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = {
                                Icon(Icons.Filled.Star, null,
                                    Modifier.size(14.dp),
                                    tint = KarnatakaGold)
                            }
                        )
                    }
                }
            }
        }

        // ── Recent Services ───────────────────────────────────
        item {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isKannada) "ಇತ್ತೀಚಿನ ಸೇವೆಗಳು" else "Recent Services",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                TextButton(onClick = { onTabChange(DashboardTab.SERVICES) }) {
                    Text(if (isKannada) "ಎಲ್ಲ ನೋಡಿ" else "See All")
                }
            }
        }

        if (services.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Outlined.Work, null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isKannada) "ಇನ್ನೂ ಸೇವೆ ಸೇರಿಸಲಾಗಿಲ್ಲ"
                                   else            "No services yet — tap Add Service",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        } else {
            items(services.take(3)) { svc ->
                HomeServiceRow(svc, isKannada)
            }
        }

        // ── Recent Reviews ────────────────────────────────────
        if (reviews.isNotEmpty()) {
            item {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (isKannada) "ಇತ್ತೀಚಿನ ಪ್ರತಿಕ್ರಿಯೆ" else "Recent Reviews",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            items(reviews.take(2)) { review ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(review.reviewerName, fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.labelLarge)
                            Row {
                                repeat(review.rating.toInt()) {
                                    Icon(Icons.Filled.Star, null,
                                        Modifier.size(12.dp), tint = KarnatakaGold)
                                }
                            }
                        }
                        if (review.comment.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(review.comment,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                        }
                    }
                }
            }
        }
    }
}

// ── Sub-composables ───────────────────────────────────────────

@Composable
private fun StatCard(
    modifier: Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, null, modifier = Modifier.size(20.dp), tint = color)
            Text(value, style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
        }
    }
}

@Composable
private fun QuickActionChip(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    ElevatedButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
        colors = ButtonDefaults.elevatedButtonColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Icon(icon, null, Modifier.size(16.dp), tint = color)
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
private fun HomeServiceRow(card: ServiceCard, isKannada: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Work, null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp))
                }
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = if (isKannada && card.titleKannada.isNotBlank())
                        card.titleKannada else card.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                if (card.priceMin > 0 || card.priceMax > 0) {
                    val price = when {
                        card.priceMin > 0 && card.priceMax > 0 ->
                            "₹%.0f–₹%.0f".format(card.priceMin, card.priceMax)
                        else -> "₹%.0f".format(maxOf(card.priceMin, card.priceMax))
                    }
                    Text("$price / ${card.priceUnit.displayEn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
            if (card.isAiGenerated) {
                Icon(Icons.Outlined.AutoAwesome, null,
                    Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}
