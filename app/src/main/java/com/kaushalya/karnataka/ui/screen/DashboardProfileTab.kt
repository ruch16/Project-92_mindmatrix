package com.kaushalya.karnataka.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.ui.theme.KarnatakaGold

@Composable
fun DashboardProfileTab(
    worker: Worker?,
    isKannada: Boolean,
    isSaving: Boolean,
    onSave: (Worker) -> Unit,
    onAddSkill: (String) -> Unit,
    onRemoveSkill: (String) -> Unit,
    onPhotoAdded: (String) -> Unit,
    onImagePicked: (String) -> Unit
) {
    if (worker == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var name           by remember(worker.id) { mutableStateOf(worker.name) }
    var nameKn         by remember(worker.id) { mutableStateOf(worker.nameKannada) }
    var bio            by remember(worker.id) { mutableStateOf(worker.bio) }
    var bioKn          by remember(worker.id) { mutableStateOf(worker.bioKannada) }
    var phone          by remember(worker.id) { mutableStateOf(worker.phone) }
    var district       by remember(worker.id) { mutableStateOf(worker.district) }
    var taluk          by remember(worker.id) { mutableStateOf(worker.taluk) }
    var village        by remember(worker.id) { mutableStateOf(worker.village) }
    var expYears       by remember(worker.id) { mutableStateOf(worker.yearsExperience.toString()) }
    var completedJobs  by remember(worker.id) { mutableStateOf(worker.completedJobs.toString()) }
    var skillInput     by remember { mutableStateOf("") }

    // Profile image picker
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { onImagePicked(it.toString()) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (isKannada) "ನನ್ನ ಪ್ರೊಫೈಲ್" else "My Profile",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // ── Profile image ─────────────────────────────────────
        Card(
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    if (worker.profileImageUri != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(worker.profileImageUri).crossfade(true).build(),
                            contentDescription = "Profile photo",
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                .clickable { imagePicker.launch("image/*") },
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Surface(
                            modifier = Modifier
                                .size(100.dp)
                                .clickable { imagePicker.launch("image/*") },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = worker.name.firstOrNull()?.uppercase() ?: "W",
                                    style = MaterialTheme.typography.headlineLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    SmallFloatingActionButton(
                        onClick = { imagePicker.launch("image/*") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Filled.CameraAlt, null, Modifier.size(14.dp))
                    }
                }

                Text(
                    text = if (isKannada) "ಫೋಟೋ ಅಪ್‌ಲೋಡ್ ಮಾಡಲು ಒತ್ತಿ"
                           else "Tap avatar to change photo",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                // Ratings display
                if (worker.totalReviews > 0) {
                    HorizontalDivider()
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        RatingStat(
                            label = if (isKannada) "ರೇಟಿಂಗ್" else "Rating",
                            value = "%.1f".format(worker.averageRating),
                            icon  = Icons.Filled.Star,
                            tint  = KarnatakaGold
                        )
                        VerticalDivider(Modifier.height(40.dp))
                        RatingStat(
                            label = if (isKannada) "ವಿಮರ್ಶೆ" else "Reviews",
                            value = "${worker.totalReviews}",
                            icon  = Icons.Outlined.Reviews,
                            tint  = MaterialTheme.colorScheme.tertiary
                        )
                        VerticalDivider(Modifier.height(40.dp))
                        RatingStat(
                            label = if (isKannada) "ಕೆಲಸ" else "Jobs",
                            value = "${worker.completedJobs}",
                            icon  = Icons.Filled.CheckCircle,
                            tint  = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // ── Personal info ─────────────────────────────────────
        ProfileSectionLabel(if (isKannada) "ವೈಯಕ್ತಿಕ ಮಾಹಿತಿ" else "Personal Info")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileTextField(
                value = name,
                onValueChange = { name = it },
                label = if (isKannada) "ಹೆಸರು (English)" else "Name (English)",
                icon = Icons.Filled.Person,
                modifier = Modifier.weight(1f)
            )
            ProfileTextField(
                value = nameKn,
                onValueChange = { nameKn = it },
                label = "ಹೆಸರು (ಕನ್ನಡ)",
                icon = Icons.Filled.Person,
                modifier = Modifier.weight(1f)
            )
        }

        ProfileTextField(
            value = phone,
            onValueChange = { if (it.length <= 10) phone = it.filter(Char::isDigit) },
            label = if (isKannada) "ಮೊಬೈಲ್ ನಂಬರ್" else "Mobile Number",
            icon = Icons.Filled.Phone,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileTextField(
                value = expYears,
                onValueChange = { expYears = it },
                label = if (isKannada) "ಅನುಭವ (ವರ್ಷ)" else "Experience (yrs)",
                icon = Icons.Outlined.WorkHistory,
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            ProfileTextField(
                value = completedJobs,
                onValueChange = { completedJobs = it },
                label = if (isKannada) "ಮುಗಿದ ಕೆಲಸ" else "Jobs Done",
                icon = Icons.Filled.CheckCircle,
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }

        // ── Location ──────────────────────────────────────────
        ProfileSectionLabel(if (isKannada) "ಸ್ಥಳ" else "Location")

        ProfileTextField(
            value = district,
            onValueChange = { district = it },
            label = if (isKannada) "ಜಿಲ್ಲೆ" else "District",
            icon = Icons.Outlined.LocationOn
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileTextField(
                value = taluk,
                onValueChange = { taluk = it },
                label = if (isKannada) "ತಾಲ್ಲೂಕ" else "Taluk",
                icon = Icons.Outlined.LocationOn,
                modifier = Modifier.weight(1f)
            )
            ProfileTextField(
                value = village,
                onValueChange = { village = it },
                label = if (isKannada) "ಗ್ರಾಮ" else "Village",
                icon = Icons.Outlined.LocationOn,
                modifier = Modifier.weight(1f)
            )
        }

        // ── Bio ───────────────────────────────────────────────
        ProfileSectionLabel(if (isKannada) "ಪರಿಚಯ (Bio)" else "Bio / About")

        OutlinedTextField(
            value = if (isKannada) bioKn else bio,
            onValueChange = { if (isKannada) bioKn = it else bio = it },
            label = { Text(if (isKannada) "ನಿಮ್ಮ ಬಗ್ಗೆ ಬರೆಯಿರಿ" else "Write about yourself…") },
            leadingIcon = { Icon(Icons.Outlined.Person, null) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
            maxLines = 5,
            shape = RoundedCornerShape(12.dp)
        )

        // ── Skills ────────────────────────────────────────────
        ProfileSectionLabel(if (isKannada) "ಕೌಶಲ್ಯಗಳು" else "Skills")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = skillInput,
                onValueChange = { skillInput = it },
                label = { Text(if (isKannada) "ಕೌಶಲ್ಯ ಸೇರಿಸಿ" else "Add a skill") },
                leadingIcon = { Icon(Icons.Outlined.Star, null) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
            IconButton(onClick = {
                if (skillInput.isNotBlank()) {
                    onAddSkill(skillInput.trim())
                    skillInput = ""
                }
            }) {
                Icon(Icons.Filled.Add, null, tint = MaterialTheme.colorScheme.primary)
            }
        }

        if (worker.skills.isNotEmpty()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                worker.skills.forEach { skill ->
                    InputChip(
                        selected = false,
                        onClick = { onRemoveSkill(skill) },
                        label = { Text(skill, fontSize = 12.sp) },
                        trailingIcon = { Icon(Icons.Filled.Close, null, Modifier.size(12.dp)) }
                    )
                }
            }
        }

        // ── Save button ───────────────────────────────────────
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                onSave(
                    worker.copy(
                        name             = name.trim(),
                        nameKannada      = nameKn.trim(),
                        phone            = phone.trim(),
                        bio              = bio.trim(),
                        bioKannada       = bioKn.trim(),
                        district         = district.trim(),
                        taluk            = taluk.trim(),
                        village          = village.trim(),
                        yearsExperience  = expYears.toIntOrNull() ?: 0,
                        completedJobs    = completedJobs.toIntOrNull() ?: 0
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
                Text(if (isKannada) "ಪ್ರೊಫೈಲ್ ಉಳಿಸಿ" else "Save Profile",
                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null) },
        modifier = modifier,
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = keyboardOptions
    )
}

@Composable
private fun ProfileSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
    HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
}

@Composable
private fun RatingStat(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, tint: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Icon(icon, null, Modifier.size(20.dp), tint = tint)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
    }
}
