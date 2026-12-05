package com.itos.coui.demo

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.itos.coui.backdrop.couiBackdrop
import com.itos.coui.backdrop.rememberCouiBackdrop
import com.itos.coui.button.Button
import com.itos.coui.button.CouiButtonDefaults
import com.itos.coui.button.CouiButtonStyle
import com.itos.coui.dialog.CouiDialogDefaults
import com.itos.coui.layout.Divider
import com.itos.coui.layout.Footer
import com.itos.coui.layout.Group
import com.itos.coui.theme.CouiColor
import com.itos.coui.theme.CouiTheme

private data class ButtonAccentPreset(val labelRes: Int, val light: Color, val dark: Color)

private val ButtonAccentPresets = listOf(
    ButtonAccentPreset(R.string.button_accent_green, CouiColor.Day.GREEN, CouiColor.Night.GREEN),
    ButtonAccentPreset(R.string.button_accent_orange, CouiColor.Day.ORANGE, CouiColor.Night.ORANGE),
    ButtonAccentPreset(R.string.button_accent_cyan, CouiColor.Day.CYAN_BLUE, CouiColor.Night.CYAN_BLUE),
    ButtonAccentPreset(R.string.button_accent_purple, Color(0xFF6B57FF), Color(0xFF8373FF)),
    ButtonAccentPreset(R.string.button_accent_gray, CouiColor.Day.GRAY, Color(0xFF666666)),
)

