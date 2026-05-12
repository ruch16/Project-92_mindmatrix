// ============================================================
// ui/screen/RegisterWorkerScreen.kt
// ============================================================
package com.kaushalya.karnataka.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.kaushalya.karnataka.data.db.entity.TradeCategory
import com.kaushalya.karnataka.data.db.entity.Worker
import com.kaushalya.karnataka.ui.viewmodel.RegisterWorkerViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterWorkerScreen(
    isKannada: Boolean,
    onRegistered: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RegisterWorkerViewModel = hiltViewModel()
) {
    var name by remember { mutableStateOf("") }
    var nameKannada by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var trade by remember { mutableStateOf("") }
    var tradeKannada by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var taluk by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TradeCategory.OTHER) }
    var showCategoryDropdown by remember { mutableStateOf(false) }

    val isValid = name.isNotBlank() && phone.length == 10 && trade.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isKannada) "ನೋಂದಾಯಿಸಿ" else "Register Worker") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isKannada) "ವೈಯಕ್ತಿಕ ಮಾಹಿತಿ" else "Personal Information",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(if (isKannada) "ಪೂರ್ಣ ಹೆಸರು (English)" else "Full Name (English)") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Filled.Person, null) },
                singleLine = true
            )

            OutlinedTextField(
                value = nameKannada,
                onValueChange = { nameKannada = it },
                label = { Text("ಪೂರ್ಣ ಹೆಸರು (ಕನ್ನಡ)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 10) phone = it.filter(Char::isDigit) },
                label = { Text(if (isKannada) "ಮೊಬೈಲ್ ನಂಬರ್" else "Mobile Number") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Filled.Phone, null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                supportingText = {
                    Text(if (phone.length < 10) "${phone.length}/10" else "✓")
                }
            )

            HorizontalDivider()
            Text(
                text = if (isKannada) "ವೃತ್ತಿ ಮಾಹಿತಿ" else "Trade Information",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            // Trade category dropdown
            ExposedDropdownMenuBox(
                expanded = showCategoryDropdown,
                onExpandedChange = { showCategoryDropdown = it }
            ) {
                OutlinedTextField(
                    value = if (isKannada) selectedCategory.displayKn else selectedCategory.displayEn,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (isKannada) "ವೃತ್ತಿ ವಿಭಾಗ" else "Trade Category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryDropdown) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = showCategoryDropdown,
                    onDismissRequest = { showCategoryDropdown = false }
                ) {
                    TradeCategory.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(cat.displayEn, style = MaterialTheme.typography.bodyMedium)
                                    Text(cat.displayKn, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                }
                            },
                            onClick = {
                                selectedCategory = cat
                                trade = cat.displayEn
                                tradeKannada = cat.displayKn
                                showCategoryDropdown = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = trade,
                onValueChange = { trade = it },
                label = { Text(if (isKannada) "ವಿಶೇಷ ವೃತ್ತಿ (English)" else "Specific Trade (English)") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Filled.Work, null) },
                singleLine = true,
                placeholder = { Text(if (isKannada) "ಉದಾ: Furniture Carpenter" else "e.g. Furniture Carpenter") }
            )

            HorizontalDivider()
            Text(
                text = if (isKannada) "ಸ್ಥಳ" else "Location",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = district,
                onValueChange = { district = it },
                label = { Text(if (isKannada) "ಜಿಲ್ಲೆ" else "District") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Filled.LocationOn, null) },
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = taluk,
                    onValueChange = { taluk = it },
                    label = { Text(if (isKannada) "ತಾಲ್ಲೂಕ" else "Taluk") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text(if (isKannada) "ಗ್ರಾಮ" else "Village") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    val workerId = UUID.randomUUID().toString()
                    val worker = Worker(
                        id = workerId,
                        name = name.trim(),
                        nameKannada = nameKannada.trim(),
                        phone = phone.trim(),
                        trade = trade.trim(),
                        tradeKannada = tradeKannada.trim(),
                        tradeCategory = selectedCategory,
                        district = district.trim(),
                        taluk = taluk.trim(),
                        village = village.trim()
                    )
                    viewModel.registerWorker(worker)
                    onRegistered(workerId)
                },
                enabled = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Filled.PersonAdd, null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isKannada) "ನೋಂದಾಯಿಸಿ" else "Register",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
