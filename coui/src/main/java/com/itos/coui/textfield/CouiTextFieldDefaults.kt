package com.itos.coui.textfield

import android.graphics.Typeface
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.layout.CouiPageDefaults
import com.itos.coui.text.CouiTextKind
import com.itos.coui.text.couiLineSpacing
import com.itos.coui.text.couiTextStyle
import com.itos.coui.theme.CouiTheme
import kotlin.math.roundToInt

/**
 * 输入行的配色角色。输入行本身不绘制卡片背景，通常放入 [com.itos.coui.layout.Group] 与同页卡片统一呈现。
 * 需要强调色与主题不一致时，在 [CouiTextFieldDefaults.colors] 的结果上 `copy`。
 */
@Immutable
data class CouiTextFieldColors(
    /** 输入正文。 */
    val text: Color,
    /** 占位提示。 */
    val placeholder: Color,
    /** 光标。 */
    val cursor: Color,
    /** 禁用时的正文与占位提示。 */
    val disabled: Color,
)

/**
 * 带焦点下划线输入框的配色角色。
 * 省略颜色覆盖时由 [CouiTextFieldDefaults.underlinedColors] 按当前主题解析；
 * 需要单独调整强调线、占位提示或错误计数颜色时可在返回值上 `copy`。
 */
@Immutable
data class CouiUnderlinedTextFieldColors(
    /** 启用时的输入正文。 */
    val text: Color,
    /** 启用时的占位提示。 */
    val placeholder: Color,
    /** 光标。 */
    val cursor: Color,
    /** 禁用时的正文、占位提示与计数。 */
    val disabled: Color,
    /** 未聚焦时的底部基线。 */
    val indicator: Color,
    /** 聚焦时从起始侧展开的底部强调线。 */
    val focusedIndicator: Color,
    /** 尾部清除按钮的圆形底色。 */
    val clearIcon: Color,
    /** 正常状态的计数文案。 */
    val counter: Color,
    /** 错误态（`counterIsError = true`）的计数文案。 */
    val errorCounter: Color,
)

/**
 * 输入行、下划线输入框与前置选择器的固定度量与预设。
 * 卡片外壳由 [com.itos.coui.layout.Group] 或外部 Modifier 提供，组件只负责行内留白、最小高度与排版配色。
 */
object CouiTextFieldDefaults {
    /** 单行输入的最小高度；多行或放大字号时会继续撑高。 */
    val minHeight = 52.dp

    /** 行内留白；水平方向与分组行一致，垂直方向使 24dp 图标在首行居中。 */
    val contentPadding = PaddingValues(horizontal = CouiPageDefaults.rowPadding, vertical = 14.dp)

    internal val underlinedVerticalPadding = 15.dp

    /** 下划线输入框默认内边距；水平对齐分组卡片行边距（16dp），垂直对齐原厂 COUIInputView 无标题留白（15dp）。 */
    val underlinedContentPadding = PaddingValues(
        horizontal = CouiPageDefaults.rowPadding,
        vertical = underlinedVerticalPadding,
    )

    /** 槽位与输入区之间的间距（对应联系人编辑页图标及竖线到输入区的 12dp 间距）。 */
    val slotSpacing = 12.dp

    /** 带 24dp 前导图标的多行输入卡片内，`Divider(startIndent = ...)` 与首行文字对齐的缩进。 */
    val iconDividerIndent = CouiPageDefaults.rowPadding + CouiPageDefaults.iconSize + slotSpacing

    internal val selectorMinWidth = 37.dp
    internal val selectorMaxWidth = 105.dp
    internal val selectorDividerWidth = 1.dp
    internal val selectorDividerHeight = 14.dp

    internal fun selectorIndicatorColor(dark: Boolean): Color =
        Color(if (dark) 0x40FFFFFF else 0x29000000)

    @Composable
    fun colors(dark: Boolean = CouiTheme.isDark): CouiTextFieldColors {
        val theme = CouiTheme.colorSchemeFor(dark)
        // 禁用强度与页面禁用文字一致，避免同一页出现两种淡化程度。
        return CouiTextFieldColors(
            text = theme.onSurface,
            placeholder = theme.onSurfaceVariant,
            cursor = theme.accent,
            disabled = theme.onSurface.copy(alpha = .3f),
        )
    }

    /** [UnderlinedTextField] 的默认主题配色；底部基线随主题 `outlineVariant` 变化。 */
    @Composable
    fun underlinedColors(dark: Boolean = CouiTheme.isDark): CouiUnderlinedTextFieldColors {
        val theme = CouiTheme.colorSchemeFor(dark)
        return CouiUnderlinedTextFieldColors(
            text = theme.onSurface,
            placeholder = theme.onSurfaceVariant,
            cursor = theme.accent,
            disabled = theme.onSurface.copy(alpha = .3f),
            indicator = theme.outlineVariant,
            focusedIndicator = theme.accent,
            clearIcon = theme.onSurfaceVariant,
            counter = theme.onSurfaceVariant,
            errorCounter = if (dark) Color(0xFFFF6C61) else Color(0xFFDB382C),
        )
    }

    /**
     * 输入正文、占位提示与前置选择器共用的排版：16sp、常规字重、列表主文字行距，字体族跟随当前主题。
     */
    @Composable
    fun textStyle(): TextStyle {
        val configuration = LocalConfiguration.current
        val density = LocalDensity.current
        val family = CouiTheme.typography.body.fontFamily
        val themedTypeface = family?.let {
            LocalFontFamilyResolver.current.resolve(
                fontFamily = it,
                fontWeight = FontWeight.Normal,
                fontSynthesis = FontSynthesis.None,
            ).value as? Typeface
        }
        return remember(configuration, density, family, themedTypeface) {
            val weight = 400
            val typeface = themedTypeface ?: Typeface.create(
                Typeface.create("sans-serif", Typeface.NORMAL),
                weight,
                false,
            )
            val pixels = with(density) { 16.sp.toPx().roundToInt().toFloat() }
            couiTextStyle(
                typeface, weight, pixels, couiLineSpacing(CouiTextKind.ItemTitle),
                includeFontPadding = true, density = density,
            ).copy(fontFamily = family ?: FontFamily.SansSerif)
        }
    }
}
