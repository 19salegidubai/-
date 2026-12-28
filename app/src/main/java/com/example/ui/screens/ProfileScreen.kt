package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.model.AppLanguage
import com.example.domain.model.CurrencyUnit
import com.example.domain.model.ThemeMode
import com.example.ui.components.PlanBadge
import com.example.ui.components.SabadchiCard
import com.example.ui.localization.stringsFor
import com.example.ui.theme.PremiumGold
import com.example.ui.viewmodel.SabadchiUiState
import com.example.util.Formatters

@Composable
fun ProfileScreen(
    uiState: SabadchiUiState,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onCurrencyChange: (CurrencyUnit) -> Unit,
    onBudgetAlertToggle: (Boolean) -> Unit,
    onShoppingReminderToggle: (Boolean) -> Unit,
    onExportBackupClick: () -> Unit,
    onImportBackupClick: () -> Unit,
    onTogglePinClick: (Boolean) -> Unit,
    onChangePinClick: () -> Unit,
    onOpenSubscription: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val s = stringsFor(settings.language)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = s.profileTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Offline privacy banner
            item {
                SabadchiCard(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    contentPadding = 16
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OfflinePin,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.appName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = s.profileOfflineNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Preferences: Language, Theme, Currency
            item {
                SabadchiCard(contentPadding = 16) {
                    Text(
                        text = s.sectionPreferences,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Language
                    SettingRowHeader(Icons.Rounded.Language, s.languageSetting)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = settings.language == AppLanguage.FA,
                            onClick = { onLanguageChange(AppLanguage.FA) },
                            label = { Text(s.languagePersian) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lang_fa_chip"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        FilterChip(
                            selected = settings.language == AppLanguage.EN,
                            onClick = { onLanguageChange(AppLanguage.EN) },
                            label = { Text(s.languageEnglish) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lang_en_chip"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Theme
                    SettingRowHeader(Icons.Rounded.Brightness6, s.themeSetting)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = settings.themeMode == ThemeMode.LIGHT,
                            onClick = { onThemeChange(ThemeMode.LIGHT) },
                            label = { Text(s.themeLight) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_light_chip"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        FilterChip(
                            selected = settings.themeMode == ThemeMode.DARK,
                            onClick = { onThemeChange(ThemeMode.DARK) },
                            label = { Text(s.themeDark) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_dark_chip"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        FilterChip(
                            selected = settings.themeMode == ThemeMode.SYSTEM,
                            onClick = { onThemeChange(ThemeMode.SYSTEM) },
                            label = { Text(s.themeSystem) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_system_chip"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Currency Unit
                    SettingRowHeader(Icons.Rounded.CurrencyExchange, s.currencySetting)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = s.currencyHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = settings.currencyUnit == CurrencyUnit.TOMAN,
                            onClick = { onCurrencyChange(CurrencyUnit.TOMAN) },
                            label = { Text(s.currencyToman) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("currency_toman_chip"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        FilterChip(
                            selected = settings.currencyUnit == CurrencyUnit.RIAL,
                            onClick = { onCurrencyChange(CurrencyUnit.RIAL) },
                            label = { Text(s.currencyRial) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("currency_rial_chip"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }

            // Notifications
            item {
                SabadchiCard(contentPadding = 16) {
                    Text(
                        text = s.sectionNotifications,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    ToggleSettingRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = s.budgetAlertToggle,
                        subtitle = s.budgetAlertDesc,
                        checked = settings.budgetAlertEnabled,
                        onCheckedChange = onBudgetAlertToggle,
                        testTag = "toggle_budget_alert"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(10.dp))
                    ToggleSettingRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = s.shoppingReminderToggle,
                        subtitle = s.shoppingReminderDesc,
                        checked = settings.shoppingReminderEnabled,
                        onCheckedChange = onShoppingReminderToggle,
                        testTag = "toggle_shopping_reminder"
                    )
                }
            }

            // Backup & Restore
            item {
                SabadchiCard(contentPadding = 16) {
                    Text(
                        text = s.sectionBackup,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val lastStr = if (settings.lastBackupMillis > 0L) {
                        Formatters.formatDate(settings.lastBackupMillis, settings.language)
                    } else s.backupNever
                    Text(
                        text = "${s.lastBackupLabel}: $lastStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ClickableSettingRow(
                        icon = Icons.Rounded.Backup,
                        title = s.exportBackup,
                        subtitle = s.exportBackupDesc,
                        onClick = onExportBackupClick,
                        testTag = "export_backup_row"
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(6.dp))
                    ClickableSettingRow(
                        icon = Icons.Rounded.Restore,
                        title = s.importBackup,
                        subtitle = s.importBackupDesc,
                        onClick = onImportBackupClick,
                        testTag = "import_backup_row"
                    )
                }
            }

            // Security & PIN Lock
            item {
                SabadchiCard(contentPadding = 16) {
                    Text(
                        text = s.sectionSecurity,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    ToggleSettingRow(
                        icon = Icons.Rounded.Lock,
                        title = s.pinLockToggle,
                        subtitle = if (settings.pinLockEnabled) s.pinLockEnabledDesc else s.pinLockDisabledDesc,
                        checked = settings.pinLockEnabled,
                        onCheckedChange = onTogglePinClick,
                        testTag = "toggle_pin_lock"
                    )
                    if (settings.pinLockEnabled) {
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = onChangePinClick,
                            modifier = Modifier.testTag("change_pin_button")
                        ) {
                            Text(s.changePin)
                        }
                    }
                }
            }

            // Subscription management
            item {
                SabadchiCard(
                    onClick = onOpenSubscription,
                    contentPadding = 16,
                    modifier = Modifier.testTag("manage_subscription_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PremiumGold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = PremiumGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.manageSubscription,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${s.currentPlanLabel}: ${if (settings.isPremium) s.planPremium else s.planFree}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        PlanBadge(
                            label = if (settings.isPremium) s.premiumBadge else s.freeBadge,
                            isPremium = settings.isPremium
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SettingRowHeader(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ToggleSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun ClickableSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    androidx.compose.material3.Surface(
        onClick = onClick,
        color = androidx.compose.ui.graphics.Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
