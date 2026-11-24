package com.creditcardmanager.app.ui.screens.categories

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.Category
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.viewmodel.AppViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCategoryScreen(
    categoryId: String?,
    viewModel: AppViewModel,
    onNavigateUp: () -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    val existingCat = remember(categories, categoryId) { categories.firstOrNull { it.id == categoryId } }

    var name by remember { mutableStateOf("") }
    var colorHex by remember { mutableStateOf("#3B82F6") }
    var iconKey by remember { mutableStateOf("Category") }

    LaunchedEffect(existingCat) {
        if (existingCat != null) {
            name = existingCat.name
            colorHex = existingCat.colorHex
            iconKey = existingCat.iconKey
        }
    }

    val colorOptions = listOf(
        "#3B82F6", "#EF4444", "#10B981", "#8B5CF6",
        "#F59E0B", "#EC4899", "#14B8A6", "#6366F1",
        "#84CC16", "#A855F7", "#64748B"
    )

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (existingCat != null) "Edit Category" else "Add Category",
                onBackClick = onNavigateUp
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Preview Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    com.creditcardmanager.app.ui.components.CategoryVisuals.CategoryIconBadge(
                        iconKey = iconKey,
                        categoryName = name.ifBlank { "Category Preview" },
                        colorHex = colorHex,
                        size = 48.dp
                    )
                    Column {
                        Text(
                            text = name.ifBlank { "Category Preview" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (existingCat?.isDefault == true) "System Default" else "Custom Category",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Category Name *") },
                placeholder = { Text("e.g. Pet Care, Gaming, Investment") },
                modifier = Modifier.fillMaxWidth()
            )

            // Icon Picker: Clean, compact icon grid without visible text clutter
            Text(text = "Choose Icon", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            val catColor = try {
                Color(android.graphics.Color.parseColor(colorHex))
            } catch (_: Exception) {
                MaterialTheme.colorScheme.primary
            }

            val row1 = remember { com.creditcardmanager.app.ui.components.CategoryVisuals.SELECTABLE_ICONS.filterIndexed { idx, _ -> idx % 3 == 0 } }
            val row2 = remember { com.creditcardmanager.app.ui.components.CategoryVisuals.SELECTABLE_ICONS.filterIndexed { idx, _ -> idx % 3 == 1 } }
            val row3 = remember { com.creditcardmanager.app.ui.components.CategoryVisuals.SELECTABLE_ICONS.filterIndexed { idx, _ -> idx % 3 == 2 } }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(row1, row2, row3).forEach { rowIcons ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        rowIcons.forEach { option ->
                            val isSelected = iconKey.equals(option.key, ignoreCase = true)

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) catColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                border = if (isSelected) BorderStroke(2.dp, catColor) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .size(52.dp)
                                    .clickable { iconKey = option.key }
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = option.label,
                                        tint = if (isSelected) catColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(text = "Category Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

            // Two rows of colors with >=44dp touch targets
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    colorOptions.take(6).forEach { hex ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = colorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable { colorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    colorOptions.drop(6).forEach { hex ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = colorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable { colorHex = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val cat = (existingCat ?: Category(
                            id = UUID.randomUUID().toString(),
                            name = name,
                            iconKey = iconKey,
                            colorHex = colorHex
                        )).copy(
                            name = name.trim(),
                            iconKey = iconKey,
                            colorHex = colorHex
                        )
                        viewModel.saveCategory(cat) {
                            onNavigateUp()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = name.isNotBlank()
            ) {
                Text(if (existingCat != null) "Update Category" else "Create Category", fontWeight = FontWeight.Bold)
            }
        }
    }
}
