package com.itos.coui.textfield

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.toTextFieldBuffer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.hintText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import com.itos.coui.theme.CouiTheme
import kotlinx.coroutines.flow.first

/**
 * 无边框 COUI 输入行，通常放进 [com.itos.coui.layout.Group] 组成单行卡片或带分隔线的多行/可展开表单卡片；
 * 也可配合外部 Modifier 单独使用。值、校验、展开与业务提交均由宿主持有。
 *
 * 聚焦不画描边或底色变化，编辑态只由光标体现。点击输入行任意留白均可聚焦，
 * [leading]、[prefix] 与 [trailing] 槽位内的可点击控件优先消费事件，不连带聚焦输入区；
 * 图标尺寸与颜色由调用方决定，组件不创建局部主题作用域。
 *
 * [textStyle] 合并覆盖 [CouiTextFieldDefaults.textStyle]，文字颜色始终由 [colors] 控制。
 * [placeholder] 按显示变换后的可见文本判断空态，同时写入编辑节点的无障碍提示；
 * [autoFocus] 在启用且非只读、所属窗口获焦后请求焦点并弹起键盘（同一页面至多开启一处）。
 * [minLines] 与 [maxLines] 须满足 `minLines > 0` 且 `maxLines >= minLines`，否则在入口抛出 `IllegalArgumentException`。
 * 两者均为 `1` 时自动启用单行横向滚动模式；任一大于 `1` 时自动进入多行模式，超出 [maxLines] 后在输入区内部滚动。
 * `enabled = false` 时停止输入、释放已有焦点并改用禁用文字色；`readOnly = true` 仍可聚焦、选择与复制。
 */
@Composable
fun TextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    autoFocus: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = minLines,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    interactionSource: MutableInteractionSource? = null,
    dark: Boolean = CouiTheme.isDark,
    colors: CouiTextFieldColors = CouiTextFieldDefaults.colors(dark),
    contentPadding: PaddingValues = CouiTextFieldDefaults.contentPadding,
    textStyle: TextStyle = TextStyle.Default,
    placeholder: String? = null,
    leading: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    require(minLines > 0) { "minLines 必须大于 0，当前为 $minLines" }
    require(maxLines >= minLines) { "maxLines ($maxLines) 不能小于 minLines ($minLines)" }
    val focusRequester = remember { FocusRequester() }
    var ownsFocus by remember { mutableStateOf(false) }
    TextFieldFocusEffects(enabled, readOnly, autoFocus, ownsFocus, focusRequester)
    val resolvedStyle = CouiTextFieldDefaults.textStyle().merge(textStyle)
    val hint = placeholder?.takeIf { it.isNotEmpty() }
    val singleLine = minLines == 1 && maxLines == 1
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .defaultMinSize(minHeight = CouiTextFieldDefaults.minHeight)
            .focusRequester(focusRequester)
            .onFocusChanged { ownsFocus = it.hasFocus }
            .then(if (hint == null) Modifier else Modifier.semantics { hintText = hint }),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = resolvedStyle.copy(color = if (enabled) colors.text else colors.disabled),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.cursor),
        decorationBox = { inner ->
            val visibleTextIsEmpty = if (visualTransformation == VisualTransformation.None) {
                value.isEmpty()
            } else {
                remember(value, visualTransformation) {
                    visualTransformation.filter(AnnotatedString(value)).text.isEmpty()
                }
            }
            CouiTextFieldDecoration(
                placeholder = hint,
                visibleTextIsEmpty = visibleTextIsEmpty,
                enabled = enabled,
                singleLine = singleLine,
                maxPlaceholderLines = maxLines,
                textStyle = resolvedStyle,
                colors = colors,
                contentPadding = contentPadding,
                leading = leading,
                prefix = prefix,
                trailing = trailing,
                inner = inner,
            )
        },
    )
}

/**
 * 同一外观的宿主状态重载：编辑事务、选区、光标与撤销栈由 [state] 持有，组件不复制文本。
 * [minLines] 与 [maxLines] 与值回调重载保持同一契约（两者均为 `1` 时自动单行，否则按起止行数自动多行并限制可见上限）；
 * [inputTransformation] 与 [outputTransformation] 直接交给 Foundation，占位提示空态以 [outputTransformation] 变换后的可见文本为准。
 * [autoFocus] 在启用且非只读、所属窗口获焦后请求焦点并弹起键盘。
 */
