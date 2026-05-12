// ============================================================
// ui/screen/WorkerProfileScreen.kt
// ============================================================
package com.kaushalya.karnataka.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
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
import com.journeyapps.barcodescanner.ScanContract
import com.kaushalya.karnataka.data.db.entity.ServiceCard
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.ui.theme.LocalAppLanguage
import com.kaushalya.karnataka.ui.viewmodel.WorkerProfileViewModel
import com.kaushalya.karnataka.util.QrScannerUtil
import java.io.File

/**
 * Worker Portfolio Screen — the main profile view.
 *
 * Shows:
 *  - Profile header (avatar, name, trade, rating, verification badge)
 *  - 10-photo scrollable grid (local URIs) with add-photo action
 *  - Bio section (AI-enhanced)
 *  - Editable Service Cards
 *  - QR code bottom sheet
 *  - Backup button
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerProfileScreen(
    workerId: String,
    onNavigateBack: () -> Unit,
    onAddService: (String) -> Unit,
    onEditService: (String) -> Unit,
    viewModel: WorkerProfileViewModel = hiltViewModel()
) {
    val lang = LocalAppLanguage.current
    val context = LocalContext.current

    val worker by viewModel.worker.collectAsStateWithLifecycle()
    val serviceCards by viewModel.serviceCards.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()
    val backupState by viewModel.backupState.collectAsStateWithLifecycle()
    val qrPath by viewModel.qrPath.collectAsStateWithLifecycle()

    var showQrSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<ServiceCard?>(null) }

    // Photo picker
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.addPhoto(it.toString()) }
    }

    LaunchedEffect(workerId) {
        viewModel.loadWorker(workerId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (lang.isKannada) "ಪ್ರೊಫೈಲ್" else "Profile",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // QR code
                    IconButton(onClick = { showQrSheet = true }) {
                        Icon(Icons.Filled.QrCode2, contentDescription = "QR Code")
                    }
                    // Backup
                    IconButton(onClick = { viewModel.createBackup() }) {
                        Icon(Icons.Outlined.CloudUpload, contentDescription = "Backup")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onAddService(workerId) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Service")
            }
        }
    ) { paddingValues ->

        worker?.let { w ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // ── Profile Header ────────────────────────────
                item {
                    ProfileHeader(
                        worker = w,
                        isKannada = lang.isKannada,
                        onEditProfile = { /* navigate to edit */ }
                    )
                }

                // ── Photo Grid (10 photos max) ────────────────
                item {
                    PhotoGridSection(
                        photoUris = w.photoUris,
                        isKannada = lang.isKannada,
                        onAddPhoto = { photoPicker.launch("image/*") }
                    )
                }

                // ── Bio ───────────────────────────────────────
                if (w.bio.isNotBlank() || w.bioKannada.isNotBlank()) {
                    item {
                        BioSection(
                            bio = if (lang.isKannada) w.bioKannada.ifBlank { w.bio } else w.bio,
                            isKannada = lang.isKannada
                        )
                    }
                }

                // ── Service Cards ─────────────────────────────
                item {
                    SectionHeader(
                        title = if (lang.isKannada) "ಸೇವೆಗಳು" else "Services",
                        count = serviceCards.size
                    )
                }

                if (serviceCards.isEmpty()) {
                    item {
                        EmptyServicePlaceholder(isKannada = lang.isKannada)
                    }
                } else {
                    items(serviceCards, key = { it.id }) { card ->
                        ServiceCardItem(
                            card = card,
                            isKannada = lang.isKannada,
                            onEdit = { onEditService(card.id) },
                            onDelete = { showDeleteDialog = card }
                        )
                    }
                }

                // ── Reviews ───────────────────────────────────
                if (reviews.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = if (lang.isKannada) "ಪ್ರತಿಕ್ರಿಯೆಗಳು" else "Reviews",
                            count = reviews.size
                        )
                    }
                    items(reviews.take(5), key = { it.id }) { review ->
                        ReviewItem(review = review)
                    }
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        } ?: Box(
            Modifier.fillMaxSize().padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }

    // ── QR Bottom Sheet ───────────────────────────────────────
    if (showQrSheet) {
        ModalBottomSheet(
            onDismissRequest = { showQrSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            QrBottomSheet(
                qrPath = qrPath,
                workerName = worker?.name ?: "",
                isKannada = lang.isKannada,
                onGenerateQr = { worker?.let { viewModel.generateQrCode(it.id) } },
                onDismiss = { showQrSheet = false }
            )
        }
    }

    // ── Delete Service Dialog ─────────────────────────────────
    showDeleteDialog?.let { card ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text(if (lang.isKannada) "ಅಳಿಸಲು ಖಚಿತಪಡಿಸಿ" else "Confirm Delete") },
            text  = {
                Text(
                    if (lang.isKannada)
                        "ಈ ಸೇವೆಯನ್ನು ಅಳಿಸಲು ಬಯಸುತ್ತೀರಾ?"
                    else
                        "Delete the service '${card.title}'?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteService(card)
                    showDeleteDialog = null
                }) {
                    Text(
                        if (lang.isKannada) "ಅಳಿಸಿ" else "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text(if (lang.isKannada) "ರದ್ದು" else "Cancel")
                }
            }
        )
    }

    // ── Backup snackbar ───────────────────────────────────────
    backupState?.let { state ->
        // Handle via a SnackbarHost in a real implementation
    }
}