@Composable
internal fun ButtonSample(dark: Boolean) {
    var enabled by rememberSaveable { mutableStateOf(true) }
    var blurMaterial by rememberSaveable { mutableStateOf(true) }
    var accentIndex by rememberSaveable { mutableIntStateOf(0) }
    var lastClicked by rememberSaveable { mutableStateOf<String?>(null) }

    val blurSupported = Build.VERSION.SDK_INT >= 34
    val destructive = CouiDialogDefaults.colors(dark).destructive
    val selectedPreset = ButtonAccentPresets[accentIndex.coerceIn(ButtonAccentPresets.indices)]
    val customAccent = if (dark) selectedPreset.dark else selectedPreset.light

    val cardSecondary = CouiButtonDefaults.secondaryColors(dark = dark)
    val warningTextColors = cardSecondary.copy(
        content = destructive,
        disabledContent = destructive.copy(alpha = 0.38f),
    )
    val transparentWarningColors = CouiButtonDefaults.transparentColors(dark = dark).copy(
        content = destructive,
        disabledContent = destructive.copy(alpha = 0.38f),
    )
    val customAccentTextColors = cardSecondary.copy(
        content = customAccent,
        disabledContent = customAccent.copy(alpha = 0.38f),
    )

    Group {
        DemoSwitchPreference(
            title = stringResource(R.string.button_enabled),
            checked = enabled,
            onCheckedChange = { enabled = it },
        )
        Divider()
        if (blurSupported) {
            DemoSwitchPreference(
                title = stringResource(R.string.button_blur_material),
                summary = stringResource(R.string.button_blur_material_summary),
                checked = blurMaterial,
                onCheckedChange = { blurMaterial = it },
            )
        } else {
            DemoPreference(
                title = stringResource(R.string.button_blur_material),
                summary = stringResource(R.string.requires_api_34),
                enabled = false,
            )
        }
    }

    val primaryLabel = stringResource(R.string.button_primary_label)
    val secondaryLabel = stringResource(R.string.button_secondary_label)
    val transparentLabel = stringResource(R.string.button_transparent_label)
    val cancelLabel = stringResource(R.string.dialog_cancel)
    val confirmLabel = stringResource(R.string.dialog_confirm)
    val circleLabel = stringResource(R.string.button_single_char)
    val longLabel = stringResource(R.string.button_long_label)
    val warningTextLabel = stringResource(R.string.button_warning_text_label)
    val warningFilledLabel = stringResource(R.string.button_warning_filled_label)
    val transparentWarningLabel = stringResource(R.string.button_transparent_warning_label)

    Group(title = stringResource(R.string.button_section_blur_material)) {
        ButtonMaterialStage(
            dark = dark,
            enabled = enabled,
            blurEnabled = blurSupported && blurMaterial,
            destructive = destructive,
            primaryLabel = primaryLabel,
            secondaryLabel = secondaryLabel,
            transparentLabel = transparentLabel,
            warningFilledLabel = warningFilledLabel,
            transparentWarningLabel = transparentWarningLabel,
            onButtonClick = { lastClicked = it },
        )
    }

    Group(title = stringResource(R.string.button_section_basic)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = primaryLabel,
                onClick = { lastClicked = primaryLabel },
                enabled = enabled,
                dark = dark,
                style = CouiButtonStyle.Primary,
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = secondaryLabel,
                onClick = { lastClicked = secondaryLabel },
                enabled = enabled,
                dark = dark,
                style = CouiButtonStyle.Secondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    text = cancelLabel,
                    onClick = { lastClicked = cancelLabel },
                    enabled = enabled,
                    dark = dark,
                    style = CouiButtonStyle.Secondary,
                )
                Button(
                    modifier = Modifier.weight(1f),
                    text = confirmLabel,
                    onClick = { lastClicked = confirmLabel },
                    enabled = enabled,
                    dark = dark,
                    style = CouiButtonStyle.Primary,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    text = circleLabel,
                    onClick = { lastClicked = circleLabel },
                    enabled = enabled,
                    dark = dark,
                    style = CouiButtonStyle.Secondary,
                )
                Button(
                    modifier = Modifier.weight(1f),
                    text = longLabel,
                    onClick = { lastClicked = longLabel },
                    enabled = enabled,
                    dark = dark,
                    style = CouiButtonStyle.Secondary,
                )
            }
        }
    }

    val customPrimaryLabel = stringResource(R.string.button_custom_primary_label)
    val customSecondaryLabel = stringResource(R.string.button_custom_secondary_label)
    Group(title = stringResource(R.string.button_section_custom_accent)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val ringColor = CouiTheme.colorSchemeFor(dark).onSurface
                ButtonAccentPresets.forEachIndexed { index, preset ->
                    val swatch = if (dark) preset.dark else preset.light
                    val selected = index == accentIndex
                    val swatchLabel = stringResource(preset.labelRes)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .then(
                                if (selected) Modifier.border(2.dp, ringColor, CircleShape)
                                else Modifier,
                            )
                            .selectable(
                                selected = selected,
                                role = Role.RadioButton,
                                onClick = { accentIndex = index },
                            )
                            .semantics { contentDescription = swatchLabel },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (selected) 26.dp else 30.dp)
                                .clip(CircleShape)
                                .background(swatch),
                        )
                    }
                }
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = customPrimaryLabel,
                onClick = { lastClicked = customPrimaryLabel },
                enabled = enabled,
                dark = dark,
                style = CouiButtonStyle.Primary,
                colors = CouiButtonDefaults.primaryColors(customAccent),
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = customSecondaryLabel,
                onClick = { lastClicked = customSecondaryLabel },
                enabled = enabled,
                dark = dark,
                style = CouiButtonStyle.Secondary,
                colors = customAccentTextColors,
            )
        }
    }

    Group(title = stringResource(R.string.button_section_semantic_transparent)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = warningTextLabel,
                onClick = { lastClicked = warningTextLabel },
                enabled = enabled,
                dark = dark,
                style = CouiButtonStyle.Secondary,
                colors = warningTextColors,
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = warningFilledLabel,
                onClick = { lastClicked = warningFilledLabel },
                enabled = enabled,
                dark = dark,
                style = CouiButtonStyle.Primary,
                colors = CouiButtonDefaults.primaryColors(destructive),
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = transparentLabel,
                onClick = { lastClicked = transparentLabel },
                enabled = enabled,
                dark = dark,
                style = CouiButtonStyle.Transparent,
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = transparentWarningLabel,
                onClick = { lastClicked = transparentWarningLabel },
                enabled = enabled,
                dark = dark,
                style = CouiButtonStyle.Transparent,
                colors = transparentWarningColors,
            )
        }
    }

    lastClicked?.let { clicked ->
        Footer(text = stringResource(R.string.button_last_clicked, clicked))
    }
}