@Composable
fun TextField(
    modifier: Modifier = Modifier,
    state: TextFieldState,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    autoFocus: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = minLines,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    interactionSource: MutableInteractionSource? = null,
    dark: Boolean = CouiTheme.isDark,
    colors: CouiTextFieldColors = CouiTextFieldDefaults.colors(dark),
    contentPadding: PaddingValues = CouiTextFieldDefaults.contentPadding,
    textStyle: TextStyle = TextStyle.Default,
    placeholder: String? = null,
    leading: (@Composable () -> Unit)? = null,
    prefix: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    require(minLines > 0) { "minLines 必须大于 0，当前为 $minLines" }
    require(maxLines >= minLines) { "maxLines ($maxLines) 不能小于 minLines ($minLines)" }
    val focusRequester = remember { FocusRequester() }
    var ownsFocus by remember { mutableStateOf(false) }
    TextFieldFocusEffects(enabled, readOnly, autoFocus, ownsFocus, focusRequester)
    val resolvedStyle = CouiTextFieldDefaults.textStyle().merge(textStyle)
    val hint = placeholder?.takeIf { it.isNotEmpty() }
    val singleLine = minLines == 1 && maxLines == 1
    val lineLimits = if (singleLine) {
        TextFieldLineLimits.SingleLine
    } else {
        TextFieldLineLimits.MultiLine(minHeightInLines = minLines, maxHeightInLines = maxLines)
    }
    BasicTextField(
        state = state,
        modifier = modifier
            .defaultMinSize(minHeight = CouiTextFieldDefaults.minHeight)
            .focusRequester(focusRequester)
            .onFocusChanged { ownsFocus = it.hasFocus }
            .then(if (hint == null) Modifier else Modifier.semantics { hintText = hint }),
        enabled = enabled,
        readOnly = readOnly,
        inputTransformation = inputTransformation,
        textStyle = resolvedStyle.copy(color = if (enabled) colors.text else colors.disabled),
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(colors.cursor),
        outputTransformation = outputTransformation,
        decorator = { inner ->
            val visibleTextIsEmpty = if (outputTransformation == null) {
                state.text.isEmpty()
            } else {
                remember(state.text, outputTransformation) {
                    val buffer = state.toTextFieldBuffer()
                    with(outputTransformation) { buffer.transformOutput() }
                    buffer.length == 0
                }
            }
            CouiTextFieldDecoration(
                placeholder = hint,
                visibleTextIsEmpty = visibleTextIsEmpty,
                enabled = enabled,
                singleLine = singleLine,
                maxPlaceholderLines = maxLines,
                textStyle = resolvedStyle,
                colors = colors,
                contentPadding = contentPadding,
                leading = leading,
                prefix = prefix,
                trailing = trailing,
                inner = inner,
            )
        },
    )
}

@Composable
internal fun TextFieldFocusEffects(
    enabled: Boolean,
    readOnly: Boolean,
    autoFocus: Boolean,
    hasFocus: Boolean,
    focusRequester: FocusRequester,
) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val windowInfo = LocalWindowInfo.current
    LaunchedEffect(enabled) {
        if (!enabled && hasFocus) {
            keyboard?.hide()
            focusManager.clearFocus()
        }
    }
    LaunchedEffect(enabled, readOnly, autoFocus, windowInfo) {
        if (enabled && !readOnly && autoFocus) {
            snapshotFlow { windowInfo.isWindowFocused }.first { it }
            if (focusRequester.requestFocus()) keyboard?.show()
        }
    }
}

@Composable
private fun CouiTextFieldDecoration(
    placeholder: String?,
    visibleTextIsEmpty: Boolean,
    enabled: Boolean,
    singleLine: Boolean,
    maxPlaceholderLines: Int,
    textStyle: TextStyle,
    colors: CouiTextFieldColors,
    contentPadding: PaddingValues,
    leading: (@Composable () -> Unit)?,
    prefix: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    inner: @Composable () -> Unit,
) {
    val direction = LocalLayoutDirection.current
    val placeholderColor = if (enabled) colors.placeholder else colors.disabled
    val topPadding = contentPadding.calculateTopPadding()
    val bottomPadding = contentPadding.calculateBottomPadding()
    val symmetricVertical = minOf(topPadding, bottomPadding)
    // 单行把对称垂直留白留在文本区，让前置选择器与尾部按钮在 52dp 行高内保留充足点击区；
    // 非对称差值（如多项分组首尾 +2dp）保留在整行 Row，使槽位与正文保持同一条水平中线。
    val rowModifier = if (singleLine) {
        Modifier.padding(
            start = contentPadding.calculateStartPadding(direction),
            top = topPadding - symmetricVertical,
            end = contentPadding.calculateEndPadding(direction),
            bottom = bottomPadding - symmetricVertical,
        )
    } else {
        Modifier.padding(contentPadding)
    }
    Row(
        modifier = rowModifier,
        horizontalArrangement = Arrangement.spacedBy(CouiTextFieldDefaults.slotSpacing),
        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
    ) {
        leading?.invoke()
        prefix?.invoke()
        Box(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (singleLine) {
                        Modifier.padding(top = symmetricVertical, bottom = symmetricVertical)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
        ) {
            if (visibleTextIsEmpty && placeholder != null) {
                BasicText(
                    text = placeholder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { hideFromAccessibility() },
                    maxLines = maxPlaceholderLines,
                    overflow = TextOverflow.Ellipsis,
                    style = textStyle.copy(color = placeholderColor),
                )
            }
            Box(Modifier.fillMaxWidth()) { inner() }
        }
        trailing?.invoke()
    }
}
