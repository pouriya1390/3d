package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.repository.LearningProgressState
import com.example.ui.components.MonoTag
import com.example.ui.components.ScientificGridBackdrop
import com.example.ui.components.ScientificTopBar
import com.example.ui.components.TechnicalPanel
import com.example.ui.theme.DeepSpaceNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.IceBlue
import com.example.ui.theme.MidnightBlue
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.WarningAmber

@Composable
fun SettingsScreen(
    progress: LearningProgressState,
    onSetReducedMotion: (Boolean) -> Unit,
    onSetAutoRotateHome: (Boolean) -> Unit,
    onSetPersianDigits: (Boolean) -> Unit,
    onResetAllProgress: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by remember { mutableStateOf(false) }

    ScientificGridBackdrop(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScientificTopBar(
                title = "تنظیمات و درباره برنامه",
                subtitle = "SETTINGS & SCIENTIFIC INFO",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    TechnicalPanel(modifier = Modifier.fillMaxWidth()) {
                        Text("تجربه کاربری و انیمیشن", style = MaterialTheme.typography.titleMedium.copy(color = IceBlue))
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingSwitchRow(
                            title = "کاهش حرکت (Reduced Motion)",
                            description = "کاهش سرعت چرخش و انیمیشن‌های سه‌بعدی برای راحتی چشم",
                            checked = progress.reducedMotion,
                            onCheckedChange = onSetReducedMotion,
                            testTag = "switch_reduced_motion",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingSwitchRow(
                            title = "چرخش خودکار کره زمین در خانه",
                            description = "چرخش آرام سیاره زمین در صفحه اصلی آزمایشگاه",
                            checked = progress.autoRotateHome,
                            onCheckedChange = onSetAutoRotateHome,
                            testTag = "switch_auto_rotate",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingSwitchRow(
                            title = "نمایش ارقام فارسی",
                            description = "استفاده از اعداد فارسی (۰۱۲۳۴۵۶۷۸۹) در گزارش‌های آموزشی",
                            checked = progress.persianDigits,
                            onCheckedChange = onSetPersianDigits,
                            testTag = "switch_persian_digits",
                        )
                    }
                }

                item {
                    TechnicalPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = WarningAmber.copy(alpha = 0.45f),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(20.dp))
                            Text("شفافیت علمی و محدودیت مدل", style = MaterialTheme.typography.titleMedium.copy(color = WarningAmber))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "SEISMO 3D یک آزمایشگاه مجازی کاملاً آموزشی است. تمامی نمودارها، سرعت‌های امواج و مسیرهای انتشار در شبیه‌سازی، پارامترهای مفهومی ساده‌شده برای درک بهتر دانش‌آموزان هستند و نباید برای پیش‌بینی زمین‌لرزه‌های واقعی یا تحلیل مهندسی استفاده شوند.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = SoftWhite),
                        )
                    }
                }

                item {
                    TechnicalPanel(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("درباره SEISMO 3D", style = MaterialTheme.typography.titleMedium)
                            MonoTag(text = "v1.0 OFFLINE", accent = ElectricCyan)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "آزمایشگاه سه‌بعدی زمین‌لرزه • موتور رندر بومی OpenGL ES 2.0 • ذخیره‌سازی محلی با Room Database بدون نیاز به اینترنت یا حساب کاربری.",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_reset_progress_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ErrorCoral.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCoral),
                    ) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("بازنشانی کامل پیشرفت محلی", style = MaterialTheme.typography.labelLarge.copy(color = ErrorCoral))
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = MidnightBlue,
            title = { Text("بازنشانی پیشرفت؟", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "تمام امتیازها، مأموریت‌های تکمیل‌شده و لایه‌های ثبت‌شده از حافظه محلی حذف می‌شوند. آیا مطمئن هستید؟",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetAllProgress()
                    },
                    modifier = Modifier.testTag("confirm_reset_button"),
                ) {
                    Text("بله، بازنشانی شود", color = ErrorCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("انصراف", color = IceBlue)
                }
            },
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(color = SoftWhite))
            Text(description, style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText))
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DeepSpaceNavy,
                checkedTrackColor = ElectricCyan,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}