// ── Sub-composables ───────────────────────────────────────────

@Composable
private fun ProfileHeader(
    worker: Worker,
    isKannada: Boolean,
    onEditProfile: () -> Unit
) {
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            Box(contentAlignment = Alignment.BottomEnd) {
                if (worker.profileImageUri != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(worker.profileImageUri)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Profile photo",
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .size(100.dp)
                            .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = worker.name.firstOrNull()?.uppercase() ?: "?",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Edit button overlay
                SmallFloatingActionButton(
                    onClick = onEditProfile,
                    containerColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit", modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Name
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isKannada && worker.nameKannada.isNotBlank())
                        worker.nameKannada else worker.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (worker.isVerified) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        Icons.Filled.Verified,
                        contentDescription = "Verified",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Trade badge
            SuggestionChip(
                onClick = {},
                label = {
                    Text(
                        text = if (isKannada && worker.tradeKannada.isNotBlank())
                            worker.tradeKannada else worker.trade
                    )
                },
                icon = { Icon(Icons.Filled.Work, contentDescription = null, Modifier.size(16.dp)) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Rating row
            if (worker.totalReviews > 0) {
                RatingRow(rating = worker.averageRating, count = worker.totalReviews)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Location
            if (worker.district.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = listOfNotNull(worker.village, worker.taluk, worker.district)
                            .filter { it.isNotBlank() }
                            .joinToString(", "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun RatingRow(rating: Float, count: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(5) { i ->
            Icon(
                imageVector = when {
                    i < rating.toInt() -> Icons.Filled.Star
                    i < rating         -> Icons.Filled.StarHalf
                    else               -> Icons.Outlined.StarOutline
                },
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = "%.1f (%d)".format(rating, count),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun PhotoGridSection(
    photoUris: List<String>,
    isKannada: Boolean,
    onAddPhoto: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        SectionHeader(
            title = if (isKannada) "ಕೆಲಸದ ಚಿತ್ರಗಳು" else "Work Photos",
            count = photoUris.size,
            trailingContent = {
                if (photoUris.size < 10) {
                    TextButton(onClick = onAddPhoto) {
                        Icon(Icons.Filled.AddPhotoAlternate, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isKannada) "ಸೇರಿಸಿ" else "Add")
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (photoUris.isEmpty()) {
            // Empty state
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clickable { onAddPhoto() },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = if (isKannada) "ಚಿತ್ರಗಳನ್ನು ಸೇರಿಸಿ (10 ವರೆಗೆ)"
                               else           "Add work photos (up to 10)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.heightIn(max = 400.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                userScrollEnabled = false
            ) {
                items(photoUris.take(10)) { uri ->
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(uri)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Work photo",
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                // Add photo slot if < 10
                if (photoUris.size < 10) {
                    item {
                        Surface(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onAddPhoto() },
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Add,
                                    contentDescription = "Add photo",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BioSection(bio: String, isKannada: Boolean) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isKannada) "ನನ್ನ ಬಗ್ಗೆ" else "About",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = bio,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ServiceCardItem(
    card: ServiceCard,
    isKannada: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Service photo thumbnail
            card.sampleImageUri?.let { uri ->
                AsyncImage(
                    model = uri,
                    contentDescription = null,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
            } ?: Surface(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Construction,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isKannada && card.titleKannada.isNotBlank())
                            card.titleKannada else card.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.Edit, null, Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.width(4.dp))
                        IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.Delete, null, Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                if (card.description.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (isKannada && card.descriptionKannada.isNotBlank())
                            card.descriptionKannada else card.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Price chip
                if (card.priceMin > 0 || card.priceMax > 0) {
                    val price = when {
                        card.priceMin > 0 && card.priceMax > 0 ->
                            "₹%.0f – ₹%.0f".format(card.priceMin, card.priceMax)
                        card.priceMax > 0 -> "₹%.0f".format(card.priceMax)
                        else -> "₹%.0f".format(card.priceMin)
                    }
                    AssistChip(
                        onClick = {},
                        label = { Text("$price / ${card.priceUnit.displayEn}", fontSize = 11.sp) },
                        leadingIcon = { Icon(Icons.Outlined.CurrencyRupee, null, Modifier.size(14.dp)) }
                    )
                }

                if (card.isAiGenerated) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "AI assisted",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QrBottomSheet(
    qrPath: String?,
    workerName: String,
    isKannada: Boolean,
    onGenerateQr: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (isKannada) "ನಿಮ್ಮ QR ಕೋಡ್" else "Your QR Code",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (isKannada)
                "ಗ್ರಾಹಕರು ನಿಮ್ಮ ಪ್ರೊಫೈಲ್ ತೆರೆಯಲು ಸ್ಕ್ಯಾನ್ ಮಾಡಬಹುದು"
            else
                "Customers scan this to open your profile instantly",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Spacer(Modifier.height(24.dp))

        if (qrPath != null) {
            val file = File(qrPath)
            if (file.exists()) {
                val bmp = remember(qrPath) {
                    android.graphics.BitmapFactory.decodeFile(qrPath)
                }
                bmp?.let {
                    Image(
                        bitmap = it.asImageBitmap(),
                        contentDescription = "QR Code for $workerName",
                        modifier = Modifier
                            .size(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                2.dp,
                                MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(12.dp)
                            )
                    )
                }
            }
        } else {
            Surface(
                modifier = Modifier.size(220.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Outlined.QrCode2,
                            contentDescription = null,
                            modifier = Modifier.size(60.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isKannada) "QR ಇನ್ನೂ ರಚಿಸಲಾಗಿಲ್ಲ"
                                   else            "Not yet generated",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = onGenerateQr,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Filled.QrCode2, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = if (qrPath != null)
                    (if (isKannada) "ಮತ್ತೆ ರಚಿಸಿ" else "Regenerate QR")
                else
                    (if (isKannada) "QR ರಚಿಸಿ" else "Generate QR Code")
            )
        }

        Spacer(Modifier.height(8.dp))

        OutlinedButton(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isKannada) "ಮುಚ್ಚಿ" else "Close")
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun ReviewItem(review: com.kaushalya.karnataka.data.db.entity.Review) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = review.reviewerName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                RatingRow(rating = review.rating, count = 0)
            }
            if (review.comment.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    count: Int,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        if (count > 0) {
            Badge { Text(count.toString()) }
        }
        trailingContent?.invoke()
    }
}

@Composable
private fun EmptyServicePlaceholder(isKannada: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isKannada) "ಇನ್ನೂ ಯಾವುದೇ ಸೇವೆ ಸೇರಿಸಲಾಗಿಲ್ಲ. + ಒತ್ತಿ ಸೇರಿಸಿ."
                   else            "No services yet. Tap + to add your first service.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}