@Composable
private fun ButtonMaterialStage(
    dark: Boolean,
    enabled: Boolean,
    blurEnabled: Boolean,
    destructive: Color,
    primaryLabel: String,
    secondaryLabel: String,
    transparentLabel: String,
    warningFilledLabel: String,
    transparentWarningLabel: String,
    onButtonClick: (String) -> Unit,
) {
    val stageBackdrop = rememberCouiBackdrop()
    val activeBackdrop = if (blurEnabled) stageBackdrop else null
    val transparentWarningColors = CouiButtonDefaults.transparentColors(dark = dark).copy(
        content = destructive,
        disabledContent = destructive.copy(alpha = 0.38f),
    )
    // 高饱和底图避免浅色模式接近纯白导致 Secondary（80% 白）与 Transparent（通透玻璃）难以区分。
    val backdropBrush = Brush.linearGradient(
        if (dark) listOf(Color(0xFF102A43), Color(0xFF3E1F47), Color(0xFF173D35))
        else listOf(Color(0xFF3B82D6), Color(0xFFCF5D83), Color(0xFF2EA07A)),
    )

    Box(Modifier.fillMaxWidth()) {
        // 独立兄弟背景源，不包含上方按钮，用于呈现按钮自身的实时模糊透底。
        Box(Modifier.matchParentSize().couiBackdrop(stageBackdrop).background(backdropBrush)) {
            Canvas(Modifier.fillMaxSize()) {
                val orbA = if (dark) Color(0x9935A7FF) else Color(0x88FFE066)
                val orbB = if (dark) Color(0x88FF6B9D) else Color(0x771E40AF)
                val orbC = if (dark) Color(0x8838D9A9) else Color(0x77FFFFFF)
                drawCircle(orbA, radius = size.minDimension * 0.40f, center = Offset(size.width * 0.18f, size.height * 0.25f))
                drawCircle(orbB, radius = size.minDimension * 0.42f, center = Offset(size.width * 0.84f, size.height * 0.40f))
                drawCircle(orbC, radius = size.minDimension * 0.36f, center = Offset(size.width * 0.46f, size.height * 0.86f))
            }
            Text(
                text = stringResource(R.string.button_blur_preview_background),
                modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 24.dp),
                color = Color.White.copy(alpha = if (dark) 0.72f else 0.88f),
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    text = secondaryLabel,
                    onClick = { onButtonClick(secondaryLabel) },
                    enabled = enabled,
                    backdrop = activeBackdrop,
                    dark = dark,
                    style = CouiButtonStyle.Secondary,
                )
                Button(
                    modifier = Modifier.weight(1f),
                    text = primaryLabel,
                    onClick = { onButtonClick(primaryLabel) },
                    enabled = enabled,
                    backdrop = activeBackdrop,
                    dark = dark,
                    style = CouiButtonStyle.Primary,
                )
            }
            Button(
                modifier = Modifier.fillMaxWidth(),
                text = transparentLabel,
                onClick = { onButtonClick(transparentLabel) },
                enabled = enabled,
                backdrop = activeBackdrop,
                dark = dark,
                style = CouiButtonStyle.Transparent,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    text = transparentWarningLabel,
                    onClick = { onButtonClick(transparentWarningLabel) },
                    enabled = enabled,
                    backdrop = activeBackdrop,
                    dark = dark,
                    style = CouiButtonStyle.Transparent,
                    colors = transparentWarningColors,
                )
                Button(
                    modifier = Modifier.weight(1f),
                    text = warningFilledLabel,
                    onClick = { onButtonClick(warningFilledLabel) },
                    enabled = enabled,
                    backdrop = activeBackdrop,
                    dark = dark,
                    style = CouiButtonStyle.Primary,
                    colors = CouiButtonDefaults.primaryColors(destructive),
                )
            }
        }
    }
}
