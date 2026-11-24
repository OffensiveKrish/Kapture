package com.creditcardmanager.app.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Numbers
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.creditcardmanager.app.domain.model.AppThemeMode
import com.creditcardmanager.app.domain.model.DisplayDensity
import com.creditcardmanager.app.domain.model.FontScaleOption
import com.creditcardmanager.app.ui.components.AppTopBar
import com.creditcardmanager.app.ui.components.KaptureConfirmationSheet
import com.creditcardmanager.app.ui.navigation.Screen
import com.creditcardmanager.app.ui.theme.Amber500
import com.creditcardmanager.app.ui.theme.ElectricBlue
import com.creditcardmanager.app.ui.theme.Emerald500
import com.creditcardmanager.app.ui.theme.Purple500
import com.creditcardmanager.app.ui.theme.Rose500
import com.creditcardmanager.app.ui.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralAppearanceSettingsScreen(
    viewModel: AppViewModel,
    onNavigate: (String) -> Unit = {},
    onNavigateUp: () -> Unit
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val currency by viewModel.currencyConfig.collectAsState()
    val density by viewModel.displayDensity.collectAsState()
    val fontScale by viewModel.fontScale.collectAsState()
    val showDecimals by viewModel.showDecimals.collectAsState()
    val monthStartDay by viewModel.monthStartDay.collectAsState()
    val dateFormat by viewModel.dateFormat.collectAsState()
    val numberFormat by viewModel.numberFormat.collectAsState()
    val hapticFeedback by viewModel.hapticFeedback.collectAsState()
    val hideAmounts by viewModel.hideAmountsMode.collectAsState()
    val showTips by viewModel.showTips.collectAsState()
    val autoTagLocation by viewModel.autoTagLocation.collectAsState()
    val isPersonalFinanceEnabled by viewModel.isPersonalFinanceEnabled.collectAsState()

    var showDateFormatMenu by remember { mutableStateOf(false) }
    var showNumberFormatMenu by remember { mutableStateOf(false) }
    var showRestoreDefaultsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(title = "General & Appearance", onBackClick = onNavigateUp)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. THEME MODE
            SectionHeader("THEME & VISUAL STYLE")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    ThemeSelectRow(
                        icon = Icons.Default.BrightnessAuto,
                        iconTint = ElectricBlue,
                        title = "System Default",
                        subtitle = "Follow Android device system theme",
                        isSelected = themeMode == AppThemeMode.SYSTEM,
                        onClick = { viewModel.setThemeMode(AppThemeMode.SYSTEM) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    ThemeSelectRow(
                        icon = Icons.Default.LightMode,
                        iconTint = Amber500,
                        title = "Light Mode",
                        subtitle = "Clean, high-contrast bright theme",
                        isSelected = themeMode == AppThemeMode.LIGHT,
                        onClick = { viewModel.setThemeMode(AppThemeMode.LIGHT) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    ThemeSelectRow(
                        icon = Icons.Default.DarkMode,
                        iconTint = Purple500,
                        title = "Dark Mode",
                        subtitle = "Deep slate theme optimized for OLED",
                        isSelected = themeMode == AppThemeMode.DARK,
                        onClick = { viewModel.setThemeMode(AppThemeMode.DARK) }
                    )
                }
            }

            // 2. DISPLAY DENSITY & TEXT SCALE
            SectionHeader("LAYOUT & READABILITY")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Density Header with pastel badge
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PastelIconBox(icon = Icons.Default.AspectRatio, tint = Emerald500)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Display Density", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Adjust padding, card height, and list spacing across the app.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Segmented Selector for Density
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DisplayDensity.values().forEach { d ->
                            val isSelected = density == d
                            SegmentedOptionPill(
                                label = d.displayName,
                                isSelected = isSelected,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.setDisplayDensity(d) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Font Size Header with pastel badge
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PastelIconBox(icon = Icons.Default.FormatSize, tint = Purple500)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Font Size Scale", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                "Controls readability scale for financial ledger entries and labels.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Segmented Selector for Font Scale
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FontScaleOption.values().forEach { scaleOption ->
                            val isSelected = fontScale == scaleOption
                            SegmentedOptionPill(
                                label = scaleOption.displayName,
                                isSelected = isSelected,
                                modifier = Modifier.weight(1f),
                                onClick = { viewModel.setFontScale(scaleOption) }
                            )
                        }
                    }
                }
            }

            // 3. CURRENCY & NUMBER FORMATTING
            SectionHeader("CURRENCY & FORMATTING")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingActionRow(
                        icon = Icons.Default.CurrencyRupee,
                        iconTint = Emerald500,
                        title = "Base Currency",
                        subtitle = "${currency.displayName} (${currency.symbol})",
                        onClick = { onNavigate(Screen.CurrencySettings.route) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingSwitchRow(
                        icon = Icons.Default.Numbers,
                        iconTint = ElectricBlue,
                        title = "Show decimal digits",
                        subtitle = "Show two digits after decimals (e.g. ₹1,450.50)",
                        checked = showDecimals,
                        onCheckedChange = { viewModel.setShowDecimals(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    Box {
                        SettingActionRow(
                            icon = Icons.Default.CalendarToday,
                            iconTint = Amber500,
                            title = "Date Format",
                            subtitle = dateFormat,
                            onClick = { showDateFormatMenu = true }
                        )
                        DropdownMenu(
                            expanded = showDateFormatMenu,
                            onDismissRequest = { showDateFormatMenu = false },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {
                            listOf("dd MMM yyyy", "yyyy-MM-dd", "MM/dd/yyyy", "dd/MM/yyyy").forEach { fmt ->
                                DropdownMenuItem(
                                    text = { Text(fmt, fontWeight = if (dateFormat == fmt) FontWeight.Bold else FontWeight.Normal) },
                                    trailingIcon = if (dateFormat == fmt) { { Icon(Icons.Default.Check, contentDescription = null, tint = ElectricBlue) } } else null,
                                    onClick = {
                                        viewModel.setDateFormat(fmt)
                                        showDateFormatMenu = false
                                    }
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    Box {
                        SettingActionRow(
                            icon = Icons.Default.FormatListNumbered,
                            iconTint = Purple500,
                            title = "Number Grouping",
                            subtitle = if (numberFormat == "INDIAN") "Indian Numbering (Lakhs & Crores: 1,23,456)" else "International (Millions: 123,456)",
                            onClick = { showNumberFormatMenu = true }
                        )
                        DropdownMenu(
                            expanded = showNumberFormatMenu,
                            onDismissRequest = { showNumberFormatMenu = false },
                            modifier = Modifier.heightIn(max = 280.dp)
                        ) {
                            listOf("INDIAN" to "Indian (1,23,456)", "INTERNATIONAL" to "International (123,456)").forEach { (key, label) ->
                                DropdownMenuItem(
                                    text = { Text(label, fontWeight = if (numberFormat == key) FontWeight.Bold else FontWeight.Normal) },
                                    trailingIcon = if (numberFormat == key) { { Icon(Icons.Default.Check, contentDescription = null, tint = ElectricBlue) } } else null,
                                    onClick = {
                                        viewModel.setNumberFormat(key)
                                        showNumberFormatMenu = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // 4. CALENDAR & REPORTING
            SectionHeader("CALENDAR & REPORTING")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ElectricBlue.copy(alpha = 0.12f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = ElectricBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = "Month Start Day",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Custom report & summary cycle",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { if (monthStartDay > 1) viewModel.setMonthStartDay(monthStartDay - 1) },
                                modifier = Modifier.size(36.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = "Day $monthStartDay",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 12.dp),
                                color = ElectricBlue
                            )
                            OutlinedButton(
                                onClick = { if (monthStartDay < 28) viewModel.setMonthStartDay(monthStartDay + 1) },
                                modifier = Modifier.size(36.dp),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 5. INTERACTION & PRIVACY
            SectionHeader("INTERACTION & PRIVACY")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingSwitchRow(
                        icon = Icons.Default.Vibration,
                        iconTint = Amber500,
                        title = "Haptic Feedback",
                        subtitle = if (hapticFeedback) "Tactile vibration active on taps" else "Disabled",
                        checked = hapticFeedback,
                        onCheckedChange = { viewModel.setHapticFeedback(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingSwitchRow(
                        icon = Icons.Default.VisibilityOff,
                        iconTint = Rose500,
                        title = "Hide Amounts",
                        subtitle = "Mask balance and transaction totals across screens",
                        checked = hideAmounts,
                        onCheckedChange = { viewModel.setHideAmountsMode(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingSwitchRow(
                        icon = Icons.Default.Lightbulb,
                        iconTint = Emerald500,
                        title = "Show Tips & Guides",
                        subtitle = "Display contextual advice on dashboard and calculators",
                        checked = showTips,
                        onCheckedChange = { viewModel.setShowTips(it) }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    SettingSwitchRow(
                        icon = Icons.Default.LocationOn,
                        iconTint = ElectricBlue,
                        title = "Auto-tag Location",
                        subtitle = "Tag city/coordinates on new manual entries",
                        checked = autoTagLocation,
                        onCheckedChange = { viewModel.setAutoTagLocation(it) }
                    )
                }
            }

            // 6. OPTIONAL MODULES & EXTENSIONS
            SectionHeader("OPTIONAL MODULES")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column {
                    SettingSwitchRow(
                        icon = Icons.Default.AccountBalanceWallet,
                        iconTint = Emerald500,
                        title = "Enable Personal Finance",
                        subtitle = if (isPersonalFinanceEnabled) "Track net worth, bank accounts, investments & loans" else "Disabled (data kept safely on device)",
                        checked = isPersonalFinanceEnabled,
                        onCheckedChange = { viewModel.setPersonalFinanceEnabled(it) }
                    )
                }
            }

            // 7. RESTORE DEFAULTS
            OutlinedButton(
                onClick = { showRestoreDefaultsDialog = true },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp), tint = ElectricBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Restore Default Appearance Settings", fontWeight = FontWeight.SemiBold, color = ElectricBlue)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }



    // Bottom Sheet: Restore Defaults Confirmation
    if (showRestoreDefaultsDialog) {
        KaptureConfirmationSheet(
            title = "Restore Default Settings?",
            message = "Theme will be set to System Default, display density to Comfortable, decimal digits enabled, and month start to Day 1.",
            confirmText = "Restore Defaults",
            dismissText = "Cancel",
            icon = Icons.Default.Refresh,
            onConfirm = {
                viewModel.restoreDefaultAppearanceSettings()
                showRestoreDefaultsDialog = false
            },
            onDismiss = { showRestoreDefaultsDialog = false }
        )
    }
}

// REUSABLE COMPONENTS MATCHING SETTINGS SCREEN UI/UX

@Composable
private fun SectionHeader(title: String, color: Color = MaterialTheme.colorScheme.primary) {
    Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = color,
        modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun PastelIconBox(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun ThemeSelectRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PastelIconBox(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (isSelected) {
            Icon(Icons.Default.Check, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SettingActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
                onClick()
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PastelIconBox(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PastelIconBox(icon = icon, tint = iconTint)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = {
                com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
                onCheckedChange(it)
            },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ElectricBlue
            )
        )
    }
}

@Composable
private fun SegmentedOptionPill(
    label: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val view = androidx.compose.ui.platform.LocalView.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) ElectricBlue.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(
            1.dp,
            if (isSelected) ElectricBlue.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
        ),
        modifier = modifier.clickable {
            com.creditcardmanager.app.ui.util.AppHapticFeedback.performClick(view)
            onClick()
        }
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) ElectricBlue else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun SettingsCardSection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column { content() }
        }
    }
}
