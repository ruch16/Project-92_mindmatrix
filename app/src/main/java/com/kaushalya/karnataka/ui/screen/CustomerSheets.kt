package com.kaushalya.karnataka.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kaushalya.karnataka.data.db.entity.Review
import com.kaushalya.karnataka.ui.theme.KarnatakaGold
import java.util.UUID

// ── Add Review Sheet ──────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddReviewBottomSheet(
    workerId: String,
    reviewerName: String,
    isKannada: Boolean,
    onSubmit: (Review) -> Unit,
    onDismiss: () -> Unit
) {
    var rating  by remember { mutableFloatStateOf(0f) }
    var comment by remember { mutableStateOf("") }
    var nameOverride by remember { mutableStateOf(reviewerName) }
    var ratingError by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = if (isKannada) "ವಿಮರ್ಶೆ ಸೇರಿಸಿ" else "Add a Review",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            // Reviewer name
            OutlinedTextField(
                value = nameOverride,
                onValueChange = { nameOverride = it },
                label = { Text(if (isKannada) "ನಿಮ್ಮ ಹೆಸರು" else "Your Name") },
                leadingIcon = { Icon(Icons.Filled.Person, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )

            // Star rating
            Column {
                Text(
                    text = if (isKannada) "ರೇಟಿಂಗ್ ನೀಡಿ" else "Tap to Rate",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (ratingError) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { rating = star.toFloat(); ratingError = false },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = "$star stars",
                                tint = if (star <= rating) KarnatakaGold
                                       else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    if (rating > 0) {
                        Text(
                            text = when (rating.toInt()) {
                                1 -> if (isKannada) "ಕಳಪೆ" else "Poor"
                                2 -> if (isKannada) "ಸಾಧಾರಣ" else "Fair"
                                3 -> if (isKannada) "ಉತ್ತಮ" else "Good"
                                4 -> if (isKannada) "ತುಂಬಾ ಉತ್ತಮ" else "Very Good"
                                5 -> if (isKannada) "ಅತ್ಯುತ್ತಮ" else "Excellent"
                                else -> ""
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = KarnatakaGold,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
                if (ratingError) {
                    Text(
                        text = if (isKannada) "ದಯವಿಟ್ಟು ರೇಟಿಂಗ್ ಆಯ್ಕೆ ಮಾಡಿ" else "Please select a rating",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Comment
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text(if (isKannada) "ನಿಮ್ಮ ಅಭಿಪ್ರಾಯ (ಐಚ್ಛಿಕ)" else "Your Comment (optional)") },
                leadingIcon = { Icon(Icons.Outlined.Comment, null) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isKannada) "ರದ್ದು" else "Cancel")
                }
                Button(
                    onClick = {
                        if (rating == 0f) { ratingError = true; return@Button }
                        onSubmit(
                            Review(
                                id           = UUID.randomUUID().toString(),
                                workerId     = workerId,
                                reviewerName = nameOverride.trim().ifBlank { reviewerName },
                                rating       = rating,
                                comment      = comment.trim()
                            )
                        )
                    },
                    modifier = Modifier.weight(2f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Send, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isKannada) "ಸಲ್ಲಿಸಿ" else "Submit Review",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ── Customer Edit Profile Sheet ───────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerEditProfileSheet(
    isKannada: Boolean,
    userName: String,
    onDismiss: () -> Unit
) {
    var name  by remember { mutableStateOf(userName) }
    var phone by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isKannada) "ಪ್ರೊಫೈಲ್ ಸಂಪಾದಿಸಿ" else "Edit Profile",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (isKannada) "ಹೆಸರು" else "Full Name") },
                leadingIcon = { Icon(Icons.Filled.Person, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 10) phone = it.filter(Char::isDigit) },
                label = { Text(if (isKannada) "ಮೊಬೈಲ್ ನಂಬರ್" else "Mobile Number") },
                leadingIcon = { Icon(Icons.Filled.Phone, null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text(if (isKannada) "ರದ್ದು" else "Cancel")
                }
                Button(
                    onClick = onDismiss, // In production: save to DB
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isKannada) "ಉಳಿಸಿ" else "Save", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

// ── Customer Change Password Sheet ────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerChangePasswordSheet(
    isKannada: Boolean,
    onDismiss: () -> Unit
) {
    var current  by remember { mutableStateOf("") }
    var newPass  by remember { mutableStateOf("") }
    var confirm  by remember { mutableStateOf("") }
    var currVis  by remember { mutableStateOf(false) }
    var newVis   by remember { mutableStateOf(false) }
    var conVis   by remember { mutableStateOf(false) }
    var error    by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isKannada) "ಪಾಸ್‌ವರ್ಡ್ ಬದಲಿಸಿ" else "Change Password",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

                    // Current password
            OutlinedTextField(
                value = current, onValueChange = { current = it; error = null },
                label = { Text(if (isKannada) "ಪ್ರಸ್ತುತ ಪಾಸ್‌ವರ್ಡ್" else "Current Password") },
                leadingIcon = { Icon(Icons.Filled.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { currVis = !currVis }) {
                        Icon(if (currVis) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null)
                    }
                },
                visualTransformation = if (currVis) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            // New password
            OutlinedTextField(
                value = newPass, onValueChange = { newPass = it; error = null },
                label = { Text(if (isKannada) "ಹೊಸ ಪಾಸ್‌ವರ್ಡ್" else "New Password") },
                leadingIcon = { Icon(Icons.Filled.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { newVis = !newVis }) {
                        Icon(if (newVis) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null)
                    }
                },
                visualTransformation = if (newVis) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            // Confirm password
            OutlinedTextField(
                value = confirm, onValueChange = { confirm = it; error = null },
                label = { Text(if (isKannada) "ದೃಢೀಕರಿಸಿ" else "Confirm New Password") },
                leadingIcon = { Icon(Icons.Filled.Lock, null) },
                trailingIcon = {
                    IconButton(onClick = { conVis = !conVis }) {
                        Icon(if (conVis) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, null)
                    }
                },
                visualTransformation = if (conVis) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            error?.let {
                Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(8.dp)) {
                    Text(it, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Text(if (isKannada) "ರದ್ದು" else "Cancel")
                }
                Button(
                    onClick = {
                        val passRegex = Regex("^(?=.*[A-Z])(?=.*[0-9]).{8,}$")
                        when {
                            current.isBlank() -> error = if (isKannada) "ಪ್ರಸ್ತುತ ಪಾಸ್‌ವರ್ಡ್ ನಮೂದಿಸಿ" else "Enter current password"
                            !passRegex.matches(newPass) -> error = if (isKannada) "ಕನಿಷ್ಠ 8 ಅಕ್ಷರ, 1 ದೊಡ್ಡ ಅಕ್ಷರ, 1 ಸಂಖ್ಯೆ" else "Min 8 chars, 1 uppercase, 1 number"
                            newPass != confirm -> error = if (isKannada) "ಪಾಸ್‌ವರ್ಡ್ ಹೊಂದಾಣಿಕೆ ಇಲ್ಲ" else "Passwords don't match"
                            else -> onDismiss() // In production: call authRepository.changePassword
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isKannada) "ಉಳಿಸಿ" else "Update", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
